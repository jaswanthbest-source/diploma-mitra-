package com.example.data.remote

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class FsUserSettings(
  @DocumentId val id: String = "",
  val userId: String = "",
  val darkMode: Boolean = false,
  val useTeluguScript: Boolean = false,
  val examName: String = "Diploma Sem Exams",
  val examDateMillis: Long = 0L,
  val englishLessonIndex: Long = 0L,
  val completedEnglishQuizIds: List<String> = emptyList(),
  val remindersEnabled: Boolean = false,
  val reminderHour: Long = 19L,
  val reminderMinute: Long = 30L,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FsStudyBlock(
  @DocumentId val id: String = "",
  val userId: String = "",
  val dayOfWeek: String = "Mon",
  val timeSlot: String = "",
  val subjectOrSkill: String = "",
  val focusType: String = "College",
  val completed: Boolean = false,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FsLearningLog(
  @DocumentId val id: String = "",
  val userId: String = "",
  val dateIso: String = "",
  val topic: String = "",
  val minutesSpent: Long = 30L,
  val note: String = "",
  val confidence: String = "Getting There",
  val createdAtMillis: Long = 0L,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FsProjectStep(
  @DocumentId val id: String = "",
  val userId: String = "",
  val projectId: String = "",
  val stepIndex: Long = 0L,
  val done: Boolean = false,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FsDoubtEntry(
  @DocumentId val id: String = "",
  val userId: String = "",
  val question: String = "",
  val answer: String = "",
  val source: String = "ai",
  val createdAtMillis: Long = 0L,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FsCurriculumItem(
  @DocumentId val id: String = "",
  val itemType: String = "topic",
  val title: String = "",
  val category: String = "",
  val summary: String = "",
  val tenglishNote: String = "",
  val teluguUnicodeNote: String = "",
  val extraUrl: String = "",
  val semesterOrLevel: String = "",
  val published: Boolean = true,
)

@Keep
@IgnoreExtraProperties
data class FsSkillProgress(
  @DocumentId val id: String = "",
  val userId: String = "",
  val skillId: String = "",
  val status: String = "NOT_STARTED",
  val updatedAtMillis: Long = 0L,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FsGuideSession(
  @DocumentId val id: String = "",
  val userId: String = "",
  val title: String = "New Chat",
  val createdAtMillis: Long = 0L,
  val updatedAtMillis: Long = 0L,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FsGuideMessage(
  @DocumentId val id: String = "",
  val userId: String = "",
  val sessionId: String = "",
  val role: String = "user",
  val text: String = "",
  val feedback: String = "none",
  val createdAtMillis: Long = 0L,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)
