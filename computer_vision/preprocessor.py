import cv2
import numpy as np
from typing import Dict, Any, List, Tuple



def _foreground_mask(image_bgr: np.ndarray) -> np.ndarray:
    """
    Segment crop objects using GrabCut.
    Retains multiple objects and falls back to colour-based segmentation
    when GrabCut fails or produces an implausible mask.
    """
    h, w = image_bgr.shape[:2]

    if h < 16 or w < 16:
        return np.full((h, w), 255, dtype=np.uint8)

    def fallback_mask():
        hsv = cv2.cvtColor(image_bgr, cv2.COLOR_BGR2HSV)

        border = np.concatenate([
            image_bgr[0, :, :],
            image_bgr[-1, :, :],
            image_bgr[:, 0, :],
            image_bgr[:, -1, :]
        ], axis=0).astype(np.float32)

        background = np.median(border, axis=0)
        distance = np.linalg.norm(
            image_bgr.astype(np.float32) - background, axis=2
        )

        mask = (
            (distance > 28) | (hsv[:, :, 1] > 45)
        ).astype(np.uint8) * 255

        kernel = cv2.getStructuringElement(
            cv2.MORPH_ELLIPSE, (7, 7)
        )
        mask = cv2.morphologyEx(
            mask, cv2.MORPH_CLOSE, kernel, iterations=2
        )
        mask = cv2.morphologyEx(
            mask, cv2.MORPH_OPEN, np.ones((3, 3), np.uint8)
        )

        return mask

    try:
        # Leave a narrow border outside the probable foreground region.
        margin = max(2, int(min(h, w) * 0.015))
        rect = (
            margin,
            margin,
            max(1, w - 2 * margin),
            max(1, h - 2 * margin)
        )

        grabcut_mask = np.zeros((h, w), dtype=np.uint8)
        bg_model = np.zeros((1, 65), dtype=np.float64)
        fg_model = np.zeros((1, 65), dtype=np.float64)

        cv2.grabCut(
            image_bgr,
            grabcut_mask,
            rect,
            bg_model,
            fg_model,
            5,
            cv2.GC_INIT_WITH_RECT
        )

        mask = np.where(
            (grabcut_mask == cv2.GC_FGD) |
            (grabcut_mask == cv2.GC_PR_FGD),
            255,
            0
        ).astype(np.uint8)

        kernel = cv2.getStructuringElement(
            cv2.MORPH_ELLIPSE, (5, 5)
        )
        mask = cv2.morphologyEx(
            mask, cv2.MORPH_CLOSE, kernel, iterations=2
        )

        count, labels, stats, _ = cv2.connectedComponentsWithStats(
            mask, 8
        )

        clean_mask = np.zeros((h, w), dtype=np.uint8)
        min_area = max(30, int(h * w * 0.0005))

        for i in range(1, count):
            if stats[i, cv2.CC_STAT_AREA] >= min_area:
                clean_mask[labels == i] = 255

        coverage = cv2.countNonZero(clean_mask) / float(h * w)

        # Reject empty or implausibly large foreground masks.
        if 0.03 <= coverage <= 0.90:
            return clean_mask

    except cv2.error:
        pass

    fallback = fallback_mask()

    if cv2.countNonZero(fallback) < h * w * 0.03:
        return np.full((h, w), 255, dtype=np.uint8)

    return fallback


