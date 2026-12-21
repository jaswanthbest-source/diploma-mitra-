from __future__ import annotations

import logging
from typing import Any, Literal

import httpx
from fastapi import FastAPI
from pydantic import BaseModel, Field, ValidationError

from app.config import get_settings

logger = logging.getLogger("mitra_bot.tools")


class SearchCurriculumArgs(BaseModel):
  semester: Literal["All", "Sem 3", "Sem 4", "Sem 5", "Sem 6"] = "All"
  keyword: str = Field(default="", max_length=60)


class GetStudySlotsArgs(BaseModel):
  day_of_week: Literal["All", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"] = "All"


class CreateStudySlotArgs(BaseModel):
  day_of_week: Literal["Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"]
  time_slot: str = Field(min_length=3, max_length=40)
  subject_or_skill: str = Field(min_length=2, max_length=80)
  focus_type: Literal["College", "Skill", "Exam Prep"] = "College"


class RestToolExecutor:
  """Wraps backend REST endpoints with strict Pydantic validation, timeouts, and error handling."""

  def __init__(self, fastapi_app: FastAPI) -> None:
    self._app = fastapi_app

  def _build_client(self, auth_header: str) -> httpx.AsyncClient:
    settings = get_settings()
    timeout = httpx.Timeout(settings.tool_timeout_seconds)
    headers = {"Authorization": auth_header}
    if settings.internal_rest_base_url == "asgi://local":
      transport = httpx.ASGITransport(app=self._app)
      return httpx.AsyncClient(
        transport=transport,
        base_url="http://diplomamitra.internal",
        timeout=timeout,
        headers=headers,
      )
    return httpx.AsyncClient(
      base_url=settings.internal_rest_base_url.rstrip("/"),
      timeout=timeout,
      headers=headers,
    )

  async def execute(
    self,
    tool_name: str,
    raw_args: dict[str, Any],
    auth_header: str,
  ) -> tuple[dict[str, Any], bool]:
    """Returns (tool_result_dict, is_mutating_call)."""
    try:
      async with self._build_client(auth_header) as client:
        if tool_name == "search_c23_curriculum":
          args = SearchCurriculumArgs(**raw_args)
          resp = await client.get(
            "/api/v1/curriculum/search",
            params={"semester": args.semester, "keyword": args.keyword},
          )
          resp.raise_for_status()
          return resp.json(), False

        if tool_name == "get_study_slots":
          args = GetStudySlotsArgs(**raw_args)
          resp = await client.get(
            "/api/v1/planner/slots",
            params={"day_of_week": args.day_of_week},
          )
          resp.raise_for_status()
          return resp.json(), False

        if tool_name == "create_study_slot":
          args = CreateStudySlotArgs(**raw_args)
          resp = await client.post(
            "/api/v1/planner/slots",
            json=args.model_dump(),
          )
          resp.raise_for_status()
          return resp.json(), True

        return {"error": f"Unknown tool: {tool_name}"}, False

    except ValidationError as exc:
      logger.info("Tool argument validation rejected for %s", tool_name)
      return {"error": "Invalid parameters supplied for tool.", "details": exc.errors()}, False
    except httpx.TimeoutException:
      logger.warning("Tool HTTP timeout on %s", tool_name)
      return {"error": "The study service took too long to respond."}, False
    except httpx.HTTPStatusError as exc:
      logger.warning("Tool HTTP error %s on %s", exc.response.status_code, tool_name)
      return {"error": f"Service returned HTTP {exc.response.status_code}."}, False
    except httpx.RequestError as exc:
      logger.warning("Tool network error on %s: %s", tool_name, type(exc).__name__)
      return {"error": "Could not reach the study service right now."}, False
