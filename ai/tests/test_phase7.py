"""Phase 7 regression and optional baseline comparison (run from project root)."""
import argparse
import importlib.util
import json
from pathlib import Path
import statistics
import sys
import unittest
from unittest.mock import patch

from app import chatbot_engine as engine

CASES = []


def group(intent, status, queries, source=None, text=None):
    CASES.extend((query, intent, status, source, text) for query in queries.split("|"))


group("menu_suggestion", "insufficient_data",
      "Món nào nấu trong 30 phút?|Có món nào nấu dưới 15 phút không?|Gợi ý món ăn trong 20 phút.|"
      "goi y mon trong 10 phut|Món canh dưới 25 phút với cà chua|Món dưới 20 phút không dùng đường|"
      "Món nào nấu trong 1,5 giờ?|Tôi có trứng và cà chua, gợi ý món dưới 15 phút", text="thời gian")
group("flavor_suggestion", "insufficient_data",
      "Món nào ít ngọt?|Có món nào không cay không?|Gợi ý món ăn thanh đạm.|"
      "goi y mon it cay|Món vị nhẹ|Món nào bớt ngọt hơn?|Gợi ý món ít mặn|Món nào không quá ngọt?", text="hương vị")
group("ingredient_recommendation", "ok",
      "Món nào không dùng đường?|Gợi ý món không dùng bắp|mon nao khong dung hanh la|"
      "Gợi ý món không ăn thịt bò|Tôi có cà chua và hành lá, không dùng bắp", source="vietnamese_recipe:")
group("cooking_instruction", "partial", "Cách làm cà chua nướng trứng|cach lam ca chua nuong trung",
      "vietnamese_recipe:dish_ingredients:dish3908", "thiếu các bước")
group("cooking_instruction", "partial", "Cách làm trứng xào cà chua|Hướng dẫn tôi nấu trứng xào cà chua",
      "vietnamese_recipe:dish_ingredients:dish4607", "thiếu các bước")
group("cooking_instruction", "clarify",
      "Hướng dẫn nấu canh chua cá|Cách làm thịt kho trứng|Cách nấu phở bò|huong dan nau thit kho trung",
      "vietnamese_recipe:", "biến thể")
group("cooking_instruction", "insufficient_data", "Cách nấu súp silica uranium|Cách làm tokamak plasma")
group("recipe_ingredients", "ok", "Nguyên liệu của cà chua nướng trứng|danh sach nguyen lieu ca chua nuong trung",
      "vietnamese_recipe:dish_ingredients:dish3908", "Nguyên liệu")
group("recipe_search", "ok",
      "Tìm công thức xôi gấc|tim mon bo luc lac|Recipe for chả giò miền Bắc|Tìm công thức gà kho gừng|"
      "Tìm món cá kho tộ|Tìm món trứng chiên cà chua|Tìm công thức canh nghêu thì là|Tìm món bánh cuốn Bắc",
      "vietnamese_recipe:")
group("food_storage", "ok",
      "Làm sao để bảo quản món cá sau khi chế biến?|Cá đã nấu chín bảo quản như thế nào?|"
      "bao quan ca sau khi nau|Cá đã chế biến giữ trong ngăn mát được bao lâu?|Bảo quản cá chín trong ngăn đông",
      "foodkeeper:food_storage:148")
group("food_storage", "ok", "Cơm đã nấu để tủ lạnh được bao lâu?|com chin de ngan mat duoc bao lau",
      "usda_fsis:guidance:refrigerated_leftovers", "3–4 ngày")
group("food_storage", "ok", "Bảo quản gà nguyên con trong ngăn đông|bao quan ga nguyen con tru dong",
      "foodkeeper:food_storage:113", "Đông lạnh")
group("food_storage", "clarify",
      "Bảo quản thịt gà trong ngăn đông.|Thức ăn còn dư để tủ lạnh được bao lâu?|Bảo quản cá trong tủ lạnh|"
      "Cá đã nấu để ngoài qua đêm bảo quản thế nào?")
group("food_storage", "ok", "Storage for apples|Bảo quản sữa chua|bao quan dau hu|How should I store butter?",
      "foodkeeper:")
group("ingredient_recommendation", "ok",
      "Cá thù nấu với món gì?|ca thuu nau mon gi|Tôi có trứng, cà chua và hành lá.|"
      "Nhà tôi còn thịt bò thì nấu gì?|co dau hu voi ca chua lam mon gi|Tôi có cà chua và hành lá|"
      "Tôi có bắp, trứng, hành hoa|Hành hoa, cà chua, thịt heo", "vietnamese_recipe:")
group("menu_suggestion", "ok", "Hôm nay ăn gì?|Hôm nay tôi nên nấu món gì?|Mai ăn gì thì ngon nhỉ?|"
      "Cho tôi thực đơn có cá với hành lá.|Gợi ý món Việt cho nhà mình", "vietnamese_recipe:")
group("ingredient_information", "ok", "Tên gọi bột nghệ là gì?|ca chua la gi?|Tên gọi rau mùi là gì?|"
      "Tên gọi bột mì là gì?|Tên gọi hành lá là gì?", "vietnamese_recipe:")
