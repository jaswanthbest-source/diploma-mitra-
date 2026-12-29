package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.attemptAutoSignIn
import com.example.auth.authStateFlow
import com.example.auth.onGoogleSignInClicked
import com.example.auth.signOutUser
import com.example.data.DiplomaRepository
import com.example.data.ai.DoubtAiRepository
import com.example.data.ai.MitraGuideAiRepository
import com.example.data.local.AppDatabase
import com.example.data.local.UserPreferencesRepository
import com.example.data.remote.FirestoreSyncRepository
import com.example.ui.DiplomaViewModel
import com.example.ui.GuideChatViewModel
import com.example.ui.components.DiplomaTopBar
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CareerScreen
import com.example.ui.screens.GoalsScreen
import com.example.ui.screens.GuideChatScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.PlannerScreen
import com.example.ui.screens.ProgressDoubtsScreen
import com.example.ui.theme.DiplomaMitraTheme
import com.example.ui.theme.SuccessEmerald
import com.example.util.OfflineExporter
import com.example.util.configureAppCheck
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class AppTab(
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
) {
  LEARN("Learn", Icons.Rounded.School, Icons.Outlined.School, "nav_learn"),
  CAREER("Career", Icons.Rounded.Explore, Icons.Outlined.Explore, "nav_career"),
  GOALS("GOALS", Icons.Rounded.Flag, Icons.Outlined.Flag, "nav_goals"),
  PLANNER("Plan", Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth, "nav_plan"),
  PROGRESS("Progress", Icons.Rounded.Analytics, Icons.Outlined.Analytics, "nav_progress"),
}

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    // Must initialize App Check (including debug token intent extra) BEFORE UI & Firebase operations
    configureAppCheck(this, intent)
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      DiplomaMitraRoot()
    }
  }
}

@Composable
fun DiplomaMitraRoot() {
  val context = LocalContext.current
  val appContext = context.applicationContext
  val coroutineScope = rememberCoroutineScope()
  val credentialManager = remember(context) { CredentialManager.create(context) }

  val firebaseAuth = remember { com.example.auth.getFirebaseAuthOrNull() }
  val authFlow = remember(firebaseAuth) { firebaseAuth?.authStateFlow() ?: kotlinx.coroutines.flow.flowOf(null) }
  val currentUser by authFlow.collectAsStateWithLifecycle(initialValue = firebaseAuth?.currentUser)
  var continueOffline by rememberSaveable { mutableStateOf(false) }

  LaunchedEffect(firebaseAuth) {
    if (firebaseAuth != null && firebaseAuth.currentUser == null) {
      attemptAutoSignIn(
        context = context,
        credentialManager = credentialManager,
        onAuthSuccess = {},
        onUnauthenticated = {},
        scope = coroutineScope,
      )
    }
  }

  val prefsRepo = remember(appContext) { UserPreferencesRepository(appContext) }
  val prefsState by
    prefsRepo.prefsFlow.collectAsStateWithLifecycle(
      initialValue = com.example.data.local.UserPrefsState()
    )

  if (currentUser == null && !continueOffline) {
    DiplomaMitraTheme(darkTheme = prefsState.isDarkMode) {
      Surface(modifier = Modifier.fillMaxSize()) {
        AuthScreen(
          onAuthSuccess = { continueOffline = false },
          onContinueOffline = { continueOffline = true },
        )
      }
    }
  } else {
    val uid = currentUser?.uid
    key(uid ?: "offline") {
      val repository =
        remember(uid, appContext) {
          val db = AppDatabase.getInstance(appContext)
          val remote = if (uid != null) FirestoreSyncRepository(appContext) else null
          DiplomaRepository(
            db = db,
            prefs = prefsRepo,
            remote = remote,
            currentUserId = uid,
          )
        }
      val vm: DiplomaViewModel =
        viewModel(
          key = uid ?: "offline",
          factory =
            viewModelFactory {
              initializer {
                DiplomaViewModel(
                  repository = repository,
                  doubtAiRepository = DoubtAiRepository(),
                )
              }
            },
        )
      val guideVm: GuideChatViewModel =
        viewModel(
          key = "guide_${uid ?: "offline"}",
          factory =
            viewModelFactory {
              initializer {
                GuideChatViewModel(
                  repository = repository,
                  aiRepository = MitraGuideAiRepository(),
                  backendRepository = com.example.data.chatbot.GuideChatRepository(),
                )
              }
            },
        )
      DiplomaMitraApp(
        viewModel = vm,
        guideChatViewModel = guideVm,
        currentUser = currentUser,
        onSignInWithGoogle = { onSuccess, onError, onCancelled ->
          onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
              continueOffline = false
              onSuccess()
            },
            onAuthError = onError,
            scope = coroutineScope,
            onAuthCancelled = onCancelled,
          )
        },
        onSignOut = {
          signOutUser(
            credentialManager = credentialManager,
            scope = coroutineScope,
            onSignOutComplete = { continueOffline = false },
          )
        },
      )
    }
  }
}

