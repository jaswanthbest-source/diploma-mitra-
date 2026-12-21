package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiplomaTopBar(
  isDarkMode: Boolean,
  onToggleDarkMode: () -> Unit,
  useTeluguScript: Boolean = false,
  onToggleTeluguScript: () -> Unit = {},
  isCloudConnected: Boolean = false,
  onAccountClick: () -> Unit = {},
) {
  TopAppBar(
    colors =
      TopAppBarDefaults.topAppBarColors(
        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
      ),
    title = {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier =
            Modifier.size(36.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(MaterialTheme.colorScheme.primary),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.AutoStories,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(20.dp),
          )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
          Text(
            text = "DiplomaMitra",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = if (useTeluguScript) "తెలుగు + English Study" else "Free Tenglish + C-23 CME",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    },
    actions = {
      androidx.compose.material3.TextButton(
        onClick = onToggleTeluguScript,
        modifier = Modifier.testTag("telugu_script_toggle"),
      ) {
        Text(
          text = if (useTeluguScript) "తె" else "EN",
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
        )
      }
      IconButton(
        onClick = onAccountClick,
        modifier = Modifier.testTag("account_sync_button"),
      ) {
        Icon(
          imageVector =
            if (isCloudConnected) Icons.Rounded.CloudDone
            else Icons.Outlined.CloudOff,
          contentDescription =
            if (isCloudConnected) "Cloud Sync Active — Account options"
            else "Offline Mode — Sign in to sync",
          tint =
            if (isCloudConnected) com.example.ui.theme.SuccessEmerald
            else MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      IconButton(
        onClick = onToggleDarkMode,
        modifier = Modifier.testTag("dark_mode_toggle"),
      ) {
        Icon(
          imageVector = if (isDarkMode) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
          contentDescription =
            if (isDarkMode) "Switch to light theme" else "Switch to dark theme",
          tint =
            if (isDarkMode) MaterialTheme.colorScheme.tertiary
            else MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    },
  )
}

@Composable
fun SectionHeader(
  icon: ImageVector,
  title: String,
  subtitle: String,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      modifier =
        Modifier.size(42.dp)
          .clip(CircleShape)
          .background(MaterialTheme.colorScheme.primaryContainer),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier.size(22.dp),
      )
    }
    Spacer(modifier = Modifier.width(12.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onBackground,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
fun OfflineExportCard(
  timetableCount: Int,
  logsCount: Int,
  onExportText: () -> Unit,
  onPrintPdf: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    colors =
      CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
      ),
  ) {
    Column(modifier = Modifier.padding(18.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Rounded.OfflinePin,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.secondary,
          modifier = Modifier.size(24.dp),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Study Offline — Export & Print",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
          )
          Text(
            text =
              "$timetableCount timetable slot(s) • $logsCount learning log(s) • Exam countdown",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text =
          "Save your weekly timetable and daily logs as a clean .txt file or print-friendly PDF so you can revise even without internet or battery.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(14.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Button(
          onClick = onExportText,
          modifier = Modifier.weight(1f).testTag("export_txt_button"),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primary,
            ),
        ) {
          Icon(
            imageVector = Icons.Outlined.Download,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Download .txt", maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        OutlinedButton(
          onClick = onPrintPdf,
          modifier = Modifier.weight(1f).testTag("export_print_button"),
        ) {
          Icon(
            imageVector = Icons.Outlined.Print,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Print / PDF", maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
      }
    }
  }
}

@Composable
fun PillBadge(
  text: String,
  containerColor: androidx.compose.ui.graphics.Color,
  contentColor: androidx.compose.ui.graphics.Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(50),
    color = containerColor,
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelMedium,
      color = contentColor,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
    )
  }
}

@Composable
fun DepartmentCreditPlaque(modifier: Modifier = Modifier) {
  val neonBlue = androidx.compose.ui.graphics.Color(0xFF00A8FF)
  val iceBlue = androidx.compose.ui.graphics.Color(0xFF93C5FD)
  val brightCyan = androidx.compose.ui.graphics.Color(0xFF38BDF8)
  val plaqueBg = androidx.compose.ui.graphics.Color(0xFF04070E)

  val borderBrush =
    androidx.compose.runtime.remember {
      androidx.compose.ui.graphics.Brush.linearGradient(
        colors =
          listOf(
            neonBlue.copy(alpha = 0.45f),
            neonBlue.copy(alpha = 0.12f),
            neonBlue.copy(alpha = 0.45f),
          )
      )
    }
  val dividerBrush =
    androidx.compose.runtime.remember {
      androidx.compose.ui.graphics.Brush.horizontalGradient(
        colors =
          listOf(
            androidx.compose.ui.graphics.Color.Transparent,
            neonBlue.copy(alpha = 0.7f),
            androidx.compose.ui.graphics.Color(0xFFBAE6FD),
            neonBlue.copy(alpha = 0.7f),
            androidx.compose.ui.graphics.Color.Transparent,
          )
      )
    }
  val badgeBorderBrush =
    androidx.compose.runtime.remember {
      androidx.compose.ui.graphics.Brush.horizontalGradient(
        listOf(neonBlue, brightCyan, neonBlue)
      )
    }
  val leftRayBrush =
    androidx.compose.runtime.remember {
      androidx.compose.ui.graphics.Brush.horizontalGradient(
        listOf(androidx.compose.ui.graphics.Color.Transparent, neonBlue)
      )
    }
  val rightRayBrush =
    androidx.compose.runtime.remember {
      androidx.compose.ui.graphics.Brush.horizontalGradient(
        listOf(neonBlue, androidx.compose.ui.graphics.Color.Transparent)
      )
    }
  val topLeftLineBrush =
    androidx.compose.runtime.remember {
      androidx.compose.ui.graphics.Brush.horizontalGradient(
        listOf(androidx.compose.ui.graphics.Color.Transparent, brightCyan)
      )
    }
  val topRightLineBrush =
    androidx.compose.runtime.remember {
      androidx.compose.ui.graphics.Brush.horizontalGradient(
        listOf(brightCyan, androidx.compose.ui.graphics.Color.Transparent)
      )
    }
  val nibPath = androidx.compose.runtime.remember { androidx.compose.ui.graphics.Path() }

  androidx.compose.foundation.layout.BoxWithConstraints(
    modifier = modifier.fillMaxWidth(),
  ) {
    val isCompact = maxWidth < 400.dp

    Surface(
      modifier = Modifier.fillMaxWidth().testTag("hod_department_plaque"),
      shape = MaterialTheme.shapes.large,
      color = plaqueBg,
      border = androidx.compose.foundation.BorderStroke(width = 1.dp, brush = borderBrush),
    ) {
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .padding(horizontal = if (isCompact) 14.dp else 24.dp, vertical = 22.dp),
      ) {
        androidx.compose.foundation.Canvas(modifier = Modifier.matchParentSize()) {
          val strokePx = 1.5.dp.toPx()
          val cornerLen = 28.dp.toPx()
          val dotRadius = 2.5.dp.toPx()
          val glowColor = neonBlue.copy(alpha = 0.55f)
          // Top-left circuit trace
          drawLine(
            color = glowColor,
            start = androidx.compose.ui.geometry.Offset(0f, 0f),
            end = androidx.compose.ui.geometry.Offset(cornerLen, 0f),
            strokeWidth = strokePx,
          )
          drawCircle(
            color = neonBlue,
            radius = dotRadius,
            center = androidx.compose.ui.geometry.Offset(cornerLen, 0f),
          )
          // Top-right circuit trace
          drawLine(
            color = glowColor,
            start = androidx.compose.ui.geometry.Offset(size.width - cornerLen, 0f),
            end = androidx.compose.ui.geometry.Offset(size.width, 0f),
            strokeWidth = strokePx,
          )
          drawCircle(
            color = neonBlue,
            radius = dotRadius,
            center = androidx.compose.ui.geometry.Offset(size.width - cornerLen, 0f),
          )
          // Bottom-left circuit trace
          drawLine(
            color = glowColor,
            start = androidx.compose.ui.geometry.Offset(0f, size.height),
            end = androidx.compose.ui.geometry.Offset(cornerLen, size.height),
            strokeWidth = strokePx,
          )
          drawCircle(
            color = neonBlue,
            radius = dotRadius,
            center = androidx.compose.ui.geometry.Offset(cornerLen, size.height),
          )
          // Bottom-right circuit trace
          drawLine(
            color = glowColor,
            start = androidx.compose.ui.geometry.Offset(size.width - cornerLen, size.height),
            end = androidx.compose.ui.geometry.Offset(size.width, size.height),
            strokeWidth = strokePx,
          )
          drawCircle(
            color = neonBlue,
            radius = dotRadius,
            center = androidx.compose.ui.geometry.Offset(size.width - cornerLen, size.height),
          )
        }

        Column(
          modifier = Modifier.fillMaxWidth(),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          // Top emblem with flanking neon lines
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth(0.7f),
          ) {
            Box(modifier = Modifier.weight(1f).height(1.dp).background(topLeftLineBrush))
            Spacer(modifier = Modifier.width(10.dp))
            Icon(
              imageVector = Icons.Rounded.AutoStories,
              contentDescription = null,
              tint = brightCyan,
              modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(modifier = Modifier.weight(1f).height(1.dp).background(topRightLineBrush))
          }

          Spacer(modifier = Modifier.height(10.dp))

          // Existing HOD Name, Designation, Department Name (preserved verbatim)
          Text(
            text = "Mrs. Nagarani Madam",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = androidx.compose.ui.graphics.Color(0xFFF8FAFC),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
          )
          Spacer(modifier = Modifier.height(3.dp))
          Text(
            text = "Head of Department",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
            color = iceBlue,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = "Department of Computer Engineering (CME)",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = androidx.compose.ui.graphics.Color(0xFFE2E8F0),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
          )

          Spacer(modifier = Modifier.height(14.dp))

          // Glowing horizontal neon-blue divider
          Box(modifier = Modifier.fillMaxWidth(0.92f).height(2.dp).background(dividerBrush))

          Spacer(modifier = Modifier.height(12.dp))

          // Existing College Name (preserved verbatim)
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth(),
          ) {
            if (!isCompact) {
              Box(
                modifier =
                  Modifier.width(36.dp)
                    .height(1.dp)
                    .background(iceBlue.copy(alpha = 0.45f))
              )
              Spacer(modifier = Modifier.width(12.dp))
            }
            Text(
              text = "NUZVID POLYTECHNIC",
              style =
                MaterialTheme.typography.titleSmall.copy(
                  letterSpacing =
                    if (isCompact) androidx.compose.ui.unit.TextUnit(2.5f, androidx.compose.ui.unit.TextUnitType.Sp)
                    else androidx.compose.ui.unit.TextUnit(4.0f, androidx.compose.ui.unit.TextUnitType.Sp),
                ),
              fontWeight = FontWeight.SemiBold,
              color = androidx.compose.ui.graphics.Color(0xFFF1F5F9),
              textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
            if (!isCompact) {
              Spacer(modifier = Modifier.width(12.dp))
              Box(
                modifier =
                  Modifier.width(36.dp)
                    .height(1.dp)
                    .background(iceBlue.copy(alpha = 0.45f))
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          // Designer Credit directly below NUZVID POLYTECHNIC, center-aligned horizontally
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth(),
          ) {
            if (!isCompact) {
              Box(modifier = Modifier.weight(1f).height(1.5.dp).background(leftRayBrush))
              Spacer(modifier = Modifier.width(8.dp))
            }

            Surface(
              shape = RoundedCornerShape(50),
              color = androidx.compose.ui.graphics.Color(0xFF071324),
              border = androidx.compose.foundation.BorderStroke(width = 1.2.dp, brush = badgeBorderBrush),
              modifier = Modifier.testTag("designer_credit_badge"),
            ) {
              Row(
                modifier =
                  Modifier.padding(
                    horizontal = if (isCompact) 14.dp else 18.dp,
                    vertical = 8.dp,
                  ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
              ) {
                androidx.compose.foundation.Canvas(modifier = Modifier.size(16.dp)) {
                  val w = size.width
                  val h = size.height
                  nibPath.reset()
                  nibPath.moveTo(w * 0.5f, h * 0.08f)
                  nibPath.lineTo(w * 0.88f, h * 0.56f)
                  nibPath.lineTo(w * 0.66f, h * 0.90f)
                  nibPath.lineTo(w * 0.34f, h * 0.90f)
                  nibPath.lineTo(w * 0.12f, h * 0.56f)
                  nibPath.close()
                  drawPath(
                    path = nibPath,
                    color = androidx.compose.ui.graphics.Color(0xFFE0F2FE),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5.dp.toPx()),
                  )
                  drawLine(
                    color = brightCyan,
                    start = androidx.compose.ui.geometry.Offset(w * 0.5f, h * 0.12f),
                    end = androidx.compose.ui.geometry.Offset(w * 0.5f, h * 0.55f),
                    strokeWidth = 1.3.dp.toPx(),
                  )
                  drawCircle(
                    color = brightCyan,
                    radius = 1.6.dp.toPx(),
                    center = androidx.compose.ui.geometry.Offset(w * 0.5f, h * 0.58f),
                  )
                }

                Spacer(modifier = Modifier.width(8.dp))
                Box(
                  modifier =
                    Modifier.width(1.dp)
                      .height(14.dp)
                      .background(brightCyan.copy(alpha = 0.55f))
                )
                Spacer(modifier = Modifier.width(8.dp))

                Text(
                  text =
                    androidx.compose.ui.text.buildAnnotatedString {
                      withStyle(
                        androidx.compose.ui.text.SpanStyle(
                          color = androidx.compose.ui.graphics.Color(0xFFE2E8F0),
                          fontWeight = FontWeight.Normal,
                          fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                        )
                      ) {
                        append("Designed by ")
                      }
                      withStyle(
                        androidx.compose.ui.text.SpanStyle(
                          color = brightCyan,
                          fontWeight = FontWeight.Bold,
                          shadow =
                            androidx.compose.ui.graphics.Shadow(
                              color = neonBlue,
                              offset = androidx.compose.ui.geometry.Offset(0f, 0f),
                              blurRadius = 14f,
                            ),
                        )
                      ) {
                        append("JASWANTH KONA")
                      }
                    },
                  style = MaterialTheme.typography.bodyMedium,
                  textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                )
              }
            }

            if (!isCompact) {
              Spacer(modifier = Modifier.width(8.dp))
              Box(modifier = Modifier.weight(1f).height(1.5.dp).background(rightRayBrush))
            }
          }
        }
      }
    }
  }
}