def analyze_surface_opencv(
    image_bgr: np.ndarray
) -> Tuple[np.ndarray, Dict[str, Any], List[Dict[str, Any]]]:

    """Extract heuristic surface indicators; these are not confirmed defects."""

    if (
        image_bgr is None
        or not isinstance(image_bgr, np.ndarray)
        or image_bgr.size == 0
    ):
        raise ValueError("A non-empty decoded image is required.")

    if image_bgr.ndim != 3 or image_bgr.shape[2] != 3:
        raise ValueError("Expected a three-channel BGR image.")

    h, w = image_bgr.shape[:2]

    if h < 16 or w < 16:
        raise ValueError("Image is too small for reliable surface analysis.")

    resized = cv2.resize(
        image_bgr, (512, 512), interpolation=cv2.INTER_AREA
    )

    fg_mask = _foreground_mask(resized)
    fg_bool = fg_mask > 0
    fg_area = max(1, int(np.count_nonzero(fg_bool)))

    # Exclude the immediate object boundary from spot/discoloration detection.
    # Keep fg_bool unchanged for all other surface measurements.
    interior_kernel = cv2.getStructuringElement(
        cv2.MORPH_ELLIPSE, (17, 17)
    )
    interior_mask = cv2.erode(
        fg_mask, interior_kernel, iterations=1
    )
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

    hue_values = hue[fg_bool].astype(np.float32)
    sat_values = sat[fg_bool].astype(np.float32)

    # Circular hue statistics avoid errors around the hue wrap-around.
    if hue_values.size:
        angles = hue_values * (2.0 * np.pi / 180.0)
        mean_sin = float(np.mean(np.sin(angles)))
        mean_cos = float(np.mean(np.cos(angles)))
        resultant = np.clip(
            np.sqrt(mean_sin ** 2 + mean_cos ** 2), 1e-6, 1.0
        )
        circular_std = float(
            np.sqrt(-2.0 * np.log(resultant)) * 180.0 / (2.0 * np.pi)
        )
    else:
        circular_std = 0.0

    sat_mean = float(np.mean(sat_values)) if sat_values.size else 0.0
    color_uniformity = float(
        np.clip(1.0 - circular_std / 75.0, 0.0, 1.0)
    )

    gray = cv2.cvtColor(norm_bgr, cv2.COLOR_BGR2GRAY)

    # Compare each pixel with its local neighbourhood instead of
    # automatically labelling a fixed percentage of pixels as defective.
    local_background = cv2.GaussianBlur(
        gray, (0, 0), sigmaX=9, sigmaY=9
    )

    local_darkness = (
        local_background.astype(np.int16) - gray.astype(np.int16)
    )

    dark_candidate = (
        (local_darkness >= 24)
        & (val < 145)
        & interior_bool
    ).astype(np.uint8) * 255

    dark_candidate = cv2.morphologyEx(
        dark_candidate, cv2.MORPH_OPEN, np.ones((3, 3), np.uint8)
    )

    # Discard tiny isolated pixel variations.
    count, component_labels, component_stats, _ = (
        cv2.connectedComponentsWithStats(dark_candidate, 8)
    )

    dark_spots = np.zeros_like(dark_candidate)
    min_defect_area = 20

    for i in range(1, count):
        area = component_stats[i, cv2.CC_STAT_AREA]
        if area >= min_defect_area:
            dark_spots[component_labels == i] = 255

    spot_ratio = float(np.count_nonzero(dark_spots)) / fg_area

    # Discoloration is only counted when it also has local contrast.
    low_sat_dark = (val < 90) & (sat < 65)
    brown_discoloration = (
        (hue >= 5) & (hue <= 28) & (val < 115)
    )

    discoloration_mask = (
        (low_sat_dark | brown_discoloration)
        & (local_darkness >= 18)
        & interior_bool
    )

    decay_ratio = (
        float(np.count_nonzero(discoloration_mask)) / fg_area
    )

    # Smooth small-scale noise before measuring texture.
    texture_gray = cv2.GaussianBlur(gray, (3, 3), 0)

    gx = cv2.Sobel(
        texture_gray, cv2.CV_32F, 1, 0, ksize=3
    )
    gy = cv2.Sobel(
        texture_gray, cv2.CV_32F, 0, 1, ksize=3
    )

    grad = cv2.magnitude(gx, gy)
    wrinkle_energy = (
        float(np.mean(grad[fg_bool])) if np.any(fg_bool) else 0.0
    )
    wrinkle_score = float(
        np.clip(wrinkle_energy / 150.0, 0.0, 1.0)
    )

    lap_var = float(cv2.Laplacian(gray, cv2.CV_64F).var())

    contours, _ = cv2.findContours(
        fg_mask, cv2.RETR_EXTERNAL, cv2.CHAIN_APPROX_SIMPLE
    )

    shape_regularity = None

    if contours:
        total_area = 0.0
        total_hull_area = 0.0

        for contour in contours:
            area = cv2.contourArea(contour)
            if area < 100:
                continue

            hull_area = cv2.contourArea(cv2.convexHull(contour))
            total_area += area
            total_hull_area += hull_area

        if total_hull_area > 0:
            shape_regularity = float(
                np.clip(total_area / total_hull_area, 0.0, 1.0)
            )

    defect_contours, _ = cv2.findContours(
        dark_spots, cv2.RETR_EXTERNAL, cv2.CHAIN_APPROX_SIMPLE
    )

    cv_defects: List[Dict[str, Any]] = []

    for cnt in defect_contours:
        area = cv2.contourArea(cnt)

        if area < 20:
            continue

        x, y, bw, bh = cv2.boundingRect(cnt)
        relative_area = area / fg_area

        severity = (
            "high" if relative_area >= 0.025
            else "moderate" if relative_area >= 0.006
            else "low"
        )

        cv_defects.append({
            "defect_type": "Dark surface anomaly (heuristic)",
            "severity": severity,
            "confidence": None,
            "bbox_xyxy": [
                round(x / 512, 4),
                round(y / 512, 4),
                round((x + bw) / 512, 4),
                round((y + bh) / 512, 4)
            ],
            "detector_source": "opencv_heuristic",
        })

    metrics = {
        "original_resolution": [w, h],
        "foreground_coverage": round(fg_area / float(512 * 512), 4),
        "laplacian_sharpness": round(lap_var, 2),
        "blur_warning": lap_var < 50.0,
        "mean_hue": round(
            float(np.mean(hue_values)) if hue_values.size else 0.0, 2
        ),
        "mean_saturation": round(sat_mean, 2),
        "color_uniformity_score": round(color_uniformity, 3),
        "surface_defect_ratio": round(
            float(np.clip(spot_ratio, 0.0, 1.0)), 4
        ),
        "decay_indicator_score": round(
            float(np.clip(decay_ratio, 0.0, 1.0)), 3
        ),
        "wrinkle_texture_score": round(wrinkle_score, 3),
        "shape_regularity_score": (
            round(shape_regularity, 3)
            if shape_regularity is not None else None
        ),
        "measurement_note": (
            "OpenCV local-contrast heuristic indicators; lighting, "
            "background, cultivar and camera angle can affect results. "
            "Detected anomalies are not confirmed defects."
        ),
    }

    cnn_input = cv2.resize(
        norm_bgr, (224, 224), interpolation=cv2.INTER_AREA
    )

    return cnn_input, metrics, cv_defects
