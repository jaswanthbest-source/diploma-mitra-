from __future__ import annotations

import asyncio
from collections import defaultdict
from typing import Literal
from uuid import uuid4

from fastapi import APIRouter, Depends, HTTPException, Query, status
from pydantic import BaseModel, Field

from app.auth import AuthenticatedUser, verify_firebase_token

router = APIRouter(prefix="/api/v1", tags=["planner-and-curriculum"])

VALID_SEMESTERS = ("All", "Sem 3", "Sem 4", "Sem 5", "Sem 6")
VALID_DAYS = ("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
VALID_FOCUS = ("College", "Skill", "Exam Prep")

C23_CURRICULUM = [
  {"code": "CM-301", "title": "Engineering Mathematics - II", "semester": "Sem 3", "category": "Theory", "key_units": "Integrals, Differential Equations, Laplace Transforms"},
  {"code": "CM-302", "title": "Digital Electronics", "semester": "Sem 3", "category": "Theory", "key_units": "Boolean Algebra, K-Maps, Flip-Flops, Counters"},
  {"code": "CM-303", "title": "Operating Systems", "semester": "Sem 3", "category": "Theory", "key_units": "Process States, CPU Scheduling, Deadlocks, Paging"},
  {"code": "CM-304", "title": "Data Structures Through C", "semester": "Sem 3", "category": "Theory", "key_units": "Pointers, Linked Lists, Stacks, Queues, BST"},
  {"code": "CM-305", "title": "Database Management Systems (DBMS)", "semester": "Sem 3", "category": "Theory", "key_units": "ER Model, SQL Joins, Normalization 1NF-3NF, ACID"},
  {"code": "CM-401", "title": "Software Engineering", "semester": "Sem 4", "category": "Theory", "key_units": "SDLC Models, SRS, DFD, Black/White Box Testing"},
  {"code": "CM-402", "title": "Web Technologies", "semester": "Sem 4", "category": "Theory", "key_units": "HTML5, CSS Flexbox, JavaScript DOM, PHP Basics"},
  {"code": "CM-403", "title": "Computer Organization and Microprocessors", "semester": "Sem 4", "category": "Theory", "key_units": "8086 Architecture, Addressing Modes, Cache Memory"},
  {"code": "CM-404", "title": "OOP Through Java", "semester": "Sem 4", "category": "Theory", "key_units": "Classes, Inheritance, Interfaces, Exception Handling"},
  {"code": "CM-405", "title": "Computer Networks and Cyber Security", "semester": "Sem 4", "category": "Theory", "key_units": "OSI 7 Layers, TCP/IP, IPv4 Subnetting, Cryptography"},
  {"code": "CM-501", "title": "Industrial Management & Entrepreneurship", "semester": "Sem 5", "category": "Theory", "key_units": "Management Principles, EOQ, TQM, Startups"},
  {"code": "CM-502", "title": "Big Data & Cloud Computing", "semester": "Sem 5", "category": "Theory", "key_units": "Big Data 5Vs, Hadoop HDFS, IaaS/PaaS/SaaS"},
  {"code": "CM-503", "title": "Android Programming", "semester": "Sem 5", "category": "Theory", "key_units": "Activity Lifecycle, Intents, Compose/Layouts, Room"},
  {"code": "CM-504", "title": "Internet of Things (IoT)", "semester": "Sem 5", "category": "Theory", "key_units": "Sensors, Arduino vs Raspberry Pi, MQTT, CoAP"},
  {"code": "CM-505", "title": "Python Programming", "semester": "Sem 5", "category": "Theory", "key_units": "Lists, Tuples, Dicts, File Handling, OOP"},
  {"code": "CM-601", "title": "Industrial Training (6 Months)", "semester": "Sem 6", "category": "Industrial Training", "key_units": "6-Month Internship, Logbook, Seminar & Viva"},
]

_planner_lock = asyncio.Lock()
_planner_slots_by_user: dict[str, list[dict]] = defaultdict(list)


class StudySlotCreate(BaseModel):
  day_of_week: Literal["Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"]
  time_slot: str = Field(min_length=3, max_length=40)
  subject_or_skill: str = Field(min_length=2, max_length=80)
  focus_type: Literal["College", "Skill", "Exam Prep"] = "College"


class StudySlotUpdate(BaseModel):
  day_of_week: Literal["Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"] | None = None
  time_slot: str | None = Field(default=None, min_length=3, max_length=40)
  subject_or_skill: str | None = Field(default=None, min_length=2, max_length=80)
  focus_type: Literal["College", "Skill", "Exam Prep"] | None = None
  completed: bool | None = None


@router.get("/curriculum/search")
async def search_curriculum(
  semester: str = Query(default="All", pattern=r"^(All|Sem [3-6])$"),
  keyword: str = Query(default="", max_length=60),
  user: AuthenticatedUser = Depends(verify_firebase_token),
) -> dict:
  _ = user.uid  # Auth verified via dependency
  clean_kw = keyword.strip().lower()
  results = [
    item
    for item in C23_CURRICULUM
    if (semester == "All" or item["semester"] == semester)
    and (
      not clean_kw
      or clean_kw in item["code"].lower()
      or clean_kw in item["title"].lower()
      or clean_kw in item["key_units"].lower()
    )
  ]
  return {"count": len(results), "subjects": results[:8]}


@router.get("/planner/slots")
async def list_study_slots(
  day_of_week: str = Query(default="All", pattern=r"^(All|Mon|Tue|Wed|Thu|Fri|Sat|Sun)$"),
  user: AuthenticatedUser = Depends(verify_firebase_token),
) -> dict:
  async with _planner_lock:
    items = list(_planner_slots_by_user[user.uid])
  if day_of_week != "All":
    items = [s for s in items if s["day_of_week"] == day_of_week]
  return {"count": len(items), "slots": items}


@router.post("/planner/slots", status_code=201)
async def create_study_slot(
  payload: StudySlotCreate,
  user: AuthenticatedUser = Depends(verify_firebase_token),
) -> dict:
  slot = {
    "id": uuid4().hex[:12],
    "day_of_week": payload.day_of_week,
    "time_slot": payload.time_slot.strip(),
    "subject_or_skill": payload.subject_or_skill.strip(),
    "focus_type": payload.focus_type,
    "completed": False,
  }
  async with _planner_lock:
    user_list = _planner_slots_by_user[user.uid]
    if len(user_list) >= 50:
      user_list.pop(0)
    user_list.append(slot)
  return {"status": "created", "slot": slot}


@router.patch("/planner/slots/{slot_id}")
async def update_study_slot(
  slot_id: str,
  payload: StudySlotUpdate,
  user: AuthenticatedUser = Depends(verify_firebase_token),
) -> dict:
  async with _planner_lock:
    user_list = _planner_slots_by_user[user.uid]
    target = next((s for s in user_list if s["id"] == slot_id), None)
    if target is None:
      raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="Study slot not found.")
    if payload.day_of_week is not None:
      target["day_of_week"] = payload.day_of_week
    if payload.time_slot is not None:
      target["time_slot"] = payload.time_slot.strip()
    if payload.subject_or_skill is not None:
      target["subject_or_skill"] = payload.subject_or_skill.strip()
    if payload.focus_type is not None:
      target["focus_type"] = payload.focus_type
    if payload.completed is not None:
      target["completed"] = payload.completed
    updated = dict(target)
  return {"status": "updated", "slot": updated}


@router.delete("/planner/slots/{slot_id}")
async def delete_study_slot(
  slot_id: str,
  user: AuthenticatedUser = Depends(verify_firebase_token),
) -> dict:
  async with _planner_lock:
    user_list = _planner_slots_by_user[user.uid]
    idx = next((i for i, s in enumerate(user_list) if s["id"] == slot_id), None)
    if idx is None:
      raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="Study slot not found.")
    user_list.pop(idx)
  return {"status": "deleted", "id": slot_id}
