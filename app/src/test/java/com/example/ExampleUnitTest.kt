package com.example

import com.example.data.AP_SBTET_C23_CME_SUBJECTS
import com.example.data.generateOfflineDoubtLookup
import com.example.data.local.LearningLogEntity
import com.example.data.local.StudyBlockEntity
import com.example.util.OfflineExporter
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun plainTextExport_containsTimetableAndLogs() {
    val blocks =
      listOf(
        StudyBlockEntity(
          id = 1,
          dayOfWeek = "Mon",
          timeSlot = "07:00 PM - 08:00 PM",
          subjectOrSkill = "DBMS Joins",
          focusType = "College",
          isCompleted = true,
        )
      )
    val logs =
      listOf(
        LearningLogEntity(
          id = 1,
          dateIso = "2026-12-17",
          topic = "TCP/IP Basics",
          minutesSpent = 45,
          note = "Revised waiter analogy",
          confidence = "Confident",
        )
      )

    val text =
      OfflineExporter.buildPlainTextStudyPack(
        examName = "AP ECET",
        examDateFormatted = "07 Jan 2027",
        daysUntilExam = 21,
        timetable = blocks,
        logs = logs,
        streakDays = 3,
        totalMinutes = 45,
      )

    assertTrue(text.contains("AP ECET"))
    assertTrue(text.contains("[x] 07:00 PM - 08:00 PM | DBMS Joins (College)"))
    assertTrue(text.contains("TCP/IP Basics (45 min) - Confident"))
    assertTrue(text.contains("Current Streak : 3 day(s)"))
  }

  @Test
  fun printHtmlExport_escapesHtmlAndIncludesTables() {
    val blocks =
      listOf(
        StudyBlockEntity(
          id = 1,
          dayOfWeek = "Tue",
          timeSlot = "08:00 PM",
          subjectOrSkill = "C <Pointers> & Arrays",
          focusType = "Skill",
        )
      )
    val html =
      OfflineExporter.buildPrintFriendlyHtml(
        examName = "Sem 5",
        examDateFormatted = "10 Jan 2027",
        daysUntilExam = 24,
        timetable = blocks,
        logs = emptyList(),
        streakDays = 0,
        totalMinutes = 0,
      )

    assertTrue(html.contains("C &lt;Pointers&gt; &amp; Arrays"))
    assertTrue(html.contains("Weekly Study Timetable"))
    assertTrue(html.contains("Daily Learning Logs"))
  }

  @Test
  fun doubtAnswer_providesOfflineGuidance() {
    val ecetAnswer = generateOfflineDoubtLookup("Should I write ECET or take a job?")
    assertTrue(ecetAnswer.contains("ECET"))
    val genericAnswer = generateOfflineDoubtLookup("How does recursion work?")
    assertTrue(genericAnswer.contains("Offline Guide"))
  }

  @Test
  fun c23Curriculum_includesSem3ToSem6() {
    val semesters = AP_SBTET_C23_CME_SUBJECTS.map { it.semester }.toSet()
    assertTrue(semesters.containsAll(listOf("Sem 3", "Sem 4", "Sem 5", "Sem 6")))
  }
}