@Composable
fun DiplomaMitraApp(
  viewModel: DiplomaViewModel,
  guideChatViewModel: GuideChatViewModel = viewModel(),
  currentUser: FirebaseUser? = null,
  onSignInWithGoogle: (onSuccess: () -> Unit, onError: (String) -> Unit, onCancelled: () -> Unit) -> Unit =
    { _, _, _ -> },
  onSignOut: () -> Unit = {},
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val doubtAiState by viewModel.doubtAiState.collectAsStateWithLifecycle()
  val guideUiState by guideChatViewModel.uiState.collectAsStateWithLifecycle()

  var selectedTab by rememberSaveable { mutableStateOf(AppTab.LEARN) }
  var showAccountDialog by rememberSaveable { mutableStateOf(false) }
  var showGuideChat by rememberSaveable { mutableStateOf(false) }

  val context = LocalContext.current
  val snackbarHostState = remember { SnackbarHostState() }
  val coroutineScope = rememberCoroutineScope()

  LaunchedEffect(uiState.cloudSyncError) {
    val err = uiState.cloudSyncError
    if (!err.isNullOrBlank()) {
      snackbarHostState.showSnackbar("Cloud sync notice: $err")
      viewModel.dismissCloudSyncError()
    }
  }

  BackHandler(enabled = selectedTab != AppTab.LEARN) {
    selectedTab = AppTab.LEARN
  }

  val stateHolder = rememberSaveableStateHolder()

  val createTxtLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
      if (uri != null) {
        coroutineScope.launch {
          val result =
            withContext(Dispatchers.IO) {
              val txt =
                OfflineExporter.buildPlainTextStudyPack(
                  examName = uiState.examName,
                  examDateFormatted = uiState.examDateFormatted,
                  daysUntilExam = uiState.daysUntilExam,
                  timetable = uiState.studyBlocks,
                  logs = uiState.learningLogs,
                  streakDays = uiState.streakDays,
                  totalMinutes = uiState.totalMinutesStudied,
                )
              OfflineExporter.writeTextToUri(context, uri, txt)
            }
          snackbarHostState.showSnackbar(
            if (result.isSuccess) "Saved offline study pack (.txt)!"
            else "Could not save file. Please try again."
          )
        }
      }
    }

  val triggerExportText = {
    createTxtLauncher.launch("DiplomaMitra_Study_Pack.txt")
  }

  val triggerPrintPdf = {
    coroutineScope.launch {
      val html =
        withContext(Dispatchers.Default) {
          OfflineExporter.buildPrintFriendlyHtml(
            examName = uiState.examName,
            examDateFormatted = uiState.examDateFormatted,
            daysUntilExam = uiState.daysUntilExam,
            timetable = uiState.studyBlocks,
            logs = uiState.learningLogs,
            streakDays = uiState.streakDays,
            totalMinutes = uiState.totalMinutesStudied,
          )
        }
      OfflineExporter.printStudyPackHtml(
        context = context,
        html = html,
        onUnavailable = {
          coroutineScope.launch {
            snackbarHostState.showSnackbar("Printing is not available on this device.")
          }
        },
      )
    }
    Unit
  }

  DiplomaMitraTheme(darkTheme = uiState.isDarkMode) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      val useNavRail = maxWidth >= 600.dp

      Row(modifier = Modifier.fillMaxSize()) {
        if (useNavRail) {
          NavigationRail(modifier = Modifier.fillMaxHeight()) {
            AppTab.entries.forEach { tab ->
              NavigationRailItem(
                selected = selectedTab == tab,
                onClick = { selectedTab = tab },
                modifier = Modifier.testTag(tab.testTag),
                icon = {
                  Icon(
                    imageVector =
                      if (selectedTab == tab) tab.selectedIcon else tab.unselectedIcon,
                    contentDescription = tab.label,
                  )
                },
                label = { Text(tab.label) },
              )
            }
          }
        }

        Scaffold(
          modifier = Modifier.fillMaxSize(),
          contentWindowInsets = WindowInsets.safeDrawing,
          snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
          topBar = {
            DiplomaTopBar(
              isDarkMode = uiState.isDarkMode,
              onToggleDarkMode = { viewModel.toggleDarkMode(!uiState.isDarkMode) },
              useTeluguScript = uiState.useTeluguScript,
              onToggleTeluguScript = { viewModel.toggleTeluguScript(!uiState.useTeluguScript) },
              isCloudConnected = uiState.isCloudConnected,
              onAccountClick = { showAccountDialog = true },
            )
          },
          floatingActionButton = {
            ExtendedFloatingActionButton(
              onClick = { showGuideChat = true },
              icon = {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.Chat,
                  contentDescription = null,
                )
              },
              text = { Text("Guide") },
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
              modifier = Modifier.testTag("floating_guide_button"),
            )
          },
          bottomBar = {
            if (!useNavRail) {
              NavigationBar {
                AppTab.entries.forEach { tab ->
                  NavigationBarItem(
                    selected = selectedTab == tab,
                    onClick = { selectedTab = tab },
                    modifier = Modifier.testTag(tab.testTag),
                    icon = {
                      Icon(
                        imageVector =
                          if (selectedTab == tab) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = tab.label,
                      )
                    },
                    label = { Text(tab.label) },
                  )
                }
              }
            }
          },
        ) { innerPadding ->
          Box(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
          ) {
            Box(modifier = Modifier.fillMaxSize().widthIn(max = 840.dp)) {
              Crossfade(
                targetState = selectedTab,
                animationSpec = tween(durationMillis = 180),
                label = "tab_crossfade",
              ) { tab ->
                stateHolder.SaveableStateProvider(tab.name) {
                  when (tab) {
                    AppTab.LEARN ->
                      LearnScreen(
                        uiState = uiState,
                        onNextEnglishLesson = viewModel::nextEnglishLesson,
                        onCompleteEnglishQuiz = viewModel::markEnglishQuizDone,
                      )
                    AppTab.CAREER ->
                      CareerScreen(
                        dynamicCurriculum = uiState.dynamicCurriculum,
                        useTeluguScript = uiState.useTeluguScript,
                      )
                    AppTab.GOALS ->
                      GoalsScreen(
                        skillStatuses = uiState.skillStatuses,
                        onUpdateSkillStatus = viewModel::setSkillStatus,
                        onAskGuide = { prompt ->
                          showGuideChat = true
                          guideChatViewModel.startNewChat()
                          guideChatViewModel.sendMessage(prompt)
                        },
                      )
                    AppTab.PLANNER ->
                      PlannerScreen(
                        uiState = uiState,
                        onToggleProjectStep = viewModel::toggleProjectStep,
                        onUpdateExamTarget = viewModel::updateExamTarget,
                        onAddStudyBlock = viewModel::addStudyBlock,
                        onToggleStudyBlock = viewModel::toggleStudyBlock,
                        onDeleteStudyBlock = viewModel::deleteStudyBlock,
                        onExportText = triggerExportText,
                        onPrintPdf = triggerPrintPdf,
                        onUpdateReminderSettings = viewModel::updateReminderSettings,
                      )
                    AppTab.PROGRESS ->
                      ProgressDoubtsScreen(
                        uiState = uiState,
                        onAddLearningLog = viewModel::addLearningLog,
                        onDeleteLearningLog = viewModel::deleteLearningLog,
                        onSubmitDoubt = viewModel::askAiDoubt,
                        onDeleteDoubt = viewModel::deleteDoubt,
                        onExportText = triggerExportText,
                        onPrintPdf = triggerPrintPdf,
                        doubtAiState = doubtAiState,
                        onSubmitOfflineDoubt = viewModel::submitOfflineDoubt,
                        onDismissAiError = viewModel::dismissDoubtAiError,
                      )
                  }
                }
              }
            }
          }
        }
      }
    }

    if (showGuideChat) {
      Surface(modifier = Modifier.fillMaxSize()) {
        GuideChatScreen(
          uiState = guideUiState,
          onSendMessage = guideChatViewModel::sendMessage,
          onStopGenerating = guideChatViewModel::stopGenerating,
          onRegenerateMessage = guideChatViewModel::regenerateMessage,
          onToggleFeedback = guideChatViewModel::toggleFeedback,
          onNewChat = guideChatViewModel::startNewChat,
          onSelectSession = guideChatViewModel::selectSession,
          onDeleteSession = guideChatViewModel::deleteSession,
          onRetry = guideChatViewModel::retryLastFailed,
          onDismissError = guideChatViewModel::dismissError,
          onClose = { showGuideChat = false },
        )
      }
    }

    if (showAccountDialog) {
      AccountSyncDialog(
        currentUser = currentUser,
        onSyncNow = {
          viewModel.syncNowToCloud()
          showAccountDialog = false
          coroutineScope.launch {
            snackbarHostState.showSnackbar("Syncing your timetable, logs & doubts to cloud...")
          }
        },
        onSignInWithGoogle = { onDone, onErr, onCancel ->
          onSignInWithGoogle(
            {
              onDone()
              showAccountDialog = false
            },
            onErr,
            onCancel,
          )
        },
        onSignOut = {
          showAccountDialog = false
          onSignOut()
        },
        onDismiss = { showAccountDialog = false },
      )
    }
  }
}

