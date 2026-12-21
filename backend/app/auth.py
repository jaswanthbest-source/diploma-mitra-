from __future__ import annotations

import logging
from dataclasses import dataclass

import firebase_admin
from fastapi import Header, HTTPException, status
from firebase_admin import auth as firebase_auth

from app.config import get_settings

# Never log tokens, emails, display names, or raw user IDs.
logger = logging.getLogger("mitra_bot.auth")


@dataclass(frozen=True)
class AuthenticatedUser:
  uid: str


def _ensure_firebase_initialized() -> None:
  if firebase_admin._apps:
    return
  settings = get_settings()
  options = {"projectId": settings.firebase_project_id} if settings.firebase_project_id else None
  firebase_admin.initialize_app(options=options)


def _decode_firebase_id_token(id_token: str) -> str:
  _ensure_firebase_initialized()
  decoded = firebase_auth.verify_id_token(id_token, check_revoked=False)
  uid = decoded.get("uid") or decoded.get("sub")
  if not uid or not isinstance(uid, str):
    raise ValueError("Missing subject in verified token")
  return uid


async def verify_firebase_token(
  authorization: str | None = Header(default=None, alias="Authorization"),
) -> AuthenticatedUser:
  if not authorization or not authorization.startswith("Bearer "):
    raise HTTPException(
      status_code=status.HTTP_401_UNAUTHORIZED,
      detail="Please sign in with Google to use Mitra Guide.",
    )
  token = authorization.removeprefix("Bearer ").strip()
  if not token or len(token) > 8192:
    raise HTTPException(
      status_code=status.HTTP_401_UNAUTHORIZED,
      detail="Invalid authentication token format.",
    )
  try:
    uid = _decode_firebase_id_token(token)
    return AuthenticatedUser(uid=uid)
  except firebase_auth.ExpiredIdTokenError:
    raise HTTPException(
      status_code=status.HTTP_401_UNAUTHORIZED,
      detail="Your sign-in session expired. Tap Retry to refresh.",
    ) from None
  except Exception as exc:
    # Log only the exception class name, never token contents or PII.
    logger.warning("Token verification failed: %s", type(exc).__name__)
    raise HTTPException(
      status_code=status.HTTP_401_UNAUTHORIZED,
      detail="Could not verify your Google Sign-In session.",
    ) from None
