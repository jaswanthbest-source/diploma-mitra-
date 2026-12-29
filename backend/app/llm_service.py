from __future__ import annotations

import asyncio
import logging
from typing import Any

from google import genai
from google.genai import errors as genai_errors
from google.genai import types

from app.cache import ChatTurn
from app.config import get_settings, load_system_prompt
from app.tools import RestToolExecutor

logger = logging.getLogger("mitra_bot.llm")


class RateLimitExceededError(Exception):
  pass


class UpstreamTimeoutError(Exception):
  pass


class UpstreamServiceError(Exception):
  pass


def _build_tool_declarations() -> list[types.Tool]:
  search_decl = types.FunctionDeclaration(
    name="search_c23_curriculum",
    description="Search AP SBTET C-23 Computer Engineering subjects by semester or topic keyword.",
    parameters=types.Schema(
      type=types.Type.OBJECT,
      properties={
        "semester": types.Schema(
          type=types.Type.STRING,
          enum=["All", "Sem 3", "Sem 4", "Sem 5", "Sem 6"],
          description="Semester filter.",
        ),
        "keyword": types.Schema(
          type=types.Type.STRING,
          description="Optional subject code or topic keyword such as DBMS, Java, 8086, Android.",
        ),
      },
    ),
  )

  get_slots_decl = types.FunctionDeclaration(
    name="get_study_slots",
    description="Fetch the signed-in student's study timetable slots from the server planner.",
    parameters=types.Schema(
      type=types.Type.OBJECT,
      properties={
        "day_of_week": types.Schema(
          type=types.Type.STRING,
          enum=["All", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"],
        ),
      },
    ),
  )

  create_slot_decl = types.FunctionDeclaration(
    name="create_study_slot",
    description="Add a new study session slot to the student's server timetable.",
    parameters=types.Schema(
      type=types.Type.OBJECT,
      required=["day_of_week", "time_slot", "subject_or_skill"],
      properties={
        "day_of_week": types.Schema(
          type=types.Type.STRING,
          enum=["Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"],
        ),
        "time_slot": types.Schema(
          type=types.Type.STRING,
          description="Time window such as 07:00 PM - 08:00 PM.",
        ),
        "subject_or_skill": types.Schema(
          type=types.Type.STRING,
          description="Subject or topic to study.",
        ),
        "focus_type": types.Schema(
          type=types.Type.STRING,
          enum=["College", "Skill", "Exam Prep"],
        ),
      },
    ),
  )

  return [types.Tool(function_declarations=[search_decl, get_slots_decl, create_slot_decl])]


class GeminiGuideService:
  def __init__(self, tool_executor: RestToolExecutor) -> None:
    self._tool_executor = tool_executor
    self._tools = _build_tool_declarations()
    self._client: genai.Client | None = None

  def _get_client(self) -> genai.Client:
    settings = get_settings()
    if not settings.gemini_api_key:
      raise UpstreamServiceError("GEMINI_API_KEY is not configured on the server.")
    if self._client is None:
      self._client = genai.Client(api_key=settings.gemini_api_key)
    return self._client

  async def generate_reply(
    self,
    message: str,
    history: list[ChatTurn],
    auth_header: str,
  ) -> tuple[str, bool]:
    """Returns (reply_text, used_mutating_or_user_specific_tool)."""
    settings = get_settings()
    system_prompt = load_system_prompt()
    client = self._get_client()

    contents: list[types.Content] = []
    for turn in history[-settings.max_history_messages :]:
      contents.append(
        types.Content(
          role=turn.role,
          parts=[types.Part.from_text(text=turn.text)],
        )
      )
    contents.append(types.Content(role="user", parts=[types.Part.from_text(text=message)]))

    config = types.GenerateContentConfig(
      system_instruction=system_prompt,
      tools=self._tools,
      temperature=0.35,
      max_output_tokens=300,
    )

    used_personal_or_mutating_tool = False

    async def _run_loop() -> str:
      nonlocal used_personal_or_mutating_tool
      for _ in range(3):
        response = await client.aio.models.generate_content(
          model=settings.gemini_model,
          contents=contents,
          config=config,
        )
        function_calls = getattr(response, "function_calls", None) or []
        if not function_calls:
          text = (response.text or "").strip()
          if not text:
            raise UpstreamServiceError("Empty reply returned from Gemini.")
          return text

        model_parts = (
          response.candidates[0].content.parts
          if response.candidates and response.candidates[0].content
          else []
        )
        if model_parts:
          contents.append(types.Content(role="model", parts=list(model_parts)))

        tool_response_parts: list[types.Part] = []
        for call in function_calls:
          call_name = call.name or ""
          call_args: dict[str, Any] = dict(call.args or {})
          if call_name in ("get_study_slots", "create_study_slot"):
            used_personal_or_mutating_tool = True
          result_dict, mutating = await self._tool_executor.execute(
            tool_name=call_name,
            raw_args=call_args,
            auth_header=auth_header,
          )
          if mutating:
            used_personal_or_mutating_tool = True
          tool_response_parts.append(
            types.Part.from_function_response(
              name=call_name,
              response=result_dict,
            )
          )
        contents.append(types.Content(role="user", parts=tool_response_parts))

      return "Tap Plan > Add Slot or Learn > AP SBTET C-23 CME Syllabus to view those details."

    try:
      reply_text = await asyncio.wait_for(_run_loop(), timeout=settings.llm_timeout_seconds)
      return reply_text, used_personal_or_mutating_tool
    except TimeoutError:
      logger.warning("Gemini generation timed out after %.1fs", settings.llm_timeout_seconds)
      raise UpstreamTimeoutError("Mitra Guide took too long to answer. Please try again.") from None
    except genai_errors.APIError as exc:
      code = getattr(exc, "code", None)
      logger.warning("Gemini API error status=%s", code)
      if code == 429:
        raise RateLimitExceededError(
          "Too many students are asking right now. Please wait a few seconds and try again."
        ) from None
      raise UpstreamServiceError("Mitra Guide could not connect right now. Please retry.") from None
    except (RateLimitExceededError, UpstreamTimeoutError, UpstreamServiceError):
      raise
    except Exception as exc:
      logger.warning("Unexpected Gemini failure type=%s", type(exc).__name__)
      raise UpstreamServiceError("Something went wrong on our server. Please tap Retry.") from None
