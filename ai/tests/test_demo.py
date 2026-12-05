from time import time
import unittest

from app.demo_auth import AuthUnavailable, DemoAccess, uid_from_claims


class DemoAuthTests(unittest.TestCase):
    def test_claim_checks(self):
        claims = {"sub": "user-a", "aud": "cookmate", "iss": "https://securetoken.google.com/cookmate",
                  "auth_time": int(time())}
        self.assertNotEqual(uid_from_claims(claims, "cookmate"), claims["sub"])
        for change in ({"aud": "other"}, {"iss": "other"}, {"sub": ""}, {"auth_time": int(time()) + 60}):
            with self.assertRaises(ValueError):
                uid_from_claims({**claims, **change}, "cookmate")

    def test_quota_window(self):
        access = DemoAccess(lambda token: token)
        for _ in range(6):
            self.assertIsNone(access.retry_after("first", now=100))
        self.assertEqual(access.retry_after("first", now=100), 60)
        self.assertIsNone(access.retry_after("first", now=160))
        for i in range(29):
            self.assertIsNone(access.retry_after(str(i), now=160))
        self.assertEqual(access.retry_after("other", now=160), 60)

    def test_http_session_ownership(self):
        from fastapi.testclient import TestClient
        from app.chatbot_engine import load_engine
        from app.main import create_app

        def verify(token):
            if token == "provider-down":
                raise AuthUnavailable
            if token not in {"a", "b"}:
                raise ValueError
            return token

        def request(client, token, message="Xin chào", **fields):
            headers = {"Authorization": f"Bearer {token}"} if token else {}
            return client.post("/api/v1/chat", headers=headers, json={"message": message, **fields})

        with TestClient(create_app(load_engine, demo_verifier_factory=lambda: verify)) as client:
            self.assertTrue(client.get("/health").json()["ready"])
            self.assertEqual(client.get("/docs").status_code, 404)
            self.assertEqual(request(client, None).status_code, 401)
            self.assertEqual(request(client, "forged").status_code, 401)
            self.assertEqual(request(client, "provider-down").status_code, 503)
            self.assertEqual(request(client, "a", "").status_code, 422)
            first = request(client, "a", "Tôi có tôm và sả thì nấu món gì?")
            self.assertEqual(first.status_code, 200)
            body = first.json()
            self.assertTrue(body["sources"])
            session = body["session_id"]
            self.assertEqual(request(client, "b", session_id=session).status_code, 404)
            follow = request(client, "a", "Món thứ nhất cần gì?", session_id=session)
            self.assertEqual(follow.json()["sources"][0]["document_id"], body["sources"][0]["document_id"])
            for _ in range(4):
                self.assertEqual(request(client, "a").status_code, 200)
            limited = request(client, "a")
            self.assertEqual(limited.status_code, 429)
            self.assertEqual(limited.headers["Retry-After"], "60")
