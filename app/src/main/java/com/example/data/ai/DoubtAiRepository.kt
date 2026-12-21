package com.example.data.ai

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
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

private const val TAG = "DoubtAiRepository"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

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

sealed interface DoubtStreamEvent {
  data object Loading : DoubtStreamEvent

  data class Chunk(val partialText: String) : DoubtStreamEvent

  data class Completed(val fullText: String) : DoubtStreamEvent
}

class DoubtAiRepository {

  private fun createModel(
    modelName: String,
    level: ThinkingLevel,
    useTeluguScript: Boolean,
  ): GenerativeModel {
    val languageInstruction =
      if (useTeluguScript) {
        "Explain concepts in simple English mixed with clear Telugu Unicode script (తెలుగు) so a Telugu-medium diploma student understands comfortably."
      } else {
        "Explain concepts in simple English mixed with friendly Tenglish (Telugu written in English letters, e.g. 'Chala simple! Mee phone ki...') so a Telugu-speaking diploma student understands without English fear."
      }

    val sysPrompt =
      content {
        text(
          """
          You are DiplomaMitra, a warm, encouraging, non-judgmental study mentor for AP SBTET C-23 Diploma in Computer Engineering (CME) students.
          Rules:
          1. Never make fun of any question. Start encouragingly in 1 short sentence.
          2. $languageInstruction
          3. Include:
             - Direct simple explanation (3-5 short lines)
             - 1 relatable real-life Indian/college analogy
             - If the question involves C, Java, Python, SQL, Android, OS, or Networking, give a tiny 3-6 line practical example or command.
          4. Keep answers focused, accurate for AP SBTET C-23 / ECET exams, and easy to read on a mobile screen.
          """.trimIndent()
        )
      }

    return Firebase.ai.generativeModel(
      modelName = modelName,
      generationConfig =
        generationConfig {
          maxOutputTokens = 2048
          thinkingConfig = thinkingConfig { thinkingLevel = level }
        },
      systemInstruction = sysPrompt,
    )
  }

  private val primaryTenglishModel by lazy {
    createModel("gemini-4-hydrogen", ThinkingLevel.LOW, useTeluguScript = false)
  }

  private val fallbackTenglishModel by lazy {
    createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, useTeluguScript = false)
  }

  private val primaryTeluguModel by lazy {
    createModel("gemini-4-hydrogen", ThinkingLevel.LOW, useTeluguScript = true)
  }

  private val fallbackTeluguModel by lazy {
    createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, useTeluguScript = true)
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

  fun askDoubtStream(question: String, useTeluguScript: Boolean): Flow<DoubtStreamEvent> = flow {
    emit(DoubtStreamEvent.Loading)
    val primary = if (useTeluguScript) primaryTeluguModel else primaryTenglishModel
    val fallback = if (useTeluguScript) fallbackTeluguModel else fallbackTenglishModel

    val prompt =
      "Student Question: ${question.trim()}\n" +
        "Answer clearly for a Polytechnic Computer Engineering (CME) student."

    suspend fun streamFrom(model: GenerativeModel): String {
      val buffer = StringBuilder()
      model.generateContentStream(prompt).collect { chunk ->
        val delta = chunk.text
        if (!delta.isNullOrEmpty()) {
          buffer.append(delta)
          emit(DoubtStreamEvent.Chunk(buffer.toString()))
        }
      }
      return buffer.toString().trim()
    }

    val fullText =
      try {
        withTimeout(PRIMARY_TIMEOUT_MS) { streamFrom(primary) }
      } catch (e: TimeoutCancellationException) {
        currentCoroutineContext().ensureActive()
        Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        withTimeout(FALLBACK_TIMEOUT_MS) { streamFrom(fallback) }
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        if (!isTransientAiFailure(e)) {
          throw e
        }
        Log.w(TAG, "Primary model hit transient failure; falling back", e)
        currentCoroutineContext().ensureActive()
        withTimeout(FALLBACK_TIMEOUT_MS) { streamFrom(fallback) }
      }

    if (fullText.isBlank()) {
      throw IllegalStateException("AI returned an empty response. Please try asking again.")
    }
    emit(DoubtStreamEvent.Completed(fullText))
  }
}
