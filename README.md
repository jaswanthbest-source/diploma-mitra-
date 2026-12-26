# DiplomaMitra

[![Build Debug APK](https://github.com/jaswanthbest-source/diploma-mitra-/actions/workflows/build-apk.yml/badge.svg)](https://github.com/jaswanthbest-source/diploma-mitra-/actions/workflows/build-apk.yml)
[![License](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](LICENSE)

**DiplomaMitra** is an Android study companion app built for Telugu-speaking **AP SBTET C-23 Diploma in Computer Engineering (CME)** students, paired with a FastAPI AI guide backend and Firebase Firestore sync.

## Features

- **Learn** — AP SBTET C-23 CME semester syllabus, offline cheat sheets, Tenglish / Telugu script toggle (`EN` / `తె`), and Daily 5-Minute English with TTS pronunciation & quizzes.
- **Career** — After-diploma roadmaps (ECET, software, core IT, government jobs) and curated free learning resources with offline quick notes.
- **Goals** — Private IT and Government job breakdowns (eligibility, exam patterns, roadmaps) paired with trackable skill progress.
- **Plan** — Weekly study timetable, exam countdown, practical project checklists, daily study reminders, and offline `.txt` / PDF export.
- **Progress & Doubt Corner** — Daily study logs, streaks, 7-day chart, AI mentor doubts (Firebase AI Logic with App Check), and an offline Q&A knowledge base.
- **Mitra Guide** — Full-screen conversational guide supporting both Firebase AI Logic and the FastAPI backend (`backend/`).

## Tech Stack

- **Android:** Kotlin, Jetpack Compose, Material 3, Room, DataStore Preferences, Retrofit/OkHttp/Moshi, Coroutines & Flow, Robolectric & Compose UI tests
- **Cloud & AI:** Firebase Auth (Google Sign-In via Credential Manager), Cloud Firestore, Firebase App Check, Firebase AI Logic
- **Backend (`backend/`):** Python 3.12, FastAPI, Uvicorn, `google-genai`, Firebase Admin SDK, `httpx`, Pydantic, Pytest, Docker

## Project Structure

```text
app/                  Android application (Kotlin + Jetpack Compose)
backend/              Optional FastAPI backend for Mitra Guide
firestore.rules       Cloud Firestore security rules
firestore.test.js     Firestore security rules unit tests
.github/workflows/    CI workflows (Debug APK build & backend tests)
```

## Getting Started

### Android App

1. Open the repository in Android Studio (JDK 21, Android SDK 36).
2. *(Optional for cloud sync & AI features)* Add your Firebase `google-services.json` to `app/`.
   Without `google-services.json`, the app compiles and runs cleanly in **Offline Study Mode**.
3. Build the debug APK:
   ```bash
   ./gradlew :app:assembleDebug
   ```
4. Run unit tests:
   ```bash
   ./gradlew :app:testDebugUnitTest
   ```

### Backend (FastAPI)

See [`backend/README.md`](backend/README.md) for local setup, Android emulator (`10.0.2.2:8000`) testing, and Render / Cloud Run deployment instructions.

```bash
cd backend
python3 -m venv .venv && source .venv/bin/activate
pip install -r requirements.txt
cp .env.example .env
# Set GEMINI_API_KEY in backend/.env
pytest
```

### Firestore Rules Tests

Requires the Firebase Firestore emulator (`127.0.0.1:8085`):

```bash
node --test firestore.test.js
```

## Security & Configuration

Never commit `google-services.json`, `.env`, or release keystores (`*.jks`) to Git. See [`SECURITY.md`](SECURITY.md) for reporting guidelines and Firebase hardening notes.

## License

Licensed under the [Apache License 2.0](LICENSE).
