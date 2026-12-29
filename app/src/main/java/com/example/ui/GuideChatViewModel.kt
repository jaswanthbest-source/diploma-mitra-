package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DiplomaRepository
import com.example.data.ai.ChatTurn
import com.example.data.ai.MitraGuideAiRepository
import com.example.data.ai.MitraGuideStreamEvent
import com.example.data.chatbot.GuideChatRepository
import com.example.data.chatbot.GuideChatResult
import com.example.data.local.GuideMessageEntity
import com.example.data.local.GuideSessionEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

private const val TAG = "GuideChatViewModel"

data class GuideMessage(
  val id: String = newGuideId("msg"),
  val text: String,
  val isFromUser: Boolean,
  val feedback: String = "none", // "none", "like", "dislike"
  val isStreaming: Boolean = false,
  val timestampMillis: Long = System.currentTimeMillis(),
)

data class GuideSessionSummary(
  val sessionId: String,
  val title: String,
  val updatedAtMillis: Long,
)

data class GuideSuggestionCard(
  val title: String,
  val subtitle: String,
  val prompt: String,
)

data class GuideChatUiState(
  val activeSessionId: String? = null,
  val activeSessionTitle: String = "New Chat",
  val sessions: List<GuideSessionSummary> = emptyList(),
  val messages: List<GuideMessage> = emptyList(),
  val isStreaming: Boolean = false,
  val errorMessage: String? = null,
  val canRetry: Boolean = false,
  val lastFailedMessage: String? = null,
  val suggestions: List<GuideSuggestionCard> = DEFAULT_SUGGESTIONS,
)

val DEFAULT_SUGGESTIONS =
  listOf(
    GuideSuggestionCard(
      title = "SQL Beginner Plan",
      subtitle = "SELECT nundi JOINs daka easy roadmap",
      prompt = "SQL beginner nundi interview level daka simple Tenglish lo 1-week plan + sample query ivvu.",
    ),
    GuideSuggestionCard(
      title = "SSC JE & RRB Guide",
      subtitle = "Exam pattern & daily prep tip",
      prompt = "Diploma CME tarvata SSC JE & RRB exam pattern simple ga explain cheyyi, daily ela prepare avvali?",
    ),
    GuideSuggestionCard(
      title = "Find C-23 Syllabus",
      subtitle = "App lo Sem 3/4/5 notes ekkada?",
      prompt = "DiplomaMitra app lo AP SBTET C-23 notes, GOALS tab & PDF export ekkada unnay?",
    ),
    GuideSuggestionCard(
      title = "Java OOP Analogy",
      subtitle = "Class vs Object with code example",
      prompt = "Java Class & Object ni real-life Telugu college analogy + small code example tho cheppu.",
    ),
  )

private fun newGuideId(prefix: String): String =
  "${prefix}_${UUID.randomUUID().toString().replace("-", "").take(16)}"

