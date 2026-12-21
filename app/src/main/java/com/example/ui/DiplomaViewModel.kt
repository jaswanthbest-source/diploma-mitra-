package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DiplomaRepository
import com.example.data.EDITABLE_ENGLISH_LESSONS
import com.example.data.SkillStatus
import com.example.data.ai.DoubtAiRepository
import com.example.data.ai.DoubtStreamEvent
import com.example.data.local.DoubtItemEntity
import com.example.data.local.DynamicCurriculumEntity
import com.example.data.local.LearningLogEntity
import com.example.data.local.SkillProgressEntity
import com.example.data.local.StudyBlockEntity
import com.example.data.local.UserPrefsState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

private const val TAG = "DiplomaViewModel"

data class DayChartBar(
  val shortLabel: String,
  val dateIso: String,
  val minutes: Int,
)

sealed interface DoubtAiUiState {
  data object Idle : DoubtAiUiState

  data object Loading : DoubtAiUiState

  data class Streaming(val question: String, val partialAnswer: String) : DoubtAiUiState

  data class Error(val message: String) : DoubtAiUiState
}

data class DiplomaUiState(
  val isCloudConnected: Boolean = false,
  val cloudSyncError: String? = null,
  val isDarkMode: Boolean = false,
  val useTeluguScript: Boolean = false,
  val remindersEnabled: Boolean = false,
  val reminderHour: Int = 19,
  val reminderMinute: Int = 30,
  val examName: String = "Diploma Sem Exams",
  val examDateMillis: Long = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(21),
  val examDateFormatted: String = "",
  val daysUntilExam: Long = 21L,
  val studyBlocks: List<StudyBlockEntity> = emptyList(),
  val learningLogs: List<LearningLogEntity> = emptyList(),
  val completedProjectSteps: Map<String, Set<Int>> = emptyMap(),
  val doubts: List<DoubtItemEntity> = emptyList(),
  val dynamicCurriculum: List<DynamicCurriculumEntity> = emptyList(),
  val englishLessonIndex: Int = 0,
  val completedEnglishQuizIds: Set<String> = emptySet(),
  val streakDays: Int = 0,
  val totalMinutesStudied: Int = 0,
  val weeklyChartBars: List<DayChartBar> = emptyList(),
  val skillStatuses: Map<String, SkillStatus> = emptyMap(),
)

