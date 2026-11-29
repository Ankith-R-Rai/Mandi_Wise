import numpy as np
import pytest

from computer_vision.preprocessor import analyze_surface_opencv
from computer_vision.grading_rules import compute_estimated_visual_grade


def test_preprocessor_rejects_empty_image():
    with pytest.raises(ValueError):
        analyze_surface_opencv(None)


def test_preprocessor_returns_normalized_image_and_metrics():
    image = np.full((300, 420, 3), 245, dtype=np.uint8)
    image[70:240, 120:300] = (30, 90, 180)
    normalized, metrics, defects = analyze_surface_opencv(image)

    assert normalized.shape == (224, 224, 3)
    assert metrics["original_resolution"] == [420, 300]
    assert 0 <= metrics["color_uniformity_score"] <= 1
    assert 0 <= metrics["surface_defect_ratio"] <= 1
    assert isinstance(defects, list)


@pytest.mark.parametrize(
    "metrics, expected",
    [
        ({"surface_defect_ratio": 0, "decay_indicator_score": 0, "wrinkle_texture_score": 0, "color_uniformity_score": 1}, "Grade A"),
        ({"surface_defect_ratio": 0.03125, "decay_indicator_score": 0.25, "wrinkle_texture_score": 0.4375, "color_uniformity_score": 0.75}, "Grade B"),
        ({"surface_defect_ratio": 0.05, "decay_indicator_score": 0.4, "wrinkle_texture_score": 0.55, "color_uniformity_score": 0.6}, "Grade C"),
        ({"surface_defect_ratio": 0.1, "decay_indicator_score": 0.7, "wrinkle_texture_score": 0.775, "color_uniformity_score": 0.3}, "Grade D"),
    ],
)
def test_visual_grading_covers_all_four_bands(metrics, expected):
    result = compute_estimated_visual_grade("Tomato", metrics, [])
    assert result["grade"] == expected
    assert 0 <= result["grade_score"] <= 100
    assert result["grade_basis"] == "ESTIMATED_VISUAL_GRADE"
    assert result["confidence"] is None
    assert "not an official AGMARK" in result["agmark_disclaimer"]
