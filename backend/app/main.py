from __future__ import annotations

import logging
import time
from contextlib import asynccontextmanager

from fastapi import Depends, FastAPI, Header, HTTPException, Request, status
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import JSONResponse
from pydantic import BaseModel, Field, field_validator

from app.auth import AuthenticatedUser, verify_firebase_token
from app.cache import CommonAnswerCache, ConversationHistoryStore
from app.config import get_settings, load_system_prompt
from app.llm_service import (
  GeminiGuideService,
  RateLimitExceededError,
  UpstreamServiceError,
  UpstreamTimeoutError,
)
from app.rate_limiter import PerUserRateLimiter
from app.routers.rest_api import router as rest_api_router
from app.tools import RestToolExecutor

# Logging deliberately omits message text, user IDs, tokens, and emails.
logging.basicConfig(level=logging.INFO, format="%(asctime)s %(levelname)s %(name)s: %(message)s")
logger = logging.getLogger("mitra_bot.api")


class ChatRequest(BaseModel):
  user_id: str = Field(min_length=1, max_length=128)
  message: str = Field(min_length=1, max_length=600)

  @field_validator("message")
  @classmethod
  def strip_non_empty(cls, value: str) -> str:
    cleaned = value.strip()
    if not cleaned:
      raise ValueError("Message must not be empty.")
    return cleaned


class ChatResponse(BaseModel):
  reply: str


@asynccontextmanager
async def lifespan(fastapi_app: FastAPI):
  load_system_prompt()
  logger.info("Mitra Guide backend initialized cleanly.")
  yield


app = FastAPI(title="DiplomaMitra Guide API", version="1.0.0", lifespan=lifespan)

_settings = get_settings()
if _settings.allowed_origins:
  app.add_middleware(
    CORSMiddleware,
    allow_origins=list(_settings.allowed_origins),
    allow_methods=["GET", "POST"],
    allow_headers=["Authorization", "Content-Type"],
  )

app.include_router(rest_api_router)

rate_limiter = PerUserRateLimiter(
  max_requests=_settings.rate_limit_max_requests,
  window_seconds=_settings.rate_limit_window_seconds,
)
history_store = ConversationHistoryStore(max_messages=_settings.max_history_messages)
answer_cache = CommonAnswerCache(
  max_items=_settings.cache_max_items,
  ttl_seconds=_settings.cache_ttl_seconds,
)
tool_executor = RestToolExecutor(app)
llm_service = GeminiGuideService(tool_executor=tool_executor)


def get_llm_service() -> GeminiGuideService:
  return llm_service


@app.get("/health")
async def health() -> dict[str, str]:
  return {"status": "ok"}


@app.post("/chat", response_model=ChatResponse)
async def chat_endpoint(
  payload: ChatRequest,
  request: Request,
  user: AuthenticatedUser = Depends(verify_firebase_token),
  authorization: str = Header(alias="Authorization"),
  guide_service: GeminiGuideService = Depends(get_llm_service),
) -> ChatResponse | JSONResponse:
  started = time.monotonic()

  # Reject cross-user spoofing attempts without logging any PII.
  if user.uid != payload.user_id:
    raise HTTPException(
      status_code=status.HTTP_403_FORBIDDEN,
      detail="Authenticated account does not match user_id.",
    )

  allowed, retry_after = await rate_limiter.check_and_record(user.uid)
  if not allowed:
    logger.info("Rate limit reached status=429 retry_after=%s", retry_after)
    return JSONResponse(
      status_code=status.HTTP_429_TOO_MANY_REQUESTS,
      headers={"Retry-After": str(retry_after)},
      content={
        "detail": f"Slow down a little. Please wait {retry_after} seconds before sending another question."
      },
    )

  # Check non-personal FAQ cache first (skipped when query mentions personal schedule actions).
  lower_msg = payload.message.lower()
  personal_keywords = (
    "my slot",
    "my timetable",
    "timetable",
    "study slot",
    "add slot",
    "create slot",
    "schedule",
    "today",
    "tomorrow",
    "mon ",
    "tue ",
    "wed ",
    "thu ",
    "fri ",
    "sat ",
    "sun ",
    "monday",
    "tuesday",
    "wednesday",
    "thursday",
    "friday",
    "saturday",
    "sunday",
  )
  can_use_cache = not any(kw in lower_msg for kw in personal_keywords)

  if can_use_cache:
    cached_reply = await answer_cache.get(payload.message)
    if cached_reply is not None:
      await history_store.append_exchange(user.uid, payload.message, cached_reply)
      elapsed_ms = int((time.monotonic() - started) * 1000)
      logger.info("chat status=200 cache=hit latency_ms=%d", elapsed_ms)
      return ChatResponse(reply=cached_reply)

  history = await history_store.get_history(user.uid)

  try:
    reply, used_personal_or_mutating = await guide_service.generate_reply(
      message=payload.message,
      history=history,
      auth_header=authorization,
    )
  except RateLimitExceededError as exc:
    return JSONResponse(
      status_code=status.HTTP_429_TOO_MANY_REQUESTS,
      headers={"Retry-After": "10"},
      content={"detail": str(exc)},
    )
  except UpstreamTimeoutError as exc:
    raise HTTPException(
      status_code=status.HTTP_504_GATEWAY_TIMEOUT,
      detail=str(exc),
    ) from None
  except UpstreamServiceError as exc:
    raise HTTPException(
      status_code=status.HTTP_502_BAD_GATEWAY,
      detail=str(exc),
    ) from None

  await history_store.append_exchange(user.uid, payload.message, reply)
  if can_use_cache and not used_personal_or_mutating:
    await answer_cache.put(payload.message, reply)

  elapsed_ms = int((time.monotonic() - started) * 1000)
  logger.info("chat status=200 cache=miss latency_ms=%d", elapsed_ms)
  return ChatResponse(reply=reply)
