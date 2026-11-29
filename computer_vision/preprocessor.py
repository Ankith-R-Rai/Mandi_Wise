import cv2
import numpy as np
from typing import Dict, Any, List, Tuple


def _foreground_mask(image_bgr: np.ndarray) -> np.ndarray:
    """Estimate the crop foreground using border colour distance and colour cues.

    This is a segmentation heuristic, not a trained segmentation model. If the
    image has a complex background, the returned mask may include background.
    """
    hsv = cv2.cvtColor(image_bgr, cv2.COLOR_BGR2HSV)
    h, w = image_bgr.shape[:2]
    border = np.concatenate([
        image_bgr[0, :, :], image_bgr[-1, :, :],
        image_bgr[:, 0, :], image_bgr[:, -1, :]
    ], axis=0).astype(np.float32)
    bg = np.median(border, axis=0)
    distance = np.linalg.norm(image_bgr.astype(np.float32) - bg, axis=2)
    # Combine contrast from the image border with chroma; this works better
    # than treating every non-white pixel as foreground.
    mask = ((distance > 24) | (hsv[:, :, 1] > 42)).astype(np.uint8) * 255
    kernel = cv2.getStructuringElement(cv2.MORPH_ELLIPSE, (7, 7))
    mask = cv2.morphologyEx(mask, cv2.MORPH_CLOSE, kernel, iterations=2)
    mask = cv2.morphologyEx(mask, cv2.MORPH_OPEN, np.ones((3, 3), np.uint8))
    count, labels, stats, _ = cv2.connectedComponentsWithStats(mask, 8)
    if count > 1:
        candidates = [(stats[i, cv2.CC_STAT_AREA], i) for i in range(1, count)
                      if stats[i, cv2.CC_STAT_AREA] >= max(100, int(h * w * 0.002))]
        if candidates:
            _, largest = max(candidates)
            mask = np.where(labels == largest, 255, 0).astype(np.uint8)
    # Avoid a nearly empty mask for white/pale crops on white backgrounds.
    if cv2.countNonZero(mask) < h * w * 0.03:
        mask = np.full((h, w), 255, dtype=np.uint8)
    return mask


