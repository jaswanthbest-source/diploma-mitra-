package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.OfflinePin
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.EDITABLE_DOUBTS_KB
import com.example.data.local.DoubtItemEntity
import com.example.data.local.LearningLogEntity
import com.example.ui.DayChartBar
import com.example.ui.DiplomaUiState
import com.example.ui.DoubtAiUiState
import com.example.ui.components.DepartmentCreditPlaque
import com.example.ui.components.OfflineExportCard
import com.example.ui.components.PillBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.SuccessEmerald

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProgressDoubtsScreen(
  uiState: DiplomaUiState,
  onAddLearningLog: (String, Int, String, String) -> Unit,
  onDeleteLearningLog: (Int) -> Unit,
  onSubmitDoubt: (String) -> Unit,
  onDeleteDoubt: (Int) -> Unit,
  onExportText: () -> Unit,
  onPrintPdf: () -> Unit,
  modifier: Modifier = Modifier,
  doubtAiState: DoubtAiUiState = DoubtAiUiState.Idle,
  onSubmitOfflineDoubt: (String) -> Unit = {},
  onDismissAiError: () -> Unit = {},
) {
  var subSectionIndex by rememberSaveable { mutableIntStateOf(0) }

  // Progress log form state
  var topicInput by rememberSaveable { mutableStateOf("") }
  var selectedMinutes by rememberSaveable { mutableIntStateOf(30) }
  var selectedConfidence by rememberSaveable { mutableStateOf("Getting There") }
  var noteInput by rememberSaveable { mutableStateOf("") }

  // Doubt corner form state
  var doubtInput by rememberSaveable { mutableStateOf("") }
  val isAiBusy = doubtAiState is DoubtAiUiState.Loading || doubtAiState is DoubtAiUiState.Streaming

  LazyColumn(
    modifier = modifier.fillMaxSize().testTag("progress_lazy_list"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(18.dp),
  ) {
    item {
      SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        SegmentedButton(
          selected = subSectionIndex == 0,
          onClick = { subSectionIndex = 0 },
          shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
          modifier = Modifier.testTag("tab_progress_tracker"),
        ) {
          Text("Progress Tracker")
        }
        SegmentedButton(
          selected = subSectionIndex == 1,
          onClick = { subSectionIndex = 1 },
          shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
          modifier = Modifier.testTag("tab_doubt_corner"),
        ) {
          Text("Doubt Corner")
        }
      }
    }

    if (subSectionIndex == 0) {
      // 8. PROGRESS TRACKER
      item {
        SectionHeader(
          icon = Icons.Outlined.Analytics,
          title = if (uiState.useTeluguScript) "ప్రోగ్రెస్ ట్రాకర్" else "Progress Tracker",
          subtitle = "Every 15 minutes counts. Build your streak slowly & steadily!",
        )
      }

      // Streak + Total minutes summary row
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          ElevatedCard(
            modifier = Modifier.weight(1f),
            shape = MaterialTheme.shapes.large,
            colors =
              CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
              ),
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Icon(
                imageVector = Icons.Outlined.LocalFireDepartment,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(24.dp),
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "${uiState.streakDays} Day${if (uiState.streakDays == 1) "" else "s"}",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = "Learning Streak",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          ElevatedCard(
            modifier = Modifier.weight(1f),
            shape = MaterialTheme.shapes.large,
            colors =
              CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
              ),
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Icon(
                imageVector = Icons.Outlined.Schedule,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp),
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "${uiState.totalMinutesStudied} min",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = "${uiState.learningLogs.size} total log(s)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      // Weekly Bar Chart
      item {
        WeeklyStudyBarChartCard(bars = uiState.weeklyChartBars)
      }

      // Daily "What I learned today" Log Form
      item {
        ElevatedCard(
          modifier = Modifier.fillMaxWidth(),
          shape = MaterialTheme.shapes.large,
        ) {
          Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Text(
              text = "What I learned today",
              style = MaterialTheme.typography.titleLarge,
            )
            OutlinedTextField(
              value = topicInput,
              onValueChange = { topicInput = it },
              label = { Text("Topic studied (e.g., SQL Joins, C Arrays)") },
              singleLine = true,
              modifier = Modifier.fillMaxWidth().testTag("log_topic_input"),
            )

            Text("Time Spent", style = MaterialTheme.typography.labelLarge)
            Row(
              modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              listOf(15, 30, 45, 60, 90).forEach { mins ->
                FilterChip(
                  selected = selectedMinutes == mins,
                  onClick = { selectedMinutes = mins },
                  label = { Text("$mins min") },
                )
              }
            }

            Text("How did it feel?", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              listOf("Confident", "Getting There", "Need Practice").forEach { conf ->
                FilterChip(
                  selected = selectedConfidence == conf,
                  onClick = { selectedConfidence = conf },
                  label = { Text(conf) },
                )
              }
            }

            OutlinedTextField(
              value = noteInput,
              onValueChange = { noteInput = it },
              label = { Text("Quick note for revision (optional)") },
              maxLines = 2,
              modifier = Modifier.fillMaxWidth(),
            )

            Button(
              onClick = {
                if (topicInput.isNotBlank()) {
                  onAddLearningLog(topicInput, selectedMinutes, noteInput, selectedConfidence)
                  topicInput = ""
                  noteInput = ""
                }
              },
              enabled = topicInput.isNotBlank(),
              modifier = Modifier.fillMaxWidth().testTag("save_log_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text("Save Today's Log")
            }
          }
        }
      }

      // Offline Export Card inside Progress Tracker
      item {
        OfflineExportCard(
          timetableCount = uiState.studyBlocks.size,
          logsCount = uiState.learningLogs.size,
          onExportText = onExportText,
          onPrintPdf = onPrintPdf,
        )
      }

      // Saved Logs History
      item {
        Text(
          text = "Recent Learning Logs",
          style = MaterialTheme.typography.titleLarge,
        )
      }

      if (uiState.learningLogs.isEmpty()) {
        item {
          Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(22.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = "Your notebook is ready!",
                style = MaterialTheme.typography.titleMedium,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text =
                  "Add what you studied today above — even 15 minutes builds your streak and saves offline.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      } else {
        items(uiState.learningLogs, key = { it.id }) { log ->
          LearningLogCard(
            log = log,
            onDelete = { onDeleteLearningLog(log.id) },
          )
        }
      }
    } else {
      // 9. DOUBT CORNER (AI MENTOR + OFFLINE GUIDE)
      item {
        SectionHeader(
          icon = Icons.Outlined.Forum,
          title = if (uiState.useTeluguScript) "సందేహాల కార్నర్ (AI Mentor)" else "AI Doubt Corner",
          subtitle =
            if (uiState.useTeluguScript)
              "ఏ సందేహమైనా ఇంగ్లీష్ లేదా తెలుగులో అడగండి — AI Mentor వివరిస్తుంది!"
            else "No question is silly. Ask any C-23, coding, or ECET doubt in English or Tenglish!",
        )
      }

      item {
        Surface(
          shape = MaterialTheme.shapes.large,
          color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Rounded.AutoAwesome,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.secondary,
              modifier = Modifier.size(24.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
              text =
                if (uiState.useTeluguScript)
                  "సందేహం అడగడానికి సిగ్గుపడకండి! 'Ask AI Mentor' తో కస్టమ్ సమాధానం పొందండి లేదా ఆఫ్‌లైన్ గైడ్ చూడండి."
                else
                  "Anonymous & judgment-free zone! Adagadaniki siggu padakandi — ask AI Mentor live or check Offline Quick Guide without internet.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
          }
        }
      }

      item {
        ElevatedCard(
          modifier = Modifier.fillMaxWidth(),
          shape = MaterialTheme.shapes.large,
        ) {
          Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Text(
              text = "Common doubts (tap to fill)",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
            )
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              EDITABLE_DOUBTS_KB.take(4).forEach { seed ->
                SuggestionChip(
                  onClick = { doubtInput = seed.sampleQuestion },
                  label = {
                    Text(
                      text =
                        seed.sampleQuestion.take(36) +
                          if (seed.sampleQuestion.length > 36) "..." else "",
                      style = MaterialTheme.typography.bodySmall,
                    )
                  },
                )
              }
            }

            OutlinedTextField(
              value = doubtInput,
              onValueChange = { doubtInput = it },
              label = {
                Text(
                  if (uiState.useTeluguScript) "మీ సందేహాన్ని ఇక్కడ టైప్ చేయండి (తెలుగు / Tenglish / English)..."
                  else "Type your doubt here (English, Tenglish, or C-23 topic)..."
                )
              },
              minLines = 2,
              maxLines = 4,
              modifier = Modifier.fillMaxWidth().testTag("doubt_input"),
            )

            Button(
              onClick = {
                if (doubtInput.isNotBlank()) {
                  onSubmitDoubt(doubtInput)
                  doubtInput = ""
                }
              },
              enabled = doubtInput.isNotBlank() && !isAiBusy,
              modifier = Modifier.fillMaxWidth().testTag("submit_doubt_button"),
            ) {
              if (isAiBusy) {
                CircularProgressIndicator(
                  modifier = Modifier.size(18.dp),
                  color = MaterialTheme.colorScheme.onPrimary,
                  strokeWidth = 2.dp,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Asking AI Mentor...")
              } else {
                Icon(
                  imageVector = Icons.Rounded.AutoAwesome,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Ask AI Mentor")
              }
            }

            OutlinedButton(
              onClick = {
                if (doubtInput.isNotBlank()) {
                  onSubmitOfflineDoubt(doubtInput)
                  doubtInput = ""
                }
              },
              enabled = doubtInput.isNotBlank() && !isAiBusy,
              modifier = Modifier.fillMaxWidth().testTag("offline_doubt_button"),
            ) {
              Icon(
                imageVector = Icons.Outlined.OfflinePin,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text("Offline Quick Guide")
            }
          }
        }
      }

      // Live AI Streaming / Loading / Transparent Error Status
      when (doubtAiState) {
        DoubtAiUiState.Loading -> {
          item {
            ElevatedCard(
              modifier = Modifier.fillMaxWidth().testTag("ai_loading_card"),
              shape = MaterialTheme.shapes.large,
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                  text =
                    if (uiState.useTeluguScript)
                      "AI Mentor ఆలోచిస్తోంది... దయచేసి వేచి ఉండండి."
                    else "Thinking with AI Mentor...",
                  style = MaterialTheme.typography.bodyMedium,
                )
              }
            }
          }
        }
        is DoubtAiUiState.Streaming -> {
          item {
            ElevatedCard(
              modifier = Modifier.fillMaxWidth().testTag("ai_streaming_card"),
              shape = MaterialTheme.shapes.large,
            ) {
              Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                PillBadge(
                  text = "AI Mentor • Live Reply",
                  containerColor = MaterialTheme.colorScheme.primaryContainer,
                  contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                  text = doubtAiState.question,
                  style = MaterialTheme.typography.titleSmall,
                )
                Text(
                  text = doubtAiState.partialAnswer,
                  style = MaterialTheme.typography.bodyMedium,
                )
              }
            }
          }
        }
        is DoubtAiUiState.Error -> {
          item {
            Surface(
              modifier = Modifier.fillMaxWidth().testTag("ai_error_card"),
              shape = MaterialTheme.shapes.large,
              color = MaterialTheme.colorScheme.errorContainer,
            ) {
              Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    imageVector = Icons.Rounded.ErrorOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    text = "AI Mentor Unavailable",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    fontWeight = FontWeight.Bold,
                  )
                }
                Text(
                  text = doubtAiState.message,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onErrorContainer,
                )
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.End,
                ) {
                  TextButton(onClick = onDismissAiError) {
                    Text(
                      text = "Dismiss",
                      color = MaterialTheme.colorScheme.onErrorContainer,
                    )
                  }
                }
              }
            }
          }
        }
        DoubtAiUiState.Idle -> Unit
      }

      items(uiState.doubts, key = { it.id }) { item ->
        DoubtAnswerCard(
          item = item,
          onDelete = { onDeleteDoubt(item.id) },
        )
      }
    }

    // 10. FOOTER / ABOUT SECTION
    item {
      AboutFooterCard()
    }

    item { Spacer(modifier = Modifier.height(16.dp)) }
  }
}

