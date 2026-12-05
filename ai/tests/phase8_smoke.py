"""Run the Phase AI.8 engine and loopback HTTP smoke checks on Windows."""
import ctypes
import json
import os
from pathlib import Path
import statistics
import subprocess
import sys
import time
from urllib.request import Request, ProxyHandler, build_opener

from app import chatbot_engine as ce

questions = [
"Món nào nấu trong 30 phút?", "Món nào nấu trong 15 phút?",
"Có món nào nấu dưới 15 phút không?", "Cách làm tôm sú hấp sả gừng.",
"Cách làm cá hồi áp chảo sốt bơ tỏi chanh.", "Cách làm trứng cuộn phô mai.",
"Cách làm đậu hũ non sốt nấm.", "Tôi có tôm và sả thì nấu món gì?",
"Gợi ý món từ thịt gà trong 30 phút.", "Cách làm món thứ hai.",
"Bao quan ca da nau chin nhu the nao?", "Xin chào."
]

def memory():
    class PMC(ctypes.Structure):
        _fields_ = [("cb", ctypes.c_ulong), ("faults", ctypes.c_ulong)] + [
            (str(i), ctypes.c_size_t) for i in range(8)]
    pmc = PMC()
    pmc.cb = ctypes.sizeof(pmc)
    ctypes.windll.kernel32.GetCurrentProcess.restype = ctypes.c_void_p
    assert ctypes.windll.psapi.GetProcessMemoryInfo(
        ctypes.c_void_p(ctypes.windll.kernel32.GetCurrentProcess()), ctypes.byref(pmc), pmc.cb)
    return getattr(pmc, "1") / 2**20

def check(results, mode):
    if mode == "before":
        return
    for i, (limit, inclusive) in {0:(30,True),1:(15,True),2:(15,False),8:(30,True)}.items():
        assert results[i]["status"] == "ok", results[i]
        sources = results[i]["sources"]
        assert sources, results[i]
        for source in sources:
            minutes = ce.load_record(source["document_id"])["metadata"]["recipe_minutes"]
            assert minutes <= limit if inclusive else minutes < limit
            assert f"{minutes} phút" in results[i]["answer"]
    for i, number in {3:5,4:4,5:11,6:6}.items():
        result = results[i]
        assert f"recipe-{number:02d}-" in result["sources"][0]["document_id"], result
        assert result["status"] == "ok" and "1. " in result["answer"] and "4. " in result["answer"]
        doc = ce.load_record(result["sources"][0]["document_id"])
        assert all(line in result["answer"] for line in ce.ingredient_lines(doc))
    assert results[7]["status"] == "ok" and results[7]["sources"]
    assert results[9]["sources"][0]["document_id"] == results[8]["sources"][1]["document_id"]
    assert results[10]["sources"] and results[10]["sources"][0]["source"] == "foodkeeper"
    assert results[11]["status"] == "ok"

def run(mode, root, output, port):
    ce._ROOT = root
    t = time.perf_counter()
    engine = ce.load_engine()
    load_seconds = time.perf_counter() - t
    rss_mib = memory()
    direct = [engine.chat(q, "time-menu" if i in {8, 9} else str(i)) for i, q in enumerate(questions)]
    opener = build_opener(ProxyHandler({}))
    url = f"http://127.0.0.1:{port}"
    def request(path, payload=None):
        body = json.dumps(payload).encode() if payload is not None else None
        with opener.open(Request(url + path, body, {"Content-Type": "application/json"}), timeout=12) as res:
            return json.load(res)

    env = dict(os.environ)
    for key in ("COOKMATE_PRODUCTION", "COOKMATE_SERVICE_TOKEN", "COOKMATE_DEMO_AUTH"):
        env.pop(key, None)
    started = time.perf_counter()
    with output.with_suffix(".log").open("w", encoding="utf-8") as log:
        server = subprocess.Popen([sys.executable, "-m", "uvicorn", "app.main:app",
                                   "--host", "127.0.0.1", "--port", str(port)], cwd=root,
                                  env=env, stdout=log, stderr=log)
        try:
            while True:
                try:
                    health = request("/health")
                    break
                except OSError:
                    if server.poll() is not None or time.perf_counter() - started > 50:
                        raise
                    time.sleep(.15)
            ready_seconds = time.perf_counter() - started
            session = None
            http = []
            wall_ms = []
            for i, q in enumerate(questions):
                t = time.perf_counter()
                row = request("/api/v1/chat", {"message": q, **({"session_id": session} if i == 9 else {})})
                wall_ms.append((time.perf_counter() - t) * 1000)
                if i == 8:
                    session = row["session_id"]
                http.append(row)
        finally:
            server.terminate()
            server.wait(timeout=10)
    output.write_text(json.dumps(dict(health=health, ready_seconds=ready_seconds,
        load_seconds=load_seconds, rss_mib=rss_mib, http_mean_ms=statistics.mean(wall_ms),
        direct=direct, http=http), ensure_ascii=False, indent=2), encoding="utf-8")
    for a, b in zip(direct, http):
        assert a["answer"] == b["answer"] and a["sources"] == b["sources"], (a, b)
    check(direct, mode)
    check(http, mode)

if __name__ == "__main__":
    run(sys.argv[1], Path(sys.argv[2]).resolve(), Path(sys.argv[3]), int(sys.argv[4]))
