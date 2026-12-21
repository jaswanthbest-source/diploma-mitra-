package com.example.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.QuestionAnswer
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.example.data.GoalsCatalog
import com.example.data.JobGroup
import com.example.data.JobOpportunity
import com.example.data.RequiredSkill
import com.example.data.SkillStatus
import com.example.ui.components.PillBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.SuccessEmerald

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalsScreen(
  skillStatuses: Map<String, SkillStatus>,
  onUpdateSkillStatus: (String, SkillStatus) -> Unit,
  onAskGuide: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var selectedSubTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Jobs, 1 = Skills
  var activeJobDetail by remember { mutableStateOf<JobOpportunity?>(null) }
  var highlightedJobId by rememberSaveable { mutableStateOf<String?>(null) }
  val expandedSkills = remember { mutableStateMapOf<String, Boolean>() }

  val highlightedJob = remember(highlightedJobId) { GoalsCatalog.findJob(highlightedJobId) }
  val completedCount =
    remember(skillStatuses) {
      GoalsCatalog.SKILLS.count { skillStatuses[it.id] == SkillStatus.COMPLETED }
    }
  val learningCount =
    remember(skillStatuses) {
      GoalsCatalog.SKILLS.count { skillStatuses[it.id] == SkillStatus.LEARNING }
    }
  val notStartedCount = (GoalsCatalog.SKILLS.size - completedCount - learningCount).coerceAtLeast(0)
  val totalSkills = GoalsCatalog.SKILLS.size

  val openUrl: (String) -> Unit = { url ->
    runCatching {
      val intent = Intent(Intent.ACTION_VIEW, url.toUri())
      context.startActivity(intent)
    }.onFailure {
      Toast.makeText(context, "Link open avvaledu. Browser check cheyyi.", Toast.LENGTH_SHORT).show()
    }
  }

  Column(modifier = modifier.fillMaxSize().testTag("goals_screen")) {
    // Switchable Tabs: Jobs & Required Skills
    SecondaryTabRow(selectedTabIndex = selectedSubTab) {
      Tab(
        selected = selectedSubTab == 0,
        onClick = { selectedSubTab = 0 },
        modifier = Modifier.testTag("goals_tab_jobs"),
        text = { Text("Job Opportunities", fontWeight = FontWeight.SemiBold) },
        icon = {
          Icon(
            imageVector = Icons.Rounded.Work,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
        },
      )
      Tab(
        selected = selectedSubTab == 1,
        onClick = { selectedSubTab = 1 },
        modifier = Modifier.testTag("goals_tab_skills"),
        text = { Text("Required Skills", fontWeight = FontWeight.SemiBold) },
        icon = {
          Icon(
            imageVector = Icons.Rounded.Code,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
        },
      )
    }

    Crossfade(
      targetState = selectedSubTab,
      animationSpec = tween(durationMillis = 180),
      label = "goals_subtab",
    ) { tab ->
      if (tab == 0) {
        GoalsJobsList(
          skillStatuses = skillStatuses,
          completedCount = completedCount,
          learningCount = learningCount,
          totalSkills = totalSkills,
          onJobClick = { activeJobDetail = it },
          onJumpToSkills = {
            highlightedJobId = null
            selectedSubTab = 1
          },
        )
      } else {
        GoalsSkillsList(
          skillStatuses = skillStatuses,
          highlightedJob = highlightedJob,
          completedCount = completedCount,
          learningCount = learningCount,
          notStartedCount = notStartedCount,
          expandedSkills = expandedSkills,
          onClearJobFilter = { highlightedJobId = null },
          onCycleStatus = { skillId ->
            val current = skillStatuses[skillId] ?: SkillStatus.NOT_STARTED
            onUpdateSkillStatus(skillId, current.next())
          },
          onToggleExpand = { skillId ->
            expandedSkills[skillId] = !(expandedSkills[skillId] ?: false)
          },
          onOpenUrl = openUrl,
          onAskGuide = onAskGuide,
        )
      }
    }
  }

  activeJobDetail?.let { job ->
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
      onDismissRequest = { activeJobDetail = null },
      sheetState = sheetState,
    ) {
      JobDetailSheetContent(
        job = job,
        skillStatuses = skillStatuses,
        onOpenUrl = openUrl,
        onSeeMatchingSkills = {
          highlightedJobId = job.id
          activeJobDetail = null
          selectedSubTab = 1
        },
        onAskGuide = {
          activeJobDetail = null
          onAskGuide(
            "Naaku ${job.title} target undi. Simple Tenglish lo 30-day beginner plan & top interview tips cheppu!"
          )
        },
      )
    }
  }
}

@Composable
private fun GoalsJobsList(
  skillStatuses: Map<String, SkillStatus>,
  completedCount: Int,
  learningCount: Int,
  totalSkills: Int,
  onJobClick: (JobOpportunity) -> Unit,
  onJumpToSkills: () -> Unit,
) {
  val privateJobs = remember { GoalsCatalog.JOBS.filter { it.group == JobGroup.PRIVATE_IT } }
  val govtJobs = remember { GoalsCatalog.JOBS.filter { it.group == JobGroup.GOVT } }
  val progressRatio =
    if (totalSkills == 0) 0f
    else ((completedCount + learningCount * 0.4f) / totalSkills).coerceIn(0f, 1f)

  LazyColumn(
    modifier = Modifier.fillMaxSize().testTag("goals_jobs_list"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    item {
      GoalsHeroCard(
        completedCount = completedCount,
        learningCount = learningCount,
        totalSkills = totalSkills,
        progressRatio = progressRatio,
        onJumpToSkills = onJumpToSkills,
      )
    }

    item {
      SectionHeader(
        icon = Icons.Rounded.Work,
        title = JobGroup.PRIVATE_IT.label,
        subtitle = JobGroup.PRIVATE_IT.tenglishSubtitle,
      )
    }

    items(privateJobs, key = { it.id }) { job ->
      JobOpportunityCard(
        job = job,
        skillStatuses = skillStatuses,
        badgeColor = MaterialTheme.colorScheme.secondaryContainer,
        badgeContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        onClick = { onJobClick(job) },
      )
    }

    item {
      Spacer(modifier = Modifier.height(4.dp))
      SectionHeader(
        icon = Icons.Rounded.AccountBalance,
        title = JobGroup.GOVT.label,
        subtitle = JobGroup.GOVT.tenglishSubtitle,
      )
    }

    items(govtJobs, key = { it.id }) { job ->
      JobOpportunityCard(
        job = job,
        skillStatuses = skillStatuses,
        badgeColor = MaterialTheme.colorScheme.tertiaryContainer,
        badgeContentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        onClick = { onJobClick(job) },
      )
    }

    item {
      Spacer(modifier = Modifier.height(72.dp))
    }
  }
}

@Composable
private fun GoalsHeroCard(
  completedCount: Int,
  learningCount: Int,
  totalSkills: Int,
  progressRatio: Float,
  onJumpToSkills: () -> Unit,
) {
  val primary = MaterialTheme.colorScheme.primary
  val secondary = MaterialTheme.colorScheme.secondary
  val gradient = remember(primary, secondary) { Brush.linearGradient(listOf(primary, secondary)) }

  Card(
    shape = MaterialTheme.shapes.extraLarge,
    colors = CardDefaults.cardColors(containerColor = primary),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.background(gradient).padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      PillBadge(
        text = "Your Career Goals • C-23 Friendly",
        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
      )
      Text(
        text = "Nee target job fix chesko, step by step ready avudam!",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onPrimary,
      )
      Text(
        text =
          "Oka job card tap cheyyi — salary, eligibility, exam pattern & matching skills anni okachote chudochu.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f),
      )
      LinearProgressIndicator(
        progress = { progressRatio },
        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(8.dp)),
        color = MaterialTheme.colorScheme.tertiary,
        trackColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.25f),
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "$completedCount/$totalSkills skills ready • $learningCount learning",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onPrimary,
        )
        Surface(
          onClick = onJumpToSkills,
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
          modifier = Modifier.testTag("goals_hero_track_skills"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Track Skills",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(14.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun JobOpportunityCard(
  job: JobOpportunity,
  skillStatuses: Map<String, SkillStatus>,
  badgeColor: Color,
  badgeContentColor: Color,
  onClick: () -> Unit,
) {
  val readyCount =
    job.requiredSkillIds.count { skillStatuses[it] == SkillStatus.COMPLETED }
  val totalRequired = job.requiredSkillIds.size

  ElevatedCard(
    onClick = onClick,
    shape = MaterialTheme.shapes.large,
    modifier = Modifier.fillMaxWidth().testTag("goal_job_card_${job.id}"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        PillBadge(
          text = if (job.group == JobGroup.PRIVATE_IT) "Private IT" else "Govt Job",
          containerColor = badgeColor,
          contentColor = badgeContentColor,
        )
        PillBadge(
          text = "$readyCount/$totalRequired skills done",
          containerColor =
            if (readyCount == totalRequired && totalRequired > 0) SuccessEmerald.copy(alpha = 0.16f)
            else MaterialTheme.colorScheme.surfaceVariant,
          contentColor =
            if (readyCount == totalRequired && totalRequired > 0) SuccessEmerald
            else MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Text(
        text = job.title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
      )

      Text(
        text = job.taglineTenglish,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f),
        ) {
          Icon(
            imageVector = Icons.Rounded.Payments,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = job.salaryRangeIndia.substringBefore("(").trim(),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
          )
        }
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
          contentDescription = "Open ${job.title} details",
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(18.dp),
        )
      }
    }
  }
}

@Composable
private fun GoalsSkillsList(
  skillStatuses: Map<String, SkillStatus>,
  highlightedJob: JobOpportunity?,
  completedCount: Int,
  learningCount: Int,
  notStartedCount: Int,
  expandedSkills: MutableMap<String, Boolean>,
  onClearJobFilter: () -> Unit,
  onCycleStatus: (String) -> Unit,
  onToggleExpand: (String) -> Unit,
  onOpenUrl: (String) -> Unit,
  onAskGuide: (String) -> Unit,
) {
  val orderedSkills =
    remember(highlightedJob) {
      if (highlightedJob == null) GoalsCatalog.SKILLS
      else {
        val requiredSet = highlightedJob.requiredSkillIds.toSet()
        GoalsCatalog.SKILLS.sortedByDescending { it.id in requiredSet }
      }
    }

  LazyColumn(
    modifier = Modifier.fillMaxSize().testTag("goals_skills_list"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeader(
          icon = Icons.Rounded.TrackChanges,
          title = "Required Skills Tracker",
          subtitle = "Tap status chip to cycle: Not Started → Learning → Completed. Auto-saved!",
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          SkillSummaryPill("Completed", completedCount, SuccessEmerald, Modifier.weight(1f))
          SkillSummaryPill(
            "Learning",
            learningCount,
            MaterialTheme.colorScheme.secondary,
            Modifier.weight(1f),
          )
          SkillSummaryPill(
            "Pending",
            notStartedCount,
            MaterialTheme.colorScheme.onSurfaceVariant,
            Modifier.weight(1f),
          )
        }

        if (highlightedJob != null) {
          InputChip(
            selected = true,
            onClick = onClearJobFilter,
            modifier = Modifier.testTag("goals_active_job_filter"),
            label = {
              Text(
                text = "Matched for ${highlightedJob.title} (${highlightedJob.requiredSkillIds.size} skills)",
                style = MaterialTheme.typography.labelMedium,
              )
            },
            leadingIcon = {
              Icon(
                imageVector = Icons.Rounded.Flag,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
            },
            trailingIcon = {
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Clear job filter",
                modifier = Modifier.size(16.dp),
              )
            },
          )
        }
      }
    }

    items(orderedSkills, key = { it.id }) { skill ->
      val status = skillStatuses[skill.id] ?: SkillStatus.NOT_STARTED
      val isMatched =
        highlightedJob != null && skill.id in highlightedJob.requiredSkillIds
      val isExpanded = expandedSkills[skill.id] ?: isMatched

      SkillTrackerCard(
        skill = skill,
        status = status,
        isHighlightedForJob = isMatched,
        isExpanded = isExpanded,
        onCycleStatus = { onCycleStatus(skill.id) },
        onToggleExpand = { onToggleExpand(skill.id) },
        onOpenUrl = { onOpenUrl(skill.starterUrl) },
        onAskGuide = {
          onAskGuide(
            "Naaku ${skill.name} beginner nundi nerchukovali. Simple Tenglish lo 5-day starter plan + 1 small example ivvu!"
          )
        },
      )
    }

    item {
      Spacer(modifier = Modifier.height(72.dp))
    }
  }
}

