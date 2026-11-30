import cv2
import numpy as np
from fastapi.testclient import TestClient

from backend.config import SUPPORTED_VEGETABLES
from backend.main import app

client = TestClient(app)


def _make_test_png(color_bgr=(30, 180, 30)) -> bytes:
    img = np.full((256, 256, 3), color_bgr, dtype=np.uint8)
    cv2.circle(img, (128, 128), 70, (20, 140, 220), -1)
    ok, buf = cv2.imencode(".png", img)
    assert ok
    return buf.tobytes()


def test_supported_vegetables_count():
    r = client.get("/api/vegetables")
    assert r.status_code == 200
    assert r.json()["count"] == len(SUPPORTED_VEGETABLES) == 5


def test_reject_invalid_mime():
    r = client.post("/api/analyze-image", files={"file": ("bad.txt", b"hello", "text/plain")})
    assert r.status_code == 400


def test_analyze_image_and_history_persistence():
    img_bytes = _make_test_png()
    r = client.post(
        "/api/analyze-image",
        files={"file": ("tomato_sample.png", img_bytes, "image/png")},
        data={"vegetable_hint": "Tomato", "is_demo": "true"},
    )
    assert r.status_code == 200
    body = r.json()
    assert body["grading"]["grade"] in {"Grade A", "Grade B", "Grade C", "Grade D"}
    assert body["grading"]["grade_basis"] == "ESTIMATED_VISUAL_GRADE"

    hist = client.get("/api/analysis-history").json()["history"]
    assert any(item["image_id"] == body["image_id"] for item in hist)


def test_agmarknet_csv_ingest_and_price_training_and_comparison():
    csv_lines = ["State,District,Market,Commodity,Variety,Grade,Arrival_Date,Min_Price,Max_Price,Modal_Price"]
    for day in range(1, 35):
        dt = f"{day:02d}/10/2026" if day <= 31 else f"{day-31:02d}/11/2026"
        csv_lines.append(f"Karnataka,Bengaluru,Binny Mill (F&V) Bengaluru,Tomato,Local,FAQ,{dt},{1200+day*10},{1800+day*10},{1500+day*10}")
        csv_lines.append(f"Karnataka,Kolar,Kolar,Tomato,Hybrid,FAQ,{dt},{1300+day*10},{1900+day*10},{1650+day*10}")
    csv_bytes = "\n".join(csv_lines).encode("utf-8")

    up = client.post("/api/market-data/upload-csv", files={"file": ("agmarknet_ka.csv", csv_bytes, "text/csv")})
    print("UPLOAD DETAILS:", up.json())
    assert up.status_code == 200
    assert up.json()["rows_matched_supported_vegetables"] >= 60
    assert up.json()["rows_skipped"] == 0

    tr = client.post("/api/models/train-price?exclude_demo=true")
    assert tr.status_code == 200
    assert tr.json()["status"] == "TRAINED"
    assert "mae" in tr.json()["baseline_metrics"]

    pred = client.post("/api/predict-price", json={
        "vegetable_name": "Tomato",
        "mandi_name": "Kolar",
        "grade": "Grade A",
    })
    assert pred.status_code == 200
    assert pred.json()["predicted_modal_price"] is not None
    assert pred.json()["is_grade_specific"] is False

    cmp_res = client.get("/api/market-comparison?vegetable_name=Tomato&mandis=Kolar&mandis=Binny%20Mill%20(F%26V)%20Bengaluru")
    assert cmp_res.status_code == 200
    assert cmp_res.json()["highest_observed_mandi"] == "Kolar"
