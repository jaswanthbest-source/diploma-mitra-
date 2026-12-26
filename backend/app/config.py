from __future__ import annotations

import os
from dataclasses import dataclass
from functools import lru_cache
from pathlib import Path

from dotenv import load_dotenv

BASE_DIR = Path(__file__).resolve().parent.parent
PROMPTS_DIR = (BASE_DIR / "prompts").resolve()
load_dotenv(BASE_DIR / ".env")


@dataclass(frozen=True)
class Settings:
  gemini_api_key: str
  gemini_model: str
  firebase_project_id: str
  system_prompt_path: Path
  rate_limit_max_requests: int
  rate_limit_window_seconds: int
  max_history_messages: int
  cache_ttl_seconds: int
  cache_max_items: int
  llm_timeout_seconds: float
  tool_timeout_seconds: float
  internal_rest_base_url: str
  allowed_origins: tuple[str, ...]


@lru_cache(maxsize=1)
def get_settings() -> Settings:
  raw_prompt = os.getenv("SYSTEM_PROMPT_FILE", "system_prompt.md").strip()
  resolved_prompt = (PROMPTS_DIR / raw_prompt).resolve()
  if not str(resolved_prompt).startswith(str(PROMPTS_DIR) + os.sep):
    raise ValueError("SYSTEM_PROMPT_FILE must reside inside prompts/")

  raw_origins = os.getenv("ALLOWED_ORIGINS", "").strip()
  origins = tuple(o.strip() for o in raw_origins.split(",") if o.strip())

  return Settings(
    gemini_api_key=os.getenv("GEMINI_API_KEY", "").strip(),
    gemini_model=os.getenv("GEMINI_MODEL", "gemini-2.5-flash").strip(),
    firebase_project_id=os.getenv("FIREBASE_PROJECT_ID", "gen-lang-client-0985077638").strip(),
    system_prompt_path=resolved_prompt,
    rate_limit_max_requests=max(1, int(os.getenv("RATE_LIMIT_MAX_REQUESTS", "12"))),
    rate_limit_window_seconds=max(1, int(os.getenv("RATE_LIMIT_WINDOW_SECONDS", "60"))),
    max_history_messages=min(10, max(2, int(os.getenv("MAX_HISTORY_MESSAGES", "10")))),
    cache_ttl_seconds=max(30, int(os.getenv("CACHE_TTL_SECONDS", "600"))),
    cache_max_items=max(32, int(os.getenv("CACHE_MAX_ITEMS", "256"))),
    llm_timeout_seconds=max(3.0, float(os.getenv("LLM_TIMEOUT_SECONDS", "20.0"))),
    tool_timeout_seconds=max(1.0, float(os.getenv("TOOL_TIMEOUT_SECONDS", "5.0"))),
    internal_rest_base_url=os.getenv("INTERNAL_REST_BASE_URL", "asgi://local").strip(),
    allowed_origins=origins,
  )


@lru_cache(maxsize=1)
def load_system_prompt() -> str:
  settings = get_settings()
  if not settings.system_prompt_path.is_file():
    raise FileNotFoundError(f"System prompt file not found: {settings.system_prompt_path.name}")
  content = settings.system_prompt_path.read_text(encoding="utf-8").strip()
  if not content:
    raise ValueError("System prompt file is empty")
  return content
