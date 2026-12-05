"""Build a separate runtime from a team-approved, recipe-only JSON projection."""
import argparse
import hashlib
import json
import math
from pathlib import Path
import shutil
import re

import joblib
from scipy import sparse
from sklearn.base import clone

from app.artifacts import DEMO_FILES, FILES, INDEX, sha256
from app.chatbot_engine import normalize_text, project_document

DISHES = "data/processed/full/vietnamese_dishes.jsonl"
ALIASES = {
    "recipe-05": "Tôm sú hấp sả gừng",
    "recipe-06": "Đậu hũ non sốt nấm",
    "recipe-11": "Trứng cuộn phô mai",
}
# Explicit sequential waits from step text missing from or exceeding the timer.
WAIT = {("recipe-08", 1): 7200, ("recipe-15", 4): 14400,
        ("recipe-20", 4): 7200}
# Two sides at up to 3 minutes, followed by 5 minutes resting.
STEP_MINIMUM = {("recipe-02", 3): 660, ("recipe-03", 3): 720}


SEED_BLOB = "3b87d0cab9c1933a605ee50840e7f2f254e045da"
SEED_URL = "https://github.com/QynhAnhh/Food-Social-App/blob/develop/backend/prisma/seed.ts"
TOKEN = re.compile(r"""//[^\n]*|'(?:\\.|[^'\\])*'|"(?:\\.|[^"\\])*"|[A-Za-z_$][\w$]*|-?\d+(?:\.\d+)?|\S""")


def literal_array(text, name):
    """Accept seed literal data only. Python and TypeScript code are never executed."""
    declaration = re.search(r"^const " + name + r"(?:\s*:[^=\n]+)?\s*=\s*\[", text, re.M)
    if declaration is None:
        raise ValueError(f"Missing seed array {name}")
    end = re.search(r"^\];", text[declaration.end():], re.M)
    if end is None:
        raise ValueError(f"Unterminated seed array {name}")
    raw = text[declaration.end()-1:declaration.end()+end.start()+1]
    tokens = [token for token in TOKEN.findall(raw) if not token.startswith("//")]
    converted = []
    for token, following in zip(tokens, tokens[1:] + [""]):
        if token.startswith("'"):
            token = json.dumps(token[1:-1].replace("\\'", "'"))
        elif following == ":" and re.fullmatch(r"[A-Za-z_$][\w$]*", token):
            token = json.dumps(token)
        elif token == "," and following in {"}", "]"}:
            continue
        converted.append(token)
    return json.loads(" ".join(converted))


def load_seed(path):
    if path.suffix == ".json":
        return json.loads(path.read_text(encoding="utf-8"))
    content = path.read_bytes()
    as_lf = content.replace(b"\r\n", b"\n")
    def git_blob(data):
        return hashlib.sha1(f"blob {len(data)}\0".encode() + data).hexdigest()
    if SEED_BLOB not in {git_blob(content), git_blob(as_lf)}:
        raise ValueError("Seed differs from the audited GitHub blob")
    text = content.decode("utf-8-sig")
    keys = ("id", "title", "description", "categorySlug", "servings",
            "cookingTime", "ingredients", "steps")
    return {
        "source_url": SEED_URL,
        "recipes20": [{key: row[key] for key in keys}
                      for row in literal_array(text, "recipes20")],
        "ingredients": {row["name"]: row["standardUnit"]
                        for row in literal_array(text, "ingredients")},
        "categories": {row["slug"]: row["name"]
                       for row in literal_array(text, "categories")},
    }


def document(recipe, seed):
    code = recipe["id"][:9]
    steps = recipe["steps"]
    assert [step["stepNumber"] for step in steps] == list(range(1, len(steps) + 1))
    assert steps and all(step["instruction"].strip() and step["timerSeconds"] > 0 for step in steps)
    total = 0
    for step in steps:
        key = (code, step["stepNumber"])
        timer = step["timerSeconds"]
        # The timer for the final crepe step also covers assembly before chilling.
        total += timer + WAIT[key] if key == ("recipe-20", 4) else max(
            timer, WAIT.get(key, 0), STEP_MINIMUM.get(key, 0)
        )
    minutes = max(recipe["cookingTime"], math.ceil(total / 60))
    items = [{
        "name_vi": item["name"], "quantity": item["quantity"],
        "unit": seed["ingredients"][item["name"]], "quantity_status": "present",
        "note": item.get("note"),
    } for item in recipe["ingredients"]]
    assert items and all(item["quantity"] > 0 and item["unit"] for item in items)
    category = seed["categories"][recipe["categorySlug"]]
    instructions = [f'{s["instruction"]} (Hẹn giờ nguồn: {s["timerSeconds"]} giây.)' for s in steps]
    return {
        "document_id": "cookmate_team:dish_ingredients:" + recipe["id"],
        "source": "vietnamese_recipe", "source_record_id": recipe["id"],
        "category": "dish_ingredients", "title": recipe["title"],
        "language": "vi", "license": "team_reuse_pending",
        "source_url": seed["source_url"],
        "content": "\n".join([recipe["description"],
                              *[f'{i["name_vi"]}: {i["quantity"]} {i["unit"]}' for i in items],
                              *instructions]),
        "metadata": {
            "original": {"category": category, "category_slug": recipe["categorySlug"]},
            "source_dataset": "CookMate backend seed.ts / recipes20",
            "description": recipe["description"], "servings": recipe["servings"],
            "ingredients_normalized": items, "instructions": instructions,
            "recipe_title_aliases": [ALIASES[code]] if code in ALIASES else [],
            "seed_steps": steps, "has_instructions": True, "recipe_minutes": minutes,
            "seed_timing": {"reported_minutes": recipe["cookingTime"],
                            "reviewed_step_seconds": total},
        },
    }


