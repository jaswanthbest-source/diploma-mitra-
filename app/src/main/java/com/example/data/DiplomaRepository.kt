package com.example.data

import android.util.Log
import com.example.data.local.AppDatabase
import com.example.data.local.DoubtItemEntity
import com.example.data.local.DynamicCurriculumEntity
import com.example.data.local.GuideMessageEntity
import com.example.data.local.GuideSessionEntity
import com.example.data.local.LearningLogEntity
import com.example.data.local.ProjectChecklistEntity
import com.example.data.local.SkillProgressEntity
import com.example.data.local.StudyBlockEntity
import com.example.data.local.UserPreferencesRepository
import com.example.data.local.UserPrefsState
import com.example.data.remote.FirestoreSyncRepository
import com.example.data.remote.FsDoubtEntry
import com.example.data.remote.FsGuideMessage
import com.example.data.remote.FsGuideSession
import com.example.data.remote.FsLearningLog
import com.example.data.remote.FsProjectStep
import com.example.data.remote.FsSkillProgress
import com.example.data.remote.FsStudyBlock
import com.example.data.remote.FsUserSettings
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

private const val TAG = "DiplomaRepository"

class DiplomaRepository(
  private val db: AppDatabase,
  private val prefs: UserPreferencesRepository,
  private val remote: FirestoreSyncRepository? = null,
  private val currentUserId: String? = null,
) {
  val studyBlocks: Flow<List<StudyBlockEntity>> = db.studyBlockDao().observeAll()
  val learningLogs: Flow<List<LearningLogEntity>> = db.learningLogDao().observeAll()
  val projectChecklist: Flow<List<ProjectChecklistEntity>> = db.projectChecklistDao().observeAll()
  val doubts: Flow<List<DoubtItemEntity>> = db.doubtDao().observeAll()
  val dynamicCurriculum: Flow<List<DynamicCurriculumEntity>> = db.dynamicCurriculumDao().observeAll()
  val skillProgress: Flow<List<SkillProgressEntity>> = db.skillProgressDao().observeAll()
  val guideSessions: Flow<List<GuideSessionEntity>> = db.guideChatDao().observeSessions()
  val userPrefs: Flow<UserPrefsState> = prefs.prefsFlow

  val isCloudConnected: Boolean
    get() = remote != null && !currentUserId.isNullOrBlank()

  suspend fun ensureInitialSeedData() {
    val currentPrefs = prefs.prefsFlow.first()
    if (currentPrefs.hasSeededInitialData) return

    if (db.studyBlockDao().count() == 0) {
      db.studyBlockDao().insertAll(
        listOf(
          StudyBlockEntity(
            cloudId = newCloudId("blk"),
            dayOfWeek = "Mon",
            timeSlot = "07:00 PM - 08:00 PM",
            subjectOrSkill = "CM-303 Operating Systems (Unit 2)",
            focusType = "College",
          ),
          StudyBlockEntity(
            cloudId = newCloudId("blk"),
            dayOfWeek = "Tue",
            timeSlot = "07:30 PM - 08:30 PM",
            subjectOrSkill = "CM-304 C Loops & Functions Practice",
            focusType = "Skill",
          ),
          StudyBlockEntity(
            cloudId = newCloudId("blk"),
            dayOfWeek = "Wed",
            timeSlot = "07:00 PM - 08:00 PM",
            subjectOrSkill = "CM-305 DBMS Keys & SQL Joins",
            focusType = "College",
          ),
          StudyBlockEntity(
            cloudId = newCloudId("blk"),
            dayOfWeek = "Thu",
            timeSlot = "08:00 PM - 08:45 PM",
            subjectOrSkill = "ECET Maths Previous MCQs",
            focusType = "Exam Prep",
          ),
          StudyBlockEntity(
            cloudId = newCloudId("blk"),
            dayOfWeek = "Fri",
            timeSlot = "07:30 PM - 08:30 PM",
            subjectOrSkill = "Mini Project HTML/CSS Card",
            focusType = "Skill",
          ),
          StudyBlockEntity(
            cloudId = newCloudId("blk"),
            dayOfWeek = "Sat",
            timeSlot = "10:00 AM - 11:00 AM",
            subjectOrSkill = "Weekly Revision + 5-Min English",
            focusType = "Exam Prep",
          ),
        )
      )
    }

    if (db.doubtDao().count() == 0) {
      val starter = EDITABLE_DOUBTS_KB.first()
      db.doubtDao().insert(
        DoubtItemEntity(
          cloudId = newCloudId("dbt"),
          question = starter.sampleQuestion,
          answer = starter.answer,
          source = "starter",
        )
      )
    }

    prefs.markSeeded()
  }

  suspend fun uploadUnsyncedLocalDataToCloud(): Result<Unit> {
    val uid = currentUserId
    val fs = remote
    if (uid.isNullOrBlank() || fs == null) return Result.success(Unit)

    return try {
      val localPrefs = prefs.prefsFlow.first()
      fs.upsertUserSettings(
        userId = uid,
        darkMode = localPrefs.isDarkMode,
        useTeluguScript = localPrefs.useTeluguScript,
        examName = localPrefs.examName,
        examDateMillis = localPrefs.examDateMillis,
        englishLessonIndex = localPrefs.englishLessonIndex,
        completedEnglishQuizIds = localPrefs.completedEnglishQuizIds.toList(),
        remindersEnabled = localPrefs.remindersEnabled,
        reminderHour = localPrefs.reminderHour,
        reminderMinute = localPrefs.reminderMinute,
      ).getOrThrow()

      db.studyBlockDao().getAllOnce().forEach { block ->
        val cid = block.cloudId.ifBlank {
          newCloudId("blk").also { db.studyBlockDao().updateCloudId(block.id, it) }
        }
        fs.saveStudyBlock(
          userId = uid,
          blockId = cid,
          dayOfWeek = block.dayOfWeek,
          timeSlot = block.timeSlot,
          subjectOrSkill = block.subjectOrSkill,
          focusType = block.focusType,
          completed = block.isCompleted,
          isNew = false,
        )
      }

      db.learningLogDao().getAllOnce().forEach { log ->
        val cid = log.cloudId.ifBlank {
          newCloudId("log").also { db.learningLogDao().updateCloudId(log.id, it) }
        }
        fs.saveLearningLog(
          userId = uid,
          logId = cid,
          dateIso = log.dateIso,
          topic = log.topic,
          minutesSpent = log.minutesSpent,
          note = log.note,
          confidence = log.confidence,
          createdAtMillis = log.createdAtMillis,
        )
      }

      db.projectChecklistDao().getAllOnce().forEach { step ->
        fs.saveProjectStep(uid, step.projectId, step.stepIndex, step.isDone)
      }

      db.doubtDao().getAllOnce().forEach { doubt ->
        val cid = doubt.cloudId.ifBlank {
          newCloudId("dbt").also { db.doubtDao().updateCloudId(doubt.id, it) }
        }
        fs.saveDoubt(
          userId = uid,
          doubtId = cid,
          question = doubt.question,
          answer = doubt.answer,
          source = doubt.source,
          createdAtMillis = doubt.createdAtMillis,
        )
      }

      db.skillProgressDao().getAllOnce().forEach { skill ->
        fs.saveSkillProgress(
          userId = uid,
          skillId = skill.skillId,
          status = skill.status,
          updatedAtMillis = skill.updatedAtMillis,
        )
      }

      db.guideChatDao().getAllSessionsOnce().forEach { session ->
        fs.saveGuideSession(
          userId = uid,
          sessionId = session.sessionId,
          title = session.title,
          createdAtMillis = session.createdAtMillis,
          updatedAtMillis = session.updatedAtMillis,
        )
      }

      db.guideChatDao().getAllMessagesOnce().forEach { msg ->
        fs.saveGuideMessage(
          userId = uid,
          messageId = msg.messageId,
          sessionId = msg.sessionId,
          role = msg.role,
          text = msg.text,
          feedback = msg.feedback,
          createdAtMillis = msg.createdAtMillis,
        )
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Log.w(TAG, "Cloud seed sync warning", e)
      Result.failure(e)
    }
  }

  fun observeCloudSyncErrors(): Flow<String?>? {
    val uid = currentUserId
    val fs = remote
    if (uid.isNullOrBlank() || fs == null) return null

    return fs.observeUserSettings(uid)
      .map { remoteSettings ->
        if (remoteSettings != null) {
          applyRemoteUserSettings(remoteSettings)
        }
        null as String?
      }
      .catch { error ->
        emit(unwrapFirestoreMessage(error, "Failed to sync user preferences"))
      }
  }

  fun observeCloudStudyBlocks(): Flow<String?>? {
    val uid = currentUserId
    val fs = remote
    if (uid.isNullOrBlank() || fs == null) return null

    return fs.observeStudyBlocks(uid)
      .map { list ->
        syncStudyBlocksFromCloud(list)
        null as String?
      }
      .catch { error ->
        emit(unwrapFirestoreMessage(error, "Failed to sync timetable"))
      }
  }

  fun observeCloudLearningLogs(): Flow<String?>? {
    val uid = currentUserId
    val fs = remote
    if (uid.isNullOrBlank() || fs == null) return null

    return fs.observeLearningLogs(uid)
      .map { list ->
        syncLogsFromCloud(list)
        null as String?
      }
      .catch { error ->
        emit(unwrapFirestoreMessage(error, "Failed to sync learning logs"))
      }
  }

  fun observeCloudProjectSteps(): Flow<String?>? {
    val uid = currentUserId
    val fs = remote
    if (uid.isNullOrBlank() || fs == null) return null

    return fs.observeProjectSteps(uid)
      .map { list ->
        syncProjectStepsFromCloud(list)
        null as String?
      }
      .catch { error ->
        emit(unwrapFirestoreMessage(error, "Failed to sync project checklist"))
      }
  }

  fun observeCloudDoubts(): Flow<String?>? {
    val uid = currentUserId
    val fs = remote
    if (uid.isNullOrBlank() || fs == null) return null

    return fs.observeDoubts(uid)
      .map { list ->
        syncDoubtsFromCloud(list)
        null as String?
      }
      .catch { error ->
        emit(unwrapFirestoreMessage(error, "Failed to sync doubts"))
      }
  }

  fun observeCloudCurriculum(): Flow<String?>? {
    val uid = currentUserId
    val fs = remote
    if (uid.isNullOrBlank() || fs == null) return null

    return fs.observePublishedCurriculum(uid)
      .map { items ->
        val entities =
          items.map { item ->
            DynamicCurriculumEntity(
              id = item.id,
              itemType = item.itemType,
              title = item.title,
              category = item.category,
              summary = item.summary,
              tenglishNote = item.tenglishNote,
              teluguUnicodeNote = item.teluguUnicodeNote,
              extraUrl = item.extraUrl,
              semesterOrLevel = item.semesterOrLevel,
            )
          }
        db.dynamicCurriculumDao().clearAll()
        if (entities.isNotEmpty()) {
          db.dynamicCurriculumDao().insertAll(entities)
        }
        null as String?
      }
      .catch { error ->
        emit(unwrapFirestoreMessage(error, "Failed to fetch live curriculum updates"))
      }
  }

  fun observeCloudSkillProgress(): Flow<String?>? {
    val uid = currentUserId
    val fs = remote
    if (uid.isNullOrBlank() || fs == null) return null

    return fs.observeSkillProgress(uid)
      .map { list ->
        syncSkillProgressFromCloud(list)
        null as String?
      }
      .catch { error ->
        emit(unwrapFirestoreMessage(error, "Failed to sync skill progress"))
      }
  }

  fun observeCloudGuideSessions(): Flow<String?>? {
    val uid = currentUserId
    val fs = remote
    if (uid.isNullOrBlank() || fs == null) return null

    return fs.observeGuideSessions(uid)
      .map { list ->
        syncGuideSessionsFromCloud(list)
        null as String?
      }
      .catch { error ->
        emit(unwrapFirestoreMessage(error, "Failed to sync Mitra Guide history"))
      }
  }

  fun observeCloudGuideMessages(): Flow<String?>? {
    val uid = currentUserId
    val fs = remote
    if (uid.isNullOrBlank() || fs == null) return null

    return fs.observeGuideMessages(uid)
      .map { list ->
        syncGuideMessagesFromCloud(list)
        null as String?
      }
      .catch { error ->
        emit(unwrapFirestoreMessage(error, "Failed to sync Mitra Guide messages"))
      }
  }

  private fun unwrapFirestoreMessage(error: Throwable, fallback: String): String {
    val firestoreError =
      generateSequence(error) { it.cause }
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()
    if (firestoreError == null && error is CancellationException) throw error
    val root = firestoreError ?: error
    return root.localizedMessage ?: fallback
  }

  private suspend fun applyRemoteUserSettings(remoteSettings: FsUserSettings) {
    prefs.applyRemoteSettings(
      darkMode = remoteSettings.darkMode,
      useTeluguScript = remoteSettings.useTeluguScript,
      examName = remoteSettings.examName.ifBlank { "Diploma Sem Exams" },
      examDateMillis = remoteSettings.examDateMillis,
      englishLessonIndex = remoteSettings.englishLessonIndex.toInt(),
      completedEnglishQuizIds = remoteSettings.completedEnglishQuizIds.toSet(),
      remindersEnabled = remoteSettings.remindersEnabled,
      reminderHour = remoteSettings.reminderHour.toInt(),
      reminderMinute = remoteSettings.reminderMinute.toInt(),
    )
  }

  private suspend fun syncStudyBlocksFromCloud(remoteBlocks: List<FsStudyBlock>) {
    if (remoteBlocks.isEmpty()) return
    val mapped =
      remoteBlocks.map { fs ->
        StudyBlockEntity(
          cloudId = fs.id,
          dayOfWeek = fs.dayOfWeek,
          timeSlot = fs.timeSlot,
          subjectOrSkill = fs.subjectOrSkill,
          focusType = fs.focusType,
          isCompleted = fs.completed,
        )
      }
    db.studyBlockDao().clearAll()
    db.studyBlockDao().insertAll(mapped)
  }

  private suspend fun syncLogsFromCloud(remoteLogs: List<FsLearningLog>) {
    if (remoteLogs.isEmpty()) return
    val mapped =
      remoteLogs.map { fs ->
        LearningLogEntity(
          cloudId = fs.id,
          dateIso = fs.dateIso,
          topic = fs.topic,
          minutesSpent = fs.minutesSpent.toInt().coerceIn(1, 600),
          note = fs.note,
          confidence = fs.confidence,
          createdAtMillis = fs.createdAtMillis,
        )
      }
    db.learningLogDao().clearAll()
    db.learningLogDao().insertAll(mapped)
  }

  private suspend fun syncProjectStepsFromCloud(remoteSteps: List<FsProjectStep>) {
    if (remoteSteps.isEmpty()) return
    val mapped =
      remoteSteps.map { fs ->
        ProjectChecklistEntity(
          projectId = fs.projectId,
          stepIndex = fs.stepIndex.toInt(),
          isDone = fs.done,
        )
      }
    db.projectChecklistDao().upsertAll(mapped)
  }

  private suspend fun syncDoubtsFromCloud(remoteDoubts: List<FsDoubtEntry>) {
    if (remoteDoubts.isEmpty()) return
    val mapped =
      remoteDoubts.map { fs ->
        DoubtItemEntity(
          cloudId = fs.id,
          question = fs.question,
          answer = fs.answer,
          source = fs.source,
          createdAtMillis = fs.createdAtMillis,
        )
      }
    db.doubtDao().clearAll()
    db.doubtDao().insertAll(mapped)
  }

  private suspend fun syncSkillProgressFromCloud(remoteSkills: List<FsSkillProgress>) {
    if (remoteSkills.isEmpty()) return
    val mapped =
      remoteSkills.map { fs ->
        SkillProgressEntity(
          skillId = fs.skillId.ifBlank { fs.id },
          status = SkillStatus.fromKey(fs.status).key,
          updatedAtMillis = fs.updatedAtMillis,
        )
      }
    db.skillProgressDao().upsertAll(mapped)
  }

  private suspend fun syncGuideSessionsFromCloud(remoteSessions: List<FsGuideSession>) {
    if (remoteSessions.isEmpty()) return
    val mapped =
      remoteSessions.map { fs ->
        GuideSessionEntity(
          sessionId = fs.id,
          title = fs.title.ifBlank { "New Chat" },
          createdAtMillis = fs.createdAtMillis,
          updatedAtMillis = fs.updatedAtMillis,
        )
      }
    db.guideChatDao().upsertSessions(mapped)
  }

  private suspend fun syncGuideMessagesFromCloud(remoteMessages: List<FsGuideMessage>) {
    if (remoteMessages.isEmpty()) return
    val mapped =
      remoteMessages.map { fs ->
        GuideMessageEntity(
          messageId = fs.id,
          sessionId = fs.sessionId,
          role = if (fs.role == "model") "model" else "user",
          text = fs.text,
          feedback = fs.feedback.ifBlank { "none" },
          createdAtMillis = fs.createdAtMillis,
        )
      }
    db.guideChatDao().upsertMessages(mapped)
  }

  suspend fun addStudyBlock(
    dayOfWeek: String,
    timeSlot: String,
    subjectOrSkill: String,
    focusType: String,
  ): Result<Unit> {
    val cid = newCloudId("blk")
    db.studyBlockDao().insert(
      StudyBlockEntity(
        cloudId = cid,
        dayOfWeek = dayOfWeek,
        timeSlot = timeSlot,
        subjectOrSkill = subjectOrSkill,
        focusType = focusType,
      )
    )
    val uid = currentUserId ?: return Result.success(Unit)
    return remote?.saveStudyBlock(
      userId = uid,
      blockId = cid,
      dayOfWeek = dayOfWeek,
      timeSlot = timeSlot,
      subjectOrSkill = subjectOrSkill,
      focusType = focusType,
      completed = false,
      isNew = true,
    ) ?: Result.success(Unit)
  }

  suspend fun toggleStudyBlock(id: Int, isCompleted: Boolean): Result<Unit> {
    val existing = db.studyBlockDao().getAllOnce().firstOrNull { it.id == id }
    db.studyBlockDao().setCompleted(id, isCompleted)
    val uid = currentUserId ?: return Result.success(Unit)
    val cid = existing?.cloudId?.takeIf { it.isNotBlank() } ?: return Result.success(Unit)
    return remote?.toggleStudyBlock(uid, cid, isCompleted) ?: Result.success(Unit)
  }

  suspend fun deleteStudyBlock(id: Int): Result<Unit> {
    val existing = db.studyBlockDao().getAllOnce().firstOrNull { it.id == id }
    db.studyBlockDao().deleteById(id)
    val uid = currentUserId ?: return Result.success(Unit)
    val cid = existing?.cloudId?.takeIf { it.isNotBlank() } ?: return Result.success(Unit)
    return remote?.deleteStudyBlock(uid, cid) ?: Result.success(Unit)
  }

  suspend fun addLearningLog(
    topic: String,
    minutesSpent: Int,
    note: String,
    confidence: String,
  ): Result<Unit> {
    val todayIso = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    val nowMillis = System.currentTimeMillis()
    val cid = newCloudId("log")
    db.learningLogDao().insert(
      LearningLogEntity(
        cloudId = cid,
        dateIso = todayIso,
        topic = topic,
        minutesSpent = minutesSpent,
        note = note,
        confidence = confidence,
        createdAtMillis = nowMillis,
      )
    )
    val uid = currentUserId ?: return Result.success(Unit)
    return remote?.saveLearningLog(
      userId = uid,
      logId = cid,
      dateIso = todayIso,
      topic = topic,
      minutesSpent = minutesSpent,
      note = note,
      confidence = confidence,
      createdAtMillis = nowMillis,
    ) ?: Result.success(Unit)
  }

  suspend fun deleteLearningLog(id: Int): Result<Unit> {
    val existing = db.learningLogDao().getAllOnce().firstOrNull { it.id == id }
    db.learningLogDao().deleteById(id)
    val uid = currentUserId ?: return Result.success(Unit)
    val cid = existing?.cloudId?.takeIf { it.isNotBlank() } ?: return Result.success(Unit)
    return remote?.deleteLearningLog(uid, cid) ?: Result.success(Unit)
  }

  suspend fun toggleProjectStep(projectId: String, stepIndex: Int, isDone: Boolean): Result<Unit> {
    db.projectChecklistDao().upsert(
      ProjectChecklistEntity(
        projectId = projectId,
        stepIndex = stepIndex,
        isDone = isDone,
      )
    )
    val uid = currentUserId ?: return Result.success(Unit)
    return remote?.saveProjectStep(uid, projectId, stepIndex, isDone) ?: Result.success(Unit)
  }

  suspend fun saveDoubtResult(question: String, answer: String, source: String): Result<Unit> {
    val cid = newCloudId("dbt")
    val nowMillis = System.currentTimeMillis()
    db.doubtDao().insert(
      DoubtItemEntity(
        cloudId = cid,
        question = question.trim(),
        answer = answer.trim(),
        source = source,
        createdAtMillis = nowMillis,
      )
    )
    val uid = currentUserId ?: return Result.success(Unit)
    return remote?.saveDoubt(
      userId = uid,
      doubtId = cid,
      question = question.trim(),
      answer = answer.trim(),
      source = source,
      createdAtMillis = nowMillis,
    ) ?: Result.success(Unit)
  }

  suspend fun submitOfflineDoubt(question: String): Result<Unit> {
    val answer = generateOfflineDoubtLookup(question)
    return saveDoubtResult(question = question, answer = answer, source = "offline_kb")
  }

  suspend fun deleteDoubt(id: Int): Result<Unit> {
    val existing = db.doubtDao().getAllOnce().firstOrNull { it.id == id }
    db.doubtDao().deleteById(id)
    val uid = currentUserId ?: return Result.success(Unit)
    val cid = existing?.cloudId?.takeIf { it.isNotBlank() } ?: return Result.success(Unit)
    return remote?.deleteDoubt(uid, cid) ?: Result.success(Unit)
  }

  suspend fun setDarkMode(enabled: Boolean): Result<Unit> {
    prefs.toggleDarkMode(enabled)
    return syncPrefsToCloud()
  }

  suspend fun setTeluguScript(enabled: Boolean): Result<Unit> {
    prefs.toggleTeluguScript(enabled)
    return syncPrefsToCloud()
  }

  suspend fun updateExamTarget(name: String, dateMillis: Long): Result<Unit> {
    prefs.updateExamTarget(name, dateMillis)
    return syncPrefsToCloud()
  }

  suspend fun setEnglishLessonIndex(index: Int): Result<Unit> {
    prefs.setEnglishLessonIndex(index)
    return syncPrefsToCloud()
  }

  suspend fun markEnglishQuizDone(lessonId: Int): Result<Unit> {
    prefs.markEnglishQuizDone(lessonId)
    return syncPrefsToCloud()
  }

  suspend fun updateReminderSettings(enabled: Boolean, hour: Int, minute: Int): Result<Unit> {
    prefs.updateReminderSettings(enabled, hour, minute)
    return syncPrefsToCloud()
  }

  private suspend fun syncPrefsToCloud(): Result<Unit> {
    val uid = currentUserId ?: return Result.success(Unit)
    val fs = remote ?: return Result.success(Unit)
    val current = prefs.prefsFlow.first()
    return fs.upsertUserSettings(
      userId = uid,
      darkMode = current.isDarkMode,
      useTeluguScript = current.useTeluguScript,
      examName = current.examName,
      examDateMillis = current.examDateMillis,
      englishLessonIndex = current.englishLessonIndex,
      completedEnglishQuizIds = current.completedEnglishQuizIds.toList(),
      remindersEnabled = current.remindersEnabled,
      reminderHour = current.reminderHour,
      reminderMinute = current.reminderMinute,
    )
  }

  suspend fun setSkillStatus(skillId: String, status: SkillStatus): Result<Unit> {
    val now = System.currentTimeMillis()
    db.skillProgressDao().upsert(
      SkillProgressEntity(
        skillId = skillId,
        status = status.key,
        updatedAtMillis = now,
      )
    )
    val uid = currentUserId ?: return Result.success(Unit)
    return remote?.saveSkillProgress(uid, skillId, status.key, now) ?: Result.success(Unit)
  }

  fun observeGuideMessagesForSession(sessionId: String): Flow<List<GuideMessageEntity>> =
    db.guideChatDao().observeMessagesForSession(sessionId)

  suspend fun getGuideMessagesOnce(sessionId: String): List<GuideMessageEntity> =
    db.guideChatDao().getMessagesForSessionOnce(sessionId)

  suspend fun upsertGuideSession(session: GuideSessionEntity): Result<Unit> {
    db.guideChatDao().upsertSession(session)
    val uid = currentUserId ?: return Result.success(Unit)
    return remote?.saveGuideSession(
      userId = uid,
      sessionId = session.sessionId,
      title = session.title,
      createdAtMillis = session.createdAtMillis,
      updatedAtMillis = session.updatedAtMillis,
    ) ?: Result.success(Unit)
  }

  suspend fun deleteGuideSession(sessionId: String): Result<Unit> {
    db.guideChatDao().deleteMessagesForSession(sessionId)
    db.guideChatDao().deleteSessionById(sessionId)
    val uid = currentUserId ?: return Result.success(Unit)
    return remote?.deleteGuideSession(uid, sessionId) ?: Result.success(Unit)
  }

  suspend fun upsertGuideMessage(message: GuideMessageEntity): Result<Unit> {
    val cleanText = message.text.trim()
    if (cleanText.isEmpty()) return Result.success(Unit)
    val safeMsg = message.copy(text = cleanText.take(16000))
    db.guideChatDao().upsertMessage(safeMsg)
    val uid = currentUserId ?: return Result.success(Unit)
    return remote?.saveGuideMessage(
      userId = uid,
      messageId = safeMsg.messageId,
      sessionId = safeMsg.sessionId,
      role = safeMsg.role,
      text = safeMsg.text,
      feedback = safeMsg.feedback,
      createdAtMillis = safeMsg.createdAtMillis,
    ) ?: Result.success(Unit)
  }

  suspend fun updateGuideMessageFeedback(messageId: String, feedback: String): Result<Unit> {
    db.guideChatDao().updateMessageFeedback(messageId, feedback)
    val uid = currentUserId ?: return Result.success(Unit)
    return remote?.updateGuideMessageFeedback(uid, messageId, feedback) ?: Result.success(Unit)
  }

  suspend fun deleteGuideMessage(messageId: String): Result<Unit> {
    db.guideChatDao().deleteMessageById(messageId)
    val uid = currentUserId ?: return Result.success(Unit)
    return remote?.deleteGuideMessage(uid, messageId) ?: Result.success(Unit)
  }

  private fun newCloudId(prefix: String): String =
    "${prefix}_${UUID.randomUUID().toString().replace("-", "").take(16)}"
}
