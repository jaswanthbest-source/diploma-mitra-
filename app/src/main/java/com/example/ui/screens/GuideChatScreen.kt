package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ThumbDown
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material.icons.rounded.AddComment
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.GuideChatUiState
import com.example.ui.GuideMessage
import com.example.ui.GuideSessionSummary
import com.example.ui.GuideSuggestionCard
import com.example.ui.components.MarkdownMessageContent
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuideChatScreen(
  uiState: GuideChatUiState,
  onSendMessage: (String) -> Unit,
  onStopGenerating: () -> Unit,
  onRegenerateMessage: (String) -> Unit,
  onToggleFeedback: (String, String) -> Unit,
  onNewChat: () -> Unit,
  onSelectSession: (String) -> Unit,
  onDeleteSession: (String) -> Unit,
  onRetry: () -> Unit,
  onDismissError: () -> Unit,
  onClose: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val drawerState = rememberDrawerState(DrawerValue.Closed)
  val scope = rememberCoroutineScope()
  val snackbarHostState = remember { SnackbarHostState() }
  val listState = rememberLazyListState()
  var inputText by rememberSaveable { mutableStateOf("") }

  BackHandler {
    if (drawerState.isOpen) {
      scope.launch { drawerState.close() }
    } else {
      onClose()
    }
  }

  val copyText: (String, String) -> Unit = { label, text ->
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
    scope.launch { snackbarHostState.showSnackbar("$label copied!") }
  }

  LaunchedEffect(uiState.messages.size, uiState.messages.lastOrNull()?.text?.length) {
    if (uiState.messages.isNotEmpty()) {
      listState.animateScrollToItem((uiState.messages.size - 1).coerceAtLeast(0))
    }
  }

  ModalNavigationDrawer(
    drawerState = drawerState,
    drawerContent = {
      GuideHistoryDrawer(
        sessions = uiState.sessions,
        activeSessionId = uiState.activeSessionId,
        onNewChat = {
          onNewChat()
          scope.launch { drawerState.close() }
        },
        onSelectSession = { id ->
          onSelectSession(id)
          scope.launch { drawerState.close() }
        },
        onDeleteSession = onDeleteSession,
      )
    },
  ) {
    Scaffold(
      modifier = modifier.fillMaxSize().testTag("guide_chat_screen"),
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(snackbarHostState) },
      topBar = {
        TopAppBar(
          colors =
            TopAppBarDefaults.topAppBarColors(
              containerColor = MaterialTheme.colorScheme.surface,
            ),
          navigationIcon = {
            Row(verticalAlignment = Alignment.CenterVertically) {
              IconButton(
                onClick = { scope.launch { drawerState.open() } },
                modifier = Modifier.testTag("guide_history_drawer_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Menu,
                  contentDescription = "Open chat history",
                )
              }
            }
          },
          title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier =
                  Modifier.size(30.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Rounded.AutoAwesome,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(16.dp),
                )
              }
              Spacer(modifier = Modifier.width(8.dp))
              Column {
                Text(
                  text = "Mitra Guide",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                )
                Text(
                  text = "Firebase Gemini • Senior Chat",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.primary,
                  maxLines = 1,
                )
              }
            }
          },
          actions = {
            IconButton(
              onClick = onNewChat,
              modifier = Modifier.testTag("guide_new_chat_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.AddComment,
                contentDescription = "Start new chat",
              )
            }
            IconButton(
              onClick = onClose,
              modifier = Modifier.testTag("guide_close_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back to DiplomaMitra",
              )
            }
          },
        )
      },
    ) { innerPadding ->
      Column(
        modifier = Modifier.fillMaxSize().padding(innerPadding).imePadding(),
      ) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        if (uiState.messages.isEmpty()) {
          EmptyChatWelcome(
            suggestions = uiState.suggestions,
            onPickSuggestion = { prompt -> onSendMessage(prompt) },
            modifier = Modifier.weight(1f).fillMaxWidth(),
          )
        } else {
          LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth().testTag("guide_messages_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
          ) {
            items(uiState.messages, key = { it.id }) { msg ->
              if (msg.isFromUser) {
                UserMessageRow(message = msg)
              } else {
                AssistantMessageRow(
                  message = msg,
                  onCopyFull = { copyText("Reply", msg.text) },
                  onCopyCode = { code -> copyText("Code", code) },
                  onRegenerate = { onRegenerateMessage(msg.id) },
                  onLike = {
                    onToggleFeedback(msg.id, "like")
                    scope.launch { snackbarHostState.showSnackbar("Thanks for the feedback!") }
                  },
                  onDislike = {
                    onToggleFeedback(msg.id, "dislike")
                    scope.launch { snackbarHostState.showSnackbar("Got it! Try Regenerate for another angle.") }
                  },
                )
              }
            }
          }
        }

        if (!uiState.errorMessage.isNullOrBlank()) {
          GuideErrorBanner(
            message = uiState.errorMessage,
            canRetry = uiState.canRetry,
            onRetry = onRetry,
            onDismiss = onDismissError,
          )
        }

        // ChatGPT-style floating composer
        Surface(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
          shape = RoundedCornerShape(28.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(start = 8.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.Bottom,
          ) {
            OutlinedTextField(
              value = inputText,
              onValueChange = { inputText = it },
              placeholder = { Text("Ask anything in Tenglish or English...") },
              maxLines = 4,
              colors =
                OutlinedTextFieldDefaults.colors(
                  focusedBorderColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0f),
                  unfocusedBorderColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0f),
                ),
              modifier = Modifier.weight(1f).testTag("guide_chat_input"),
            )
            Spacer(modifier = Modifier.width(6.dp))
            if (uiState.isStreaming) {
              Surface(
                onClick = onStopGenerating,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(bottom = 4.dp).size(48.dp).testTag("guide_stop_button"),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Rounded.Stop,
                    contentDescription = "Stop generating",
                    tint = MaterialTheme.colorScheme.onError,
                    modifier = Modifier.size(22.dp),
                  )
                }
              }
            } else {
              val canSend = inputText.isNotBlank()
              Surface(
                onClick = {
                  if (canSend) {
                    onSendMessage(inputText)
                    inputText = ""
                  }
                },
                enabled = canSend,
                shape = CircleShape,
                color =
                  if (canSend) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.outlineVariant,
                modifier = Modifier.padding(bottom = 4.dp).size(48.dp).testTag("guide_send_button"),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Rounded.ArrowUpward,
                    contentDescription = "Send message",
                    tint =
                      if (canSend) MaterialTheme.colorScheme.onPrimary
                      else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp),
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun EmptyChatWelcome(
  suggestions: List<GuideSuggestionCard>,
  onPickSuggestion: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  LazyColumn(
    modifier = modifier.testTag("guide_welcome_view"),
    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 28.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    item {
      Box(
        modifier =
          Modifier.size(64.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.AutoAwesome,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(32.dp),
        )
      }
    }
    item {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Text(
          text = "Hey! Doubts ah? Free ga adugu!",
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.Bold,
          textAlign = TextAlign.Center,
        )
        Text(
          text = "C-23 subjects, GOALS jobs, SQL/Java code or app help — senior la easy ga cheptha.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
      }
    }
    items(suggestions.chunked(2)) { pair ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        pair.forEachIndexed { idx, card ->
          Surface(
            onClick = { onPickSuggestion(card.prompt) },
            shape = MaterialTheme.shapes.medium,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            color = MaterialTheme.colorScheme.surface,
            modifier =
              Modifier.weight(1f)
                .testTag("guide_suggestion_${suggestions.indexOf(card)}"),
          ) {
            Column(
              modifier = Modifier.padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Text(
                text = card.title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = card.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
              )
            }
          }
        }
        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
      }
    }
  }
}

