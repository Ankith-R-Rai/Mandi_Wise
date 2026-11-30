from typing import Dict, Any, List
import re

from backend.config import VEGETABLE_REGISTRY


CROP_WEIGHTS = {
    "Tomato": {"surface": 0.30, "discoloration": 0.30, "texture": 0.20, "colour": 0.20},
    "Potato": {"surface": 0.35, "discoloration": 0.35, "texture": 0.15, "colour": 0.15},
    "Onion": {"surface": 0.30, "discoloration": 0.35, "texture": 0.20, "colour": 0.15},
    "Brinjal": {"surface": 0.35, "discoloration": 0.25, "texture": 0.20, "colour": 0.20},
    "Green Chilli": {"surface": 0.30, "discoloration": 0.25, "texture": 0.25, "colour": 0.20},
}

DEFAULT_WEIGHTS = {
    "surface": 0.30,
    "discoloration": 0.30,
    "texture": 0.20,
    "colour": 0.20,
}


def _normalize_quality_label(label: str | None) -> str:
    """Normalize model labels so underscores, spaces and hyphens match."""
    if not label:
        return ""

    return re.sub(r"[^a-z]", "", label.strip().lower())


def _quality_model_penalty(label: str) -> float:
    if label in {
        "damaged",
        "damageddefective",
        "defective",
        "rotten",
    }:
        return 0.90

    if label in {"overmature", "overripe"}:
        return 0.55

    if label in {"unripe", "immature"}:
        return 0.25

    # Fresh and unrecognized labels do not receive a damage penalty.
    return 0.0


def compute_estimated_visual_grade(
    vegetable_name: str,
    cv_metrics: Dict[str, Any],
    defects: List[Dict[str, Any]],
    quality_model_label: str | None = None,
    quality_model_conf: float | None = None,
) -> Dict[str, Any]:

    """Return an explainable estimated visual screening grade (A-D)."""

    surface = float(cv_metrics.get("surface_defect_ratio") or 0.0)
    discoloration = float(cv_metrics.get("decay_indicator_score") or 0.0)
    texture = float(cv_metrics.get("wrinkle_texture_score") or 0.0)
    colour_uniformity = float(
        cv_metrics.get("color_uniformity_score") or 0.0
    )

    weights = CROP_WEIGHTS.get(vegetable_name, DEFAULT_WEIGHTS)

    surface_penalty = min(1.0, max(0.0, surface) * 8.0)
    discoloration = max(0.0, min(1.0, discoloration))
    texture_penalty = max(0.0, texture - 0.25) / 0.75
    colour_uniformity = max(0.0, min(1.0, colour_uniformity))
    colour_penalty = 1.0 - colour_uniformity

    weighted_penalty = (
        weights["surface"] * surface_penalty
        + weights["discoloration"] * discoloration
        + weights["texture"] * texture_penalty
        + weights["colour"] * colour_penalty
    )

    normalized_label = _normalize_quality_label(quality_model_label)

    model_is_valid = (
        bool(normalized_label)
        and quality_model_conf is not None
    )

    confidence = None
    model_penalty = 0.0

    if model_is_valid:
        confidence = max(
            0.0, min(1.0, float(quality_model_conf))
        )
        model_penalty = _quality_model_penalty(normalized_label)

        # A more confident quality prediction receives more influence.
        # The model contributes 15%-40% of the combined penalty.
        model_weight = 0.15 + (0.25 * confidence)

        weighted_penalty = (
            (1.0 - model_weight) * weighted_penalty
            + model_weight * model_penalty
        )

    score = int(round(
        max(0.0, min(100.0, (1.0 - weighted_penalty) * 100.0))
    ))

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

    if normalized_label in {
        "damaged", "damageddefective", "defective", "rotten"
    }:
        reasons.append("the quality classifier detected a damaged category")
    elif normalized_label in {"overmature", "overripe"}:
        reasons.append("the quality classifier detected an over-mature category")
    elif normalized_label in {"unripe", "immature"}:
        reasons.append("the quality classifier detected an unripe category")

    if cv_metrics.get("blur_warning"):
        reasons.append(
            "the image is soft or blurred, so visual measurements may be less reliable"
        )

    if not reasons:
        reasons.append(
            "measured surface indicators were within the stronger visual-screening range"
        )

    freshness = quality_model_label or (
        "No major visual warning detected"
        if score >= 70
        else "Visual warning indicators detected; inspect manually"
    )

    maturity = (
        "Model assessed"
        if model_is_valid
        else "Not reliably inferred from surface metrics"
    )

    crop_note = VEGETABLE_REGISTRY.get(
        vegetable_name, {}
    ).get(
        "agmark_visual_note",
        "Visual screening based on image-derived surface indicators."
    )

    disclaimer = (
        "This is an estimated visual screening grade, not an official AGMARK "
        "grade or food-safety decision. Image-only measurements cannot reliably "
        "establish firmness, weight, moisture, internal defects, or statutory "
        "quality compliance. Confirm through physical inspection."
    )

    basis = (
        "MODEL_ASSISTED_VISUAL_ESTIMATE"
        if model_is_valid
        else "ESTIMATED_VISUAL_GRADE"
    )

    return {
        "grade": grade,
        "grade_score": score,
        "grade_basis": "ESTIMATED_VISUAL_GRADE",
        "freshness_classification": freshness,
        "maturity_stage": maturity,
        "confidence": round(confidence, 4) if confidence is not None else None,
        "factor_scores": {
            "surface_condition": round((1.0 - surface_penalty) * 100, 1),
            "discoloration": round((1.0 - discoloration) * 100, 1),
            "texture": round((1.0 - texture_penalty) * 100, 1),
            "colour_uniformity": round(colour_uniformity * 100, 1),
        },
        "explanation": f"{grade} ({score}/100). "
        + "; ".join(reasons)
        + f". {crop_note}",
        "agmark_disclaimer": disclaimer,
    }

