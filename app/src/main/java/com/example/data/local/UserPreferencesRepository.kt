package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.concurrent.TimeUnit

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "diploma_mitra_prefs")

data class UserPrefsState(
  val isDarkMode: Boolean = false,
  val useTeluguScript: Boolean = false,
  val examName: String = "Diploma Sem Exams",
  val examDateMillis: Long = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(21),
  val englishLessonIndex: Int = 0,
  val completedEnglishQuizIds: Set<String> = emptySet(),
  val hasSeededInitialData: Boolean = false,
  val remindersEnabled: Boolean = false,
  val reminderHour: Int = 19,
  val reminderMinute: Int = 30,
)

class UserPreferencesRepository(private val context: Context) {
  private object Keys {
    val DARK_MODE = booleanPreferencesKey("is_dark_mode")
    val USE_TELUGU_SCRIPT = booleanPreferencesKey("use_telugu_script")
    val EXAM_NAME = stringPreferencesKey("exam_name")
    val EXAM_DATE_MILLIS = longPreferencesKey("exam_date_millis")
    val ENGLISH_LESSON_INDEX = intPreferencesKey("english_lesson_index")
    val ENGLISH_QUIZ_DONE = stringSetPreferencesKey("english_quiz_done")
    val SEEDED_INITIAL_DATA = booleanPreferencesKey("seeded_initial_data")
    val REMINDERS_ENABLED = booleanPreferencesKey("reminders_enabled")
    val REMINDER_HOUR = intPreferencesKey("reminder_hour")
    val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
  }

  val prefsFlow: Flow<UserPrefsState> =
    context.dataStore.data.map { prefs ->
      val defaultExamDate = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(21)
      UserPrefsState(
        isDarkMode = prefs[Keys.DARK_MODE] ?: false,
        useTeluguScript = prefs[Keys.USE_TELUGU_SCRIPT] ?: false,
        examName = prefs[Keys.EXAM_NAME] ?: "Diploma Sem Exams",
        examDateMillis = prefs[Keys.EXAM_DATE_MILLIS] ?: defaultExamDate,
        englishLessonIndex = prefs[Keys.ENGLISH_LESSON_INDEX] ?: 0,
        completedEnglishQuizIds = prefs[Keys.ENGLISH_QUIZ_DONE] ?: emptySet(),
        hasSeededInitialData = prefs[Keys.SEEDED_INITIAL_DATA] ?: false,
        remindersEnabled = prefs[Keys.REMINDERS_ENABLED] ?: false,
        reminderHour = prefs[Keys.REMINDER_HOUR] ?: 19,
        reminderMinute = prefs[Keys.REMINDER_MINUTE] ?: 30,
      )
    }

  suspend fun toggleDarkMode(enabled: Boolean) {
    context.dataStore.edit { it[Keys.DARK_MODE] = enabled }
  }

  suspend fun toggleTeluguScript(enabled: Boolean) {
    context.dataStore.edit { it[Keys.USE_TELUGU_SCRIPT] = enabled }
  }

  suspend fun updateExamTarget(name: String, dateMillis: Long) {
    context.dataStore.edit {
      it[Keys.EXAM_NAME] = name
      it[Keys.EXAM_DATE_MILLIS] = dateMillis
    }
  }

  suspend fun setEnglishLessonIndex(index: Int) {
    context.dataStore.edit { it[Keys.ENGLISH_LESSON_INDEX] = index }
  }

  suspend fun markEnglishQuizDone(lessonId: Int) {
    context.dataStore.edit { prefs ->
      val current = prefs[Keys.ENGLISH_QUIZ_DONE] ?: emptySet()
      prefs[Keys.ENGLISH_QUIZ_DONE] = current + lessonId.toString()
    }
  }

  suspend fun updateReminderSettings(enabled: Boolean, hour: Int, minute: Int) {
    context.dataStore.edit {
      it[Keys.REMINDERS_ENABLED] = enabled
      it[Keys.REMINDER_HOUR] = hour.coerceIn(0, 23)
      it[Keys.REMINDER_MINUTE] = minute.coerceIn(0, 59)
    }
  }

  suspend fun applyRemoteSettings(
    darkMode: Boolean,
    useTeluguScript: Boolean,
    examName: String,
    examDateMillis: Long,
    englishLessonIndex: Int,
    completedEnglishQuizIds: Set<String>,
    remindersEnabled: Boolean,
    reminderHour: Int,
    reminderMinute: Int,
  ) {
    context.dataStore.edit {
      it[Keys.DARK_MODE] = darkMode
      it[Keys.USE_TELUGU_SCRIPT] = useTeluguScript
      it[Keys.EXAM_NAME] = examName
      it[Keys.EXAM_DATE_MILLIS] = examDateMillis
      it[Keys.ENGLISH_LESSON_INDEX] = englishLessonIndex
      it[Keys.ENGLISH_QUIZ_DONE] = completedEnglishQuizIds
      it[Keys.REMINDERS_ENABLED] = remindersEnabled
      it[Keys.REMINDER_HOUR] = reminderHour
      it[Keys.REMINDER_MINUTE] = reminderMinute
    }
  }

  suspend fun markSeeded() {
    context.dataStore.edit { it[Keys.SEEDED_INITIAL_DATA] = true }
  }
}
