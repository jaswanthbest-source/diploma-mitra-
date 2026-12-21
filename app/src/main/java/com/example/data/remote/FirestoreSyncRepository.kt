package com.example.data.remote

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class FirestoreSyncRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth,
) {
  constructor(context: Context) : this(
    FirebaseFirestore.getInstance(
      context.applicationContext.getString(R.string.firestore_database_id)
    )
  )

  private fun requireUserId(expectedUid: String? = null): String {
    val uid =
      auth.currentUser?.uid
        ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    if (expectedUid != null) {
      check(uid == expectedUid) { "Signed-in user changed; refusing cross-user Firestore operation." }
    }
    return uid
  }

  private fun <T> safeCollectionFlow(
    uid: String,
    path: String,
    flowProvider: () -> Flow<T>,
  ): Flow<T> = flow {
    requireUserId(uid)
    emitAll(
      flowProvider().catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
          handleFirestoreError(exceptionToLog, OperationType.LIST, path)
        }
        throw error
      }
    )
  }

  fun observeUserSettings(uid: String): Flow<FsUserSettings?> = flow {
    requireUserId(uid)
    val path = "users/$uid"
    emitAll(
      db.collection("users")
        .document(uid)
        .snapshots()
        .map { snap ->
          if (snap.exists()) {
            snap.toObject(FsUserSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          } else {
            null
          }
        }
        .catch { error ->
          val firestoreError =
            generateSequence(error) { it.cause }
              .filterIsInstance<FirebaseFirestoreException>()
              .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, OperationType.GET, path)
          }
          throw error
        }
    )
  }

  fun observeStudyBlocks(uid: String): Flow<List<FsStudyBlock>> =
    safeCollectionFlow(uid, "users/$uid/study_blocks") {
      db.collection("users")
        .document(uid)
        .collection("study_blocks")
        .snapshots()
        .map { snap ->
          snap.toObjects(FsStudyBlock::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }
    }

  fun observeLearningLogs(uid: String): Flow<List<FsLearningLog>> =
    safeCollectionFlow(uid, "users/$uid/learning_logs") {
      db.collection("users")
        .document(uid)
        .collection("learning_logs")
        .snapshots()
        .map { snap ->
          snap.toObjects(FsLearningLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }
    }

  fun observeProjectSteps(uid: String): Flow<List<FsProjectStep>> =
    safeCollectionFlow(uid, "users/$uid/project_steps") {
      db.collection("users")
        .document(uid)
        .collection("project_steps")
        .snapshots()
        .map { snap ->
          snap.toObjects(FsProjectStep::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }
    }

  fun observeDoubts(uid: String): Flow<List<FsDoubtEntry>> =
    safeCollectionFlow(uid, "users/$uid/doubts") {
      db.collection("users")
        .document(uid)
        .collection("doubts")
        .snapshots()
        .map { snap ->
          snap.toObjects(FsDoubtEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }
    }

  fun observePublishedCurriculum(uid: String): Flow<List<FsCurriculumItem>> =
    safeCollectionFlow(uid, "curriculum_items") {
      db.collection("curriculum_items")
        .whereEqualTo("published", true)
        .snapshots()
        .map { snap ->
          snap.toObjects(FsCurriculumItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }
    }

  fun observeSkillProgress(uid: String): Flow<List<FsSkillProgress>> =
    safeCollectionFlow(uid, "users/$uid/skill_progress") {
      db.collection("users")
        .document(uid)
        .collection("skill_progress")
        .snapshots()
        .map { snap ->
          snap.toObjects(FsSkillProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }
    }

  fun observeGuideSessions(uid: String): Flow<List<FsGuideSession>> =
    safeCollectionFlow(uid, "users/$uid/guide_sessions") {
      db.collection("users")
        .document(uid)
        .collection("guide_sessions")
        .snapshots()
        .map { snap ->
          snap.toObjects(FsGuideSession::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }
    }

  fun observeGuideMessages(uid: String): Flow<List<FsGuideMessage>> =
    safeCollectionFlow(uid, "users/$uid/guide_messages") {
      db.collection("users")
        .document(uid)
        .collection("guide_messages")
        .snapshots()
        .map { snap ->
          snap.toObjects(FsGuideMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }
    }

  suspend fun upsertUserSettings(
    userId: String,
    darkMode: Boolean,
    useTeluguScript: Boolean,
    examName: String,
    examDateMillis: Long,
    englishLessonIndex: Int,
    completedEnglishQuizIds: List<String>,
    remindersEnabled: Boolean,
    reminderHour: Int,
    reminderMinute: Int,
  ): Result<Unit> {
    val path = "users/$userId"
    return try {
      val uid = requireUserId(userId)
      val cleanExamName = examName.trim().take(80).ifEmpty { "Diploma Sem Exams" }
      val clampedDate = examDateMillis.coerceAtLeast(0L)
      val clampedLesson = englishLessonIndex.coerceIn(0, 100)
      val boundedQuizIds = completedEnglishQuizIds.distinct().take(50)
      val clampedHour = reminderHour.coerceIn(0, 23)
      val clampedMinute = reminderMinute.coerceIn(0, 59)

      val docRef = db.collection("users").document(uid)
      val existing = docRef.get().await()
      if (existing.exists()) {
        docRef.update(
          mapOf(
            "darkMode" to darkMode,
            "useTeluguScript" to useTeluguScript,
            "examName" to cleanExamName,
            "examDateMillis" to clampedDate,
            "englishLessonIndex" to clampedLesson,
            "completedEnglishQuizIds" to boundedQuizIds,
            "remindersEnabled" to remindersEnabled,
            "reminderHour" to clampedHour,
            "reminderMinute" to clampedMinute,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      } else {
        docRef.set(
          mapOf(
            "userId" to uid,
            "darkMode" to darkMode,
            "useTeluguScript" to useTeluguScript,
            "examName" to cleanExamName,
            "examDateMillis" to clampedDate,
            "englishLessonIndex" to clampedLesson,
            "completedEnglishQuizIds" to boundedQuizIds,
            "remindersEnabled" to remindersEnabled,
            "reminderHour" to clampedHour,
            "reminderMinute" to clampedMinute,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun saveStudyBlock(
    userId: String,
    blockId: String,
    dayOfWeek: String,
    timeSlot: String,
    subjectOrSkill: String,
    focusType: String,
    completed: Boolean,
    isNew: Boolean,
  ): Result<Unit> {
    val safeId = sanitizeDocId(blockId)
    val path = "users/$userId/study_blocks/$safeId"
    return try {
      val uid = requireUserId(userId)
      val validDay = if (dayOfWeek in VALID_DAYS) dayOfWeek else "Mon"
      val validFocus = if (focusType in VALID_FOCUS_TYPES) focusType else "College"
      val cleanTime = timeSlot.trim().take(60).ifEmpty { "07:00 PM - 08:00 PM" }
      val cleanSubject = subjectOrSkill.trim().take(120)
      require(cleanSubject.isNotEmpty()) { "Subject cannot be blank" }

      val docRef = db.collection("users").document(uid).collection("study_blocks").document(safeId)
      val exists = if (isNew) false else docRef.get().await().exists()
      if (exists) {
        docRef.update(
          mapOf(
            "dayOfWeek" to validDay,
            "timeSlot" to cleanTime,
            "subjectOrSkill" to cleanSubject,
            "focusType" to validFocus,
            "completed" to completed,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      } else {
        docRef.set(
          mapOf(
            "userId" to uid,
            "dayOfWeek" to validDay,
            "timeSlot" to cleanTime,
            "subjectOrSkill" to cleanSubject,
            "focusType" to validFocus,
            "completed" to completed,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun toggleStudyBlock(userId: String, blockId: String, completed: Boolean): Result<Unit> {
    val safeId = sanitizeDocId(blockId)
    val path = "users/$userId/study_blocks/$safeId"
    return try {
      val uid = requireUserId(userId)
      db.collection("users")
        .document(uid)
        .collection("study_blocks")
        .document(safeId)
        .update(
          mapOf(
            "completed" to completed,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun deleteStudyBlock(userId: String, blockId: String): Result<Unit> {
    val safeId = sanitizeDocId(blockId)
    val path = "users/$userId/study_blocks/$safeId"
    return try {
      val uid = requireUserId(userId)
      db.collection("users").document(uid).collection("study_blocks").document(safeId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }

  suspend fun saveLearningLog(
    userId: String,
    logId: String,
    dateIso: String,
    topic: String,
    minutesSpent: Int,
    note: String,
    confidence: String,
    createdAtMillis: Long,
  ): Result<Unit> {
    val safeId = sanitizeDocId(logId)
    val path = "users/$userId/learning_logs/$safeId"
    return try {
      val uid = requireUserId(userId)
      val cleanTopic = topic.trim().take(120)
      require(cleanTopic.isNotEmpty()) { "Topic cannot be blank" }
      val validDate = if (DATE_REGEX.matches(dateIso)) dateIso else "2026-01-01"
      val validConf = if (confidence in VALID_CONFIDENCE) confidence else "Getting There"

      db.collection("users")
        .document(uid)
        .collection("learning_logs")
        .document(safeId)
        .set(
          mapOf(
            "userId" to uid,
            "dateIso" to validDate,
            "topic" to cleanTopic,
            "minutesSpent" to minutesSpent.coerceIn(1, 600),
            "note" to note.trim().take(300),
            "confidence" to validConf,
            "createdAtMillis" to createdAtMillis.coerceAtLeast(0L),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  suspend fun deleteLearningLog(userId: String, logId: String): Result<Unit> {
    val safeId = sanitizeDocId(logId)
    val path = "users/$userId/learning_logs/$safeId"
    return try {
      val uid = requireUserId(userId)
      db.collection("users").document(uid).collection("learning_logs").document(safeId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }

  suspend fun saveProjectStep(
    userId: String,
    projectId: String,
    stepIndex: Int,
    done: Boolean,
  ): Result<Unit> {
    val docId = sanitizeDocId("${projectId}_${stepIndex}")
    val path = "users/$userId/project_steps/$docId"
    return try {
      val uid = requireUserId(userId)
      val cleanProject = projectId.trim().take(80)
      require(cleanProject.isNotEmpty()) { "Project ID cannot be blank" }
      val clampedStep = stepIndex.coerceIn(0, 50)
      val docRef = db.collection("users").document(uid).collection("project_steps").document(docId)
      val existing = docRef.get().await()
      if (existing.exists()) {
        docRef.update(
          mapOf(
            "done" to done,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      } else {
        docRef.set(
          mapOf(
            "userId" to uid,
            "projectId" to cleanProject,
            "stepIndex" to clampedStep,
            "done" to done,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun saveDoubt(
    userId: String,
    doubtId: String,
    question: String,
    answer: String,
    source: String,
    createdAtMillis: Long,
  ): Result<Unit> {
    val safeId = sanitizeDocId(doubtId)
    val path = "users/$userId/doubts/$safeId"
    return try {
      val uid = requireUserId(userId)
      val cleanQ = question.trim().take(500)
      val cleanA = answer.trim().take(8000)
      require(cleanQ.isNotEmpty() && cleanA.isNotEmpty()) { "Doubt question and answer must be non-empty" }
      val validSource = if (source in VALID_DOUBT_SOURCES) source else "ai"

      db.collection("users")
        .document(uid)
        .collection("doubts")
        .document(safeId)
        .set(
          mapOf(
            "userId" to uid,
            "question" to cleanQ,
            "answer" to cleanA,
            "source" to validSource,
            "createdAtMillis" to createdAtMillis.coerceAtLeast(0L),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, path)
      Result.failure(e)
    }
  }

  suspend fun deleteDoubt(userId: String, doubtId: String): Result<Unit> {
    val safeId = sanitizeDocId(doubtId)
    val path = "users/$userId/doubts/$safeId"
    return try {
      val uid = requireUserId(userId)
      db.collection("users").document(uid).collection("doubts").document(safeId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }

  suspend fun saveSkillProgress(
    userId: String,
    skillId: String,
    status: String,
    updatedAtMillis: Long,
  ): Result<Unit> {
    val safeId = sanitizeDocId(skillId).take(64)
    val path = "users/$userId/skill_progress/$safeId"
    return try {
      val uid = requireUserId(userId)
      val validStatus = if (status in VALID_SKILL_STATUSES) status else "NOT_STARTED"
      val docRef = db.collection("users").document(uid).collection("skill_progress").document(safeId)
      val existing = docRef.get().await()
      if (existing.exists()) {
        docRef.update(
          mapOf(
            "status" to validStatus,
            "updatedAtMillis" to updatedAtMillis.coerceAtLeast(0L),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      } else {
        docRef.set(
          mapOf(
            "userId" to uid,
            "skillId" to safeId,
            "status" to validStatus,
            "updatedAtMillis" to updatedAtMillis.coerceAtLeast(0L),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun saveGuideSession(
    userId: String,
    sessionId: String,
    title: String,
    createdAtMillis: Long,
    updatedAtMillis: Long,
  ): Result<Unit> {
    val safeId = sanitizeDocId(sessionId)
    val path = "users/$userId/guide_sessions/$safeId"
    return try {
      val uid = requireUserId(userId)
      val cleanTitle = title.trim().take(120).ifEmpty { "New Chat" }
      val docRef = db.collection("users").document(uid).collection("guide_sessions").document(safeId)
      val existing = docRef.get().await()
      if (existing.exists()) {
        docRef.update(
          mapOf(
            "title" to cleanTitle,
            "updatedAtMillis" to updatedAtMillis.coerceAtLeast(0L),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      } else {
        docRef.set(
          mapOf(
            "userId" to uid,
            "title" to cleanTitle,
            "createdAtMillis" to createdAtMillis.coerceAtLeast(0L),
            "updatedAtMillis" to updatedAtMillis.coerceAtLeast(0L),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun deleteGuideSession(userId: String, sessionId: String): Result<Unit> {
    val safeId = sanitizeDocId(sessionId)
    val path = "users/$userId/guide_sessions/$safeId"
    return try {
      val uid = requireUserId(userId)
      val msgs =
        db.collection("users")
          .document(uid)
          .collection("guide_messages")
          .whereEqualTo("sessionId", safeId)
          .get()
          .await()
      msgs.documents.forEach { it.reference.delete().await() }
      db.collection("users").document(uid).collection("guide_sessions").document(safeId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }

  suspend fun saveGuideMessage(
    userId: String,
    messageId: String,
    sessionId: String,
    role: String,
    text: String,
    feedback: String,
    createdAtMillis: Long,
  ): Result<Unit> {
    val safeId = sanitizeDocId(messageId)
    val safeSessionId = sanitizeDocId(sessionId)
    val path = "users/$userId/guide_messages/$safeId"
    return try {
      val uid = requireUserId(userId)
      val validRole = if (role in VALID_CHAT_ROLES) role else "user"
      val validFeedback = if (feedback in VALID_FEEDBACK) feedback else "none"
      val cleanText = text.trim().take(16000)
      require(cleanText.isNotEmpty()) { "Message text cannot be blank" }

      val docRef = db.collection("users").document(uid).collection("guide_messages").document(safeId)
      val existing = docRef.get().await()
      if (existing.exists()) {
        docRef.update(
          mapOf(
            "text" to cleanText,
            "feedback" to validFeedback,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      } else {
        docRef.set(
          mapOf(
            "userId" to uid,
            "sessionId" to safeSessionId,
            "role" to validRole,
            "text" to cleanText,
            "feedback" to validFeedback,
            "createdAtMillis" to createdAtMillis.coerceAtLeast(0L),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun updateGuideMessageFeedback(
    userId: String,
    messageId: String,
    feedback: String,
  ): Result<Unit> {
    val safeId = sanitizeDocId(messageId)
    val path = "users/$userId/guide_messages/$safeId"
    return try {
      val uid = requireUserId(userId)
      val validFeedback = if (feedback in VALID_FEEDBACK) feedback else "none"
      db.collection("users")
        .document(uid)
        .collection("guide_messages")
        .document(safeId)
        .update(
          mapOf(
            "feedback" to validFeedback,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun deleteGuideMessage(userId: String, messageId: String): Result<Unit> {
    val safeId = sanitizeDocId(messageId)
    val path = "users/$userId/guide_messages/$safeId"
    return try {
      val uid = requireUserId(userId)
      db.collection("users").document(uid).collection("guide_messages").document(safeId).delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }

  private fun sanitizeDocId(raw: String): String {
    val cleaned = raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
    return cleaned.ifEmpty { "doc_${System.currentTimeMillis()}" }
  }

  private companion object {
    val VALID_DAYS = setOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    val VALID_FOCUS_TYPES = setOf("College", "Skill", "Exam Prep")
    val VALID_CONFIDENCE = setOf("Confident", "Getting There", "Need Practice")
    val VALID_DOUBT_SOURCES = setOf("ai", "offline_kb", "starter")
    val VALID_SKILL_STATUSES = setOf("NOT_STARTED", "LEARNING", "COMPLETED")
    val VALID_CHAT_ROLES = setOf("user", "model")
    val VALID_FEEDBACK = setOf("none", "like", "dislike")
    val DATE_REGEX = Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$")
  }
}
