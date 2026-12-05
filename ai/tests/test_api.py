import importlib.util
import sys
from time import perf_counter, sleep
import unittest
from concurrent.futures import ThreadPoolExecutor
from threading import Event

from pydantic import ValidationError

from app.chatbot_engine import load_engine
from app.schemas import ChatRequest, ChatResponse


class EngineTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        started = perf_counter()
        cls.engine = load_engine()
        print(f"Artifact load: {perf_counter()-started:.2f}s", flush=True)

    def test_chat_and_errors_without_notebook(self):
        examples = {
            "Xin chào": {"ok"},
            "Hôm nay tôi nên nấu món gì?": {"ok"},
            "Tôi có trứng và cà chua thì nấu món gì?": {"ok"},
            "Tôi có cà chua và hành lá.": {"ok"},
            "Hướng dẫn tôi nấu thịt kho trứng": {"insufficient_data", "partial"},
            "Giải phương trình bậc hai": {"out_of_scope"},
            "Tìm công thức silica uranium": {"insufficient_data"},
        }
        for i, (query, statuses) in enumerate(examples.items()):
            with self.subTest(query=query):
                result = self.engine.chat(query, f"direct-{i}")
                self.assertIn(result["status"], statuses)
                self.assertTrue(result["answer"])
                ChatResponse(session_id="a"*32, **result)
        self.assertIs(load_engine(), self.engine)
        self.assertFalse({"IPython", "nbformat", "ipywidgets"} & sys.modules.keys())

    def test_validation(self):
        for body in ({}, {"message": " "}, {"message": "x"*701}, {"message": 12},
                     {"message": "cá", "session_id": "bad"}, {"message": "cá", "token": "private"}):
            with self.subTest(body=body), self.assertRaises(ValidationError):
                ChatRequest.model_validate(body)

    def test_saved_index_regression(self):
        expected = {
            "Cho tôi thực đơn có cá với hành lá.": ("menu_suggestion", "dish6006"),
            "Cá thù nấu với món gì?": ("ingredient_recommendation", "dish6918"),
        }
        for query, (intent, record_id) in expected.items():
            with self.subTest(query=query):
                got = self.engine.chat(query, query)
                self.assertEqual(got["status"], "ok")
                self.assertIn(intent, got["intent"])
                self.assertEqual(got["sources"][0]["document_id"],
                                 f"vietnamese_recipe:dish_ingredients:{record_id}")

    def test_session_isolation(self):
        first = self.engine.chat("Tôi có cà chua và hành lá", "engine-a")
        follow = "Món thứ nhất cần gì?"
        self.assertEqual(self.engine.chat(follow, "engine-b")["status"], "clarify")
        result = self.engine.chat(follow, "engine-a")
        self.assertEqual(result["sources"][0]["document_id"], first["sources"][0]["document_id"])


@unittest.skipUnless(importlib.util.find_spec("fastapi"), "FastAPI unavailable")
class HttpTests(unittest.TestCase):
    def test_real_chat_and_restart(self):
        from fastapi.testclient import TestClient
        from app.main import create_app

        calls = []
        def loader():
            calls.append(True)
            return load_engine()

        with TestClient(create_app(loader)) as client:
            self.assertEqual(client.get("/health").status_code, 200)
            self.assertTrue(client.get("/health").json()["ready"])
            self.assertEqual(client.get("/docs").status_code, 200)
            self.assertIn("/api/v1/chat", client.get("/openapi.json").json()["paths"])
            def send(message, **extra):
                return client.post("/api/v1/chat", json={"message": message, **extra})
            for message in ("", " " * 3, "x"*701, 3):
                self.assertEqual(send(message).status_code, 422)
            self.assertEqual(client.post("/api/v1/chat", content="{",
                                         headers={"Content-Type":"application/json"}).status_code, 422)
            first = send("Tôi có cà chua và hành lá").json()
            self.assertTrue(first["sources"])
            self.assertIn("Cà chua", first["answer"])
            self.assertEqual(send("Món thứ nhất cần gì?").json()["status"], "clarify")
            second = send("Món thứ nhất cần gì?", session_id=first["session_id"]).json()
            self.assertEqual(second["sources"][0]["document_id"], first["sources"][0]["document_id"])
            self.assertEqual(send("Xin chào", session_id="f"*32).status_code, 404)
            self.assertEqual(len(calls), 1)
        with TestClient(create_app(loader)) as client:
            self.assertTrue(client.get("/health").json()["ready"])
        self.assertEqual(len(calls), 2)

    def test_unavailable(self):
        from fastapi.testclient import TestClient
        from app.main import create_app

        def missing():
            raise FileNotFoundError("private")
        with TestClient(create_app(missing)) as client:
            self.assertEqual(client.get("/health").status_code, 503)
            response = client.post("/api/v1/chat", json={"message":"Xin chào"})
            self.assertEqual(response.status_code, 503)
            self.assertNotIn("private", response.text)

    def test_busy_timeout_and_inference_failure(self):
        from fastapi.testclient import TestClient
        from unittest.mock import patch
        from app.main import create_app

        started, release = Event(), Event()
        class BlockingEngine:
            sessions = {}
            def chat(self, *_):
                started.set()
                release.wait(3)
                raise ValueError("private")
        with patch("app.main.INFERENCE_TIMEOUT", 0.5), TestClient(create_app(BlockingEngine)) as client:
            with ThreadPoolExecutor(max_workers=1) as pool:
                first = pool.submit(client.post, "/api/v1/chat", json={"message": "Xin chào"})
                try:
                    self.assertTrue(started.wait(2))
                    self.assertEqual(client.post("/api/v1/chat", json={"message":"Xin chào"}).status_code, 429)
                    self.assertEqual(first.result(2).status_code, 504)
                finally:
                    release.set()
            for _ in range(50):
                result = client.post("/api/v1/chat", json={"message":"Xin chào"})
                if result.status_code != 429:
                    break
                sleep(0.01)
            self.assertEqual(result.status_code, 500)
            self.assertNotIn("private", result.text)
