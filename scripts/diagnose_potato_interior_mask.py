from pathlib import Path
import sys

PROJECT_ROOT = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(PROJECT_ROOT))

import cv2
import numpy as np
import json

from computer_vision.preprocessor import _foreground_mask

image_path = Path(
    "data/raw/VegQual/VegMining/test/images/"
    "IMG_20251004_172805_jpg.rf.5a798319438e0c0cb468202d1ebc29fb.jpg"
)

output_dir = Path("reports")
output_dir.mkdir(exist_ok=True)

image = cv2.imread(str(image_path))
if image is None:
    raise SystemExit(f"Could not read image: {image_path}")

resized = cv2.resize(image, (512, 512), interpolation=cv2.INTER_AREA)
fg_mask = _foreground_mask(resized)
fg_bool = fg_mask > 0

kernel = cv2.getStructuringElement(cv2.MORPH_ELLIPSE, (17, 17))
interior_mask = cv2.erode(fg_mask, kernel, iterations=1)
interior_bool = interior_mask > 0

lab = cv2.cvtColor(resized, cv2.COLOR_BGR2LAB)
l_ch, a_ch, b_ch = cv2.split(lab)

l_norm = cv2.createCLAHE(
    clipLimit=2.0, tileGridSize=(8, 8)
).apply(l_ch)

norm_bgr = cv2.cvtColor(
    cv2.merge((l_norm, a_ch, b_ch)), cv2.COLOR_LAB2BGR
)

hsv = cv2.cvtColor(norm_bgr, cv2.COLOR_BGR2HSV)
hue, sat, val = cv2.split(hsv)
gray = cv2.cvtColor(norm_bgr, cv2.COLOR_BGR2GRAY)

local_background = cv2.GaussianBlur(gray, (0, 0), sigmaX=9, sigmaY=9)
local_darkness = local_background.astype(np.int16) - gray.astype(np.int16)

dark_candidate = (
    (local_darkness >= 24) & (val < 145) & interior_bool
).astype(np.uint8) * 255

dark_candidate = cv2.morphologyEx(
    dark_candidate, cv2.MORPH_OPEN, np.ones((3, 3), np.uint8)
)

count, labels, stats, _ = cv2.connectedComponentsWithStats(
    dark_candidate, 8
)

dark_spots = np.zeros_like(dark_candidate)
for i in range(1, count):
    if stats[i, cv2.CC_STAT_AREA] >= 20:
        dark_spots[labels == i] = 255

low_sat_dark = (val < 90) & (sat < 65)
brown_discoloration = (hue >= 5) & (hue <= 28) & (val < 115)

discoloration_mask = (
    (low_sat_dark | brown_discoloration)
    & (local_darkness >= 18)
    & interior_bool
)

fg_area = max(1, int(np.count_nonzero(fg_bool)))

overlay = resized.copy()
overlay[dark_spots > 0] = (0, 0, 255)
overlay[discoloration_mask] = (0, 165, 255)

mask_view = cv2.cvtColor(fg_mask, cv2.COLOR_GRAY2BGR)
mask_view[interior_mask == 0] = (0, 0, 255)

comparison = np.hstack([resized, mask_view, overlay])

cv2.imwrite(str(output_dir / "potato_interior_mask_comparison.jpg"), comparison)
cv2.imwrite(str(output_dir / "potato_interior_dark_spots.jpg"), dark_spots)
cv2.imwrite(str(output_dir / "potato_interior_defect_overlay.jpg"), overlay)

results = {
    "foreground_pixels": int(np.count_nonzero(fg_bool)),
    "interior_pixels": int(np.count_nonzero(interior_bool)),
    "interior_coverage_of_foreground": round(
        np.count_nonzero(interior_bool) / fg_area, 4
    ),
    "dark_spot_pixels": int(np.count_nonzero(dark_spots)),
    "discoloration_pixels": int(np.count_nonzero(discoloration_mask)),
    "surface_defect_ratio": round(np.count_nonzero(dark_spots) / fg_area, 4),
    "decay_indicator_score": round(
        np.count_nonzero(discoloration_mask) / fg_area, 4
    ),
    "dark_spot_components": int(cv2.connectedComponents(dark_spots)[0] - 1),
}

(output_dir / "potato_interior_mask_metrics.json").write_text(
    json.dumps(results, indent=2), encoding="utf-8"
)

print(json.dumps(results, indent=2))
print("\nSaved diagnostic images and metrics in reports/.")