@Composable
private fun WeeklyStudyBarChartCard(bars: List<DayChartBar>) {
  val maxMinutes = (bars.maxOfOrNull { it.minutes } ?: 0).coerceAtLeast(60)
  val hasAnyStudy = bars.any { it.minutes > 0 }
  val primaryColor = MaterialTheme.colorScheme.primary
  val trackColor = MaterialTheme.colorScheme.surfaceVariant

  ElevatedCard(
    modifier = Modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Last 7 Days Study Minutes",
          style = MaterialTheme.typography.titleMedium,
        )
        Text(
          text = "Goal: 30m/day",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.primary,
        )
      }

      if (!hasAnyStudy) {
        Surface(
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        ) {
          Text(
            text = "Log your first study session below to light up your 7-day chart!",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth().padding(14.dp),
          )
        }
      }

      Canvas(
        modifier = Modifier.fillMaxWidth().height(120.dp),
      ) {
        if (bars.isEmpty()) return@Canvas
        val slotWidth = size.width / bars.size
        val barWidth = (slotWidth * 0.45f).coerceAtMost(40.dp.toPx())
        val maxBarHeight = size.height - 8.dp.toPx()

        bars.forEachIndexed { idx, bar ->
          val left = idx * slotWidth + (slotWidth - barWidth) / 2f
          // Background track
          drawRoundRect(
            color = trackColor,
            topLeft = Offset(left, 4.dp.toPx()),
            size = Size(barWidth, maxBarHeight),
            cornerRadius = CornerRadius(10f, 10f),
          )
          // Filled bar
          if (bar.minutes > 0) {
            val ratio = (bar.minutes.toFloat() / maxMinutes.toFloat()).coerceIn(0.08f, 1f)
            val fillH = maxBarHeight * ratio
            drawRoundRect(
              color = primaryColor,
              topLeft = Offset(left, 4.dp.toPx() + (maxBarHeight - fillH)),
              size = Size(barWidth, fillH),
              cornerRadius = CornerRadius(10f, 10f),
            )
          }
        }
      }

      Row(modifier = Modifier.fillMaxWidth()) {
        bars.forEach { bar ->
          Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text(
              text = bar.shortLabel,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (bar.minutes > 0) {
              Text(
                text = "${bar.minutes}m",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun LearningLogCard(
  log: LearningLogEntity,
  onDelete: () -> Unit,
) {
  ElevatedCard(
    modifier = Modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.medium,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalAlignment = Alignment.Top,
    ) {
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          PillBadge(
            text = log.dateIso,
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          PillBadge(
            text = "${log.minutesSpent} min",
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
          )
          PillBadge(
            text = log.confidence,
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
          )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
          text = log.topic,
          style = MaterialTheme.typography.titleMedium,
        )
        if (log.note.isNotBlank()) {
          Text(
            text = log.note,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
      IconButton(onClick = onDelete) {
        Icon(
          imageVector = Icons.Outlined.DeleteOutline,
          contentDescription = "Delete learning log",
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun DoubtAnswerCard(
  item: DoubtItemEntity,
  onDelete: () -> Unit,
) {
  val (sourceLabel, sourceBg, sourceFg) =
    when (item.source) {
      "ai" ->
        Triple(
          "AI Mentor",
          SuccessEmerald.copy(alpha = 0.16f),
          SuccessEmerald,
        )
      "starter" ->
        Triple(
          "Starter",
          MaterialTheme.colorScheme.secondaryContainer,
          MaterialTheme.colorScheme.onSecondaryContainer,
        )
      else ->
        Triple(
          "Offline Guide",
          MaterialTheme.colorScheme.tertiaryContainer,
          MaterialTheme.colorScheme.onTertiaryContainer,
        )
    }

  ElevatedCard(
    modifier = Modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            PillBadge(
              text = "Your Question",
              containerColor = MaterialTheme.colorScheme.tertiaryContainer,
              contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            )
            PillBadge(
              text = sourceLabel,
              containerColor = sourceBg,
              contentColor = sourceFg,
            )
          }
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = item.question,
            style = MaterialTheme.typography.titleMedium,
          )
        }
        IconButton(onClick = onDelete) {
          Icon(
            imageVector = Icons.Outlined.DeleteOutline,
            contentDescription = "Delete doubt",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
      HorizontalDivider()
      Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
      ) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
          Text(
            text = if (item.source == "ai") "AI Mentor Answer" else "Simple Answer",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = item.answer,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
          )
        }
      }
    }
  }
}

@Composable
private fun AboutFooterCard() {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Outlined.Info,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "About DiplomaMitra",
          style = MaterialTheme.typography.titleMedium,
        )
      }
      Text(
        text =
          "Built with care for Telugu-speaking diploma students who want clear technical concepts, practical skills, and honest career guidance — completely free, without English fear.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Outlined.Email,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.secondary,
          modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = "Community & Feedback: hello@diplomamitra.org",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.secondary,
        )
      }
      Spacer(modifier = Modifier.height(6.dp))
      DepartmentCreditPlaque()
    }
  }
}
