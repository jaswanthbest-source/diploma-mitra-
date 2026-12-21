package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AP_SBTET_C23_CME_SUBJECTS
import com.example.data.C23Subject
import com.example.data.DailyEnglishLesson
import com.example.data.EDITABLE_ENGLISH_LESSONS
import com.example.data.EDITABLE_TOPICS
import com.example.data.SimpleTopic
import com.example.data.local.DynamicCurriculumEntity
import com.example.ui.DiplomaUiState
import com.example.ui.components.DepartmentCreditPlaque
import com.example.ui.components.PillBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.SuccessEmerald
import com.example.util.EnglishSpeaker
import com.example.util.rememberEnglishSpeaker
import kotlinx.coroutines.launch

@Composable
fun LearnScreen(
  uiState: DiplomaUiState,
  onNextEnglishLesson: () -> Unit,
  onCompleteEnglishQuiz: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val listState = rememberLazyListState()
  val coroutineScope = rememberCoroutineScope()
  val speaker = rememberEnglishSpeaker()

  val categories = remember { listOf("All") + EDITABLE_TOPICS.map { it.category }.distinct() }
  var selectedCategory by rememberSaveable { mutableStateOf("All") }
  val expandedTenglishMap = remember { mutableStateMapOf<String, Boolean>() }

  val c23Semesters = remember { listOf("All", "Sem 3", "Sem 4", "Sem 5", "Sem 6") }
  var selectedSemester by rememberSaveable { mutableStateOf("All") }
  var activeOfflineSheetSubject by remember { mutableStateOf<C23Subject?>(null) }

  val filteredTopics =
    remember(selectedCategory) {
      if (selectedCategory == "All") EDITABLE_TOPICS
      else EDITABLE_TOPICS.filter { it.category == selectedCategory }
    }

  val filteredC23Subjects =
    remember(selectedSemester) {
      if (selectedSemester == "All") AP_SBTET_C23_CME_SUBJECTS
      else AP_SBTET_C23_CME_SUBJECTS.filter { it.semester == selectedSemester }
    }

  val syncedTopicsAndNotes =
    remember(uiState.dynamicCurriculum) {
      uiState.dynamicCurriculum.filter { it.itemType != "resource" }
    }

  val activeLesson = EDITABLE_ENGLISH_LESSONS[uiState.englishLessonIndex]
  val isQuizDone = uiState.completedEnglishQuizIds.contains(activeLesson.id.toString())

  LazyColumn(
    state = listState,
    modifier = modifier.fillMaxSize().testTag("learn_lazy_list"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(20.dp),
  ) {
    // HOD & DESIGNER CREDIT PLAQUE AT TOP OF PAGE
    item {
      DepartmentCreditPlaque()
    }

    // 1. HERO SECTION
    item {
      HeroBannerCard(
        streakDays = uiState.streakDays,
        useTeluguScript = uiState.useTeluguScript,
        onStartLearningClick = {
          coroutineScope.launch { listState.animateScrollToItem(2) }
        },
      )
    }

    // 2. SIMPLE EXPLANATIONS HEADER + CATEGORY CHIPS
    item {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader(
          icon = Icons.Rounded.Psychology,
          title = if (uiState.useTeluguScript) "సులభమైన వివరణలు (Simple Concepts)" else "Simple Explanations",
          subtitle =
            if (uiState.useTeluguScript)
              "కష్టమైన టెక్నికల్ టాపిక్స్ సులభమైన ఇంగ్లీష్ + తెలుగులో నేర్చుకోండి."
            else "Tough concepts broken down with real-life examples & light Tenglish.",
        )
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          categories.forEach { category ->
            FilterChip(
              selected = selectedCategory == category,
              onClick = { selectedCategory = category },
              label = { Text(category) },
            )
          }
        }
      }
    }

    // TOPIC CARDS
    items(filteredTopics, key = { it.id }) { topic ->
      SimpleTopicCard(
        topic = topic,
        useTeluguScript = uiState.useTeluguScript,
        speaker = speaker,
        isTenglishExpanded = expandedTenglishMap[topic.id] == true,
        onToggleTenglish = {
          expandedTenglishMap[topic.id] = !(expandedTenglishMap[topic.id] ?: false)
        },
      )
    }

    // 6. ENGLISH PRACTICE ("Daily 5 minutes" widget)
    item {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader(
          icon = Icons.Outlined.Translate,
          title = if (uiState.useTeluguScript) "రోజుకు 5 నిమిషాల ఇంగ్లీష్" else "Daily 5-Min English",
          subtitle = "Small daily practice — no grammar fear, just simple confidence!",
        )
        DailyEnglishWidget(
          lesson = activeLesson,
          useTeluguScript = uiState.useTeluguScript,
          speaker = speaker,
          isCompleted = isQuizDone,
          completedCount = uiState.completedEnglishQuizIds.size,
          totalLessons = EDITABLE_ENGLISH_LESSONS.size,
          onQuizCorrect = { onCompleteEnglishQuiz(activeLesson.id) },
          onNextLesson = onNextEnglishLesson,
        )
      }
    }

    // LIVE SYNCED CURRICULUM UPDATES (WHEN PUBLISHED IN FIRESTORE & CACHED IN ROOM)
    if (syncedTopicsAndNotes.isNotEmpty()) {
      item {
        SectionHeader(
          icon = Icons.Rounded.CloudSync,
          title = "Live Curriculum Updates",
          subtitle = "Synced from cloud & saved locally for offline reading.",
        )
      }
      items(syncedTopicsAndNotes, key = { "dyn_${it.id}" }) { dynItem ->
        DynamicCurriculumUpdateCard(
          item = dynItem,
          useTeluguScript = uiState.useTeluguScript,
        )
      }
    }

    // VERIFIED AP SBTET C-23 CME CURRICULUM (SEMESTERS 3 TO 6) + OFFLINE CHEAT SHEETS
    item {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader(
          icon = Icons.AutoMirrored.Rounded.MenuBook,
          title =
            if (uiState.useTeluguScript) "AP SBTET C-23 CME సిలబస్ (Sem 3–6)"
            else "AP SBTET C-23 CME Syllabus",
          subtitle = "Verified 2nd & Final Year Computer Engineering subjects + offline notes.",
        )
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          c23Semesters.forEach { sem ->
            FilterChip(
              selected = selectedSemester == sem,
              onClick = { selectedSemester = sem },
              modifier = Modifier.testTag("c23_sem_filter_$sem"),
              label = { Text(sem) },
            )
          }
        }
      }
    }

    items(filteredC23Subjects, key = { it.code }) { subject ->
      C23SubjectCard(
        subject = subject,
        useTeluguScript = uiState.useTeluguScript,
        onReadOfflineNotes = { activeOfflineSheetSubject = subject },
      )
    }

    item { Spacer(modifier = Modifier.height(16.dp)) }
  }

  activeOfflineSheetSubject?.let { subject ->
    AlertDialog(
      onDismissRequest = { activeOfflineSheetSubject = null },
      title = {
        Text(
          text = "${subject.code} • ${subject.title}",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
        )
      },
      text = {
        Column(
          modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          PillBadge(
            text = "${subject.semester} • ${subject.category} • Offline Ready",
            containerColor = SuccessEmerald.copy(alpha = 0.16f),
            contentColor = SuccessEmerald,
          )
          Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
          ) {
            Text(
              text = subject.offlineCheatSheet,
              style = MaterialTheme.typography.bodyMedium,
              modifier = Modifier.fillMaxWidth().padding(14.dp),
            )
          }
          Surface(
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
          ) {
            Text(
              text =
                if (uiState.useTeluguScript) subject.teluguUnicodeTip
                else subject.tenglishTip,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.fillMaxWidth().padding(12.dp),
            )
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { activeOfflineSheetSubject = null }) {
          Text("Close")
        }
      },
    )
  }
}

