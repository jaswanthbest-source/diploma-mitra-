from __future__ import annotations

import asyncio
import time
from collections import OrderedDict, defaultdict, deque
from dataclasses import dataclass


@dataclass(frozen=True)
class ChatTurn:
  role: str  # "user" or "model"
  text: str


class ConversationHistoryStore:
  """Caps conversation history per user to at most max_messages entries."""

  def __init__(self, max_messages: int = 10) -> None:
    self._max_messages = max_messages
    self._histories: dict[str, deque[ChatTurn]] = defaultdict(
      lambda: deque(maxlen=self._max_messages)
    )
    self._lock = asyncio.Lock()

  async def get_history(self, user_id: str) -> list[ChatTurn]:
    async with self._lock:
      return list(self._histories[user_id])

  async def append_exchange(self, user_id: str, user_text: str, model_text: str) -> None:
    async with self._lock:
      q = self._histories[user_id]
      q.append(ChatTurn(role="user", text=user_text))
      q.append(ChatTurn(role="model", text=model_text))

  async def clear_all(self) -> None:
    async with self._lock:
      self._histories.clear()


class CommonAnswerCache:
  """TTL + LRU cache for frequent general guidance answers (non-personal, non-mutating)."""

  def __init__(self, max_items: int = 256, ttl_seconds: int = 600) -> None:
    self._max_items = max_items
    self._ttl_seconds = ttl_seconds
    self._store: OrderedDict[str, tuple[float, str]] = OrderedDict()
    self._lock = asyncio.Lock()

  @staticmethod
  def normalize_question(message: str) -> str:
    return " ".join(message.strip().lower().split())

  async def get(self, message: str) -> str | None:
    key = self.normalize_question(message)
    if not key or len(key) > 160:
      return None
    now = time.monotonic()
    async with self._lock:
      entry = self._store.get(key)
      if entry is None:
        return None
      expires_at, reply = entry
      if now >= expires_at:
        self._store.pop(key, None)
        return None
      self._store.move_to_end(key)
      return reply

  async def put(self, message: str, reply: str) -> None:
    key = self.normalize_question(message)
    if not key or len(key) > 160 or not reply.strip():
      return
    expires_at = time.monotonic() + self._ttl_seconds
    async with self._lock:
      self._store[key] = (expires_at, reply)
      self._store.move_to_end(key)
      while len(self._store) > self._max_items:
        self._store.popitem(last=False)

  async def clear(self) -> None:
    async with self._lock:
      self._store.clear()
