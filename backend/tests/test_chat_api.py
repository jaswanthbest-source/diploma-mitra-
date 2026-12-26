from __future__ import annotations

import pytest
from fastapi.testclient import TestClient

from app.auth import AuthenticatedUser, verify_firebase_token
from app.llm_service import RateLimitExceededError, UpstreamTimeoutError
from app.main import answer_cache, app, get_llm_service, history_store, rate_limiter
from app.tools import RestToolExecutor


class FakeGuideService:
  def __init__(self, reply: str = "Tap **Plan** > **Add Slot**.", error: Exception | None = None) -> None:
    self.reply = reply
    self.error = error
    self.calls = 0

  async def generate_reply(self, message: str, history, auth_header: str):
    self.calls += 1
    if self.error is not None:
      raise self.error
    return self.reply, False


@pytest.fixture(autouse=True)
def reset_state():
  import asyncio

  asyncio.run(rate_limiter.clear())
  asyncio.run(history_store.clear_all())
  asyncio.run(answer_cache.clear())
  app.dependency_overrides.clear()
  yield
  app.dependency_overrides.clear()


def test_chat_requires_auth_header():
  client = TestClient(app)
  resp = client.post("/chat", json={"user_id": "u1", "message": "Where is C-23?"})
  assert resp.status_code == 401


def test_chat_rejects_mismatched_user_id():
  app.dependency_overrides[verify_firebase_token] = lambda: AuthenticatedUser(uid="user-a")
  app.dependency_overrides[get_llm_service] = lambda: FakeGuideService()
  client = TestClient(app)
  resp = client.post(
    "/chat",
    headers={"Authorization": "Bearer fake-token"},
    json={"user_id": "user-b", "message": "Hello"},
  )
  assert resp.status_code == 403


def test_chat_returns_reply_and_caches_common_question():
  fake = FakeGuideService(reply="Tap **Learn** > **AP SBTET C-23 CME Syllabus**.")
  app.dependency_overrides[verify_firebase_token] = lambda: AuthenticatedUser(uid="user-1")
  app.dependency_overrides[get_llm_service] = lambda: fake
  client = TestClient(app)

  first = client.post(
    "/chat",
    headers={"Authorization": "Bearer tok"},
    json={"user_id": "user-1", "message": "Where is C-23 syllabus?"},
  )
  assert first.status_code == 200
  assert "Learn" in first.json()["reply"]
  assert fake.calls == 1

  # Second identical common question hits the cache without calling Gemini again.
  second = client.post(
    "/chat",
    headers={"Authorization": "Bearer tok"},
    json={"user_id": "user-1", "message": "  where is c-23 syllabus? "},
  )
  assert second.status_code == 200
  assert fake.calls == 1


def test_chat_caps_history_at_10_messages():
  import asyncio

  async def _seed():
    for i in range(8):
      await history_store.append_exchange("cap-user", f"q{i}", f"a{i}")
    return await history_store.get_history("cap-user")

  hist = asyncio.run(_seed())
  assert len(hist) == 10
  assert hist[0].text == "q3"


def test_chat_handles_429_and_timeout_gracefully():
  app.dependency_overrides[verify_firebase_token] = lambda: AuthenticatedUser(uid="user-2")
  app.dependency_overrides[get_llm_service] = lambda: FakeGuideService(
    error=RateLimitExceededError("Too many requests right now.")
  )
  client = TestClient(app)
  r429 = client.post(
    "/chat",
    headers={"Authorization": "Bearer tok"},
    json={"user_id": "user-2", "message": "Help me"},
  )
  assert r429.status_code == 429

  app.dependency_overrides[get_llm_service] = lambda: FakeGuideService(
    error=UpstreamTimeoutError("Timed out")
  )
  r504 = client.post(
    "/chat",
    headers={"Authorization": "Bearer tok"},
    json={"user_id": "user-2", "message": "Another question"},
  )
  assert r504.status_code == 504


def test_rest_tool_executor_validates_and_calls_endpoints():
  import asyncio

  app.dependency_overrides[verify_firebase_token] = lambda: AuthenticatedUser(uid="user-tool")
  executor = RestToolExecutor(app)

  async def _run():
    bad, _ = await executor.execute(
      "create_study_slot",
      {"day_of_week": "Funday", "time_slot": "7pm", "subject_or_skill": "Java"},
      "Bearer tok",
    )
    assert "error" in bad

    created, mutating = await executor.execute(
      "create_study_slot",
      {"day_of_week": "Mon", "time_slot": "07:00 PM - 08:00 PM", "subject_or_skill": "DBMS", "focus_type": "College"},
      "Bearer tok",
    )
    assert mutating is True
    assert created["status"] == "created"

    listed, mutating_list = await executor.execute(
      "get_study_slots",
      {"day_of_week": "Mon"},
      "Bearer tok",
    )
    assert mutating_list is False
    assert listed["count"] >= 1

    c23, _ = await executor.execute(
      "search_c23_curriculum",
      {"semester": "Sem 3", "keyword": "DBMS"},
      "Bearer tok",
    )
    assert c23["count"] == 1

  asyncio.run(_run())


def test_health_and_planner_slot_crud():
  app.dependency_overrides[verify_firebase_token] = lambda: AuthenticatedUser(uid="user-crud")
  client = TestClient(app)

  health = client.get("/health")
  assert health.status_code == 200
  assert health.json() == {"status": "ok"}

  created = client.post(
    "/api/v1/planner/slots",
    headers={"Authorization": "Bearer tok"},
    json={
      "day_of_week": "Wed",
      "time_slot": "06:00 PM - 07:00 PM",
      "subject_or_skill": "Python Basics",
      "focus_type": "Skill",
    },
  )
  assert created.status_code == 201
  slot_id = created.json()["slot"]["id"]
  assert created.json()["slot"]["completed"] is False

  updated = client.patch(
    f"/api/v1/planner/slots/{slot_id}",
    headers={"Authorization": "Bearer tok"},
    json={"completed": True},
  )
  assert updated.status_code == 200
  assert updated.json()["slot"]["completed"] is True

  deleted = client.delete(
    f"/api/v1/planner/slots/{slot_id}",
    headers={"Authorization": "Bearer tok"},
  )
  assert deleted.status_code == 200
  assert deleted.json()["status"] == "deleted"

  missing = client.delete(
    f"/api/v1/planner/slots/{slot_id}",
    headers={"Authorization": "Bearer tok"},
  )
  assert missing.status_code == 404
