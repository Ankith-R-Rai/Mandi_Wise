import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT))

import json
import cv2
import torch
import numpy as np
from collections import Counter
from sklearn.metrics import (
    accuracy_score,
    classification_report,
    confusion_matrix,
)

from computer_vision.inference import vision_service, IMAGENET_TRANSFORM
from computer_vision.preprocessor import analyze_surface_opencv

DATA_DIR = ROOT / "data/datasets/quality_4class/test"
EXTENSIONS = {".jpg", ".jpeg", ".png", ".bmp", ".webp"}


def predict(image_bgr, preprocess):
    if preprocess:
        image_bgr, _, _ = analyze_surface_opencv(image_bgr)

    rgb = cv2.cvtColor(image_bgr, cv2.COLOR_BGR2RGB)
    tensor = IMAGENET_TRANSFORM(rgb).unsqueeze(0).to(vision_service.device)

    with torch.no_grad():
        probs = torch.softmax(vision_service.qual_model(tensor), dim=1)[0]

    idx = int(torch.argmax(probs).item())
    return vision_service.qual_labels[idx]


def main():
    if vision_service.qual_model is None:
        raise RuntimeError("Quality model is not loaded.")

    labels = vision_service.qual_labels
    results = {
        "Raw": {"true": [], "pred": []},
        "OpenCV": {"true": [], "pred": []},
    }
    skipped = 0

    for class_dir in sorted(p for p in DATA_DIR.iterdir() if p.is_dir()):
        ground_truth = class_dir.name

        if ground_truth not in labels:
            raise ValueError(f"Unknown checkpoint class: {ground_truth}")

        for image_path in class_dir.iterdir():
            if image_path.suffix.lower() not in EXTENSIONS:
                continue

            image = cv2.imread(str(image_path))
            if image is None:
                skipped += 1
                continue

            for name, preprocess in [("Raw", False), ("OpenCV", True)]:
                try:
                    prediction = predict(image.copy(), preprocess)
                    results[name]["true"].append(ground_truth)
                    results[name]["pred"].append(prediction)
                except Exception as exc:
                    skipped += 1
                    print(f"Skipped {image_path.name} ({name}): {exc}")

    summary = {
        "dataset": str(DATA_DIR.relative_to(ROOT)),
        "checkpoint_class_order": labels,
        "skipped": skipped,
        "pipelines": {},
    }

    for name, item in results.items():
        truth, predictions = item["true"], item["pred"]

        summary["pipelines"][name] = {
            "images_evaluated": len(truth),
            "accuracy": round(accuracy_score(truth, predictions), 4),
            "classification_report": classification_report(
                truth,
                predictions,
                labels=labels,
                target_names=labels,
                output_dict=True,
                zero_division=0,
            ),
            "confusion_matrix": confusion_matrix(
                truth, predictions, labels=labels
            ).tolist(),
            "prediction_distribution": dict(Counter(predictions)),
        }

    output = ROOT / "reports" / "quality_test_preprocessing_ab.json"
    output.parent.mkdir(exist_ok=True)
    output.write_text(json.dumps(summary, indent=2), encoding="utf-8")

    for name, result in summary["pipelines"].items():
        print(f"\n{name}")
        print(f"Images: {result['images_evaluated']}")
        print(f"Accuracy: {result['accuracy']:.2%}")
        print("Per-class metrics:")
        for label in labels:
            metrics = result["classification_report"][label]
            print(
                f"  {label}: "
                f"Precision={metrics['precision']:.3f}, "
                f"Recall={metrics['recall']:.3f}, "
                f"F1={metrics['f1-score']:.3f}"
            )
        print("Confusion matrix:")
        for row in result["confusion_matrix"]:
            print(" ", row)

    print(f"\nSkipped: {skipped}")
    print(f"Saved report: {output}")


if __name__ == "__main__":
    main()
