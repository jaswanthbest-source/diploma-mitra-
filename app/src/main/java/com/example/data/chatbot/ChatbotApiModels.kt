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
