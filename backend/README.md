# DiplomaMitra Guide FastAPI Backend

## Folder Structure
- `prompts/system_prompt.md`: Externalized Mitra Guide prompt and app map.
- `app/main.py`: FastAPI entrypoint exposing `POST /chat` (`{user_id, message}` -> `{reply}`) and `GET /health`.
- `app/auth.py`: Verifies Firebase Auth Google ID tokens on every request (`verify_id_token`).
- `app/rate_limiter.py`: Sliding-window per-user rate limiter (`429` + `Retry-After`).
- `app/cache.py`: 10-message capped per-user conversation history and TTL FAQ cache.
- `app/routers/rest_api.py`: Authenticated REST endpoints (`/api/v1/curriculum/search`, `/api/v1/planner/slots`).
- `app/tools.py`: `httpx` tool wrappers with Pydantic validation and timeouts.
- `app/llm_service.py`: Server-only Google Gemini (`google-genai`) free-tier integration with REST tool calling.

## Local Setup
```bash
cd backend
python3 -m venv .venv && source .venv/bin/activate
pip install -r requirements.txt
cp .env.example .env
# Add your Gemini API key inside backend/.env -> GEMINI_API_KEY=...
uvicorn app.main:app --host 0.0.0.0 --port 8000 --reload
```

## Testing on Android Emulator (`10.0.2.2`) & Real Phone
- **Android Emulator:** Debug builds use `BuildConfig.CHATBOT_BASE_URL = "http://10.0.2.2:8000/"` automatically and allow cleartext traffic for local dev in `src/debug/res/xml/network_security_config.xml`.
- **Real Phone (same Wi-Fi):**
  1. Find your computer's LAN IP (`ip addr` or `ipconfig`, e.g., `192.168.1.42`).
  2. Start Uvicorn bound to `--host 0.0.0.0 --port 8000` and allow port `8000` in your OS firewall.
  3. Build/install with `-PCHATBOT_BASE_URL_DEBUG=http://192.168.1.42:8000/`, or use USB `adb reverse tcp:8000 tcp:8000` and `-PCHATBOT_BASE_URL_DEBUG=http://127.0.0.1:8000/`.

## Deploying to Render or Google Cloud Run
### Render (Docker Web Service)
1. Connect repository with **Root Directory** set to `backend` and **Runtime** set to `Docker`.
2. Add environment variables in Render Dashboard: `GEMINI_API_KEY`, `FIREBASE_PROJECT_ID=gen-lang-client-0985077638`.
3. Point release builds to your HTTPS Render URL using `-PCHATBOT_BASE_URL_RELEASE=https://<service>.onrender.com/`.

### Google Cloud Run
```bash
cd backend
gcloud run deploy diplomamitra-guide \
  --source . \
  --region asia-south1 \
  --allow-unauthenticated \
  --set-env-vars FIREBASE_PROJECT_ID=gen-lang-client-0985077638 \
  --set-secrets GEMINI_API_KEY=GEMINI_API_KEY:latest
```
