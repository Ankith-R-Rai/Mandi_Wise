import sys
from pathlib import Path
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

import json
import cv2
import torch
import numpy as np
from collections import Counter

from backend.config import SUPPORTED_VEGETABLES
from computer_vision.inference import vision_service, IMAGENET_TRANSFORM
from computer_vision.preprocessor import analyze_surface_opencv

ROOT = Path(__file__).resolve().parents[1]
IMAGE_DIR = ROOT / "data/raw/VegQual/VegMining/test/images"
LABEL_DIR = ROOT / "data/raw/VegQual/VegMining/test/labels"

CLASSES = [
    "defected_Potato", "defected_bitter_gourd",
    "defected_brinjal", "defected_capsicum",
    "defected_onion", "defected_pointed_gourd",
    "defected_tomato", "fresh_bitter_gourd",
    "fresh_brinjal", "fresh_capsicum",
    "fresh_onion", "fresh_pointed_gourd",
    "fresh_potato", "fresh_tomato",
]

EXTENSIONS = {".jpg", ".jpeg", ".png", ".bmp", ".webp"}


def crop_object(image, xc, yc, bw, bh):
    h, w = image.shape[:2]
    x1, y1 = max(0, int((xc-bw/2)*w)), max(0, int((yc-bh/2)*h))
    x2, y2 = min(w, int((xc+bw/2)*w)), min(h, int((yc+bh/2)*h))
    if x2 <= x1 or y2 <= y1:
        return None
    crop = image[y1:y2, x1:x2].copy()
    ch, cw = crop.shape[:2]
    margin = max(2, int(max(ch, cw)*0.08))
    side = max(ch, cw) + 2*margin
    top, left = (side-ch)//2, (side-cw)//2
    return cv2.copyMakeBorder(
        crop, top, side-ch-top, left, side-cw-left,
        cv2.BORDER_REPLICATE
    )


def predict(model, labels, image_bgr, preprocess, device):
    if preprocess:
        image_bgr, _, _ = analyze_surface_opencv(image_bgr)
    rgb = cv2.cvtColor(image_bgr, cv2.COLOR_BGR2RGB)
    tensor = IMAGENET_TRANSFORM(rgb).unsqueeze(0).to(device)
    with torch.no_grad():
        probs = torch.softmax(model(tensor), dim=1)[0]
    idx = int(torch.argmax(probs).item())
    return labels[idx], float(probs[idx])


def main():
    if vision_service.qual_model is None:
        raise RuntimeError("Quality model is not loaded.")

    model = vision_service.qual_model.eval()
    labels = vision_service.qual_labels
    device = vision_service.device

    results = {
        "Raw": {"true": [], "pred": [], "all": Counter()},
        "OpenCV": {"true": [], "pred": [], "all": Counter()},
    }
    skipped = 0
    total = 0

    images = sorted(
        p for p in IMAGE_DIR.iterdir()
        if p.suffix.lower() in EXTENSIONS
    )

    for image_path in images:
        label_path = LABEL_DIR / f"{image_path.stem}.txt"
        if not label_path.exists():
            continue

        image = cv2.imread(str(image_path))
        if image is None:
            skipped += 1
            continue

        for line in label_path.read_text(encoding="utf-8").splitlines():
            parts = line.split()
            if len(parts) != 5:
                continue
            try:
                class_id = int(parts[0])
                xc, yc, bw, bh = map(float, parts[1:])
            except ValueError:
                continue

            if not 0 <= class_id < len(CLASSES):
                continue

            prefix, vegetable = CLASSES[class_id].split("_", 1)
            vegetable = vegetable.replace("_", " ").title()
            if vegetable not in SUPPORTED_VEGETABLES:
                continue

            crop = crop_object(image, xc, yc, bw, bh)
            if crop is None or min(crop.shape[:2]) < 16:
                skipped += 1
                continue

            ground_truth = (
                "Fresh" if prefix == "fresh" else "Damaged_Defective"
            )
            total += 1

            for name, preprocess in [("Raw", False), ("OpenCV", True)]:
                try:
                    prediction, confidence = predict(
                        model, labels, crop, preprocess, device
                    )
                except Exception as exc:
                    print(f"Skipped {image_path.name}: {exc}")
                    skipped += 1
                    continue

                item = results[name]
                item["true"].append(ground_truth)
                item["pred"].append(prediction)
                item["all"][prediction] += 1

    summary = {
        "evaluated_objects": total,
        "skipped": skipped,
        "checkpoint_class_order": labels,
        "pipelines": {},
    }

    for name, item in results.items():
        truth, predictions = item["true"], item["pred"]
        n = len(truth)
        comparable = [
            (a, b) for a, b in zip(truth, predictions)
            if b in ("Fresh", "Damaged_Defective")
        ]
        correct = sum(a == b for a, b in comparable)
        actual_defective = sum(a == "Damaged_Defective" for a in truth)
        detected_defective = sum(
            a == "Damaged_Defective" and b == "Damaged_Defective"
            for a, b in zip(truth, predictions)
        )
        actual_fresh = sum(a == "Fresh" for a in truth)
        detected_fresh = sum(
            a == "Fresh" and b == "Fresh"
            for a, b in zip(truth, predictions)
        )

        summary["pipelines"][name] = {
            "objects": n,
            "binary_comparable_predictions": len(comparable),
            "binary_coverage": round(len(comparable)/n, 4) if n else 0,
            "accuracy_on_binary_comparable": (
                round(correct/len(comparable), 4) if comparable else 0
            ),
            "defective_recall_all_defective_objects": (
                round(detected_defective/actual_defective, 4)
                if actual_defective else 0
            ),
            "fresh_recall": (
                round(detected_fresh/actual_fresh, 4)
                if actual_fresh else 0
            ),
            "prediction_distribution": dict(item["all"]),
        }

    out = ROOT / "reports" / "quality_preprocessing_ab_test.json"
    out.parent.mkdir(exist_ok=True)
    out.write_text(json.dumps(summary, indent=2), encoding="utf-8")

    print(json.dumps(summary, indent=2))
    print(f"\nSaved report: {out}")


if __name__ == "__main__":
    main()
