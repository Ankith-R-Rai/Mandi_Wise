import os
from pydantic_settings import BaseSettings

class Settings(BaseSettings):
    DATABASE_URL: str = os.getenv("DATABASE_URL", "sqlite:///./data/agrivision.db")
    DATA_GOV_IN_API_KEY: str = os.getenv("DATA_GOV_IN_API_KEY", "")
    DATA_GOV_DAILY_RESOURCE_ID: str = os.getenv("DATA_GOV_DAILY_RESOURCE_ID", "9ef84268-d588-465a-a308-a864a43d0070")
    DATA_GOV_HIST_RESOURCE_ID: str = os.getenv("DATA_GOV_HIST_RESOURCE_ID", "35985678-0d79-46b4-9ed6-6f13308a1d24")
    UPLOAD_DIR: str = os.getenv("UPLOAD_DIR", "./data/uploads")
    DATASET_DIR: str = os.getenv("DATASET_DIR", "./data/datasets")
    MODEL_ARTIFACTS_DIR: str = os.getenv("MODEL_ARTIFACTS_DIR", "./models/artifacts")
    ADMIN_API_TOKEN: str = os.getenv("ADMIN_API_TOKEN", "change-this-secure-admin-token")
    MAX_IMAGE_SIZE_MB: int = int(os.getenv("MAX_IMAGE_SIZE_MB", "10"))

settings = Settings()

# Registry retains market aliases and visual notes for additional crops, but the
# current trained-classifier scope is deliberately limited to these five crops.
VEGETABLE_REGISTRY = {
    "Tomato": {
        "agmarknet_aliases": ["Tomato"],
        "dominant_hue_ranges": [(0, 14), (165, 180), (15, 32)],
        "agmark_visual_note": "Tomato visual checks include firmness cues, cracks, sunscald, decay and maturity uniformity.",
    },
    "Potato": {
        "agmarknet_aliases": ["Potato"],
        "dominant_hue_ranges": [(12, 32)],
        "agmark_visual_note": "Potato visual checks include greening, cuts, surface damage, rot indicators and sprouting.",
    },
    "Brinjal": {
        "agmarknet_aliases": ["Brinjal"],
        "dominant_hue_ranges": [(125, 165), (35, 85)],
        "agmark_visual_note": "Brinjal visual checks include skin condition, calyx appearance, borer-like holes and bruising.",
    },
    "Capsicum": {
        "agmarknet_aliases": ["Capsicum", "Chilly Capsicum"],
        "dominant_hue_ranges": [(35, 85), (0, 15), (15, 32)],
        "agmark_visual_note": "Capsicum visual checks include colour uniformity, wall condition and visible blemishes.",
    },
    "Onion": {
        "agmarknet_aliases": ["Onion", "Onion Green"],
        "dominant_hue_ranges": [(155, 180), (0, 22)],
        "agmark_visual_note": "Onion visual checks include outer-scale condition, neck appearance, mold-like marks and sprouting.",
    },
    "Cucumber": {
        "agmarknet_aliases": ["Cucumbar(Kheera)", "Cucumber"],
        "dominant_hue_ranges": [(35, 85)],
        "agmark_visual_note": "Cucumber visual checks include skin colour, visible damage and shrivelling.",
    },
    "Ladies' Finger": {
        "agmarknet_aliases": ["Bhindi(Ladies Finger)", "Ladies Finger", "Okra"],
        "dominant_hue_ranges": [(35, 85)],
        "agmark_visual_note": "Okra visual checks include pod colour, browning and visible insect punctures.",
    },
    "Bitter Gourd": {
        "agmarknet_aliases": ["Bitter gourd", "Bitter Gourd"],
        "dominant_hue_ranges": [(35, 85)],
        "agmark_visual_note": "Bitter gourd visual checks include colour, ridge condition and visible decay.",
    },
    "Green Chilli": {
        "agmarknet_aliases": ["Green Chilli", "Chili Red"],
        "dominant_hue_ranges": [(35, 85)],
        "agmark_visual_note": "Green chilli visual checks include pod colour, surface condition, wilting and visible spots.",
    },
    "Pointed Gourd": {
        "agmarknet_aliases": ["Pointed gourd(Parval)", "Pointed gourd (Parval)", "Pointed gourd"],
        "dominant_hue_ranges": [(35, 85)],
        "agmark_visual_note": "Pointed gourd visual checks include colour, skin condition and visible yellowing or decay.",
    },
}

SUPPORTED_VEGETABLES = ["Tomato", "Potato", "Onion", "Brinjal", "Green Chilli"]
CLASS_LABELS = SUPPORTED_VEGETABLES + ["Unknown/Unsupported"]
