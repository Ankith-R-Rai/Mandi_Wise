"""
Prepares raw vegetable image folders into leakage-free train/val/test splits.
Images are validated and exact/near duplicates are removed before splitting.
Only the five supported crop classes are retained; other folders are grouped as
Unknown/Unsupported. The manifest records counts and dataset provenance.
"""
import argparse
import hashlib
import json
import os
import random
import shutil
from pathlib import Path
import imagehash
from PIL import Image

from backend.config import CLASS_LABELS, SUPPORTED_VEGETABLES

FOLDER_SYNONYMS = {
    "tomato": "Tomato", "tomatoes": "Tomato",
    "potato": "Potato", "potatoes": "Potato",
    "brinjal": "Brinjal", "eggplant": "Brinjal", "aubergine": "Brinjal",
    "onion": "Onion",
    "green_chilli": "Green Chilli", "green chilli": "Green Chilli",
    "chili_pepper": "Green Chilli", "indian_green_chili": "Green Chilli",
}


def map_class(folder_name: str) -> str:
    key = folder_name.strip().lower().replace("-", "_")
    mapped = FOLDER_SYNONYMS.get(key, "Unknown/Unsupported")
    return mapped if mapped in SUPPORTED_VEGETABLES else "Unknown/Unsupported"


def prepare_classification_dataset(raw_dir: str, out_dir: str, seed: int = 42, phash_threshold: int = 4):
    random.seed(seed)
    seen_sha = set()
    seen_phashes = []
    class_files = {c: [] for c in CLASS_LABELS}
    duplicates_removed = 0
    corrupted_skipped = 0

    for root, _, files in os.walk(raw_dir):
        rel = Path(root).relative_to(raw_dir)
        if not rel.parts:
            continue
        canonical = map_class(rel.parts[0])
        for fname in files:
            if not fname.lower().endswith((".jpg", ".jpeg", ".png", ".webp")):
                continue
            fpath = Path(root) / fname
            try:
                with open(fpath, "rb") as f:
                    sha = hashlib.sha256(f.read()).hexdigest()
                if sha in seen_sha:
                    duplicates_removed += 1
                    continue
                with Image.open(fpath) as img:
                    img.verify()
                with Image.open(fpath) as img:
                    ph = imagehash.phash(img.convert("RGB"))
            except Exception:
                corrupted_skipped += 1
                continue

            if any((ph - old_ph) <= phash_threshold for old_ph in seen_phashes):
                duplicates_removed += 1
                continue

            seen_sha.add(sha)
            seen_phashes.append(ph)
            class_files[canonical].append(str(fpath))

    for split in ("train", "val", "test"):
        for c in CLASS_LABELS:
            os.makedirs(os.path.join(out_dir, split, c), exist_ok=True)

    counts = {"train": 0, "val": 0, "test": 0}
    for c, paths in class_files.items():
        random.shuffle(paths)
        n = len(paths)
        n_train = int(0.70 * n)
        n_val = int(0.15 * n)
        splits = {
            "train": paths[:n_train],
            "val": paths[n_train:n_train + n_val],
            "test": paths[n_train + n_val:],
        }
        for split_name, split_paths in splits.items():
            for idx, src in enumerate(split_paths):
                ext = Path(src).suffix.lower()
                dst = os.path.join(out_dir, split_name, c, f"{c.replace(' ', '_')}_{idx:05d}{ext}")
                shutil.copy2(src, dst)
                counts[split_name] += 1

    manifest = {
        "counts": counts,
        "total_images": sum(counts.values()),
        "duplicates_removed": duplicates_removed,
        "corrupted_skipped": corrupted_skipped,
        "per_class_totals": {k: len(v) for k, v in class_files.items()},
        "supported_classes": SUPPORTED_VEGETABLES,
        "unknown_class_includes_unsupported_folders": True,
    }
    with open(os.path.join(out_dir, "split_manifest.json"), "w") as f:
        json.dump(manifest, f, indent=2)
    return manifest


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--raw-dir", required=True)
    parser.add_argument("--out-dir", required=True)
    args = parser.parse_args()
    print(json.dumps(prepare_classification_dataset(args.raw_dir, args.out_dir), indent=2))
