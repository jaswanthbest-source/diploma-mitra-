package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.LibraryBooks
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CareerMilestone
import com.example.data.EDITABLE_CAREER_PATHS
import com.example.data.EDITABLE_RESOURCES
import com.example.data.FreeResource
import com.example.data.local.DynamicCurriculumEntity
import com.example.ui.components.PillBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.SuccessEmerald

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CareerScreen(
  modifier: Modifier = Modifier,
  dynamicCurriculum: List<DynamicCurriculumEntity> = emptyList(),
  useTeluguScript: Boolean = false,
) {
  val context = LocalContext.current
  var selectedPathIndex by rememberSaveable { mutableIntStateOf(0) }
  var selectedOfflineResource by remember { mutableStateOf<FreeResource?>(null) }

  val allResources =
    remember(dynamicCurriculum, useTeluguScript) {
      val syncedResources =
        dynamicCurriculum
          .filter { it.itemType == "resource" }
          .map { item ->
            FreeResource(
              id = "dyn_${item.id}",
              title = item.title,
              provider = "Cloud Curriculum Update",
              category = item.category.ifBlank { "Coding" },
              level = item.semesterOrLevel.ifBlank { "Beginner" },
              language = if (useTeluguScript) "Telugu / Tenglish" else "Simple English",
              description = item.summary,
              url = item.extraUrl.ifBlank { "https://swayam.gov.in/" },
              offlineCheatSheet =
                if (useTeluguScript && item.teluguUnicodeNote.isNotBlank()) item.teluguUnicodeNote
                else item.tenglishNote.ifBlank { item.summary },
            )
          }
      syncedResources + EDITABLE_RESOURCES
    }

  val categoryOptions = remember(allResources) { listOf("All") + allResources.map { it.category }.distinct() }
  val levelOptions = remember { listOf("All", "Beginner", "Intermediate") }
  val languageOptions = remember { listOf("All", "Telugu / Tenglish", "Simple English") }

  var selectedCategory by rememberSaveable { mutableStateOf("All") }
  var selectedLevel by rememberSaveable { mutableStateOf("All") }
  var selectedLanguage by rememberSaveable { mutableStateOf("All") }

  val filteredResources =
    remember(allResources, selectedCategory, selectedLevel, selectedLanguage) {
      allResources.filter { res ->
        (selectedCategory == "All" || res.category == selectedCategory) &&
          (selectedLevel == "All" || res.level == selectedLevel) &&
          (selectedLanguage == "All" || res.language == selectedLanguage)
      }
    }

  val activePath = EDITABLE_CAREER_PATHS[selectedPathIndex]

  val openUrl: (String) -> Unit = { url ->
    runCatching {
      val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
      context.startActivity(intent)
    }.onFailure {
      Toast.makeText(
        context,
        "Could not open link on this device.",
        Toast.LENGTH_SHORT,
      ).show()
    }
  }

  LazyColumn(
    modifier = modifier.fillMaxSize().testTag("career_lazy_list"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(20.dp),
  ) {
    // 3. CAREER ROADMAP SECTION
    item {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader(
          icon = Icons.Outlined.Explore,
          title = if (useTeluguScript) "డిప్లొమా తర్వాత కెరీర్ రోడ్‌మ్యాప్" else "After Diploma Roadmap",
          subtitle = "Pick a path and follow one clear step at a time — no confusion.",
        )

        PrimaryScrollableTabRow(
          selectedTabIndex = selectedPathIndex,
          edgePadding = 0.dp,
          containerColor = MaterialTheme.colorScheme.surface,
        ) {
          EDITABLE_CAREER_PATHS.forEachIndexed { index, path ->
            Tab(
              selected = selectedPathIndex == index,
              onClick = { selectedPathIndex = index },
              modifier = Modifier.testTag("career_tab_${path.id}"),
              text = {
                Text(
                  text = path.tabTitle,
                  style = MaterialTheme.typography.titleSmall,
                )
              },
            )
          }
        }

        Surface(
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
        ) {
          Text(
            text = activePath.subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.fillMaxWidth().padding(14.dp),
          )
        }
      }
    }

    // ROADMAP TIMELINE MILESTONES
    items(activePath.milestones, key = { "${activePath.id}_${it.stepNumber}" }) { milestone ->
      TimelineMilestoneCard(
        milestone = milestone,
        isLast = milestone.stepNumber == activePath.milestones.size,
      )
    }

    // 4. FREE RESOURCES SECTION
    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeader(
          icon = Icons.AutoMirrored.Outlined.LibraryBooks,
          title = if (useTeluguScript) "100% ఉచిత వనరులు + ఆఫ్‌లైన్ నోట్స్" else "100% Free Resources",
          subtitle = "Read built-in quick revision notes offline, or open full videos online.",
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Outlined.FilterList,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Category", style = MaterialTheme.typography.labelLarge)
        }
        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          categoryOptions.forEach { cat ->
            FilterChip(
              selected = selectedCategory == cat,
              onClick = { selectedCategory = cat },
              label = { Text(cat) },
            )
          }
        }

        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          levelOptions.forEach { lvl ->
            FilterChip(
              selected = selectedLevel == lvl,
              onClick = { selectedLevel = lvl },
              label = { Text(if (lvl == "All") "All Levels" else lvl) },
            )
          }
          languageOptions.forEach { lang ->
            FilterChip(
              selected = selectedLanguage == lang,
              onClick = { selectedLanguage = lang },
              label = { Text(if (lang == "All") "Any Language" else lang) },
            )
          }
        }
      }
    }

    if (filteredResources.isEmpty()) {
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
              text = "No resources match all 3 filters.",
              style = MaterialTheme.typography.titleMedium,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "Try switching Level or Language back to 'All'.",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    } else {
      items(filteredResources, key = { it.id }) { resource ->
        FreeResourceCard(
          resource = resource,
          onReadOfflineNotes = { selectedOfflineResource = resource },
          onOpenUrl = openUrl,
        )
      }
    }

    item { Spacer(modifier = Modifier.height(16.dp)) }
  }

  selectedOfflineResource?.let { res ->
    AlertDialog(
      onDismissRequest = { selectedOfflineResource = null },
      title = {
        Text(
          text = res.title,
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
            text = "Offline Quick Notes • ${res.category}",
            containerColor = SuccessEmerald.copy(alpha = 0.16f),
            contentColor = SuccessEmerald,
          )
          Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
          ) {
            Text(
              text = res.offlineCheatSheet.ifBlank { res.description },
              style = MaterialTheme.typography.bodyMedium,
              modifier = Modifier.fillMaxWidth().padding(14.dp),
            )
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            selectedOfflineResource = null
            openUrl(res.url)
          }
        ) {
          Text("Open Online")
        }
      },
      dismissButton = {
        TextButton(onClick = { selectedOfflineResource = null }) {
          Text("Close")
        }
      },
    )
  }
}

