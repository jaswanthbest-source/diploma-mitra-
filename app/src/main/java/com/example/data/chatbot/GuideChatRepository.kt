package com.example.data.chatbot

import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.squareup.moshi.Moshi
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

sealed interface GuideChatResult {
  data class Success(val reply: String) : GuideChatResult

  data class Failure(
    val message: String,
    val requiresSignIn: Boolean = false,
    val canRetry: Boolean = true,
  ) : GuideChatResult
}

open class GuideChatRepository(
  private val apiService: ChatbotApiService = ChatbotNetworkClient.apiService,
  private val moshi: Moshi = ChatbotNetworkClient.moshi,
  private val currentUserIdProvider: () -> String? = { runCatching { Firebase.auth.currentUser?.uid }.getOrNull() },
) {
  open suspend fun sendChatMessage(message: String): GuideChatResult {
    val cleanMessage = message.trim()
    if (cleanMessage.isEmpty()) {
      return GuideChatResult.Failure("Type a question first.", canRetry = false)
    }

    val uid = currentUserIdProvider()
    if (uid.isNullOrBlank()) {
      return GuideChatResult.Failure(
        message = "Sign in with Google so Mitra Guide can verify your session and answer safely.",
        requiresSignIn = true,
        canRetry = false,
      )
    }

    return try {
      val response = apiService.sendMessage(ChatRequest(userId = uid, message = cleanMessage))
      val reply = response.reply.trim()
      if (reply.isEmpty()) {
        GuideChatResult.Failure("Mitra Guide sent an empty reply. Please tap Retry.")
      } else {
        GuideChatResult.Success(reply)
      }
    } catch (e: CancellationException) {
      throw e
    } catch (e: HttpException) {
      val serverDetail = parseServerDetail(e)
      when (e.code()) {
        401 ->
          GuideChatResult.Failure(
            message = serverDetail ?: "Your sign-in session expired. Tap Sign In or Retry.",
            requiresSignIn = true,
            canRetry = true,
          )
        429 ->
          GuideChatResult.Failure(
            message = serverDetail ?: "You're asking fast! Please wait a few seconds and tap Retry.",
            canRetry = true,
          )
        504 ->
          GuideChatResult.Failure(
            message = serverDetail ?: "Mitra Guide timed out while thinking. Tap Retry.",
            canRetry = true,
          )
        else ->
          GuideChatResult.Failure(
            message = serverDetail ?: "Server error (${e.code()}). Please tap Retry.",
            canRetry = true,
          )
      }
    } catch (_: SocketTimeoutException) {
      GuideChatResult.Failure(
        message = "Request timed out. Check your internet connection and tap Retry.",
        canRetry = true,
      )
    } catch (_: IOException) {
      GuideChatResult.Failure(
        message = "Cannot reach Mitra Guide server. Check internet or local server connection.",
        canRetry = true,
      )
    } catch (_: Exception) {
      GuideChatResult.Failure(
        message = "Something went wrong sending your message. Tap Retry.",
        canRetry = true,
      )
    }
  }

  open suspend fun checkHealth(): Result<HealthResponse> =
    runCatching { apiService.checkHealth() }

  open suspend fun searchCurriculum(
    semester: String = "All",
    keyword: String = "",
  ): Result<CurriculumSearchResponse> =
    runCatching { apiService.searchCurriculum(semester = semester, keyword = keyword) }

  open suspend fun listStudySlots(
    dayOfWeek: String = "All",
  ): Result<StudySlotListResponse> =
    runCatching { apiService.listStudySlots(dayOfWeek = dayOfWeek) }

  open suspend fun createStudySlot(
    request: StudySlotCreateRequest,
  ): Result<StudySlotMutationResponse> =
    runCatching { apiService.createStudySlot(request) }

  open suspend fun updateStudySlot(
    slotId: String,
    request: StudySlotUpdateRequest,
  ): Result<StudySlotMutationResponse> =
    runCatching { apiService.updateStudySlot(slotId, request) }

  open suspend fun deleteStudySlot(
    slotId: String,
  ): Result<StudySlotDeleteResponse> =
    runCatching { apiService.deleteStudySlot(slotId) }

  private fun parseServerDetail(httpException: HttpException): String? {
    return runCatching {
      val raw = httpException.response()?.errorBody()?.string() ?: return null
      moshi.adapter(ChatErrorResponse::class.java).fromJson(raw)?.detail?.takeIf { it.isNotBlank() }
    }.getOrNull()
  }
}
