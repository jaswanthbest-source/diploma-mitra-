package com.example.data.chatbot

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ChatbotApiService {
  @GET("health")
  suspend fun checkHealth(): HealthResponse

  @POST("chat")
  suspend fun sendMessage(@Body request: ChatRequest): ChatResponse

  @GET("api/v1/curriculum/search")
  suspend fun searchCurriculum(
    @Query("semester") semester: String = "All",
    @Query("keyword") keyword: String = "",
  ): CurriculumSearchResponse

  @GET("api/v1/planner/slots")
  suspend fun listStudySlots(
    @Query("day_of_week") dayOfWeek: String = "All",
  ): StudySlotListResponse

  @POST("api/v1/planner/slots")
  suspend fun createStudySlot(
    @Body request: StudySlotCreateRequest,
  ): StudySlotMutationResponse

  @PATCH("api/v1/planner/slots/{slotId}")
  suspend fun updateStudySlot(
    @Path("slotId") slotId: String,
    @Body request: StudySlotUpdateRequest,
  ): StudySlotMutationResponse

  @DELETE("api/v1/planner/slots/{slotId}")
  suspend fun deleteStudySlot(
    @Path("slotId") slotId: String,
  ): StudySlotDeleteResponse
}