@Composable
private fun SkillSummaryPill(
  label: String,
  count: Int,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = MaterialTheme.shapes.medium,
    color = accent.copy(alpha = 0.12f),
  ) {
    Column(
      modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = count.toString(),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = accent,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun SkillTrackerCard(
  skill: RequiredSkill,
  status: SkillStatus,
  isHighlightedForJob: Boolean,
  isExpanded: Boolean,
  onCycleStatus: () -> Unit,
  onToggleExpand: () -> Unit,
  onOpenUrl: () -> Unit,
  onAskGuide: () -> Unit,
) {
  val statusColor =
    when (status) {
      SkillStatus.COMPLETED -> SuccessEmerald
      SkillStatus.LEARNING -> MaterialTheme.colorScheme.secondary
      SkillStatus.NOT_STARTED -> MaterialTheme.colorScheme.onSurfaceVariant
    }
  val statusIcon =
    when (status) {
      SkillStatus.COMPLETED -> Icons.Rounded.CheckCircle
      SkillStatus.LEARNING -> Icons.Rounded.Schedule
      SkillStatus.NOT_STARTED -> Icons.Rounded.RadioButtonUnchecked
    }

  Card(
    shape = MaterialTheme.shapes.large,
    border =
      if (isHighlightedForJob) BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
      else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    colors =
      CardDefaults.cardColors(
        containerColor =
          if (isHighlightedForJob) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
          else MaterialTheme.colorScheme.surface
      ),
    modifier = Modifier.fillMaxWidth().testTag("goal_skill_card_${skill.id}"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().clickable { onToggleExpand() },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            PillBadge(
              text = skill.category,
              containerColor = MaterialTheme.colorScheme.surfaceVariant,
              contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (isHighlightedForJob) {
              PillBadge(
                text = "Required",
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
              )
            }
          }
          Text(
            text = skill.name,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "Timeline: ${skill.timeline}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        IconButton(onClick = onToggleExpand) {
          Icon(
            imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
            contentDescription = if (isExpanded) "Collapse ${skill.name}" else "Expand ${skill.name}",
          )
        }
      }

      // Interactive status cycle button (min 48dp accessible height via Surface)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          onClick = onCycleStatus,
          shape = RoundedCornerShape(24.dp),
          color = statusColor.copy(alpha = 0.14f),
          border = BorderStroke(1.dp, statusColor.copy(alpha = 0.5f)),
          modifier = Modifier.testTag("skill_status_button_${skill.id}"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = statusIcon,
              contentDescription = null,
              tint = statusColor,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = status.label,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.SemiBold,
              color = statusColor,
            )
          }
        }

        Text(
          text = "Tap to update",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      AnimatedVisibility(visible = isExpanded) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f),
          ) {
            Text(
              text = "Senior tip: ${skill.whyTenglish}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.fillMaxWidth().padding(10.dp),
            )
          }

          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = "Key Topics to Cover",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
            )
            skill.topicMilestones.forEach { milestone ->
              Row(verticalAlignment = Alignment.Top) {
                Text(
                  text = "• ",
                  style = MaterialTheme.typography.bodySmall,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.primary,
                )
                Text(
                  text = milestone,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedButton(
              onClick = onOpenUrl,
              modifier = Modifier.weight(1f),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(skill.starterLabel, maxLines = 1)
            }
            Button(
              onClick = onAskGuide,
              modifier = Modifier.weight(1f).testTag("skill_ask_guide_${skill.id}"),
            ) {
              Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text("Ask Guide", maxLines = 1)
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun JobDetailSheetContent(
  job: JobOpportunity,
  skillStatuses: Map<String, SkillStatus>,
  onOpenUrl: (String) -> Unit,
  onSeeMatchingSkills: () -> Unit,
  onAskGuide: () -> Unit,
) {
  Column(
    modifier =
      Modifier.fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    PillBadge(
      text = if (job.group == JobGroup.PRIVATE_IT) "Private IT Opportunity" else "Government Job",
      containerColor =
        if (job.group == JobGroup.PRIVATE_IT) MaterialTheme.colorScheme.secondaryContainer
        else MaterialTheme.colorScheme.tertiaryContainer,
      contentColor =
        if (job.group == JobGroup.PRIVATE_IT) MaterialTheme.colorScheme.onSecondaryContainer
        else MaterialTheme.colorScheme.onTertiaryContainer,
    )

    Text(
      text = job.title,
      style = MaterialTheme.typography.headlineSmall,
      fontWeight = FontWeight.Bold,
    )

    Text(
      text = job.taglineTenglish,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    // Primary action: Jump straight to matching skills
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Button(
        onClick = onSeeMatchingSkills,
        modifier = Modifier.weight(1f).testTag("job_see_matching_skills_button"),
      ) {
        Icon(Icons.Rounded.Code, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("See Matching Skills")
      }
      OutlinedButton(
        onClick = onAskGuide,
        modifier = Modifier.testTag("job_ask_guide_button"),
      ) {
        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text("Ask AI")
      }
    }

    // 1. Typical Salary
    SheetDetailBlock(
      icon = Icons.Rounded.Payments,
      title = "Typical Salary Range (India)",
      items = listOf(job.salaryRangeIndia),
    )

    // 2. Eligibility & Exam Pattern
    SheetDetailBlock(
      icon = Icons.AutoMirrored.Rounded.MenuBook,
      title = "Eligibility & Exam / Selection Pattern",
      items = job.eligibilityAndExamPattern,
    )

    // 3. Preparation Roadmap
    SheetDetailBlock(
      icon = Icons.Rounded.Route,
      title = "Step-by-Step Preparation Roadmap",
      items = job.preparationRoadmap,
    )

    // 4. Required Skills chips preview
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Text(
        text = "Required Skills (${job.requiredSkillIds.size})",
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
      )
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        job.requiredSkillIds.forEach { skillId ->
          val skill = GoalsCatalog.findSkill(skillId)
          val done = skillStatuses[skillId] == SkillStatus.COMPLETED
          if (skill != null) {
            PillBadge(
              text = if (done) "✓ ${skill.name}" else skill.name,
              containerColor =
                if (done) SuccessEmerald.copy(alpha = 0.16f)
                else MaterialTheme.colorScheme.surfaceVariant,
              contentColor =
                if (done) SuccessEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }

    // 5. Free Learning Links
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          Icons.Rounded.PlayCircle,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = "Free Learning Links",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
        )
      }
      job.freeLinks.forEach { link ->
        OutlinedButton(
          onClick = { onOpenUrl(link.url) },
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = "${link.title} (${link.platform})",
            modifier = Modifier.weight(1f),
          )
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
            contentDescription = "Open ${link.title}",
            modifier = Modifier.size(16.dp),
          )
        }
      }
    }

    // 6. Sample Interview Questions
    SheetDetailBlock(
      icon = Icons.Rounded.QuestionAnswer,
      title =
        if (job.group == JobGroup.GOVT) "Exam Strategy & Key Tips"
        else "Sample Interview Questions",
      items = job.sampleInterviewQuestions,
    )

    // 7. Resume Tips
    SheetDetailBlock(
      icon = Icons.Rounded.Description,
      title =
        if (job.group == JobGroup.GOVT) "Documents & Preparation Tips"
        else "Resume Tips",
      items = job.resumeTips,
    )
  }
}

@Composable
private fun SheetDetailBlock(
  icon: ImageVector,
  title: String,
  items: List<String>,
) {
  Surface(
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
        )
      }
      items.forEach { line ->
        Row(verticalAlignment = Alignment.Top) {
          Text(
            text = "• ",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = line,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }
    }
  }
}
