import sys
from pathlib import Path
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

import csv
import json
from pathlib import Path
from collections import Counter

import cv2
import numpy as np
import torch

from backend.config import SUPPORTED_VEGETABLES
from computer_vision.inference import vision_service, IMAGENET_TRANSFORM
from computer_vision.preprocessor import analyze_surface_opencv
from computer_vision.grading_rules import compute_estimated_visual_grade

ROOT = Path(__file__).resolve().parents[1]
IMAGE_DIR = ROOT / "data/raw/VegQual/VegMining/test/images"
LABEL_DIR = ROOT / "data/raw/VegQual/VegMining/test/labels"
REPORT_DIR = ROOT / "reports"

DATASET_CLASSES = [
    "defected_Potato",
    "defected_bitter_gourd",
    "defected_brinjal",
    "defected_capsicum",
    "defected_onion",
    "defected_pointed_gourd",
    "defected_tomato",
    "fresh_bitter_gourd",
    "fresh_brinjal",
    "fresh_capsicum",
    "fresh_onion",
    "fresh_pointed_gourd",
    "fresh_potato",
    "fresh_tomato",
]

IMAGE_EXTENSIONS = {".jpg", ".jpeg", ".png", ".bmp", ".webp"}
CONFIDENCE_THRESHOLD = 0.60


def crop_object(image, xc, yc, bw, bh):
    h, w = image.shape[:2]
    x1 = max(0, int((xc - bw / 2) * w))
    y1 = max(0, int((yc - bh / 2) * h))
    x2 = min(w, int((xc + bw / 2) * w))
    y2 = min(h, int((yc + bh / 2) * h))

    if x2 <= x1 or y2 <= y1:
        return None

    crop = image[y1:y2, x1:x2].copy()
    ch, cw = crop.shape[:2]

    # Add context and pad to a square without distorting the object.
    margin = max(2, int(max(ch, cw) * 0.08))
    side = max(ch, cw) + 2 * margin
    top = (side - ch) // 2
    bottom = side - ch - top
    left = (side - cw) // 2
    right = side - cw - left

    return cv2.copyMakeBorder(
        crop, top, bottom, left, right,
        cv2.BORDER_REPLICATE
    )


def macro_metrics(y_true, y_pred, classes):
    per_class = {}
    f1_values = []

    for cls in classes:
        tp = sum(a == cls and b == cls for a, b in zip(y_true, y_pred))
        fp = sum(a != cls and b == cls for a, b in zip(y_true, y_pred))
        fn = sum(a == cls and b != cls for a, b in zip(y_true, y_pred))

        precision = tp / (tp + fp) if tp + fp else 0.0
        recall = tp / (tp + fn) if tp + fn else 0.0
        f1 = (
            2 * precision * recall / (precision + recall)
            if precision + recall else 0.0
        )

        per_class[cls] = {
            "precision": round(precision, 4),
            "recall": round(recall, 4),
            "f1": round(f1, 4),
            "support": sum(x == cls for x in y_true),
        }
        f1_values.append(f1)

    accuracy = (
        sum(a == b for a, b in zip(y_true, y_pred)) / len(y_true)
        if y_true else 0.0
    )

    return {
        "accuracy": round(accuracy, 4),
        "macro_f1": round(float(np.mean(f1_values)), 4) if f1_values else 0.0,
        "per_class": per_class,
    }