@Composable
private fun TimelineMilestoneCard(
  milestone: CareerMilestone,
  isLast: Boolean,
) {
  Row(
    modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
    verticalAlignment = Alignment.Top,
  ) {
    // Timeline vertical track + node
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.width(40.dp).fillMaxHeight(),
    ) {
      Box(
        modifier =
          Modifier.size(32.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = milestone.stepNumber.toString(),
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onPrimary,
          fontWeight = FontWeight.Bold,
        )
      }
      if (!isLast) {
        Box(
          modifier =
            Modifier.width(3.dp)
              .weight(1f)
              .padding(vertical = 4.dp)
              .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
        )
      }
    }

    Spacer(modifier = Modifier.width(10.dp))

    ElevatedCard(
      modifier = Modifier.weight(1f).padding(bottom = 8.dp),
      shape = MaterialTheme.shapes.large,
      elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
    ) {
      Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        PillBadge(
          text = milestone.timeframe,
          containerColor = MaterialTheme.colorScheme.tertiaryContainer,
          contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        )
        Text(
          text = milestone.title,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = milestone.details,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Surface(
          shape = MaterialTheme.shapes.small,
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        ) {
          Text(
            text = "Mitra Tip: ${milestone.tenglishTip}",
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
private fun FreeResourceCard(
  resource: FreeResource,
  onReadOfflineNotes: () -> Unit,
  onOpenUrl: (String) -> Unit,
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
          text = "FREE",
          containerColor = SuccessEmerald.copy(alpha = 0.18f),
          contentColor = SuccessEmerald,
        )
        PillBadge(
          text = resource.category,
          containerColor = MaterialTheme.colorScheme.secondaryContainer,
          contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        )
        PillBadge(
          text = resource.language,
          containerColor = MaterialTheme.colorScheme.primaryContainer,
          contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        )
      }

      Text(
        text = resource.title,
        style = MaterialTheme.typography.titleLarge,
      )
      Text(
        text = "${resource.provider} • ${resource.level}",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
      )
      Text(
        text = resource.description,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        if (resource.offlineCheatSheet.isNotBlank()) {
          OutlinedButton(
            onClick = onReadOfflineNotes,
            modifier = Modifier.weight(1f).testTag("offline_notes_${resource.id}"),
            shape = MaterialTheme.shapes.medium,
          ) {
            Icon(
              imageVector = Icons.Outlined.Description,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Offline Notes", maxLines = 1, overflow = TextOverflow.Ellipsis)
          }
        }
        Button(
          onClick = { onOpenUrl(resource.url) },
          modifier = Modifier.weight(1f).testTag("open_resource_${resource.id}"),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.secondary,
            ),
          shape = MaterialTheme.shapes.medium,
        ) {
          Text("Open Online", maxLines = 1, overflow = TextOverflow.Ellipsis)
          Spacer(modifier = Modifier.width(6.dp))
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
        }
      }
    }
  }
}
