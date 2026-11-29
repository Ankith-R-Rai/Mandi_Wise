from typing import Dict, Any, List
from backend.config import VEGETABLE_REGISTRY


# Weights describe relative importance for a visual screening score only.
# They are configurable by crop and are not official AGMARK specifications.
CROP_WEIGHTS = {
    "Tomato": {"surface": 0.30, "discoloration": 0.30, "texture": 0.20, "colour": 0.20},
    "Potato": {"surface": 0.35, "discoloration": 0.35, "texture": 0.15, "colour": 0.15},
    "Onion": {"surface": 0.30, "discoloration": 0.35, "texture": 0.20, "colour": 0.15},
    "Brinjal": {"surface": 0.35, "discoloration": 0.25, "texture": 0.20, "colour": 0.20},
    "Green Chilli": {"surface": 0.30, "discoloration": 0.25, "texture": 0.25, "colour": 0.20},
}
DEFAULT_WEIGHTS = {"surface": 0.30, "discoloration": 0.30, "texture": 0.20, "colour": 0.20}


def compute_estimated_visual_grade(
    vegetable_name: str,
    cv_metrics: Dict[str, Any],
    defects: List[Dict[str, Any]],
    quality_model_label: str | None = None,
    quality_model_conf: float | None = None,
) -> Dict[str, Any]:
    """Return an explainable estimated visual screening grade (A-D).

    This is not statutory AGMARK certification. OpenCV features are heuristics;
    a trained quality label is included only when a trained model supplied it.
    """
    surface = float(cv_metrics.get("surface_defect_ratio") or 0.0)
    discoloration = float(cv_metrics.get("decay_indicator_score") or 0.0)
    texture = float(cv_metrics.get("wrinkle_texture_score") or 0.0)
    colour_uniformity = float(cv_metrics.get("color_uniformity_score") or 0.0)
    weights = CROP_WEIGHTS.get(vegetable_name, DEFAULT_WEIGHTS)

    surface_penalty = min(1.0, surface * 8.0)
    texture_penalty = max(0.0, texture - 0.25) / 0.75
    colour_penalty = 1.0 - colour_uniformity
    model_penalty = 0.0
    if quality_model_label:
        label = quality_model_label.strip().lower()
        if label in {"damaged", "damaged/defective", "rotten", "defective", "over-mature"}:
            model_penalty = 0.65
        elif label in {"unripe"}:
            model_penalty = 0.20

    weighted_penalty = (
        weights["surface"] * surface_penalty
        + weights["discoloration"] * discoloration
        + weights["texture"] * texture_penalty
        + weights["colour"] * colour_penalty
    )
    # Model evidence is blended only when it actually exists.
    if quality_model_label and quality_model_conf is not None:
        weighted_penalty = (0.8 * weighted_penalty) + (0.2 * model_penalty * float(quality_model_conf))

    score = int(round(max(0.0, min(100.0, (1.0 - weighted_penalty) * 100.0))))
    if score >= 85:
        grade = "Grade A"
    elif score >= 70:
        grade = "Grade B"
    elif score >= 50:
        grade = "Grade C"
    else:
        grade = "Grade D"

    reasons = []
    if surface_penalty >= 0.25:
        reasons.append("visible dark surface anomalies were measured")
    if discoloration >= 0.25:
        reasons.append("discoloration indicators were elevated")
    if texture_penalty >= 0.25:
        reasons.append("surface texture variation was elevated")
    if colour_penalty >= 0.45:
        reasons.append("colour variation was relatively high")
    if cv_metrics.get("blur_warning"):
        reasons.append("the image is soft or blurred, so visual measurements may be less reliable")
    if not reasons:
        reasons.append("measured surface indicators were within the stronger visual-screening range")

    model_is_valid = quality_model_label is not None and quality_model_conf is not None
    freshness = quality_model_label or (
        "No major visual warning detected" if score >= 70 else
        "Visual warning indicators detected; inspect manually"
    )
    maturity = "Model assessed" if model_is_valid else "Not reliably inferred from surface metrics"
    crop_note = VEGETABLE_REGISTRY.get(vegetable_name, {}).get(
        "agmark_visual_note",
        "Visual screening based on image-derived surface indicators."
    )
    disclaimer = (
        "This is an estimated visual screening grade, not an official AGMARK grade or food-safety decision. "
        "Image-only measurements cannot reliably establish firmness, weight, moisture, internal defects, "
        "or statutory quality compliance. Confirm through physical inspection."
    )
    basis = "MODEL_ASSISTED_VISUAL_ESTIMATE" if model_is_valid else "ESTIMATED_VISUAL_GRADE"
    confidence = round(float(quality_model_conf), 4) if model_is_valid else None

    return {
        "grade": grade,
        "grade_score": score,
        "grade_basis": basis,
        "freshness_classification": freshness,
        "maturity_stage": maturity,
        "confidence": confidence,
        "factor_scores": {
            "surface_condition": round((1.0 - surface_penalty) * 100, 1),
            "discoloration": round((1.0 - discoloration) * 100, 1),
            "texture": round((1.0 - texture_penalty) * 100, 1),
            "colour_uniformity": round(colour_uniformity * 100, 1),
        },
        "explanation": f"{grade} ({score}/100). " + "; ".join(reasons) + f". {crop_note}",
        "agmark_disclaimer": disclaimer,
    }
