# AgriVision AI

This folder contains the source code extracted from the supplied AgriVision AI text file. It has not been executed or validated.

## Layout notes
- `database/` remains at the project root because the supplied Python imports use `from database...`.
- `backend/routers/` is retained (rather than `backend/routes/`) because `backend/main.py` imports `backend.routers`.
- `backend/config.py` and `backend/schemas.py`, `models/`, and `documentation/` are required by the supplied source even though they were not in the shorter proposed tree.
- `requirements.txt` is at the project root, matching the supplied install command.

## Local run (Windows PowerShell)
Create a virtual environment, install root `requirements.txt`, configure `.env`, then run `python -m uvicorn backend.main:app --reload`. In a second terminal run `npm install` and `npm run dev` inside `frontend/`.

This is an extracted source bundle, not a verified working build. Review the known issues before relying on it.