class GuideChatViewModel(
  private val repository: DiplomaRepository? = null,
  private val aiRepository: MitraGuideAiRepository = MitraGuideAiRepository(),
  private val backendRepository: GuideChatRepository? = null,
) : ViewModel() {

  private val _uiState = MutableStateFlow(GuideChatUiState())
  val uiState: StateFlow<GuideChatUiState> = _uiState.asStateFlow()

  private var streamingJob: Job? = null
  private var sessionMessagesJob: Job? = null

  init {
    repository?.let { repo ->
      viewModelScope.launch {
        repo.guideSessions.collect { entities ->
          _uiState.update { state ->
            state.copy(
              sessions =
                entities.map {
                  GuideSessionSummary(
                    sessionId = it.sessionId,
                    title = it.title,
                    updatedAtMillis = it.updatedAtMillis,
                  )
                }
            )
          }
        }
      }
    }
  }

  fun startNewChat() {
    stopGenerating()
    sessionMessagesJob?.cancel()
    sessionMessagesJob = null
    _uiState.update { state ->
      state.copy(
        activeSessionId = null,
        activeSessionTitle = "New Chat",
        messages = emptyList(),
        isStreaming = false,
        errorMessage = null,
        canRetry = false,
        lastFailedMessage = null,
      )
    }
  }

  fun selectSession(sessionId: String) {
    val repo = repository ?: return
    if (_uiState.value.activeSessionId == sessionId) return
    stopGenerating()
    sessionMessagesJob?.cancel()

    val title =
      _uiState.value.sessions.firstOrNull { it.sessionId == sessionId }?.title ?: "Saved Chat"
    _uiState.update {
      it.copy(
        activeSessionId = sessionId,
        activeSessionTitle = title,
        isStreaming = false,
        errorMessage = null,
        canRetry = false,
        lastFailedMessage = null,
      )
    }

    sessionMessagesJob =
      viewModelScope.launch {
        repo.observeGuideMessagesForSession(sessionId).collect { entities ->
          if (!_uiState.value.isStreaming) {
            _uiState.update { state ->
              state.copy(
                messages =
                  entities.map { msg ->
                    GuideMessage(
                      id = msg.messageId,
                      text = msg.text,
                      isFromUser = msg.role == "user",
                      feedback = msg.feedback,
                      timestampMillis = msg.createdAtMillis,
                    )
                  }
              )
            }
          }
        }
      }
  }

  fun deleteSession(sessionId: String) {
    val repo = repository
    if (_uiState.value.activeSessionId == sessionId) {
      startNewChat()
    }
    if (repo != null) {
      viewModelScope.launch(Dispatchers.IO) {
        repo.deleteGuideSession(sessionId).onFailure { err ->
          Log.w(TAG, "Failed to delete chat session", err)
        }
      }
    } else {
      _uiState.update { state ->
        state.copy(sessions = state.sessions.filterNot { it.sessionId == sessionId })
      }
    }
  }

  fun sendMessage(rawText: String) {
    val cleanText = rawText.trim().take(1200)
    if (cleanText.isEmpty() || _uiState.value.isStreaming) return

    val now = System.currentTimeMillis()
    val existingSessionId = _uiState.value.activeSessionId
    val sessionId = existingSessionId ?: newGuideId("sess")
    val sessionTitle =
      if (existingSessionId == null) deriveSessionTitle(cleanText)
      else _uiState.value.activeSessionTitle

    val priorHistory =
      _uiState.value.messages
        .filter { it.text.isNotBlank() && !it.isStreaming }
        .map { ChatTurn(role = if (it.isFromUser) "user" else "model", text = it.text) }

    val userMsg =
      GuideMessage(
        id = newGuideId("msg"),
        text = cleanText,
        isFromUser = true,
        timestampMillis = now,
      )
    val assistantPlaceholderId = newGuideId("msg")
    val assistantPlaceholder =
      GuideMessage(
        id = assistantPlaceholderId,
        text = "",
        isFromUser = false,
        isStreaming = true,
        timestampMillis = now + 1,
      )

    _uiState.update { state ->
      state.copy(
        activeSessionId = sessionId,
        activeSessionTitle = sessionTitle,
        messages = state.messages + userMsg + assistantPlaceholder,
        isStreaming = true,
        errorMessage = null,
        canRetry = false,
        lastFailedMessage = null,
      )
    }

    repository?.let { repo ->
      viewModelScope.launch(Dispatchers.IO) {
        val existingSessionCreated =
          if (existingSessionId == null) now
          else repo.getGuideMessagesOnce(sessionId).firstOrNull()?.createdAtMillis ?: now
        repo.upsertGuideSession(
          GuideSessionEntity(
            sessionId = sessionId,
            title = sessionTitle,
            createdAtMillis = existingSessionCreated,
            updatedAtMillis = now,
          )
        )
        repo.upsertGuideMessage(
          GuideMessageEntity(
            messageId = userMsg.id,
            sessionId = sessionId,
            role = "user",
            text = userMsg.text,
            feedback = "none",
            createdAtMillis = userMsg.timestampMillis,
          )
        )
      }
    }

    streamAssistantReply(
      sessionId = sessionId,
      sessionTitle = sessionTitle,
      history = priorHistory,
      prompt = cleanText,
      assistantMsgId = assistantPlaceholderId,
      assistantTimestamp = now + 1,
    )
  }

  fun stopGenerating() {
    val activeJob = streamingJob ?: return
    streamingJob = null
    activeJob.cancel()

    val state = _uiState.value
    val sessionId = state.activeSessionId
    val streamingMsg = state.messages.lastOrNull { it.isStreaming }

    _uiState.update { current ->
      val updated =
        current.messages.mapNotNull { msg ->
          if (msg.isStreaming) {
            if (msg.text.isBlank()) null else msg.copy(isStreaming = false)
          } else {
            msg
          }
        }
      current.copy(
        messages = updated,
        isStreaming = false,
      )
    }

    if (sessionId != null && streamingMsg != null && streamingMsg.text.isNotBlank()) {
      persistAssistantMessage(
        sessionId = sessionId,
        sessionTitle = state.activeSessionTitle,
        messageId = streamingMsg.id,
        text = streamingMsg.text,
        feedback = streamingMsg.feedback,
        timestampMillis = streamingMsg.timestampMillis,
      )
    }
  }

  fun regenerateMessage(assistantMessageId: String) {
    if (_uiState.value.isStreaming) return
    val currentMessages = _uiState.value.messages
    val targetIdx = currentMessages.indexOfFirst { it.id == assistantMessageId && !it.isFromUser }
    if (targetIdx <= 0) return

    val userIdx =
      (targetIdx - 1 downTo 0).firstOrNull { currentMessages[it].isFromUser } ?: return
    val prompt = currentMessages[userIdx].text
    val priorHistory =
      currentMessages.take(userIdx)
        .filter { it.text.isNotBlank() && !it.isStreaming }
        .map { ChatTurn(role = if (it.isFromUser) "user" else "model", text = it.text) }

    val sessionId = _uiState.value.activeSessionId ?: newGuideId("sess")
    val sessionTitle = _uiState.value.activeSessionTitle
    val targetTimestamp = currentMessages[targetIdx].timestampMillis

    _uiState.update { state ->
      state.copy(
        messages =
          state.messages.map { msg ->
            if (msg.id == assistantMessageId) {
              msg.copy(text = "", feedback = "none", isStreaming = true)
            } else {
              msg
            }
          },
        isStreaming = true,
        errorMessage = null,
        canRetry = false,
        lastFailedMessage = null,
      )
    }

    streamAssistantReply(
      sessionId = sessionId,
      sessionTitle = sessionTitle,
      history = priorHistory,
      prompt = prompt,
      assistantMsgId = assistantMessageId,
      assistantTimestamp = targetTimestamp,
    )
  }

  fun retryLastFailed() {
    val failed = _uiState.value.lastFailedMessage ?: return
    if (_uiState.value.isStreaming) return
    _uiState.update {
      it.copy(errorMessage = null, canRetry = false, lastFailedMessage = null)
    }
    sendMessage(failed)
  }

  fun toggleFeedback(messageId: String, target: String) {
    var resolved = target
    _uiState.update { state ->
      state.copy(
        messages =
          state.messages.map { msg ->
            if (msg.id == messageId && !msg.isFromUser) {
              resolved = if (msg.feedback == target) "none" else target
              msg.copy(feedback = resolved)
            } else {
              msg
            }
          }
      )
    }
    repository?.let { repo ->
      viewModelScope.launch(Dispatchers.IO) {
        repo.updateGuideMessageFeedback(messageId, resolved).onFailure { err ->
          Log.w(TAG, "Failed to update message feedback", err)
        }
      }
    }
  }

  fun dismissError() {
    _uiState.update {
      it.copy(errorMessage = null, canRetry = false, lastFailedMessage = null)
    }
  }

  private fun streamAssistantReply(
    sessionId: String,
    sessionTitle: String,
    history: List<ChatTurn>,
    prompt: String,
    assistantMsgId: String,
    assistantTimestamp: Long,
  ) {
    streamingJob?.cancel()
    streamingJob =
      viewModelScope.launch {
        try {
          aiRepository.sendMessageStream(history, prompt).collect { event ->
            when (event) {
              MitraGuideStreamEvent.Started -> Unit
              is MitraGuideStreamEvent.Delta -> {
                _uiState.update { state ->
                  state.copy(
                    messages =
                      state.messages.map { msg ->
                        if (msg.id == assistantMsgId) {
                          msg.copy(text = event.accumulatedText, isStreaming = true)
                        } else {
                          msg
                        }
                      }
                  )
                }
              }
              is MitraGuideStreamEvent.Completed -> {
                _uiState.update { state ->
                  state.copy(
                    messages =
                      state.messages.map { msg ->
                        if (msg.id == assistantMsgId) {
                          msg.copy(text = event.fullText, isStreaming = false)
                        } else {
                          msg
                        }
                      },
                    isStreaming = false,
                    errorMessage = null,
                    canRetry = false,
                    lastFailedMessage = null,
                  )
                }
                persistAssistantMessage(
                  sessionId = sessionId,
                  sessionTitle = sessionTitle,
                  messageId = assistantMsgId,
                  text = event.fullText,
                  feedback = "none",
                  timestampMillis = assistantTimestamp,
                )
              }
            }
          }
        } catch (e: TimeoutCancellationException) {
          Log.e(TAG, "Mitra Guide timed out", e)
          removeEmptyStreamingPlaceholder(assistantMsgId)
          _uiState.update {
            it.copy(
              isStreaming = false,
              errorMessage = "Response timed out. Net check chesi malli Retry kottu!",
              canRetry = true,
              lastFailedMessage = prompt,
            )
          }
        } catch (e: CancellationException) {
          throw e
        } catch (e: Exception) {
          Log.w(TAG, "Mitra Guide Gemini error; checking backend API fallback", e)
          val backend = backendRepository
          if (backend != null) {
            when (val backendResult = backend.sendChatMessage(prompt)) {
              is GuideChatResult.Success -> {
                _uiState.update { state ->
                  state.copy(
                    messages =
                      state.messages.map { msg ->
                        if (msg.id == assistantMsgId) {
                          msg.copy(text = backendResult.reply, isStreaming = false)
                        } else {
                          msg
                        }
                      },
                    isStreaming = false,
                    errorMessage = null,
                    canRetry = false,
                    lastFailedMessage = null,
                  )
                }
                persistAssistantMessage(
                  sessionId = sessionId,
                  sessionTitle = sessionTitle,
                  messageId = assistantMsgId,
                  text = backendResult.reply,
                  feedback = "none",
                  timestampMillis = assistantTimestamp,
                )
                return@launch
              }
              is GuideChatResult.Failure -> {
                Log.w(TAG, "Backend API fallback failed: ${backendResult.message}")
                removeEmptyStreamingPlaceholder(assistantMsgId)
                _uiState.update {
                  it.copy(
                    isStreaming = false,
                    errorMessage = e.localizedMessage ?: backendResult.message,
                    canRetry = backendResult.canRetry,
                    lastFailedMessage = prompt,
                  )
                }
                return@launch
              }
            }
          }
          Log.e(TAG, "Mitra Guide Gemini error", e)
          removeEmptyStreamingPlaceholder(assistantMsgId)
          _uiState.update {
            it.copy(
              isStreaming = false,
              errorMessage = e.localizedMessage ?: "AI reply రాలేదు. Malli try cheyyi.",
              canRetry = true,
              lastFailedMessage = prompt,
            )
          }
        } finally {
          streamingJob = null
        }
      }
  }

  private fun removeEmptyStreamingPlaceholder(assistantMsgId: String) {
    _uiState.update { state ->
      state.copy(
        messages =
          state.messages.mapNotNull { msg ->
            if (msg.id == assistantMsgId) {
              if (msg.text.isBlank()) null else msg.copy(isStreaming = false)
            } else {
              msg
            }
          }
      )
    }
  }

  private fun persistAssistantMessage(
    sessionId: String,
    sessionTitle: String,
    messageId: String,
    text: String,
    feedback: String,
    timestampMillis: Long,
  ) {
    val repo = repository ?: return
    val updatedAt = System.currentTimeMillis()
    viewModelScope.launch(Dispatchers.IO) {
      repo.upsertGuideSession(
        GuideSessionEntity(
          sessionId = sessionId,
          title = sessionTitle,
          createdAtMillis = timestampMillis,
          updatedAtMillis = updatedAt,
        )
      )
      repo.upsertGuideMessage(
        GuideMessageEntity(
          messageId = messageId,
          sessionId = sessionId,
          role = "model",
          text = text,
          feedback = feedback,
          createdAtMillis = timestampMillis,
        )
      )
    }
  }

  private fun deriveSessionTitle(firstPrompt: String): String {
    val cleaned = firstPrompt.replace(Regex("\\s+"), " ").trim()
    return if (cleaned.length <= 40) cleaned else "${cleaned.take(37)}..."
  }
}
