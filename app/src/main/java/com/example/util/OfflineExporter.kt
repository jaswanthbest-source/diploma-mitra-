package com.example.util

import android.content.Context
import android.net.Uri
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.data.local.LearningLogEntity
import com.example.data.local.StudyBlockEntity
import java.lang.ref.WeakReference
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object OfflineExporter {

  private val weekDays = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

  fun buildPlainTextStudyPack(
    examName: String,
    examDateFormatted: String,
    daysUntilExam: Long,
    timetable: List<StudyBlockEntity>,
    logs: List<LearningLogEntity>,
    streakDays: Int,
    totalMinutes: Int,
  ): String {
    val generatedOn = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
    val sb = StringBuilder(1024)
    sb.appendLine("====================================================")
    sb.appendLine("        DIPLOMAMITRA - OFFLINE STUDY PACK")
    sb.appendLine("   Meeku Friend Laanti Study Companion (Free Forever)")
    sb.appendLine("====================================================")
    sb.appendLine("Generated on: $generatedOn")
    sb.appendLine()
    sb.appendLine("1. EXAM COUNTDOWN")
    sb.appendLine("----------------------------------------------------")
    sb.appendLine("Target Exam : $examName")
    sb.appendLine("Exam Date   : $examDateFormatted")
    sb.appendLine(
      "Remaining   : ${if (daysUntilExam >= 0) "$daysUntilExam day(s) left" else "Exam date passed — update next goal!"}"
    )
    sb.appendLine()
    sb.appendLine("2. WEEKLY TIMETABLE")
    sb.appendLine("----------------------------------------------------")
    if (timetable.isEmpty()) {
      sb.appendLine("No study blocks added yet. Add sessions in the Study Planner tab!")
    } else {
      val grouped = timetable.groupBy { it.dayOfWeek }
      weekDays.forEach { day ->
        val dayBlocks = grouped[day].orEmpty()
        if (dayBlocks.isNotEmpty()) {
          sb.appendLine("[$day]")
          dayBlocks.forEach { block ->
            val mark = if (block.isCompleted) "[x]" else "[ ]"
            sb.appendLine("  $mark ${block.timeSlot} | ${block.subjectOrSkill} (${block.focusType})")
          }
        }
      }
    }
    sb.appendLine()
    sb.appendLine("3. DAILY LEARNING LOGS & PROGRESS")
    sb.appendLine("----------------------------------------------------")
    sb.appendLine("Current Streak : $streakDays day(s)")
    sb.appendLine("Total Studied  : $totalMinutes minute(s) across ${logs.size} log(s)")
    sb.appendLine()
    if (logs.isEmpty()) {
      sb.appendLine("No learning logs recorded yet. Log what you learned today!")
    } else {
      logs.forEachIndexed { idx, log ->
        sb.appendLine("${idx + 1}. [${log.dateIso}] ${log.topic} (${log.minutesSpent} min) - ${log.confidence}")
        if (log.note.isNotBlank()) {
          sb.appendLine("   Note: ${log.note}")
        }
      }
    }
    sb.appendLine()
    sb.appendLine("----------------------------------------------------")
    sb.appendLine("Tip: Daily oka 20-30 minutes consistent ga chadivithe chalu!")
    sb.appendLine("Keep going — Diploma tarvata bright future mee chetilone undi.")
    return sb.toString()
  }

  fun writeTextToUri(context: Context, uri: Uri, content: String): Result<Unit> {
    return runCatching {
      context.contentResolver.openOutputStream(uri)?.use { stream ->
        stream.write(content.toByteArray(Charsets.UTF_8))
        stream.flush()
      } ?: error("Could not open file output stream")
    }
  }

  fun buildPrintFriendlyHtml(
    examName: String,
    examDateFormatted: String,
    daysUntilExam: Long,
    timetable: List<StudyBlockEntity>,
    logs: List<LearningLogEntity>,
    streakDays: Int,
    totalMinutes: Int,
  ): String {
    val generatedOn = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
    val grouped = timetable.groupBy { it.dayOfWeek }
    val timetableRows =
      if (timetable.isEmpty()) {
        "<tr><td colspan='4'>No study blocks added yet.</td></tr>"
      } else {
        weekDays
          .flatMap { day -> grouped[day].orEmpty() }
          .joinToString("\n") { block ->
            val status = if (block.isCompleted) "Done" else "Planned"
            "<tr>" +
              "<td><strong>${escapeHtml(block.dayOfWeek)}</strong></td>" +
              "<td>${escapeHtml(block.timeSlot)}</td>" +
              "<td>${escapeHtml(block.subjectOrSkill)}</td>" +
              "<td>${escapeHtml(block.focusType)} &bull; $status</td>" +
              "</tr>"
          }
      }

    val logRows =
      if (logs.isEmpty()) {
        "<tr><td colspan='4'>No daily learning logs yet.</td></tr>"
      } else {
        logs.joinToString("\n") { log ->
          "<tr>" +
            "<td>${escapeHtml(log.dateIso)}</td>" +
            "<td><strong>${escapeHtml(log.topic)}</strong>" +
            (if (log.note.isNotBlank()) "<br/><span class='note'>${escapeHtml(log.note)}</span>" else "") +
            "</td>" +
            "<td>${log.minutesSpent} min</td>" +
            "<td>${escapeHtml(log.confidence)}</td>" +
            "</tr>"
        }
      }

    val countdownText =
      if (daysUntilExam >= 0) "$daysUntilExam day(s) left" else "Date passed — set next goal"

    return """
      <!DOCTYPE html>
      <html lang="en">
      <head>
        <meta charset="UTF-8" />
        <title>DiplomaMitra - Study Plan &amp; Logs</title>
        <style>
          body { font-family: sans-serif; color: #111827; margin: 24px; line-height: 1.5; }
          .header { border-bottom: 2px solid #0F766E; padding-bottom: 12px; margin-bottom: 18px; }
          h1 { margin: 0; color: #0F766E; font-size: 22px; }
          .sub { color: #475569; font-size: 13px; margin-top: 4px; }
          .stats { display: flex; gap: 16px; margin-bottom: 18px; flex-wrap: wrap; }
          .stat-box { border: 1px solid #CBD5E1; border-radius: 8px; padding: 10px 14px; min-width: 140px; }
          .stat-label { font-size: 11px; text-transform: uppercase; color: #475569; }
          .stat-val { font-size: 16px; font-weight: bold; color: #0F172A; margin-top: 2px; }
          h2 { font-size: 16px; color: #0369A1; margin-top: 22px; margin-bottom: 8px; }
          table { width: 100%; border-collapse: collapse; margin-bottom: 16px; font-size: 13px; }
          th, td { border: 1px solid #CBD5E1; padding: 8px 10px; text-align: left; vertical-align: top; }
          th { background-color: #F1F5F9; font-weight: 600; }
          .note { color: #475569; font-size: 12px; }
          .footer { margin-top: 24px; border-top: 1px dashed #CBD5E1; padding-top: 10px; font-size: 12px; color: #475569; }
        </style>
      </head>
      <body>
        <div class="header">
          <h1>DiplomaMitra &mdash; Offline Study Plan &amp; Logs</h1>
          <div class="sub">Printed on $generatedOn &bull; Safe, steady progress every day!</div>
        </div>
        <div class="stats">
          <div class="stat-box">
            <div class="stat-label">Target Exam</div>
            <div class="stat-val">${escapeHtml(examName)}</div>
            <div class="sub">${escapeHtml(examDateFormatted)} ($countdownText)</div>
          </div>
          <div class="stat-box">
            <div class="stat-label">Learning Streak</div>
            <div class="stat-val">$streakDays day(s)</div>
            <div class="sub">$totalMinutes total min studied</div>
          </div>
        </div>
        <h2>Weekly Study Timetable</h2>
        <table>
          <thead>
            <tr><th>Day</th><th>Time</th><th>Subject / Skill</th><th>Focus &amp; Status</th></tr>
          </thead>
          <tbody>
            $timetableRows
          </tbody>
        </table>
        <h2>Daily Learning Logs</h2>
        <table>
          <thead>
            <tr><th>Date</th><th>What I Learned</th><th>Time</th><th>Confidence</th></tr>
          </thead>
          <tbody>
            $logRows
          </tbody>
        </table>
        <div class="footer">
          <strong>DiplomaMitra Tip:</strong> Daily oka 20-30 minutes consistent ga practice cheyandi. No question is silly!
        </div>
      </body>
      </html>
    """.trimIndent()
  }

  private var activePrintWebViewRef: WeakReference<WebView>? = null

  fun printStudyPackHtml(context: Context, html: String, onUnavailable: () -> Unit = {}) {
    val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
    if (printManager == null) {
      onUnavailable()
      return
    }
    runCatching {
      activePrintWebViewRef?.get()?.destroy()
      val webView = WebView(context).apply {
        settings.javaScriptEnabled = false
        settings.allowFileAccess = false
        settings.allowContentAccess = false
      }
      activePrintWebViewRef = WeakReference(webView)
      webView.webViewClient =
        object : WebViewClient() {
          override fun onPageFinished(view: WebView, url: String?) {
            val adapter = view.createPrintDocumentAdapter("DiplomaMitra_Study_Pack")
            printManager.print(
              "DiplomaMitra_Study_Pack",
              adapter,
              PrintAttributes.Builder().build(),
            )
            activePrintWebViewRef?.clear()
          }
        }
      webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
    }.onFailure {
      activePrintWebViewRef?.clear()
      onUnavailable()
    }
  }

  private fun escapeHtml(text: String): String =
    text
      .replace("&", "&amp;")
      .replace("<", "&lt;")
      .replace(">", "&gt;")
      .replace("\"", "&quot;")
}
