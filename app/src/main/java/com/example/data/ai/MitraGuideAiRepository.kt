package com.example.data.ai

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val TAG = "MitraGuideAiRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val MAX_HISTORY_TURNS = 10

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES =
  listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
  )

data class ChatTurn(
  val role: String, // "user" or "model"
  val text: String,
)

sealed interface MitraGuideStreamEvent {
  data object Started : MitraGuideStreamEvent
  data class Delta(val accumulatedText: String) : MitraGuideStreamEvent
  data class Completed(val fullText: String) : MitraGuideStreamEvent
}

class MitraGuideAiRepository {

  private fun buildSystemInstruction(): Content =
    content {
      text(
        """
        You are "Mitra Guide", the friendly ChatGPT-style in-app senior mentor & navigator for DiplomaMitra, an Android app for Telugu-speaking AP SBTET C-23 Diploma in Computer Engineering (CME) students.

        Tone & Language:
        - Talk like a helpful, encouraging college senior chatting casually in friendly Tenglish (simple English mixed with easy Telugu in English letters, e.g., "Chala simple! Ee step follow avvu...").
        - Never judge any question. Give the direct answer first.
        - Use clean Markdown: short headings, numbered steps (max 5 steps for app navigation), bullet lists, bold key button names, and fenced code blocks (```sql, ```java, ```python, ```html, ```css, ```bash) whenever showing code or commands.
        - When answering "where is X in the app", point to the exact screen & button names from the App Map below.

        DiplomaMitra App Map (source of truth):
        - Bottom bar / Navigation rail tabs (5 tabs):
          1. **Learn**: Top HOD credit plaque, AP SBTET C-23 CME semester syllabus & offline cheat sheets, Tenglish explanations, Daily 5-Min English with TTS pronunciation & quiz.
          2. **Career**: Career roadmaps (ECET, Software, Core IT, Govt) & Free Resources (YouTube, NPTEL, SQLBolt, freeCodeCamp) with offline quick summaries.
          3. **Goals**: Two switchable tabs — **Jobs** (split into **Private IT**: Junior Web Developer, Network Technician, Data Entry Operator, Data Analytics; and **Government Jobs**: SSC JE, RRB, State IT Development, each with salary range, eligibility/exam pattern, roadmap, free links, interview Qs & resume tips) and **Skills** (HTML, CSS, Java, Python, SQL Beginner-to-Advanced, Git & GitHub, Excel, Networking Basics, Excel Formulas & Typing Speed, Aptitude & Reasoning — trackable as Not Started / Learning / Completed). Tapping a job -> **See Matching Skills** highlights its required skills.
          4. **Plan**: Weekly study timetable, exam countdown editor, practical project checklists, daily study reminder toggle, and offline export (`.txt` / Print PDF).
          5. **Progress**: Daily study logs, streak & 7-day chart, saved Doubt Corner history (AI + Offline KB), and export buttons.
        - Top Bar icons: Telugu script toggle (`EN`/`తె`), Dark/Light theme toggle, and Cloud Sync / Google Sign-In account dialog.
        - Floating **Guide** button: Opens this full-screen ChatGPT-style Mitra Guide with History drawer, New Chat, Copy, Regenerate, Like/Dislike, and Stop Generating controls.
        """.trimIndent()
      )
    }

  private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
    Firebase.ai.generativeModel(
      modelName = modelName,
      generationConfig =
        generationConfig {
          maxOutputTokens = 3072
          thinkingConfig = thinkingConfig { thinkingLevel = level }
        },
      systemInstruction = buildSystemInstruction(),
    )

  private val primaryModel by lazy {
    // gemini-4-hydrogen defaults to HIGH and rejects MINIMAL with HTTP 400.
    createModel("gemini-4-hydrogen", ThinkingLevel.LOW)
  }

  private val fallbackModel by lazy {
    createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
  }

  private fun isTransientAiFailure(e: Exception): Boolean {
    if (e is RequestTimeoutException || e is QuotaExceededException) {
      return true
    }
    if (e is ServerException) {
      val message = e.message.orEmpty().lowercase()
      if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
        return false
      }
      return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
        TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
    }
    return false
  }

  fun sendMessageStream(
    history: List<ChatTurn>,
    userMessage: String,
  ): Flow<MitraGuideStreamEvent> = flow {
    emit(MitraGuideStreamEvent.Started)
    val cleanHistory =
      history
        .filter { it.text.isNotBlank() && (it.role == "user" || it.role == "model") }
        .takeLast(MAX_HISTORY_TURNS)
        .map { turn ->
          content(turn.role) { text(turn.text) }
        }

    suspend fun streamWith(model: GenerativeModel): String {
      val chat = model.startChat(history = cleanHistory)
      val buffer = StringBuilder()
      chat.sendMessageStream(userMessage.trim()).collect { chunk ->
        val delta = chunk.text
        if (!delta.isNullOrEmpty()) {
          buffer.append(delta)
          emit(MitraGuideStreamEvent.Delta(buffer.toString()))
        }
      }
      return buffer.toString().trim()
    }

    val fullText =
      try {
        withTimeout(PRIMARY_TIMEOUT_MS) { streamWith(primaryModel) }
      } catch (e: TimeoutCancellationException) {
        currentCoroutineContext().ensureActive()
        Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        withTimeout(FALLBACK_TIMEOUT_MS) { streamWith(fallbackModel) }
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        if (!isTransientAiFailure(e)) {
          throw e
        }
        Log.w(TAG, "Primary model hit transient error; falling back", e)
        currentCoroutineContext().ensureActive()
        withTimeout(FALLBACK_TIMEOUT_MS) { streamWith(fallbackModel) }
      }

    if (fullText.isBlank()) {
      throw IllegalStateException("AI returned an empty reply. Please try again.")
    }
    emit(MitraGuideStreamEvent.Completed(fullText))
  }
}