@Composable
private fun UserMessageRow(message: GuideMessage) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.End,
    verticalAlignment = Alignment.Top,
  ) {
    Surface(
      modifier = Modifier.widthIn(max = 310.dp),
      shape = RoundedCornerShape(20.dp, 20.dp, 4.dp, 20.dp),
      color = MaterialTheme.colorScheme.primaryContainer,
    ) {
      Text(
        text = message.text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
      )
    }
    Spacer(modifier = Modifier.width(8.dp))
    Box(
      modifier =
        Modifier.size(28.dp)
          .clip(CircleShape)
          .background(MaterialTheme.colorScheme.secondaryContainer),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.Rounded.Person,
        contentDescription = "You",
        tint = MaterialTheme.colorScheme.onSecondaryContainer,
        modifier = Modifier.size(16.dp),
      )
    }
  }
}

@Composable
private fun AssistantMessageRow(
  message: GuideMessage,
  onCopyFull: () -> Unit,
  onCopyCode: (String) -> Unit,
  onRegenerate: () -> Unit,
  onLike: () -> Unit,
  onDislike: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.Start,
    verticalAlignment = Alignment.Top,
  ) {
    Box(
      modifier =
        Modifier.size(28.dp)
          .clip(CircleShape)
          .background(MaterialTheme.colorScheme.primary),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.Rounded.AutoAwesome,
        contentDescription = "Mitra Guide",
        tint = MaterialTheme.colorScheme.onPrimary,
        modifier = Modifier.size(16.dp),
      )
    }
    Spacer(modifier = Modifier.width(10.dp))
    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Text(
        text = "Mitra Guide",
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
      )

      if (message.text.isBlank() && message.isStreaming) {
        TypingIndicatorDots()
      } else {
        MarkdownMessageContent(
          text = message.text,
          textColor = MaterialTheme.colorScheme.onSurface,
          onCopyCode = onCopyCode,
        )
        if (message.isStreaming) {
          TypingIndicatorDots()
        }
      }

      if (!message.isStreaming && message.text.isNotBlank()) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          IconButton(
            onClick = onCopyFull,
            modifier = Modifier.testTag("guide_copy_${message.id}"),
          ) {
            Icon(
              imageVector = Icons.Rounded.ContentCopy,
              contentDescription = "Copy reply",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(18.dp),
            )
          }
          IconButton(
            onClick = onRegenerate,
            modifier = Modifier.testTag("guide_regen_${message.id}"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Refresh,
              contentDescription = "Regenerate answer",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(18.dp),
            )
          }
          IconButton(
            onClick = onLike,
            modifier = Modifier.testTag("guide_like_${message.id}"),
          ) {
            Icon(
              imageVector =
                if (message.feedback == "like") Icons.Rounded.ThumbUp
                else Icons.Outlined.ThumbUp,
              contentDescription = "Helpful reply",
              tint =
                if (message.feedback == "like") MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(18.dp),
            )
          }
          IconButton(
            onClick = onDislike,
            modifier = Modifier.testTag("guide_dislike_${message.id}"),
          ) {
            Icon(
              imageVector =
                if (message.feedback == "dislike") Icons.Rounded.ThumbDown
                else Icons.Outlined.ThumbDown,
              contentDescription = "Needs improvement",
              tint =
                if (message.feedback == "dislike") MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun TypingIndicatorDots() {
  val transition = rememberInfiniteTransition(label = "typing_dots")
  val dot1 by
    transition.animateFloat(
      initialValue = 0.25f,
      targetValue = 1f,
      animationSpec = infiniteRepeatable(tween(450), RepeatMode.Reverse),
      label = "d1",
    )
  val dot2 by
    transition.animateFloat(
      initialValue = 0.25f,
      targetValue = 1f,
      animationSpec = infiniteRepeatable(tween(450, delayMillis = 150), RepeatMode.Reverse),
      label = "d2",
    )
  val dot3 by
    transition.animateFloat(
      initialValue = 0.25f,
      targetValue = 1f,
      animationSpec = infiniteRepeatable(tween(450, delayMillis = 300), RepeatMode.Reverse),
      label = "d3",
    )

  Row(
    modifier = Modifier.padding(vertical = 4.dp).testTag("guide_typing_indicator"),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    listOf(dot1, dot2, dot3).forEach { alpha ->
      Box(
        modifier =
          Modifier.size(8.dp)
            .alpha(alpha)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary)
      )
    }
  }
}

@Composable
private fun GuideHistoryDrawer(
  sessions: List<GuideSessionSummary>,
  activeSessionId: String?,
  onNewChat: () -> Unit,
  onSelectSession: (String) -> Unit,
  onDeleteSession: (String) -> Unit,
) {
  val now = System.currentTimeMillis()
  val todaySessions = remember(sessions, now) {
    sessions.filter { now - it.updatedAtMillis < TimeUnit.DAYS.toMillis(1) }
  }
  val weekSessions = remember(sessions, now) {
    sessions.filter {
      val age = now - it.updatedAtMillis
      age >= TimeUnit.DAYS.toMillis(1) && age < TimeUnit.DAYS.toMillis(7)
    }
  }
  val olderSessions = remember(sessions, now) {
    sessions.filter { now - it.updatedAtMillis >= TimeUnit.DAYS.toMillis(7) }
  }

  ModalDrawerSheet(modifier = Modifier.width(300.dp).fillMaxHeight()) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
      Button(
        onClick = onNewChat,
        modifier = Modifier.fillMaxWidth().testTag("drawer_new_chat_button"),
      ) {
        Icon(Icons.Rounded.AddComment, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text("New Chat")
      }
      Spacer(modifier = Modifier.height(14.dp))
      Text(
        text = "Saved Chats",
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(8.dp))

      if (sessions.isEmpty()) {
        Box(
          modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "Inka chats emi levu.\nFirst doubt adugu — ikkada auto-save avuthundi!",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )
        }
      } else {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          if (todaySessions.isNotEmpty()) {
            item { DrawerSectionLabel("Today") }
            items(todaySessions, key = { it.sessionId }) { session ->
              DrawerSessionRow(
                session = session,
                isActive = session.sessionId == activeSessionId,
                onSelect = { onSelectSession(session.sessionId) },
                onDelete = { onDeleteSession(session.sessionId) },
              )
            }
          }
          if (weekSessions.isNotEmpty()) {
            item { DrawerSectionLabel("Previous 7 Days") }
            items(weekSessions, key = { it.sessionId }) { session ->
              DrawerSessionRow(
                session = session,
                isActive = session.sessionId == activeSessionId,
                onSelect = { onSelectSession(session.sessionId) },
                onDelete = { onDeleteSession(session.sessionId) },
              )
            }
          }
          if (olderSessions.isNotEmpty()) {
            item { DrawerSectionLabel("Older") }
            items(olderSessions, key = { it.sessionId }) { session ->
              DrawerSessionRow(
                session = session,
                isActive = session.sessionId == activeSessionId,
                onSelect = { onSelectSession(session.sessionId) },
                onDelete = { onDeleteSession(session.sessionId) },
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun DrawerSectionLabel(text: String) {
  Text(
    text = text,
    style = MaterialTheme.typography.labelSmall,
    fontWeight = FontWeight.SemiBold,
    color = MaterialTheme.colorScheme.primary,
    modifier = Modifier.padding(top = 10.dp, bottom = 4.dp, start = 4.dp),
  )
}

@Composable
private fun DrawerSessionRow(
  session: GuideSessionSummary,
  isActive: Boolean,
  onSelect: () -> Unit,
  onDelete: () -> Unit,
) {
  Surface(
    shape = MaterialTheme.shapes.small,
    color =
      if (isActive) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
      else MaterialTheme.colorScheme.surface,
    modifier = Modifier.fillMaxWidth().clickable { onSelect() },
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(start = 10.dp, end = 2.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = Icons.Outlined.ChatBubbleOutline,
        contentDescription = null,
        tint =
          if (isActive) MaterialTheme.colorScheme.primary
          else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(16.dp),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = session.title,
        style = MaterialTheme.typography.bodySmall,
        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f),
      )
      IconButton(onClick = onDelete) {
        Icon(
          imageVector = Icons.Outlined.DeleteOutline,
          contentDescription = "Delete chat ${session.title}",
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(18.dp),
        )
      }
    }
  }
}

@Composable
private fun GuideErrorBanner(
  message: String,
  canRetry: Boolean,
  onRetry: () -> Unit,
  onDismiss: () -> Unit,
) {
  Surface(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp).testTag("guide_error_banner"),
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.errorContainer,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Rounded.ErrorOutline,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onErrorContainer,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = message,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onErrorContainer,
          modifier = Modifier.weight(1f),
        )
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
      ) {
        TextButton(onClick = onDismiss) {
          Text("Dismiss", color = MaterialTheme.colorScheme.onErrorContainer)
        }
        if (canRetry) {
          Button(
            onClick = onRetry,
            modifier = Modifier.testTag("guide_retry_button"),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
          ) {
            Icon(
              imageVector = Icons.Rounded.Refresh,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("Retry")
          }
        }
      }
    }
  }
}
