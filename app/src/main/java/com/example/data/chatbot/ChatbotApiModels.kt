package com.example.data.chatbot

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class ChatRequest(
  @param:Json(name = "user_id") val userId: String,
  @param:Json(name = "message") val message: String,
)

@JsonClass(generateAdapter = true)
data class ChatResponse(
  @param:Json(name = "reply") val reply: String,
)

@JsonClass(generateAdapter = true)
data class ChatErrorResponse(
  @param:Json(name = "detail") val detail: String? = null,
)

@JsonClass(generateAdapter = true)
data class HealthResponse(
  @param:Json(name = "status") val status: String,
)

@JsonClass(generateAdapter = true)
data class CurriculumSubjectDto(
  @param:Json(name = "code") val code: String,
  @param:Json(name = "title") val title: String,
  @param:Json(name = "semester") val semester: String,
  @param:Json(name = "category") val category: String,
  @param:Json(name = "key_units") val keyUnits: String,
)

@JsonClass(generateAdapter = true)
data class CurriculumSearchResponse(
  @param:Json(name = "count") val count: Int,
  @param:Json(name = "subjects") val subjects: List<CurriculumSubjectDto>,
)

@JsonClass(generateAdapter = true)
data class StudySlotDto(
  @param:Json(name = "id") val id: String,
  @param:Json(name = "day_of_week") val dayOfWeek: String,
  @param:Json(name = "time_slot") val timeSlot: String,
  @param:Json(name = "subject_or_skill") val subjectOrSkill: String,
  @param:Json(name = "focus_type") val focusType: String,
  @param:Json(name = "completed") val completed: Boolean = false,
)

@JsonClass(generateAdapter = true)
data class StudySlotListResponse(
  @param:Json(name = "count") val count: Int,
  @param:Json(name = "slots") val slots: List<StudySlotDto>,
)

@JsonClass(generateAdapter = true)
data class StudySlotCreateRequest(
  @param:Json(name = "day_of_week") val dayOfWeek: String,
  @param:Json(name = "time_slot") val timeSlot: String,
  @param:Json(name = "subject_or_skill") val subjectOrSkill: String,
  @param:Json(name = "focus_type") val focusType: String = "College",
)

@JsonClass(generateAdapter = true)
data class StudySlotUpdateRequest(
  @param:Json(name = "day_of_week") val dayOfWeek: String? = null,
  @param:Json(name = "time_slot") val timeSlot: String? = null,
  @param:Json(name = "subject_or_skill") val subjectOrSkill: String? = null,
  @param:Json(name = "focus_type") val focusType: String? = null,
  @param:Json(name = "completed") val completed: Boolean? = null,
)

@JsonClass(generateAdapter = true)
data class StudySlotMutationResponse(
  @param:Json(name = "status") val status: String,
  @param:Json(name = "slot") val slot: StudySlotDto,
)

@JsonClass(generateAdapter = true)
data class StudySlotDeleteResponse(
  @param:Json(name = "status") val status: String,
  @param:Json(name = "id") val id: String,
)