class DiplomaViewModel(
  private val repository: DiplomaRepository,
  private val doubtAiRepository: DoubtAiRepository = DoubtAiRepository(),
) : ViewModel() {

  private val _cloudSyncError = MutableStateFlow<String?>(null)
  private val _doubtAiState = MutableStateFlow<DoubtAiUiState>(DoubtAiUiState.Idle)
  val doubtAiState: StateFlow<DoubtAiUiState> = _doubtAiState.asStateFlow()

  init {
    viewModelScope.launch(Dispatchers.IO) {
      repository.ensureInitialSeedData()
      if (repository.isCloudConnected) {
        repository.uploadUnsyncedLocalDataToCloud().onFailure { err ->
          _cloudSyncError.value = err.localizedMessage ?: "Cloud backup sync failed"
        }
      }
    }

    listOfNotNull(
        repository.observeCloudSyncErrors(),
        repository.observeCloudStudyBlocks(),
        repository.observeCloudLearningLogs(),
        repository.observeCloudProjectSteps(),
        repository.observeCloudDoubts(),
        repository.observeCloudCurriculum(),
        repository.observeCloudSkillProgress(),
        repository.observeCloudGuideSessions(),
        repository.observeCloudGuideMessages(),
      )
      .forEach { flow ->
        flow
          .onEach { errorMsg ->
            if (!errorMsg.isNullOrBlank()) {
              _cloudSyncError.value = errorMsg
            }
          }
          .launchIn(viewModelScope)
      }
  }

  private val coreLocalState =
    combine(
      repository.userPrefs,
      repository.studyBlocks,
      repository.learningLogs,
      repository.projectChecklist,
      repository.doubts,
    ) { prefs: UserPrefsState, blocks, logs, checklist, doubts ->
      CoreSnapshot(prefs, blocks, logs, checklist, doubts)
    }

  val uiState: StateFlow<DiplomaUiState> =
    combine(
        coreLocalState,
        repository.dynamicCurriculum,
        repository.skillProgress,
        _cloudSyncError,
      ) { core, dynamicItems, skillsList, syncErr ->
        val prefs = core.prefs
        val stepMap =
          core.checklist
            .filter { it.isDone }
            .groupBy { it.projectId }
            .mapValues { (_, items) -> items.map { it.stepIndex }.toSet() }

        val skillMap =
          skillsList.associate { entity ->
            entity.skillId to SkillStatus.fromKey(entity.status)
          }

        val daysLeft = computeDaysUntil(prefs.examDateMillis)
        val examDateText =
          SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(prefs.examDateMillis))

        val streak = computeStreakDays(core.logs)
        val totalMins = core.logs.sumOf { it.minutesSpent }
        val chartBars = computeLast7DaysBars(core.logs)
        val safeLessonIdx =
          if (EDITABLE_ENGLISH_LESSONS.isEmpty()) 0
          else prefs.englishLessonIndex.mod(EDITABLE_ENGLISH_LESSONS.size)

        DiplomaUiState(
          isCloudConnected = repository.isCloudConnected,
          cloudSyncError = syncErr,
          isDarkMode = prefs.isDarkMode,
          useTeluguScript = prefs.useTeluguScript,
          remindersEnabled = prefs.remindersEnabled,
          reminderHour = prefs.reminderHour,
          reminderMinute = prefs.reminderMinute,
          examName = prefs.examName,
          examDateMillis = prefs.examDateMillis,
          examDateFormatted = examDateText,
          daysUntilExam = daysLeft,
          studyBlocks = core.blocks,
          learningLogs = core.logs,
          completedProjectSteps = stepMap,
          doubts = core.doubts,
          dynamicCurriculum = dynamicItems,
          englishLessonIndex = safeLessonIdx,
          completedEnglishQuizIds = prefs.completedEnglishQuizIds,
          streakDays = streak,
          totalMinutesStudied = totalMins,
          weeklyChartBars = chartBars,
          skillStatuses = skillMap,
        )
      }
      .flowOn(Dispatchers.Default)
      .distinctUntilChanged()
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DiplomaUiState(isCloudConnected = repository.isCloudConnected),
      )

  private data class CoreSnapshot(
    val prefs: UserPrefsState,
    val blocks: List<StudyBlockEntity>,
    val logs: List<LearningLogEntity>,
    val checklist: List<com.example.data.local.ProjectChecklistEntity>,
    val doubts: List<DoubtItemEntity>,
  )

  fun dismissCloudSyncError() {
    _cloudSyncError.value = null
  }

  fun syncNowToCloud() {
    if (!repository.isCloudConnected) return
    viewModelScope.launch(Dispatchers.IO) {
      repository.uploadUnsyncedLocalDataToCloud().onFailure { err ->
        _cloudSyncError.value = err.localizedMessage ?: "Cloud backup failed"
      }.onSuccess {
        _cloudSyncError.value = null
      }
    }
  }

  fun toggleDarkMode(enabled: Boolean) {
    viewModelScope.launch {
      repository.setDarkMode(enabled).onFailure { err ->
        _cloudSyncError.value = err.localizedMessage
      }
    }
  }

  fun toggleTeluguScript(enabled: Boolean) {
    viewModelScope.launch {
      repository.setTeluguScript(enabled).onFailure { err ->
        _cloudSyncError.value = err.localizedMessage
      }
    }
  }

  fun updateReminderSettings(enabled: Boolean, hour: Int, minute: Int) {
    viewModelScope.launch {
      repository.updateReminderSettings(enabled, hour, minute).onFailure { err ->
        _cloudSyncError.value = err.localizedMessage
      }
    }
  }

  fun updateExamTarget(name: String, daysFromToday: Int) {
    val cleanName = name.trim().take(60).ifEmpty { "Diploma Sem Exams" }
    val clampedDays = daysFromToday.coerceIn(1, 365)
    val targetMillis = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(clampedDays.toLong())
    viewModelScope.launch(Dispatchers.IO) {
      repository.updateExamTarget(cleanName, targetMillis).onFailure { err ->
        _cloudSyncError.value = err.localizedMessage
      }
    }
  }

  fun addStudyBlock(
    dayOfWeek: String,
    timeSlot: String,
    subjectOrSkill: String,
    focusType: String,
  ) {
    val cleanSubject = subjectOrSkill.trim().take(80)
    if (cleanSubject.isEmpty()) return
    val cleanTime = timeSlot.trim().take(40).ifEmpty { "07:00 PM - 08:00 PM" }
    viewModelScope.launch(Dispatchers.IO) {
      repository
        .addStudyBlock(
          dayOfWeek = dayOfWeek,
          timeSlot = cleanTime,
          subjectOrSkill = cleanSubject,
          focusType = focusType,
        )
        .onFailure { err -> _cloudSyncError.value = err.localizedMessage }
    }
  }

  fun toggleStudyBlock(id: Int, isCompleted: Boolean) {
    viewModelScope.launch(Dispatchers.IO) {
      repository.toggleStudyBlock(id, isCompleted).onFailure { err ->
        _cloudSyncError.value = err.localizedMessage
      }
    }
  }

  fun deleteStudyBlock(id: Int) {
    viewModelScope.launch(Dispatchers.IO) {
      repository.deleteStudyBlock(id).onFailure { err ->
        _cloudSyncError.value = err.localizedMessage
      }
    }
  }

  fun addLearningLog(topic: String, minutes: Int, note: String, confidence: String) {
    val cleanTopic = topic.trim().take(100)
    if (cleanTopic.isEmpty()) return
    viewModelScope.launch(Dispatchers.IO) {
      repository
        .addLearningLog(
          topic = cleanTopic,
          minutesSpent = minutes.coerceIn(5, 600),
          note = note.trim().take(240),
          confidence = confidence,
        )
        .onFailure { err -> _cloudSyncError.value = err.localizedMessage }
    }
  }

  fun deleteLearningLog(id: Int) {
    viewModelScope.launch(Dispatchers.IO) {
      repository.deleteLearningLog(id).onFailure { err ->
        _cloudSyncError.value = err.localizedMessage
      }
    }
  }

  fun toggleProjectStep(projectId: String, stepIndex: Int, isDone: Boolean) {
    viewModelScope.launch(Dispatchers.IO) {
      repository.toggleProjectStep(projectId, stepIndex, isDone).onFailure { err ->
        _cloudSyncError.value = err.localizedMessage
      }
    }
  }

  fun setSkillStatus(skillId: String, status: SkillStatus) {
    viewModelScope.launch(Dispatchers.IO) {
      repository.setSkillStatus(skillId, status).onFailure { err ->
        _cloudSyncError.value = err.localizedMessage
      }
    }
  }

  fun askAiDoubt(question: String) {
    val cleanQuestion = question.trim().take(400)
    if (cleanQuestion.isEmpty()) return
    val useTelugu = uiState.value.useTeluguScript
    viewModelScope.launch {
      _doubtAiState.value = DoubtAiUiState.Loading
      try {
        doubtAiRepository.askDoubtStream(cleanQuestion, useTelugu).collect { event ->
          when (event) {
            DoubtStreamEvent.Loading -> _doubtAiState.value = DoubtAiUiState.Loading
            is DoubtStreamEvent.Chunk ->
              _doubtAiState.value = DoubtAiUiState.Streaming(cleanQuestion, event.partialText)
            is DoubtStreamEvent.Completed -> {
              repository.saveDoubtResult(
                question = cleanQuestion,
                answer = event.fullText,
                source = "ai",
              ).onFailure { err ->
                _cloudSyncError.value = err.localizedMessage
              }
              _doubtAiState.value = DoubtAiUiState.Idle
            }
          }
        }
      } catch (e: TimeoutCancellationException) {
        Log.e(TAG, "AI doubt request timed out", e)
        _doubtAiState.value =
          DoubtAiUiState.Error("AI Mentor timed out. Check your internet and try again.")
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Log.e(TAG, "AI doubt generation failed", e)
        _doubtAiState.value =
          DoubtAiUiState.Error(
            e.localizedMessage ?: "AI Mentor could not answer right now. Please try again."
          )
      }
    }
  }

  fun submitOfflineDoubt(question: String) {
    val cleanQuestion = question.trim().take(300)
    if (cleanQuestion.isEmpty()) return
    viewModelScope.launch(Dispatchers.IO) {
      repository.submitOfflineDoubt(cleanQuestion).onFailure { err ->
        _cloudSyncError.value = err.localizedMessage
      }
    }
  }

  fun dismissDoubtAiError() {
    _doubtAiState.value = DoubtAiUiState.Idle
  }

  fun deleteDoubt(id: Int) {
    viewModelScope.launch(Dispatchers.IO) {
      repository.deleteDoubt(id).onFailure { err ->
        _cloudSyncError.value = err.localizedMessage
      }
    }
  }

  fun nextEnglishLesson() {
    val next = (uiState.value.englishLessonIndex + 1) % EDITABLE_ENGLISH_LESSONS.size
    viewModelScope.launch {
      repository.setEnglishLessonIndex(next).onFailure { err ->
        _cloudSyncError.value = err.localizedMessage
      }
    }
  }

  fun markEnglishQuizDone(lessonId: Int) {
    viewModelScope.launch {
      repository.markEnglishQuizDone(lessonId).onFailure { err ->
        _cloudSyncError.value = err.localizedMessage
      }
    }
  }

  private fun computeDaysUntil(targetMillis: Long): Long {
    val nowCal =
      Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
      }
    val targetCal =
      Calendar.getInstance().apply {
        timeInMillis = targetMillis
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
      }
    val diff = targetCal.timeInMillis - nowCal.timeInMillis
    return TimeUnit.MILLISECONDS.toDays(diff)
  }

  private fun computeStreakDays(logs: List<LearningLogEntity>): Int {
    if (logs.isEmpty()) return 0
    val loggedDates = logs.map { it.dateIso }.toSet()
    val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val cal = Calendar.getInstance()
    val todayIso = fmt.format(cal.time)
    if (!loggedDates.contains(todayIso)) {
      cal.add(Calendar.DAY_OF_YEAR, -1)
      if (!loggedDates.contains(fmt.format(cal.time))) {
        return 0
      }
    }
    var streak = 0
    while (loggedDates.contains(fmt.format(cal.time))) {
      streak++
      cal.add(Calendar.DAY_OF_YEAR, -1)
    }
    return streak
  }

  private fun computeLast7DaysBars(logs: List<LearningLogEntity>): List<DayChartBar> {
    val isoFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val dayFmt = SimpleDateFormat("EEE", Locale.getDefault())
    val minutesByDate =
      logs.groupBy { it.dateIso }.mapValues { (_, items) -> items.sumOf { it.minutesSpent } }
    val bars = mutableListOf<DayChartBar>()
    val cal = Calendar.getInstance()
    cal.add(Calendar.DAY_OF_YEAR, -6)
    repeat(7) {
      val iso = isoFmt.format(cal.time)
      val shortDay = dayFmt.format(cal.time).take(3)
      bars.add(DayChartBar(shortLabel = shortDay, dateIso = iso, minutes = minutesByDate[iso] ?: 0))
      cal.add(Calendar.DAY_OF_YEAR, 1)
    }
    return bars
  }
}
