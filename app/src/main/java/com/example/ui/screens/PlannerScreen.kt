package com.example.ui.screens

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.EDITABLE_PROJECTS
import com.example.data.PracticalProject
import com.example.data.local.StudyBlockEntity
import com.example.ui.DiplomaUiState
import com.example.ui.components.OfflineExportCard
import com.example.ui.components.PillBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.SuccessEmerald
import com.example.util.StudyReminderScheduler

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PlannerScreen(
  uiState: DiplomaUiState,
  onToggleProjectStep: (String, Int, Boolean) -> Unit,
  onUpdateExamTarget: (String, Int) -> Unit,
  onAddStudyBlock: (String, String, String, String) -> Unit,
  onToggleStudyBlock: (Int, Boolean) -> Unit,
  onDeleteStudyBlock: (Int) -> Unit,
  onExportText: () -> Unit,
  onPrintPdf: () -> Unit,
  modifier: Modifier = Modifier,
  onUpdateReminderSettings: (Boolean, Int, Int) -> Unit = { _, _, _ -> },
) {
  val context = LocalContext.current

  // Top switch: 0 = Study Planner (default so export/countdown are quick), 1 = Practical Projects
  var subSectionIndex by rememberSaveable { mutableIntStateOf(0) }
  var selectedDifficulty by rememberSaveable { mutableStateOf("All") }
  var selectedDayFilter by rememberSaveable { mutableStateOf("All") }

  var showAddBlockDialog by rememberSaveable { mutableStateOf(false) }
  var showEditExamDialog by rememberSaveable { mutableStateOf(false) }

  val notificationPermissionLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
      if (granted) {
        onUpdateReminderSettings(true, uiState.reminderHour, uiState.reminderMinute)
        StudyReminderScheduler.scheduleDailyReminder(
          context = context,
          hour = uiState.reminderHour,
          minute = uiState.reminderMinute,
          useTelugu = uiState.useTeluguScript,
        )
        StudyReminderScheduler.showConfirmationNotification(
          context = context,
          hour = uiState.reminderHour,
          minute = uiState.reminderMinute,
          useTelugu = uiState.useTeluguScript,
        )
      } else {
        onUpdateReminderSettings(false, uiState.reminderHour, uiState.reminderMinute)
        Toast.makeText(
          context,
          "Notification permission denied — enable it in Android Settings to get daily study reminders.",
          Toast.LENGTH_LONG,
        ).show()
      }
    }

  val enableReminderWithPermission: (Int, Int) -> Unit = { hour, minute ->
    if (StudyReminderScheduler.hasNotificationPermission(context)) {
      onUpdateReminderSettings(true, hour, minute)
      StudyReminderScheduler.scheduleDailyReminder(
        context = context,
        hour = hour,
        minute = minute,
        useTelugu = uiState.useTeluguScript,
      )
      StudyReminderScheduler.showConfirmationNotification(
        context = context,
        hour = hour,
        minute = minute,
        useTelugu = uiState.useTeluguScript,
      )
    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
  }

  val filteredProjects =
    remember(selectedDifficulty) {
      if (selectedDifficulty == "All") EDITABLE_PROJECTS
      else EDITABLE_PROJECTS.filter { it.difficulty == selectedDifficulty }
    }

  val filteredBlocks =
    remember(uiState.studyBlocks, selectedDayFilter) {
      if (selectedDayFilter == "All") uiState.studyBlocks
      else uiState.studyBlocks.filter { it.dayOfWeek == selectedDayFilter }
    }

  LazyColumn(
    modifier = modifier.fillMaxSize().testTag("planner_lazy_list"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(18.dp),
  ) {
    item {
      SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        SegmentedButton(
          selected = subSectionIndex == 0,
          onClick = { subSectionIndex = 0 },
          shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
          modifier = Modifier.testTag("planner_mode_timetable"),
        ) {
          Text("Study Planner")
        }
        SegmentedButton(
          selected = subSectionIndex == 1,
          onClick = { subSectionIndex = 1 },
          shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
          modifier = Modifier.testTag("planner_mode_projects"),
        ) {
          Text("Practical Projects")
        }
      }
    }

    if (subSectionIndex == 0) {
      // 7. STUDY PLANNER SECTION
      item {
        SectionHeader(
          icon = Icons.Outlined.CalendarMonth,
          title = if (uiState.useTeluguScript) "స్టడీ ప్లానర్ & కౌంట్‌డౌన్" else "Study Planner & Countdown",
          subtitle = "Balance college subjects, exam prep & skills without burnout.",
        )
      }

      // Exam Countdown Card
      item {
        ExamCountdownCard(
          examName = uiState.examName,
          examDateFormatted = uiState.examDateFormatted,
          daysLeft = uiState.daysUntilExam,
          onEditClick = { showEditExamDialog = true },
        )
      }

      // Daily Study Reminder Card
      item {
        StudyReminderCard(
          enabled = uiState.remindersEnabled,
          hour = uiState.reminderHour,
          minute = uiState.reminderMinute,
          useTeluguScript = uiState.useTeluguScript,
          onToggleReminder = { turnOn ->
            if (turnOn) {
              enableReminderWithPermission(uiState.reminderHour, uiState.reminderMinute)
            } else {
              onUpdateReminderSettings(false, uiState.reminderHour, uiState.reminderMinute)
              StudyReminderScheduler.cancelReminder(context)
            }
          },
          onSelectTime = { h, m ->
            if (uiState.remindersEnabled) {
              enableReminderWithPermission(h, m)
            } else {
              onUpdateReminderSettings(false, h, m)
            }
          },
        )
      }

      // Weekly Timetable Header + Add Button + Day Filter
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Weekly Timetable",
              style = MaterialTheme.typography.titleLarge,
            )
            Button(
              onClick = { showAddBlockDialog = true },
              modifier = Modifier.testTag("add_study_block_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text("Add Slot")
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            listOf("All", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").forEach { day ->
              FilterChip(
                selected = selectedDayFilter == day,
                onClick = { selectedDayFilter = day },
                label = { Text(day) },
              )
            }
          }
        }
      }

      if (filteredBlocks.isEmpty()) {
        item {
          Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(24.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = "No sessions scheduled for $selectedDayFilter",
                style = MaterialTheme.typography.titleMedium,
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "Tap 'Add Slot' to add even a small 30-minute focus session.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      } else {
        items(filteredBlocks, key = { it.id }) { block ->
          StudyBlockCard(
            block = block,
            onToggle = { onToggleStudyBlock(block.id, !block.isCompleted) },
            onDelete = { onDeleteStudyBlock(block.id) },
          )
        }
      }

      // Offline Export Card inside Study Planner
      item {
        OfflineExportCard(
          timetableCount = uiState.studyBlocks.size,
          logsCount = uiState.learningLogs.size,
          onExportText = onExportText,
          onPrintPdf = onPrintPdf,
        )
      }
    } else {
      // 5. PRACTICAL PROJECTS SECTION
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          SectionHeader(
            icon = Icons.Outlined.Build,
            title = "Practical Projects",
            subtitle = "Real mini-projects with step-by-step checklists for your resume.",
          )
          Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            listOf("All", "Beginner", "Intermediate", "Advanced").forEach { diff ->
              FilterChip(
                selected = selectedDifficulty == diff,
                onClick = { selectedDifficulty = diff },
                label = { Text(diff) },
              )
            }
          }
        }
      }

      items(filteredProjects, key = { it.id }) { project ->
        val doneSet = uiState.completedProjectSteps[project.id] ?: emptySet()
        PracticalProjectCard(
          project = project,
          completedSteps = doneSet,
          onToggleStep = { idx, checked -> onToggleProjectStep(project.id, idx, checked) },
        )
      }
    }

    item { Spacer(modifier = Modifier.height(16.dp)) }
  }

  if (showEditExamDialog) {
    EditExamTargetDialog(
      currentName = uiState.examName,
      currentDaysLeft = uiState.daysUntilExam.coerceAtLeast(1L).toInt(),
      onDismiss = { showEditExamDialog = false },
      onSave = { name, days ->
        onUpdateExamTarget(name, days)
        showEditExamDialog = false
      },
    )
  }

  if (showAddBlockDialog) {
    AddStudyBlockDialog(
      onDismiss = { showAddBlockDialog = false },
      onSave = { day, time, subject, focus ->
        onAddStudyBlock(day, time, subject, focus)
        showAddBlockDialog = false
      },
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StudyReminderCard(
  enabled: Boolean,
  hour: Int,
  minute: Int,
  useTeluguScript: Boolean,
  onToggleReminder: (Boolean) -> Unit,
  onSelectTime: (Int, Int) -> Unit,
) {
  val presets = remember { listOf(6 to 30, 17 to 30, 19 to 30, 21 to 0) }
  val timeFormatted = StudyReminderScheduler.formatTime12Hour(hour, minute)

  ElevatedCard(
    modifier = Modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Outlined.NotificationsActive,
          contentDescription = null,
          tint =
            if (enabled) SuccessEmerald
            else MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = if (useTeluguScript) "రోజువారీ స్టడీ రిమైండర్" else "Daily Study Reminder",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
          )
          Text(
            text =
              if (enabled) "Active • Scheduled around $timeFormatted daily"
              else "Off • Tap switch to get a gentle daily study alert",
            style = MaterialTheme.typography.bodySmall,
            color = if (enabled) SuccessEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Switch(
          checked = enabled,
          onCheckedChange = onToggleReminder,
          modifier = Modifier.testTag("study_reminder_switch"),
        )
      }

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        presets.forEach { (h, m) ->
          val label = StudyReminderScheduler.formatTime12Hour(h, m)
          FilterChip(
            selected = hour == h && minute == m,
            onClick = { onSelectTime(h, m) },
            modifier = Modifier.testTag("reminder_preset_${h}_${m}"),
            label = { Text(label) },
          )
        }
      }
    }
  }
}