@Composable
private fun HeroBannerCard(
  streakDays: Int,
  useTeluguScript: Boolean,
  onStartLearningClick: () -> Unit,
) {
  val primaryColor = MaterialTheme.colorScheme.primary
  val secondaryColor = MaterialTheme.colorScheme.secondary
  val gradient =
    remember(primaryColor, secondaryColor) {
      Brush.linearGradient(colors = listOf(primaryColor, secondaryColor))
    }
  Card(
    shape = MaterialTheme.shapes.extraLarge,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Box(modifier = Modifier.background(gradient).padding(22.dp)) {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          PillBadge(
            text = if (useTeluguScript) "100% ఉచితం • తెలుగు + English" else "100% Free • Telugu-Friendly",
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
          )
          if (streakDays > 0) {
            PillBadge(
              text = "$streakDays day streak",
              containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
              contentColor = MaterialTheme.colorScheme.primary,
            )
          }
        }

        Text(
          text =
            if (useTeluguScript) "డిప్లొమా తర్వాత క్లారిటీ లేదా? టెన్షన్ వద్దు!"
            else "Diploma tarvata clarity leda? Tension oddu!",
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onPrimary,
        )

        Text(
          text =
            if (useTeluguScript)
              "కోర్ ఇంజనీరింగ్, AP SBTET C-23 సబ్జెక్టులు, GOALS జాబ్ రోడ్‌మ్యాప్ మరియు ఇంగ్లీష్ ప్రాక్టీస్ పూర్తిగా ఫ్రీగా నేర్చుకోండి."
            else
              "Core subjects, AP SBTET C-23 notes, GOALS job targets & daily English — anni tension lekunda ikkade nerchuko!",
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.92f),
        )

        Button(
          onClick = onStartLearningClick,
          modifier = Modifier.testTag("start_learning_button"),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.tertiary,
              contentColor = MaterialTheme.colorScheme.onTertiary,
            ),
          shape = MaterialTheme.shapes.medium,
        ) {
          Icon(
            imageVector = Icons.Rounded.School,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(if (useTeluguScript) "చదువు ప్రారంభించండి" else "Start Learning")
          Spacer(modifier = Modifier.width(6.dp))
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun SimpleTopicCard(
  topic: SimpleTopic,
  useTeluguScript: Boolean,
  speaker: EnglishSpeaker,
  isTenglishExpanded: Boolean,
  onToggleTenglish: () -> Unit,
) {
  val context = LocalContext.current

  ElevatedCard(
    modifier =
      Modifier.fillMaxWidth()
        .animateContentSize(
          animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
        ),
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
          text = topic.category,
          containerColor = MaterialTheme.colorScheme.secondaryContainer,
          contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        )
      }

      Text(
        text = topic.title,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )

      Text(
        text = topic.simpleExplanation,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )

      // Real-life analogy box
      Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          verticalAlignment = Alignment.Top,
        ) {
          Icon(
            imageVector = Icons.Outlined.Lightbulb,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.size(22.dp).padding(top = 2.dp),
          )
          Spacer(modifier = Modifier.width(10.dp))
          Column {
            Text(
              text = "Real-Life Analogy",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onTertiaryContainer,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = topic.realLifeAnalogy,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }

      // Expandable "Explain again, more simply" button
      OutlinedButton(
        onClick = onToggleTenglish,
        modifier = Modifier.fillMaxWidth().testTag("explain_simpler_${topic.id}"),
        shape = MaterialTheme.shapes.medium,
      ) {
        Icon(
          imageVector =
            if (isTenglishExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
          contentDescription = null,
          modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text =
            when {
              isTenglishExpanded && useTeluguScript -> "తెలుగు వివరణ దాచండి"
              isTenglishExpanded -> "Hide simple Tenglish"
              useTeluguScript -> "మరింత సులభంగా తెలుగులో వివరించండి"
              else -> "Explain again, more simply"
            }
        )
      }

      AnimatedVisibility(visible = isTenglishExpanded) {
        Surface(
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
        ) {
          Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text =
                  if (useTeluguScript && topic.simplerTeluguUnicode.isNotBlank())
                    "సులభమైన తెలుగు వివరణ (Simple Telugu)"
                  else "Super Simple Tenglish Version",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.weight(1f),
              )
              if (topic.simplerTeluguUnicode.isNotBlank()) {
                IconButton(
                  onClick = {
                    if (!speaker.speakTelugu(topic.simplerTeluguUnicode)) {
                      Toast.makeText(
                        context,
                        "Telugu voice data is not installed — tap 'Install Voices' in Daily English.",
                        Toast.LENGTH_SHORT,
                      ).show()
                    }
                  },
                ) {
                  Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = "Listen to explanation in Telugu",
                    tint = MaterialTheme.colorScheme.primary,
                  )
                }
              }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text =
                if (useTeluguScript && topic.simplerTeluguUnicode.isNotBlank())
                  topic.simplerTeluguUnicode
                else topic.simplerTenglish,
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun DynamicCurriculumUpdateCard(
  item: DynamicCurriculumEntity,
  useTeluguScript: Boolean,
) {
  ElevatedCard(
    modifier = Modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        PillBadge(
          text = "LIVE SYNC",
          containerColor = SuccessEmerald.copy(alpha = 0.16f),
          contentColor = SuccessEmerald,
        )
        if (item.semesterOrLevel.isNotBlank()) {
          PillBadge(
            text = item.semesterOrLevel,
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
          )
        }
      }
      Text(
        text = item.title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
      )
      Text(
        text = item.summary,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      val tipText =
        if (useTeluguScript && item.teluguUnicodeNote.isNotBlank()) item.teluguUnicodeNote
        else item.tenglishNote
      if (tipText.isNotBlank()) {
        Surface(
          shape = MaterialTheme.shapes.small,
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        ) {
          Text(
            text = tipText,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.fillMaxWidth().padding(10.dp),
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun C23SubjectCard(
  subject: C23Subject,
  useTeluguScript: Boolean,
  onReadOfflineNotes: () -> Unit,
) {
  ElevatedCard(
    modifier = Modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        PillBadge(
          text = subject.code,
          containerColor = MaterialTheme.colorScheme.primaryContainer,
          contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        )
        PillBadge(
          text = subject.semester,
          containerColor = MaterialTheme.colorScheme.secondaryContainer,
          contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        )
        PillBadge(
          text = subject.category,
          containerColor = MaterialTheme.colorScheme.tertiaryContainer,
          contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        )
      }

      Text(
        text = subject.title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
      )

      Text(
        text = subject.keyUnits,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
      ) {
        Text(
          text = if (useTeluguScript) subject.teluguUnicodeTip else subject.tenglishTip,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onPrimaryContainer,
          modifier = Modifier.fillMaxWidth().padding(10.dp),
        )
      }

      OutlinedButton(
        onClick = onReadOfflineNotes,
        modifier = Modifier.fillMaxWidth().testTag("c23_offline_notes_${subject.code}"),
        shape = MaterialTheme.shapes.medium,
      ) {
        Icon(
          imageVector = Icons.Outlined.Description,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text("Read Offline Cheat Sheet")
      }
    }
  }
}

@Composable
private fun DailyEnglishWidget(
  lesson: DailyEnglishLesson,
  useTeluguScript: Boolean,
  speaker: EnglishSpeaker,
  isCompleted: Boolean,
  completedCount: Int,
  totalLessons: Int,
  onQuizCorrect: () -> Unit,
  onNextLesson: () -> Unit,
) {
  var selectedOption by rememberSaveable(lesson.id) { mutableIntStateOf(-1) }
  val context = LocalContext.current

  ElevatedCard(
    modifier = Modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        PillBadge(
          text = "Word ${lesson.id + 1} of $totalLessons",
          containerColor = MaterialTheme.colorScheme.primaryContainer,
          contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        )
        Text(
          text = "$completedCount/$totalLessons mastered",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.secondary,
        )
      }

      // Device voice status + Install voices helper when missing
      Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = speaker.voiceStatusMessage,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
          )
          if (!speaker.englishReady || !speaker.teluguReady) {
            TextButton(
              onClick = {
                if (!speaker.openInstallVoiceData(context)) {
                  Toast.makeText(
                    context,
                    "Open Android Settings > Text-to-speech output to install voices.",
                    Toast.LENGTH_SHORT,
                  ).show()
                }
              },
              modifier = Modifier.testTag("install_tts_voices_button"),
            ) {
              Text("Install Voices")
            }
          }
        }
      }

      // Word highlight + TTS button
      Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
      ) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = lesson.word,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
              )
              Text(
                text = "Say it: ${lesson.pronunciationHint}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            IconButton(
              onClick = {
                if (!speaker.speakEnglish(lesson.word)) {
                  Toast.makeText(
                    context,
                    "Voice pronunciation unavailable on this device — read '${lesson.pronunciationHint}' aloud!",
                    Toast.LENGTH_SHORT,
                  ).show()
                }
              },
              modifier = Modifier.testTag("tts_listen_word"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = "Listen to word pronunciation",
                tint = MaterialTheme.colorScheme.primary,
              )
            }
          }
          Spacer(modifier = Modifier.height(8.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text =
                if (useTeluguScript) "తెలుగు అర్థం: ${lesson.teluguUnicodeMeaning}"
                else "Telugu / Tenglish: ${lesson.teluguMeaning}",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.weight(1f),
            )
            IconButton(
              onClick = {
                if (!speaker.speakTelugu(lesson.teluguUnicodeMeaning)) {
                  Toast.makeText(
                    context,
                    "Telugu voice pack not installed on this device.",
                    Toast.LENGTH_SHORT,
                  ).show()
                }
              },
              modifier = Modifier.testTag("tts_listen_telugu_meaning"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = "Listen to Telugu meaning",
                tint = MaterialTheme.colorScheme.tertiary,
              )
            }
          }
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = lesson.simpleMeaning,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // Sentence + TTS Listen button
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = "Example Sentence",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.secondary,
          )
          Text(
            text = "\"${lesson.exampleSentence}\"",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
          )
        }
        IconButton(
          onClick = {
            if (!speaker.speakEnglish(lesson.exampleSentence)) {
              Toast.makeText(
                context,
                "Voice pronunciation unavailable — practice reading the sentence aloud!",
                Toast.LENGTH_SHORT,
              ).show()
            }
          },
          modifier = Modifier.testTag("tts_listen_sentence"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
            contentDescription = "Listen to example sentence",
            tint = MaterialTheme.colorScheme.secondary,
          )
        }
      }

      Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Outlined.RecordVoiceOver,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.size(22.dp),
          )
          Spacer(modifier = Modifier.width(10.dp))
          Column {
            Text(
              text = "1-Minute Speaking Task",
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onTertiaryContainer,
            )
            Text(
              text = lesson.speakingTask,
              style = MaterialTheme.typography.bodyMedium,
            )
          }
        }
      }

      // Tiny Quiz
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Rounded.Quiz,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "Tiny Check: ${lesson.quizQuestion}",
            style = MaterialTheme.typography.titleSmall,
          )
        }

        lesson.quizOptions.forEachIndexed { idx, option ->
          val isSelected = selectedOption == idx
          val isCorrect = idx == lesson.correctOptionIndex
          val borderColor =
            when {
              isSelected && isCorrect -> SuccessEmerald
              isSelected && !isCorrect -> MaterialTheme.colorScheme.error
              else -> MaterialTheme.colorScheme.outline
            }
          val bgColor =
            when {
              isSelected && isCorrect -> SuccessEmerald.copy(alpha = 0.12f)
              isSelected && !isCorrect -> MaterialTheme.colorScheme.error.copy(alpha = 0.10f)
              else -> MaterialTheme.colorScheme.surface
            }

          Surface(
            modifier =
              Modifier.fillMaxWidth()
                .clip(MaterialTheme.shapes.medium)
                .clickable {
                  selectedOption = idx
                  if (idx == lesson.correctOptionIndex) {
                    onQuizCorrect()
                  }
                }
                .testTag("english_quiz_option_$idx"),
            shape = MaterialTheme.shapes.medium,
            color = bgColor,
            border = BorderStroke(1.dp, borderColor),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = option,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f),
              )
              if (isSelected && isCorrect) {
                Icon(
                  imageVector = Icons.Rounded.CheckCircle,
                  contentDescription = "Correct",
                  tint = SuccessEmerald,
                  modifier = Modifier.size(20.dp),
                )
              }
            }
          }
        }

        if (selectedOption != -1) {
          val gotRight = selectedOption == lesson.correctOptionIndex
          Text(
            text =
              if (gotRight) lesson.quizExplanation
              else "Close try! Read the example sentence above and try another option — no worry!",
            style = MaterialTheme.typography.bodyMedium,
            color = if (gotRight) SuccessEmerald else MaterialTheme.colorScheme.error,
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (isCompleted) {
          PillBadge(
            text = "Completed today!",
            containerColor = SuccessEmerald.copy(alpha = 0.15f),
            contentColor = SuccessEmerald,
          )
        } else {
          Spacer(modifier = Modifier.width(1.dp))
        }
        TextButton(
          onClick = {
            selectedOption = -1
            onNextLesson()
          },
          modifier = Modifier.testTag("next_english_word_button"),
        ) {
          Text("Try Next Word")
          Spacer(modifier = Modifier.width(4.dp))
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }
  }
}
