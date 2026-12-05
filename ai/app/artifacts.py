"""Package the inference artifacts already saved by the notebook."""
import argparse
import hashlib
import os
from pathlib import Path
import re
import shutil
import tempfile
from urllib.parse import urlsplit
from urllib.request import urlopen
from zipfile import ZIP_DEFLATED, ZipFile

ROOT = Path(__file__).resolve().parents[1]
CATEGORIES = {
    "dish_ingredients": "vietnamese_dishes",
    "ingredient_alias": "vietnamese_ingredients",
    "nutrition": "usda_nutrition",
    "food_storage": "foodkeeper_storage",
}
INDEX = "data/retrieval/full"
FILES = (
    *(f"data/processed/full/{name}.jsonl" for name in CATEGORIES.values()),
    f"{INDEX}/manifest.json",
    *(f"{INDEX}/{category}.{method}.{ext}"
      for category in CATEGORIES for method in ("word", "character") for ext in ("joblib", "npz")),
)
DEMO_FILES = tuple(name for name in FILES
                   if not name.endswith("/vietnamese_ingredients.jsonl")
                   and not name.startswith(f"{INDEX}/ingredient_alias."))
LIMIT = 512 * 1024**2


def sha256(path):
    with path.open("rb") as stream:
        return hashlib.file_digest(stream, "sha256").hexdigest()


def pack(root, archive, *, demo=False):
    files = DEMO_FILES if demo else FILES
    with ZipFile(archive, "x", ZIP_DEFLATED, compresslevel=4) as bundle:
        for name in files:
            bundle.write(root / name, name)


def unpack(archive, root, expected):
    if not re.fullmatch(r"[a-f0-9]{64}", expected) or sha256(archive) != expected:
        raise ValueError("Artifact digest mismatch")
    with ZipFile(archive) as bundle:
        entries = bundle.infolist()
        names = sorted(e.filename for e in entries)
        if names not in (sorted(FILES), sorted(DEMO_FILES)):
            raise ValueError("Unexpected artifact layout")
        if sum(e.file_size for e in entries) > LIMIT:
            raise ValueError("Artifact exceeds extraction limit")
        if any((root / name).exists() for name in FILES):
            raise FileExistsError("Destination already contains runtime artifacts")
        for name in names:
            target = root / name
            target.parent.mkdir(parents=True, exist_ok=True)
            with bundle.open(name) as source, target.open("xb") as dest:
                shutil.copyfileobj(source, dest)


def fetch(root):
    url = os.environ["COOKMATE_ARTIFACT_URL"]
    expected = os.environ["COOKMATE_ARTIFACT_SHA256"]
    if urlsplit(url).scheme != "https" or not re.fullmatch(r"[a-f0-9]{64}", expected):
        raise ValueError("Artifact URL or SHA-256 invalid")
    with tempfile.TemporaryDirectory() as temp:
        archive = Path(temp) / "artifacts.zip"
        size = 0
        with urlopen(url, timeout=60) as response, archive.open("wb") as output:
            if urlsplit(response.url).scheme != "https":
                raise ValueError("Artifact redirect must use HTTPS")
            while chunk := response.read(1024 * 1024):
                size += len(chunk)
                if size > LIMIT:
                    raise ValueError("Download exceeds limit")
                output.write(chunk)
        unpack(archive, root, expected)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("action", choices=("pack", "unpack", "fetch"))
    parser.add_argument("archive", nargs="?", type=Path)
    parser.add_argument("destination", nargs="?", type=Path, default=ROOT)
    parser.add_argument("--sha256")
    args = parser.parse_args()
    try:
        if args.action == "fetch":
            fetch(ROOT)
        elif args.action == "pack":
            pack(ROOT, args.archive)
            print(sha256(args.archive))
        else:
            unpack(args.archive, args.destination, args.sha256 or "")
    except Exception as error:
        # Signed URLs must stay out of build logs.
        parser.exit(1, f"Artifact operation failed ({type(error).__name__}).\n")


if __name__ == "__main__":
    main()
