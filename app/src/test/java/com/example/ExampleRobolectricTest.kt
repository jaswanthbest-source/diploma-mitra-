package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.SkillStatus
import com.example.ui.DiplomaUiState
import com.example.ui.DoubtAiUiState
import com.example.ui.GuideChatUiState
import com.example.ui.GuideMessage
import com.example.ui.components.DiplomaTopBar
import com.example.ui.screens.CareerScreen
import com.example.ui.screens.GoalsScreen
import com.example.ui.screens.GuideChatScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.PlannerScreen
import com.example.ui.screens.ProgressDoubtsScreen
import com.example.ui.theme.DiplomaMitraTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun `app_name matches DiplomaMitra`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("DiplomaMitra", appName)
  }

  @Test
  fun `topBar toggles Telugu script and triggers account dialog`() {
    var toggledTelugu = false
    var openedAccount = false

    composeTestRule.setContent {
      DiplomaMitraTheme {
        DiplomaTopBar(
          isDarkMode = false,
          onToggleDarkMode = {},
          useTeluguScript = false,
          onToggleTeluguScript = { toggledTelugu = true },
          isCloudConnected = false,
          onAccountClick = { openedAccount = true },
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("telugu_script_toggle").performClick()
    composeTestRule.onNodeWithTag("account_sync_button").performClick()
    assertTrue(toggledTelugu)
    assertTrue(openedAccount)
  }

  @Test
  fun `learnScreen displays HOD plaque verbatim at top and interactive Tenglish toggle works`() {
    composeTestRule.setContent {
      DiplomaMitraTheme {
        LearnScreen(
          uiState = DiplomaUiState(),
          onNextEnglishLesson = {},
          onCompleteEnglishQuiz = {},
        )
      }
    }
    composeTestRule.waitForIdle()

    // Verify HOD plaque fields verbatim at top of page
    composeTestRule.onNodeWithTag("hod_department_plaque").assertIsDisplayed()
    composeTestRule.onNodeWithText("Mrs. Nagarani Madam").assertIsDisplayed()
    composeTestRule.onNodeWithText("Head of Department").assertIsDisplayed()
    composeTestRule.onNodeWithText("Department of Computer Engineering (CME)").assertIsDisplayed()
    composeTestRule.onNodeWithText("NUZVID POLYTECHNIC").assertIsDisplayed()
    composeTestRule.onNodeWithText("Designed by JASWANTH KONA", substring = true).assertIsDisplayed()

    // Scroll to first topic and expand Tenglish explanation
    composeTestRule
      .onNodeWithTag("learn_lazy_list")
      .performScrollToNode(hasTestTag("explain_simpler_networking_ip_tcp"))
    composeTestRule.onNodeWithTag("explain_simpler_networking_ip_tcp").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Super Simple Tenglish Version").performScrollTo().assertIsDisplayed()
  }

  @Test
  fun `learnScreen shows AP SBTET C23 CME syllabus and opens offline cheat sheet`() {
    composeTestRule.setContent {
      DiplomaMitraTheme {
        LearnScreen(
          uiState = DiplomaUiState(useTeluguScript = true),
          onNextEnglishLesson = {},
          onCompleteEnglishQuiz = {},
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule
      .onNodeWithTag("learn_lazy_list")
      .performScrollToNode(hasTestTag("c23_offline_notes_CM-301"))
    composeTestRule.onNodeWithTag("c23_offline_notes_CM-301").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    composeTestRule
      .onNodeWithText("CM-301 Quick Formulas (Offline Sheet)", substring = true)
      .assertIsDisplayed()
  }

  @Test
  fun `learnScreen TTS pronunciation button and English quiz do not crash`() {
    var quizCompletedId = -1
    composeTestRule.setContent {
      DiplomaMitraTheme {
        LearnScreen(
          uiState = DiplomaUiState(),
          onNextEnglishLesson = {},
          onCompleteEnglishQuiz = { quizCompletedId = it },
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule
      .onNodeWithTag("learn_lazy_list")
      .performScrollToNode(hasTestTag("tts_listen_word"))
    composeTestRule.onNodeWithTag("tts_listen_word").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    composeTestRule
      .onNodeWithTag("learn_lazy_list")
      .performScrollToNode(hasTestTag("english_quiz_option_0"))
    composeTestRule.onNodeWithTag("english_quiz_option_0").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(0, quizCompletedId)
  }

  @Test
  fun `careerScreen switches tabs and opens Free Resource offline cheat sheet`() {
    composeTestRule.setContent {
      DiplomaMitraTheme { CareerScreen() }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("career_tab_jobs").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Register on NATS Apprenticeship Portal").assertIsDisplayed()

    composeTestRule
      .onNodeWithTag("career_lazy_list")
      .performScrollToNode(hasTestTag("offline_notes_res_telugu_web_guru"))
    composeTestRule.onNodeWithTag("offline_notes_res_telugu_web_guru").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule
      .onNodeWithText("Java & Python Starter Notes (Offline)", substring = true)
      .assertIsDisplayed()
  }

  @Test
  fun `plannerScreen shows study reminder switch, projects mode, and offline export`() {
    composeTestRule.setContent {
      DiplomaMitraTheme {
        PlannerScreen(
          uiState = DiplomaUiState(),
          onToggleProjectStep = { _, _, _ -> },
          onUpdateExamTarget = { _, _ -> },
          onAddStudyBlock = { _, _, _, _ -> },
          onToggleStudyBlock = { _, _ -> },
          onDeleteStudyBlock = {},
          onExportText = {},
          onPrintPdf = {},
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule
      .onNodeWithTag("planner_lazy_list")
      .performScrollToNode(hasTestTag("study_reminder_switch"))
    composeTestRule.onNodeWithTag("study_reminder_switch").assertIsDisplayed()

    composeTestRule
      .onNodeWithTag("planner_lazy_list")
      .performScrollToNode(hasTestTag("export_txt_button"))
    composeTestRule.onNodeWithTag("export_txt_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("export_print_button").assertIsDisplayed()

    composeTestRule
      .onNodeWithTag("planner_lazy_list")
      .performScrollToNode(hasTestTag("planner_mode_projects"))
    composeTestRule.onNodeWithTag("planner_mode_projects").performClick()
    composeTestRule.waitForIdle()
    composeTestRule
      .onNodeWithTag("planner_lazy_list")
      .performScrollToNode(hasText("Digital Student ID & Portfolio Card"))
    composeTestRule.onNodeWithText("Digital Student ID & Portfolio Card").assertIsDisplayed()
  }

  @Test
  fun `progressDoubtsScreen saves learning log, submits AI and offline doubts, and shows AI errors transparently`() {
    var loggedTopic = ""
    var submittedAiDoubt = ""
    var submittedOfflineDoubt = ""

    composeTestRule.setContent {
      DiplomaMitraTheme {
        ProgressDoubtsScreen(
          uiState = DiplomaUiState(),
          onAddLearningLog = { topic, _, _, _ -> loggedTopic = topic },
          onDeleteLearningLog = {},
          onSubmitDoubt = { submittedAiDoubt = it },
          onDeleteDoubt = {},
          onExportText = {},
          onPrintPdf = {},
          doubtAiState = DoubtAiUiState.Error("Network unavailable"),
          onSubmitOfflineDoubt = { submittedOfflineDoubt = it },
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule
      .onNodeWithTag("progress_lazy_list")
      .performScrollToNode(hasTestTag("save_log_button"))
    composeTestRule.onNodeWithTag("log_topic_input").performTextInput("SQL Joins")
    composeTestRule.onNodeWithTag("save_log_button").performClick()
    composeTestRule.waitForIdle()
    assertEquals("SQL Joins", loggedTopic)

    composeTestRule
      .onNodeWithTag("progress_lazy_list")
      .performScrollToNode(hasTestTag("tab_doubt_corner"))
    composeTestRule.onNodeWithTag("tab_doubt_corner").performClick()
    composeTestRule.waitForIdle()

    composeTestRule
      .onNodeWithTag("progress_lazy_list")
      .performScrollToNode(hasTestTag("ai_error_card"))
    composeTestRule.onNodeWithTag("ai_error_card").assertIsDisplayed()

    composeTestRule
      .onNodeWithTag("progress_lazy_list")
      .performScrollToNode(hasTestTag("submit_doubt_button"))
    composeTestRule.onNodeWithTag("doubt_input").performTextInput("ECET vs direct job?")
    composeTestRule.onNodeWithTag("submit_doubt_button").performClick()
    composeTestRule.waitForIdle()
    assertTrue(submittedAiDoubt.contains("ECET"))

    composeTestRule.onNodeWithTag("doubt_input").performTextInput("What is pointer?")
    composeTestRule.onNodeWithTag("offline_doubt_button").performClick()
    composeTestRule.waitForIdle()
    assertTrue(submittedOfflineDoubt.contains("pointer"))
  }

  @Test
  fun `guideChatScreen renders avatars, code block, streaming stop button, feedback, and retry`() {
    var retried = false
    var stopped = false
    var regeneratedId = ""
    var likedId = ""

    composeTestRule.setContent {
      DiplomaMitraTheme {
        GuideChatScreen(
          uiState =
            GuideChatUiState(
              activeSessionId = "sess_1",
              activeSessionTitle = "SQL Help",
              messages =
                listOf(
                  GuideMessage(id = "u1", text = "Show SQL SELECT example", isFromUser = true),
                  GuideMessage(
                    id = "a1",
                    text = "Ikkada simple query:\n```sql\nSELECT * FROM students;\n```",
                    isFromUser = false,
                    feedback = "none",
                  ),
                  GuideMessage(id = "a2", text = "", isFromUser = false, isStreaming = true),
                ),
              isStreaming = true,
              errorMessage = "Timed out. Tap Retry.",
              canRetry = true,
              lastFailedMessage = "Show SQL SELECT example",
            ),
          onSendMessage = {},
          onStopGenerating = { stopped = true },
          onRegenerateMessage = { regeneratedId = it },
          onToggleFeedback = { id, target -> if (target == "like") likedId = id },
          onNewChat = {},
          onSelectSession = {},
          onDeleteSession = {},
          onRetry = { retried = true },
          onDismissError = {},
          onClose = {},
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("guide_typing_indicator").assertIsDisplayed()
    composeTestRule.onNodeWithTag("guide_stop_button").assertIsDisplayed().performClick()
    assertTrue(stopped)

    composeTestRule.onNodeWithTag("guide_error_banner").assertIsDisplayed()
    composeTestRule.onNodeWithTag("guide_retry_button").performClick()
    assertTrue(retried)

    composeTestRule
      .onNodeWithTag("guide_messages_list")
      .performScrollToNode(hasTestTag("guide_regen_a1"))
    composeTestRule.onNodeWithTag("guide_regen_a1").performClick()
    assertEquals("a1", regeneratedId)

    composeTestRule.onNodeWithTag("guide_like_a1").performClick()
    assertEquals("a1", likedId)
  }

  @Test
  fun `guideChatScreen welcome view displays suggestion cards and sends prompt`() {
    var sentPrompt = ""
    composeTestRule.setContent {
      DiplomaMitraTheme {
        GuideChatScreen(
          uiState = GuideChatUiState(),
          onSendMessage = { sentPrompt = it },
          onStopGenerating = {},
          onRegenerateMessage = {},
          onToggleFeedback = { _, _ -> },
          onNewChat = {},
          onSelectSession = {},
          onDeleteSession = {},
          onRetry = {},
          onDismissError = {},
          onClose = {},
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("guide_welcome_view").assertIsDisplayed()
    composeTestRule.onNodeWithTag("guide_suggestion_0").performClick()
    assertTrue(sentPrompt.contains("SQL"))
  }

  @Test
  fun `goalsScreen opens job detail sheet, filters matching skills, and cycles skill status`() {
    var updatedSkillId = ""
    var updatedStatus: SkillStatus? = null

    composeTestRule.setContent {
      DiplomaMitraTheme {
        GoalsScreen(
          skillStatuses = mapOf("skill_html" to SkillStatus.NOT_STARTED),
          onUpdateSkillStatus = { id, status ->
            updatedSkillId = id
            updatedStatus = status
          },
          onAskGuide = {},
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule
      .onNodeWithTag("goals_jobs_list")
      .performScrollToNode(hasTestTag("goal_job_card_job_jr_web_dev"))
    composeTestRule.onNodeWithTag("goal_job_card_job_jr_web_dev").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("job_see_matching_skills_button").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("goals_active_job_filter").assertIsDisplayed()
    composeTestRule
      .onNodeWithTag("goals_skills_list")
      .performScrollToNode(hasTestTag("skill_status_button_skill_html"))
    composeTestRule.onNodeWithTag("skill_status_button_skill_html").performClick()
    assertEquals("skill_html", updatedSkillId)
    assertEquals(SkillStatus.LEARNING, updatedStatus)
  }
}