def signature(doc):
    meta = doc["metadata"]
    items = sorted((normalize_text(i["name_vi"]), str(i.get("quantity")),
                    i.get("unit") or "", i.get("note") or "")
                   for i in meta["ingredients_normalized"])
    return (normalize_text(doc["title"]), tuple(items), meta.get("servings"),
            meta.get("recipe_minutes"), tuple(meta.get("instructions") or ()))


def build(baseline, destination, seed, *, demo=False):
    if destination.exists():
        raise FileExistsError(destination)
    recipes = seed["recipes20"]
    if len(recipes) != 20 or len({r["id"] for r in recipes}) != 20:
        raise ValueError("Expected exactly 20 unique team recipes")
    additions = [document(recipe, seed) for recipe in recipes]
    original = []
    if demo:
        for doc in additions:
            doc["license"] = "CookMate team approval for project demo"
            doc["metadata"]["source_git_blob"] = SEED_BLOB
    else:
        with (baseline / DISHES).open(encoding="utf-8") as stream:
            original = [json.loads(line) for line in stream]
    # A matchup by title + ingredient names alone is not an exact duplicate.
    # Preserve distinct variants and retain a more complete version of the same record.
    accepted = []
    existing_signatures = {signature(doc) for doc in original}
    for doc in additions:
        fingerprint = signature(doc)
        if fingerprint in existing_signatures:
            continue
        if any(doc["document_id"] == old["document_id"] for old in original):
            old = next(row for row in original if row["document_id"] == doc["document_id"])
            if old == doc or old["metadata"].get("has_instructions"):
                continue
            if normalize_text(old["title"]) != normalize_text(doc["title"]):
                raise ValueError("Recipe ID reused for a different recipe")
            original.remove(old)
        accepted.append(doc)
        existing_signatures.add(fingerprint)

    for file in DEMO_FILES if demo else FILES:
        target = destination / file
        target.parent.mkdir(exist_ok=True, parents=True)
        shutil.copyfile(baseline / file, target)
    target = destination / DISHES
    rows = original + accepted
    with target.open("w", encoding="utf-8", newline="\n") as stream:
        for doc in rows:
            stream.write(json.dumps(doc, ensure_ascii=False) + "\n")

    manifest_path = destination / INDEX / "manifest.json"
    manifest = json.loads(manifest_path.read_text(encoding="utf-8"))
    if demo:
        manifest["profile"] = "demo"
        del manifest["sources"]["ingredient_alias"]
        for thresholds in manifest["thresholds"].values():
            thresholds.pop("ingredient_alias", None)
    spec = manifest["sources"]["dish_ingredients"]
    spec.update(rows=len(rows), sha256=sha256(target))
    corpus = []
    for doc in rows:
        row = project_document(doc, target, 0)
        corpus.append(normalize_text(" ".join(
            [row["title"]] * 3 + row["terms"] + row.get("recipe_aliases", [])
        ), True))
    for method in spec["methods"].values():
        vectorizer = clone(joblib.load(baseline / INDEX / method["vectorizer"]))
        matrix = vectorizer.fit_transform(corpus).tocsr()
        joblib.dump(vectorizer, destination / INDEX / method["vectorizer"])
        sparse.save_npz(destination / INDEX / method["matrix"], matrix)
        method["shape"] = list(matrix.shape)
    manifest_path.write_text(json.dumps(manifest, indent=2) + "\n", encoding="utf-8")
    return {"dish_rows": len(rows), "imported": len(accepted), "timing": [
        [d["source_record_id"], d["metadata"]["seed_timing"], d["metadata"]["recipe_minutes"]]
        for d in accepted
    ]}


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("seed_source", type=Path, help="Audited seed.ts or recipe-only JSON projection")
    parser.add_argument("destination", type=Path)
    parser.add_argument("--demo", action="store_true", help="Use team recipes and reviewed USDA sources only")
    parser.add_argument("--baseline", type=Path, default=Path(__file__).resolve().parent)
    args = parser.parse_args()
    seed = load_seed(args.seed_source)
    print(json.dumps(build(args.baseline, args.destination, seed, demo=args.demo), indent=2))