def main():
    if not IMAGE_DIR.exists() or not LABEL_DIR.exists():
        raise FileNotFoundError(
            f"Dataset folders not found:\n{IMAGE_DIR}\n{LABEL_DIR}"
        )

    if vision_service.clf_model is None:
        raise RuntimeError("Vegetable classifier weights are not loaded.")

    if vision_service.qual_model is None:
        raise RuntimeError("Quality classifier weights are not loaded.")

    vision_service.clf_model.eval()
    vision_service.qual_model.eval()

    device = vision_service.device
    image_paths = sorted(
        p for p in IMAGE_DIR.iterdir()
        if p.suffix.lower() in IMAGE_EXTENSIONS
    )

    rows = []
    y_true = []
    y_pred = []
    quality_true = []
    quality_pred = []
    skipped_unsupported = 0
    skipped_invalid = 0
    grade_counts = Counter()
    images_with_labels = set()

    print(f"Images found: {len(image_paths)}")
    print("Evaluating annotated objects...")

    for image_index, image_path in enumerate(image_paths, start=1):
        label_path = LABEL_DIR / f"{image_path.stem}.txt"

        if not label_path.exists():
            continue

        image = cv2.imread(str(image_path))
        if image is None:
            skipped_invalid += 1
            continue

        try:
            annotations = label_path.read_text(encoding="utf-8").splitlines()
        except Exception:
            skipped_invalid += 1
            continue

        for line_number, line in enumerate(annotations, start=1):
            parts = line.split()
            if len(parts) != 5:
                continue

            try:
                class_id = int(parts[0])
                xc, yc, bw, bh = map(float, parts[1:])
            except ValueError:
                continue

            if not 0 <= class_id < len(DATASET_CLASSES):
                continue

            dataset_label = DATASET_CLASSES[class_id]
            prefix, vegetable = dataset_label.split("_", 1)
            ground_truth_freshness = prefix
            vegetable = vegetable.replace("_", " ").title()

            if vegetable not in SUPPORTED_VEGETABLES:
                skipped_unsupported += 1
                continue

            crop = crop_object(image, xc, yc, bw, bh)
            if crop is None or crop.size == 0:
                skipped_invalid += 1
                continue

            try:
                processed_bgr, cv_metrics, cv_defects = analyze_surface_opencv(crop)
                rgb = cv2.cvtColor(processed_bgr, cv2.COLOR_BGR2RGB)
                tensor = IMAGENET_TRANSFORM(rgb).unsqueeze(0).to(device)

                with torch.no_grad():
                    clf_logits = vision_service.clf_model(tensor)
                    clf_probs = torch.softmax(clf_logits, dim=1)[0]
                    clf_idx = int(torch.argmax(clf_probs).item())
                    clf_conf = float(clf_probs[clf_idx])

                    raw_prediction = vision_service.clf_labels[clf_idx]
                    predicted_vegetable = (
                        raw_prediction
                        if clf_conf >= CONFIDENCE_THRESHOLD
                        else "Unknown/Unsupported"
                    )

                    qual_logits = vision_service.qual_model(tensor)
                    qual_probs = torch.softmax(qual_logits, dim=1)[0]
                    qual_idx = int(torch.argmax(qual_probs).item())
                    predicted_quality = vision_service.qual_labels[qual_idx]
                    quality_conf = float(qual_probs[qual_idx])

                y_true.append(vegetable)
                y_pred.append(predicted_vegetable)

                # Only Fresh and Damaged/Defective directly map to
                # the dataset's binary freshness labels.
                normalized_quality = predicted_quality.lower().replace("/", "_")
                if normalized_quality == "fresh":
                    quality_binary = "fresh"
                elif normalized_quality == "damaged_defective":
                    quality_binary = "defected"
                else:
                    quality_binary = None

                if quality_binary is not None:
                    quality_true.append(ground_truth_freshness)
                    quality_pred.append(quality_binary)

                grade_info = compute_estimated_visual_grade(
                    vegetable_name=predicted_vegetable,
                    cv_metrics=cv_metrics,
                    defects=cv_defects,
                    quality_model_label=predicted_quality,
                    quality_model_conf=quality_conf,
                )

                grade = grade_info.get("grade")
                if grade:
                    grade_counts[str(grade)] += 1

                rows.append({
                    "image": image_path.name,
                    "object_number": line_number,
                    "ground_truth_vegetable": vegetable,
                    "predicted_vegetable": predicted_vegetable,
                    "vegetable_confidence": round(clf_conf, 4),
                    "vegetable_correct": predicted_vegetable == vegetable,
                    "ground_truth_freshness": ground_truth_freshness,
                    "predicted_quality": predicted_quality,
                    "quality_confidence": round(quality_conf, 4),
                    "quality_binary_prediction": quality_binary or "Not comparable",
                    "quality_binary_correct": (
                        quality_binary == ground_truth_freshness
                        if quality_binary is not None else ""
                    ),
                    "estimated_grade": grade,
                    "grade_confidence": grade_info.get("confidence"),
                    "opencv_defect_count": len(cv_defects),
                })

                images_with_labels.add(image_path.name)

            except Exception as exc:
                skipped_invalid += 1
                print(f"Skipped {image_path.name}, object {line_number}: {exc}")

        if image_index % 25 == 0:
            print(f"Processed {image_index}/{len(image_paths)} images")

    REPORT_DIR.mkdir(parents=True, exist_ok=True)

    csv_path = REPORT_DIR / "vegmining_object_evaluation.csv"
    json_path = REPORT_DIR / "vegmining_evaluation_summary.json"

    if rows:
        with csv_path.open("w", newline="", encoding="utf-8-sig") as f:
            writer = csv.DictWriter(f, fieldnames=rows[0].keys())
            writer.writeheader()
            writer.writerows(rows)

    summary = {
        "dataset": "VegMining test set",
        "images_found": len(image_paths),
        "images_with_evaluated_objects": len(images_with_labels),
        "evaluated_objects": len(rows),
        "supported_vegetables": SUPPORTED_VEGETABLES,
        "vegetable_classification": macro_metrics(
            y_true, y_pred, SUPPORTED_VEGETABLES
        ),
        "freshness_binary_evaluation": {
            "comparable_objects": len(quality_true),
            "accuracy": round(
                sum(a == b for a, b in zip(quality_true, quality_pred))
                / len(quality_true), 4
            ) if quality_true else None,
            "excluded_unripe_or_over_mature_predictions": (
                len(rows) - len(quality_true)
            ),
        },
        "estimated_grade_distribution": dict(grade_counts),
        "skipped_unsupported_objects": skipped_unsupported,
        "skipped_invalid_objects": skipped_invalid,
        "important_limitations": [
            "Metrics are object-crop metrics, not whole-image metrics.",
            "Unsupported VegMining vegetables are excluded from vegetable accuracy.",
            "Freshness accuracy includes only Fresh and Damaged/Defective predictions.",
            "VegMining has no official A/B/C/D grade ground truth.",
            "OpenCV contour counts are not YOLO detection metrics.",
            "Results on this dataset do not establish external real-world accuracy.",
        ],
    }

    json_path.write_text(json.dumps(summary, indent=2), encoding="utf-8")

    print("\n--- EVALUATION COMPLETE ---")
    print(json.dumps(summary, indent=2))
    print(f"\nCSV report: {csv_path}")
    print(f"JSON summary: {json_path}")


if __name__ == "__main__":
    main()
