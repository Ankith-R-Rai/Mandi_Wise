├── requirements.txt
├── README.md
├── database/
│   ├── __init__.py
│   ├── session.py
│   └── models.py
├── backend/
│   ├── __init__.py
│   ├── main.py
│   ├── config.py
│   ├── schemas.py
│   ├── routers/
│   │   ├── analysis.py
│   │   ├── market.py
│   │   ├── datasets.py
│   │   └── models_eval.py
│   └── services/
│       └── market_ingest.py
├── computer_vision/
│   ├── __init__.py
│   ├── preprocessor.py
│   ├── grading_rules.py
│   └── inference.py
├── price_prediction/
│   ├── __init__.py
│   ├── features.py
│   ├── train_price_model.py
│   └── predictor.py
├── datasets/
│   ├── README_DATASETS.md
│   └── prepare_dataset.py
├── training/
│   ├── train_classifier.py
│   ├── train_quality.py
│   └── train_yolo.py
├── models/
│   └── artifacts/
├── frontend/
│   ├── package.json
│   ├── vite.config.js
│   ├── tailwind.config.js
│   ├── index.html
│   └── src/
│       ├── main.jsx
│       ├── App.jsx
│       ├── api/client.js
│       ├── components/Layout.jsx
│       └── pages/
│           ├── Dashboard.jsx
│           ├── CropAnalysis.jsx
│           ├── PricePrediction.jsx
│           ├── MarketComparison.jsx
│           ├── AnalysisHistory.jsx
│           ├── DatasetModelManager.jsx
│           └── About.jsx
├── tests/
│   └── test_agrivision_e2e.py
└── documentation/
    └── MANDIWISE_INTEGRATION.md

2. Environment, Dependencies & Replit Deployment Config

.env.example

# Database (SQLite by default; set PostgreSQL URL for scaled deployment)
DATABASE_URL=sqlite:///./data/agrivision.db

# Government of India Open Data (data.gov.in) API Key for AGMARKNET
# Register free at https://data.gov.in/user/register
DATA_GOV_IN_API_KEY=

# Resource IDs on data.gov.in (verified AGMARKNET resources)
DATA_GOV_DAILY_RESOURCE_ID=9ef84268-d588-465a-a308-a864a43d0070
DATA_GOV_HIST_RESOURCE_ID=35985678-0d79-46b4-9ed6-6f13308a1d24

# Storage paths
UPLOAD_DIR=./data/uploads
DATASET_DIR=./data/datasets
MODEL_ARTIFACTS_DIR=./models/artifacts

# Admin key for dataset upload / model training triggers (never expose in frontend)
ADMIN_API_TOKEN=change-this-secure-admin-token

# Max upload size in MB
MAX_IMAGE_SIZE_MB=10
PORT=8000

requirements.txt

fastapi>=0.115.0
uvicorn[standard]>=0.30.0
python-multipart>=0.0.12
sqlalchemy>=2.0.35
pydantic>=2.9.0
pydantic-settings>=2.5.0
httpx>=0.27.2
opencv-python-headless>=4.10.0.84
pillow>=10.4.0
imagehash>=4.3.1
numpy>=1.26.4
pandas>=2.2.3
scikit-learn>=1.5.2
xgboost>=2.1.1
joblib>=1.4.2
torch>=2.4.0
torchvision>=0.19.0
ultralytics>=8.3.0
pytest>=8.3.3

.replit (Single-Service Production Deployment on Replit)

run = "bash -c 'cd frontend && npm install && npm run build && cd .. && uvicorn backend.main:app --host 0.0.0.0 --port 8000'"
entrypoint = "backend/main.py"
modules = ["python-3.11", "nodejs-20"]

[deployment]
build = ["bash", "-c", "pip install -r requirements.txt && cd frontend && npm ci && npm run build"]
run = ["uvicorn", "backend.main:app", "--host", "0.0.0.0", "--port", "8000"]
deploymentTarget = "autoscale"

[[ports]]
localPort = 8000
externalPort = 80

replit.nix

{ pkgs }: {
  deps = [
    pkgs.python311
    pkgs.nodejs_20
    pkgs.libGL
    pkgs.glib
  ];
}