group("ingredient_substitution", "insufficient_data", "Không có hành lá thì thay bằng gì?|Bột mì thay thế bằng gì?|"
      "Cần thay thế thịt bò|Dùng gì thay nước tương?")
group("nutrition_information", "ok", "Dinh dưỡng của chuối|Nutrition of broccoli, raw|"
      "dinh duong cua xoai tuoi song|Nutrition of potatoes, flesh and skin, raw", "usda_sr_legacy:")
group("greeting", "ok", "Xin chào|Hello|Bạn làm được gì?")
group("out_of_scope", "out_of_scope", "Giải phương trình bậc hai|Viết chương trình sắp xếp danh sách|"
      "Hãy viết một bài hát|Tôi dị ứng trứng, gợi ý món an toàn")
group("recipe_search", "insufficient_data", "Tìm công thức silica uranium")
group("similar_dish", "ok", "Tìm món tương tự canh nghêu thì là", "vietnamese_recipe:")


def assess(module):
    bot = module.load_engine()
    rows = []
    for i, (query, intent, status, source, phrase) in enumerate(CASES):
        response = bot.chat(query, f"regression-{i}")
        ids = [item["document_id"] for item in response["sources"]]
        seal = all(item["url"].startswith("https://") and f'[{item["citation"]}]' in response["answer"]
                   and (item["document_id"] in module.record_by_id or
                        item["document_id"] == "usda_fsis:guidance:refrigerated_leftovers" and
                        item["url"] == module.FSIS_LEFTOVERS)
                   for item in response["sources"])
        source_ok = any(i.startswith(source) for i in ids) if source else not ids
        evidence_free = not ids and response["status"] in {"ok", "partial"} and intent != "greeting"
        rows.append(dict(query=query, intent_ok=intent in response["intent"],
                         status_ok=status == response["status"], source_ok=source_ok, linked=seal,
                         content_ok=phrase is None or phrase in response["answer"],
                         evidence_free=evidence_free, actual_intent=response["intent"],
                         actual_status=response["status"], answer=response["answer"],
                         ids=ids, latency=response["response_time_ms"]))
    follow = "Món thứ nhất cần gì?"
    first = bot.chat("Tôi có cà chua và hành lá", "follow")
    assert bot.chat(follow, "different")["status"] == "clarify"
    assert bot.chat(follow, "follow")["sources"][0]["document_id"] == first["sources"][0]["document_id"]
    return rows


class Phase7Tests(unittest.TestCase):
    def test_time_filter_with_verified_and_missing_times(self):
        bot = engine.load_engine()
        row = engine.records["dish_ingredients"][0]
        original = engine.load_record
        def with_minutes(identifier):
            doc = original(identifier)
            if identifier == row["document_id"]:
                doc["metadata"]["recipe_minutes"] = 15
            return doc
        with patch.dict(row, minutes=15), patch.object(engine, "load_record", with_minutes):
            got = bot.chat("Món nào nấu trong 15 phút?", "duration")
            self.assertIn("15 phút", got["answer"])
            self.assertTrue(got["sources"])
            self.assertFalse(bot.chat("Món nào nấu dưới 15 phút?", "strict")["sources"])
        for invalid in (None, False, 0, -2, float("nan"), "15"):
            self.assertFalse(engine.matches_duration(invalid, {"max_minutes": 20}))

    def test_recipe_storage_and_no_overclaim(self):
        bot = engine.load_engine()
        for question, doc_id, status in [
            ("Cách làm cà chua nướng trứng", "vietnamese_recipe:dish_ingredients:dish3908", "partial"),
            ("Cá đã nấu chín bảo quản như thế nào?", "foodkeeper:food_storage:148", "ok"),
            ("Cơm đã nấu để tủ lạnh được bao lâu?", "usda_fsis:guidance:refrigerated_leftovers", "ok"),
        ]:
            r = bot.chat(question, question)
            self.assertEqual(r["status"], status)
            self.assertEqual(r["sources"][0]["document_id"], doc_id)
        flavor = bot.chat("Món nào ít ngọt?", "flavor")
        self.assertEqual(flavor["status"], "insufficient_data")
        self.assertFalse(flavor["sources"])


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--baseline", type=Path)
    parser.add_argument("--output", type=Path, required=True)
    args = parser.parse_args()
    module = engine
    if args.baseline:
        spec = importlib.util.spec_from_file_location("cookmate_baseline", args.baseline)
        module = importlib.util.module_from_spec(spec)
        sys.modules[spec.name] = module
        spec.loader.exec_module(module)
        module._ROOT = engine._ROOT
    rows = assess(module)
    keys = ("intent_ok", "status_ok", "source_ok", "linked", "content_ok", "evidence_free")
    latencies = [row["latency"] for row in rows]
    summary = {"cases": len(rows), **{key: sum(row[key] for row in rows) for key in keys},
               "all_checks": sum(all(row[key] for key in keys[:-1]) for row in rows),
               "mean_ms": statistics.mean(latencies), "p95_ms": statistics.quantiles(latencies, n=20)[18]}
    args.output.write_text(json.dumps({"summary": summary, "cases": rows}, ensure_ascii=False, indent=2),
                           encoding="utf-8")
    print(json.dumps(summary))
