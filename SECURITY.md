# Security Policy

## Reporting a Vulnerability

If you discover a security vulnerability in **DiplomaMitra**, please report it privately through GitHub's **Security Advisories** feature (or contact the repository owner) instead of opening a public issue. Include:

- A clear description of the vulnerability and its impact
- Steps to reproduce or a proof of concept
- Affected files, commits, or versions

## Secret Management & Configuration Guidelines

- **Never commit** `app/google-services.json`, `backend/.env`, service-account JSON keys, or release signing keystores (`*.jks`, `debug.keystore`).
- **Firebase App Check:** Ensure App Check enforcement is enabled for Firestore and Firebase AI Logic in the Firebase Console before shipping production builds.
- **Public client identifiers:** `firestore_database_id` and `recaptcha_site_key` in `app/src/main/res/values/firebase_applet_config.xml` are client-side identifiers (not server secrets), so restrict reCAPTCHA domains/apps and enforce strict `firestore.rules`.
- **Backend API keys:** Keep `GEMINI_API_KEY` exclusively on the backend server environment (`backend/.env` locally, or secret manager on Render / Cloud Run).
