from __future__ import annotations

import asyncio
import time
from collections import defaultdict, deque


class PerUserRateLimiter:
  """In-memory sliding-window rate limiter keyed by verified user_id."""

  def __init__(self, max_requests: int, window_seconds: int) -> None:
    self._max_requests = max_requests
    self._window_seconds = window_seconds
    self._hits: dict[str, deque[float]] = defaultdict(deque)
    self._lock = asyncio.Lock()

  async def check_and_record(self, user_key: str) -> tuple[bool, int]:
    now = time.monotonic()
    cutoff = now - self._window_seconds
    async with self._lock:
      bucket = self._hits[user_key]
      while bucket and bucket[0] <= cutoff:
        bucket.popleft()
      if len(bucket) >= self._max_requests:
        retry_after = max(1, int(self._window_seconds - (now - bucket[0])) + 1)
        return False, retry_after
      bucket.append(now)
      return True, 0

  async def clear(self) -> None:
    async with self._lock:
      self._hits.clear()