@Composable
private fun ExamCountdownCard(
  examName: String,
  examDateFormatted: String,
  daysLeft: Long,
  onEditClick: () -> Unit,
) {
  ElevatedCard(
    modifier = Modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    colors =
      CardDefaults.elevatedCardColors(
        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
      ),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(18.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Outlined.Timer,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "Exam Countdown",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
          )
        }
        Text(
          text = examName,
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
        Text(
          text = "Target date: $examDateFormatted",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedButton(
          onClick = onEditClick,
          modifier = Modifier.testTag("edit_exam_button"),
        ) {
          Icon(
            imageVector = Icons.Outlined.Edit,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Set Exam Date")
        }
      }

      Spacer(modifier = Modifier.width(12.dp))

      Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.primary,
      ) {
        Column(
          modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text(
            text = if (daysLeft >= 0) "$daysLeft" else "0",
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onPrimary,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = if (daysLeft == 1L) "day left" else "days left",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onPrimary,
          )
        }
      }
    }
  }
}

@Composable
private fun StudyBlockCard(
  block: StudyBlockEntity,
  onToggle: () -> Unit,
  onDelete: () -> Unit,
) {
  val focusContainer =
    when (block.focusType) {
      "Skill" -> MaterialTheme.colorScheme.secondaryContainer
      "Exam Prep" -> MaterialTheme.colorScheme.tertiaryContainer
      else -> MaterialTheme.colorScheme.primaryContainer
    }
  val focusContent =
    when (block.focusType) {
      "Skill" -> MaterialTheme.colorScheme.onSecondaryContainer
      "Exam Prep" -> MaterialTheme.colorScheme.onTertiaryContainer
      else -> MaterialTheme.colorScheme.onPrimaryContainer
    }

  ElevatedCard(
    modifier = Modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.medium,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().clickable { onToggle() }.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Checkbox(
        checked = block.isCompleted,
        onCheckedChange = { onToggle() },
      )
      Spacer(modifier = Modifier.width(6.dp))
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          PillBadge(
            text = block.dayOfWeek,
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          PillBadge(
            text = block.focusType,
            containerColor = focusContainer,
            contentColor = focusContent,
          )
        }
        Text(
          text = block.subjectOrSkill,
          style = MaterialTheme.typography.titleMedium,
          textDecoration = if (block.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
          color =
            if (block.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant
            else MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = block.timeSlot,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      IconButton(onClick = onDelete) {
        Icon(
          imageVector = Icons.Outlined.DeleteOutline,
          contentDescription = "Delete study block",
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PracticalProjectCard(
  project: PracticalProject,
  completedSteps: Set<Int>,
  onToggleStep: (Int, Boolean) -> Unit,
) {
  val total = project.steps.size
  val doneCount = completedSteps.size.coerceAtMost(total)
  val progress = if (total == 0) 0f else doneCount.toFloat() / total.toFloat()

  val diffColor =
    when (project.difficulty) {
      "Beginner" -> SuccessEmerald
      "Intermediate" -> MaterialTheme.colorScheme.secondary
      else -> MaterialTheme.colorScheme.tertiary
    }

  ElevatedCard(
    modifier = Modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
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
        PillBadge(
          text = project.difficulty,
          containerColor = diffColor.copy(alpha = 0.16f),
          contentColor = diffColor,
        )
        Text(
          text = "$doneCount / $total steps",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary,
        )
      }

      Text(
        text = project.title,
        style = MaterialTheme.typography.titleLarge,
      )

      Text(
        text = project.summary,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        project.skillsLearned.forEach { skill ->
          PillBadge(
            text = skill,
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
          )
        }
      }

      LinearProgressIndicator(
        progress = { progress },
        modifier = Modifier.fillMaxWidth().height(8.dp),
      )

      Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
      ) {
        Text(
          text = "Tip: ${project.tenglishTip}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onPrimaryContainer,
          modifier = Modifier.fillMaxWidth().padding(10.dp),
        )
      }

      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        project.steps.forEachIndexed { idx, stepText ->
          val isChecked = completedSteps.contains(idx)
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .clickable { onToggleStep(idx, !isChecked) }
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Checkbox(
              checked = isChecked,
              onCheckedChange = { onToggleStep(idx, it) },
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = stepText,
              style = MaterialTheme.typography.bodyMedium,
              textDecoration = if (isChecked) TextDecoration.LineThrough else TextDecoration.None,
              color =
                if (isChecked) MaterialTheme.colorScheme.onSurfaceVariant
                else MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun EditExamTargetDialog(
  currentName: String,
  currentDaysLeft: Int,
  onDismiss: () -> Unit,
  onSave: (String, Int) -> Unit,
) {
  var name by remember { mutableStateOf(currentName) }
  var daysText by remember { mutableStateOf(currentDaysLeft.toString()) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Update Exam Countdown") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          label = { Text("Exam Name (e.g., ECET / Sem 5)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = daysText,
          onValueChange = { input -> daysText = input.filter { it.isDigit() } },
          label = { Text("Days Left from Today") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val days = daysText.toIntOrNull() ?: 21
          onSave(name, days)
        }
      ) {
        Text("Save")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancel") }
    },
  )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddStudyBlockDialog(
  onDismiss: () -> Unit,
  onSave: (String, String, String, String) -> Unit,
) {
  var selectedDay by remember { mutableStateOf("Mon") }
  var timeSlot by remember { mutableStateOf("07:00 PM - 08:00 PM") }
  var subject by remember { mutableStateOf("") }
  var focusType by remember { mutableStateOf("College") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Add Weekly Study Slot") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Day", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").forEach { d ->
            FilterChip(
              selected = selectedDay == d,
              onClick = { selectedDay = d },
              label = { Text(d) },
            )
          }
        }
        OutlinedTextField(
          value = subject,
          onValueChange = { subject = it },
          label = { Text("Subject / Skill (e.g., Java Loops)") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = timeSlot,
          onValueChange = { timeSlot = it },
          label = { Text("Time Slot") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Text("Focus Type", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          listOf("College", "Skill", "Exam Prep").forEach { type ->
            FilterChip(
              selected = focusType == type,
              onClick = { focusType = type },
              label = { Text(type) },
            )
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = { onSave(selectedDay, timeSlot, subject, focusType) },
        enabled = subject.isNotBlank(),
      ) {
        Text("Add")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancel") }
    },
  )
}
