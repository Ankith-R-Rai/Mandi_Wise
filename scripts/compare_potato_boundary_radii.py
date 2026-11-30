from pathlib import Path
import sys
import cv2
import numpy as np
import json

ROOT = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(ROOT))

image_path = ROOT / (
    "data/raw/VegQual/VegMining/test/images/"
    "IMG_20251004_172805_jpg.rf.5a798319438e0c0cb468202d1ebc29fb.jpg"
)

out = ROOT / "reports"
image = cv2.imread(str(image_path))
if image is None:
    raise SystemExit("Potato image not found.")

image = cv2.resize(image, (512, 512), interpolation=cv2.INTER_AREA)

lab = cv2.cvtColor(image, cv2.COLOR_BGR2LAB)
l, a, b = cv2.split(lab)
l = cv2.createCLAHE(clipLimit=2.0, tileGridSize=(8, 8)).apply(l)
norm = cv2.cvtColor(cv2.merge((l, a, b)), cv2.COLOR_LAB2BGR)

gray = cv2.cvtColor(norm, cv2.COLOR_BGR2GRAY)
hsv = cv2.cvtColor(norm, cv2.COLOR_BGR2HSV)
hue, sat, val = cv2.split(hsv)

from computer_vision.preprocessor import _foreground_mask
fg = _foreground_mask(image)
fg_bool = fg > 0
fg_area = max(1, np.count_nonzero(fg_bool))

distance = cv2.distanceTransform(fg, cv2.DIST_L2, 5)
background = cv2.GaussianBlur(gray, (0, 0), sigmaX=9, sigmaY=9)
darkness = background.astype(np.int16) - gray.astype(np.int16)

low_sat_dark = (val < 90) & (sat < 65)
brown = (hue >= 5) & (hue <= 28) & (val < 115)

panels = []
results = []

for radius in [8, 12, 16, 20, 24]:
    interior = fg_bool & (distance > radius)

    candidate = (
        (darkness >= 24) & (val < 145) & interior
    ).astype(np.uint8) * 255

    candidate = cv2.morphologyEx(
        candidate, cv2.MORPH_OPEN, np.ones((3, 3), np.uint8)
    )

    count, labels, stats, _ = cv2.connectedComponentsWithStats(
        candidate, 8
    )

    spots = np.zeros_like(candidate)
    for i in range(1, count):
        if stats[i, cv2.CC_STAT_AREA] >= 20:
            spots[labels == i] = 255

    discoloration = (
        (low_sat_dark | brown) & (darkness >= 18) & interior
    )

    overlay = norm.copy()
    overlay[spots > 0] = (0, 0, 255)
    overlay[discoloration] = (0, 165, 255)

    label = np.zeros((512, 512, 3), dtype=np.uint8)
    label[:] = (35, 35, 35)
    cv2.putText(
        label, f"Boundary exclusion: {radius}px",
        (12, 28), cv2.FONT_HERSHEY_SIMPLEX, 0.65,
        (255, 255, 255), 2
    )

    panels.append(np.vstack([label, overlay]))

    results.append({
        "boundary_exclusion_px": radius,
        "interior_coverage": round(np.count_nonzero(interior) / fg_area, 4),
        "dark_spot_pixels": int(np.count_nonzero(spots)),
        "discoloration_pixels": int(np.count_nonzero(discoloration)),
        "surface_defect_ratio": round(np.count_nonzero(spots) / fg_area, 4),
        "dark_spot_components": int(cv2.connectedComponents(spots)[0] - 1)
    })

sheet = np.hstack(panels)
cv2.imwrite(str(out / "potato_boundary_radius_sweep.jpg"), sheet)

(out / "potato_boundary_radius_sweep.json").write_text(
    json.dumps(results, indent=2), encoding="utf-8"
)

print(json.dumps(results, indent=2))
print("Saved reports/potato_boundary_radius_sweep.jpg")