@Composable
private fun AccountSyncDialog(
  currentUser: FirebaseUser?,
  onSyncNow: () -> Unit,
  onSignInWithGoogle: (onSuccess: () -> Unit, onError: (String) -> Unit, onCancelled: () -> Unit) -> Unit,
  onSignOut: () -> Unit,
  onDismiss: () -> Unit,
) {
  var isSigningIn by remember { mutableStateOf(false) }
  var authError by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector =
            if (currentUser != null) Icons.Rounded.CloudDone else Icons.Outlined.CloudOff,
          contentDescription = null,
          tint =
            if (currentUser != null) SuccessEmerald
            else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = if (currentUser != null) "Cloud Backup Active" else "Offline Study Mode",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
        )
      }
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (currentUser != null) {
          Text(
            text = "Signed in as ${currentUser.displayName ?: "Diploma Student"}",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
          )
          if (!currentUser.email.isNullOrBlank()) {
            Text(
              text = currentUser.email.orEmpty(),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Text(
            text =
              "Your weekly timetable, study logs, project progress, and doubts sync automatically across devices.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Button(
            onClick = onSyncNow,
            modifier = Modifier.fillMaxWidth().testTag("sync_now_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.CloudSync,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Sync Now")
          }
          OutlinedButton(
            onClick = onSignOut,
            modifier = Modifier.fillMaxWidth().testTag("sign_out_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.Logout,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Sign Out")
          }
        } else {
          Text(
            text =
              "You are currently studying locally on this device. Sign in with Google anytime to back up your notes and access live curriculum sync.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          if (!authError.isNullOrBlank()) {
            Surface(
              shape = MaterialTheme.shapes.small,
              color = MaterialTheme.colorScheme.errorContainer,
            ) {
              Text(
                text = authError.orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.fillMaxWidth().padding(10.dp),
              )
            }
          }
          Button(
            onClick = {
              isSigningIn = true
              authError = null
              onSignInWithGoogle(
                { isSigningIn = false },
                { msg ->
                  isSigningIn = false
                  authError = msg
                },
                { isSigningIn = false },
              )
            },
            enabled = !isSigningIn,
            modifier = Modifier.fillMaxWidth().testTag("dialog_google_sign_in_button"),
          ) {
            if (isSigningIn) {
              CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                color = MaterialTheme.colorScheme.onPrimary,
                strokeWidth = 2.dp,
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text("Signing in...")
            } else {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.Login,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text("Sign in with Google")
            }
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text("Close")
      }
    },
  )
}