def analyze_surface_opencv(image_bgr: np.ndarray) -> Tuple[np.ndarray, Dict[str, Any], List[Dict[str, Any]]]:
    """Normalize an image and extract explainable visual indicators.

    All surface indicators are heuristic image measurements, not trained
    disease/defect predictions. They are sensitive to lighting and background.
    """
    if image_bgr is None or not isinstance(image_bgr, np.ndarray) or image_bgr.size == 0:
        raise ValueError("A non-empty decoded image is required.")
    if image_bgr.ndim != 3 or image_bgr.shape[2] != 3:
        raise ValueError("Expected a three-channel BGR image.")

    h, w = image_bgr.shape[:2]
    if h < 16 or w < 16:
        raise ValueError("Image is too small for reliable surface analysis.")

    resized = cv2.resize(image_bgr, (512, 512), interpolation=cv2.INTER_AREA)
    fg_mask = _foreground_mask(resized)
    fg_bool = fg_mask > 0
    fg_area = max(1, int(np.count_nonzero(fg_bool)))

    lab = cv2.cvtColor(resized, cv2.COLOR_BGR2LAB)
    l_ch, a_ch, b_ch = cv2.split(lab)
    l_norm = cv2.createCLAHE(clipLimit=2.0, tileGridSize=(8, 8)).apply(l_ch)
    norm_bgr = cv2.cvtColor(cv2.merge((l_norm, a_ch, b_ch)), cv2.COLOR_LAB2BGR)

    hsv = cv2.cvtColor(norm_bgr, cv2.COLOR_BGR2HSV)
    hue, sat, val = cv2.split(hsv)
    hue_values = hue[fg_bool].astype(np.float32)
    sat_values = sat[fg_bool].astype(np.float32)
    hue_std = float(np.std(hue_values)) if hue_values.size else 0.0
    sat_mean = float(np.mean(sat_values)) if sat_values.size else 0.0
    color_uniformity = float(np.clip(1.0 - hue_std / 75.0, 0.0, 1.0))

    # Adaptive low-luminance anomalies; the mask is reported as candidate spots,
    # never as a confirmed disease or rot diagnosis.
    val_values = val[fg_bool]
    dark_cutoff = min(75.0, float(np.percentile(val_values, 12))) if val_values.size else 65.0
    dark_spots = ((val < dark_cutoff) & fg_bool).astype(np.uint8) * 255
    dark_spots = cv2.morphologyEx(dark_spots, cv2.MORPH_OPEN, np.ones((3, 3), np.uint8))
    spot_ratio = float(np.count_nonzero(dark_spots)) / fg_area

    low_sat_dark = (val < 90) & (sat < 65) & fg_bool
    brown_discoloration = (hue >= 5) & (hue <= 28) & (val < 115) & fg_bool
    decay_ratio = float(np.count_nonzero(low_sat_dark | brown_discoloration)) / fg_area

    gray = cv2.cvtColor(norm_bgr, cv2.COLOR_BGR2GRAY)
    gx = cv2.Sobel(gray, cv2.CV_32F, 1, 0, ksize=3)
    gy = cv2.Sobel(gray, cv2.CV_32F, 0, 1, ksize=3)
    grad = cv2.magnitude(gx, gy)
    wrinkle_energy = float(np.mean(grad[fg_bool])) if np.any(fg_bool) else 0.0
    wrinkle_score = float(np.clip(wrinkle_energy / 110.0, 0.0, 1.0))
    lap_var = float(cv2.Laplacian(gray, cv2.CV_64F).var())

    contours, _ = cv2.findContours(fg_mask, cv2.RETR_EXTERNAL, cv2.CHAIN_APPROX_SIMPLE)
    shape_regularity = None
    if contours:
        largest = max(contours, key=cv2.contourArea)
        area = cv2.contourArea(largest)
        hull_area = cv2.contourArea(cv2.convexHull(largest))
        if hull_area > 0:
            shape_regularity = float(np.clip(area / hull_area, 0.0, 1.0))

    defect_contours, _ = cv2.findContours(dark_spots, cv2.RETR_EXTERNAL, cv2.CHAIN_APPROX_SIMPLE)
    cv_defects: List[Dict[str, Any]] = []
    for cnt in defect_contours:
        area = cv2.contourArea(cnt)
        if area < 35:
            continue
        x, y, bw, bh = cv2.boundingRect(cnt)
        relative_area = area / fg_area
        severity = "high" if relative_area >= 0.025 else ("moderate" if relative_area >= 0.006 else "low")
        cv_defects.append({
            "defect_type": "Dark surface anomaly (heuristic)",
            "severity": severity,
            "confidence": None,
            "bbox_xyxy": [round(x / 512, 4), round(y / 512, 4), round((x + bw) / 512, 4), round((y + bh) / 512, 4)],
            "detector_source": "opencv_heuristic",
        })

    metrics = {
        "original_resolution": [w, h],
        "foreground_coverage": round(fg_area / float(512 * 512), 4),
        "laplacian_sharpness": round(lap_var, 2),
        "blur_warning": lap_var < 50.0,
        "mean_hue": round(float(np.mean(hue_values)) if hue_values.size else 0.0, 2),
        "mean_saturation": round(sat_mean, 2),
        "color_uniformity_score": round(color_uniformity, 3),
        "surface_defect_ratio": round(spot_ratio, 4),
        "decay_indicator_score": round(float(np.clip(decay_ratio, 0.0, 1.0)), 3),
        "wrinkle_texture_score": round(wrinkle_score, 3),
        "shape_regularity_score": round(shape_regularity, 3) if shape_regularity is not None else None,
        "measurement_note": "OpenCV heuristic indicators; lighting, background, cultivar and camera angle can affect results.",
    }
    cnn_input = cv2.resize(norm_bgr, (224, 224), interpolation=cv2.INTER_AREA)
    return cnn_input, metrics, cv_defects
