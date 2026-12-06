package com.meyastra.astrafit

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowInsetsControllerCompat
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.BuildConfig
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.meyastra.astrafit.auth.AuthScreen
import com.meyastra.astrafit.auth.signOutUser
import com.meyastra.astrafit.data.AstraFitRepository
import com.meyastra.astrafit.data.LocalOfflineAstraFitRepository
import com.meyastra.astrafit.ui.components.AppTab
import com.meyastra.astrafit.ui.components.AstraFitBottomNavigation
import com.meyastra.astrafit.ui.components.AstraFitNavigationRail
import com.meyastra.astrafit.ui.components.QuickLogActivitySheet
import com.meyastra.astrafit.ui.components.rememberReducedMotion
import com.meyastra.astrafit.ui.screens.ActivityScreen
import com.meyastra.astrafit.ui.screens.HomeScreen
import com.meyastra.astrafit.ui.screens.MapScreen
import com.meyastra.astrafit.ui.screens.ProfileScreen
import com.meyastra.astrafit.ui.screens.ProgressScreen
import com.meyastra.astrafit.ui.theme.AstraDarkBackground
import com.meyastra.astrafit.ui.theme.AstraDarkCard
import com.meyastra.astrafit.ui.theme.AstraDarkSecondaryText
import com.meyastra.astrafit.ui.theme.AstraFitTheme
import com.meyastra.astrafit.ui.theme.AstraLightBackground
import com.meyastra.astrafit.ui.theme.AstraLightCard
import com.meyastra.astrafit.ui.theme.AstraLightPrimaryText
import com.meyastra.astrafit.ui.theme.AstraLightSecondaryText
import com.meyastra.astrafit.viewmodel.AstraFitViewModel
import com.meyastra.astrafit.viewmodel.UiState

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI or Firebase operations
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            AstraFitRootApp()
        }
    }
}

@Composable
fun AstraFitRootApp(forceLocalOfflineMode: Boolean = false) {
    val context = LocalContext.current
    val reducedMotion = rememberReducedMotion()
    var isDark by remember { mutableStateOf(false) }
    val firebaseReady = remember(context, forceLocalOfflineMode) {
        !forceLocalOfflineMode && isFirebaseAvailable(context)
    }

    var currentUser by remember(firebaseReady) {
        mutableStateOf<FirebaseUser?>(
            if (firebaseReady) runCatching { Firebase.auth.currentUser }.getOrNull() else null
        )
    }

    if (firebaseReady) {
        DisposableEffect(Unit) {
            val authInstance = runCatching { Firebase.auth }.getOrNull()
            val listener = FirebaseAuth.AuthStateListener { auth ->
                currentUser = auth.currentUser
            }
            authInstance?.addAuthStateListener(listener)
            onDispose {
                authInstance?.removeAuthStateListener(listener)
            }
        }
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowInsetsControllerCompat(window, view)
                controller.isAppearanceLightStatusBars = !isDark
                controller.isAppearanceLightNavigationBars = !isDark
            }
        }
    }

    AstraFitTheme(isDark = isDark) {
        if (!firebaseReady) {
            AstraFitAuthenticatedApp(
                currentUserId = LocalOfflineAstraFitRepository.LOCAL_USER_ID,
                userEmail = "Local Device Mode (Offline)",
                isDark = isDark,
                useCloudBackend = false,
                onThemeChange = { isDark = it },
                onSignedOut = {}
            )
        } else {
            Crossfade(
                targetState = currentUser,
                animationSpec = if (reducedMotion) snap() else tween(durationMillis = 300, easing = FastOutSlowInEasing),
                label = "authCrossfade"
            ) { user ->
                if (user == null) {
                    AuthScreen(
                        onAuthSuccess = {
                            currentUser = runCatching { Firebase.auth.currentUser }.getOrNull()
                        }
                    )
                } else {
                    val uid = user.uid
                    key(uid) {
                        AstraFitAuthenticatedApp(
                            currentUserId = uid,
                            userEmail = user.email,
                            isDark = isDark,
                            useCloudBackend = true,
                            onThemeChange = { isDark = it },
                            onSignedOut = { currentUser = null }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AstraFitAuthenticatedApp(
    currentUserId: String,
    userEmail: String?,
    isDark: Boolean,
    useCloudBackend: Boolean = true,
    onThemeChange: (Boolean) -> Unit,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val reducedMotion = rememberReducedMotion()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: AstraFitViewModel = viewModel(
        key = "${currentUserId}_${useCloudBackend}",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val repo = if (useCloudBackend && isFirebaseAvailable(app)) {
                    runCatching {
                        val databaseId = app.getString(R.string.firestore_database_id)
                        AstraFitRepository(FirebaseFirestore.getInstance(databaseId))
                    }.getOrElse {
                        LocalOfflineAstraFitRepository(app)
                    }
                } else {
                    LocalOfflineAstraFitRepository(app)
                }
                AstraFitViewModel(
                    repository = repo,
                    currentUserId = currentUserId
                )
            }
        }
    )

    val workoutsState by viewModel.workoutsState.collectAsStateWithLifecycle()
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val liveSession by viewModel.liveGpsState.collectAsStateWithLifecycle()
    val selectedHistoryWorkoutId by viewModel.selectedHistoryWorkoutId.collectAsStateWithLifecycle()
    val gymDraftSets by viewModel.gymDraftSets.collectAsStateWithLifecycle()
    val aiCoachState by viewModel.aiCoachState.collectAsStateWithLifecycle()
    val updateCheckResult by viewModel.updateCheckResult.collectAsStateWithLifecycle()
    val updateDownloadState by viewModel.updateDownloadState.collectAsStateWithLifecycle()
    val selectedCategoryIds by viewModel.selectedCategoryIds.collectAsStateWithLifecycle()
    val customCategoryTiles by viewModel.customCategoryTiles.collectAsStateWithLifecycle()
    val hiddenBuiltInIds by viewModel.hiddenBuiltInIds.collectAsStateWithLifecycle()
    val isCategoryEditMode by viewModel.isCategoryEditMode.collectAsStateWithLifecycle()
    val actionError by viewModel.actionError.collectAsStateWithLifecycle()
    val actionMessage by viewModel.actionMessage.collectAsStateWithLifecycle()

    val visibleCategoryTiles = remember(customCategoryTiles, hiddenBuiltInIds) {
        viewModel.getAllVisibleCategoryTiles()
    }

    var selectedTab by remember { mutableStateOf(AppTab.HOME) }
    var selectedActivityType by remember { mutableStateOf("Running") }
    var showQuickLogSheet by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    BackHandler(enabled = selectedTab != AppTab.HOME) {
        selectedTab = AppTab.HOME
    }

    LaunchedEffect(actionError, actionMessage) {
        val msg = actionError ?: actionMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessages()
        }
    }

    val themeColorSpec = if (reducedMotion) snap<Color>() else tween(durationMillis = 260)
    val background by animateColorAsState(
        targetValue = if (isDark) AstraDarkBackground else AstraLightBackground,
        animationSpec = themeColorSpec,
        label = "bgTheme"
    )
    val card by animateColorAsState(
        targetValue = if (isDark) AstraDarkCard else AstraLightCard,
        animationSpec = themeColorSpec,
        label = "cardTheme"
    )
    val textColor by animateColorAsState(
        targetValue = if (isDark) Color(0xFFF7F9F5) else AstraLightPrimaryText,
        animationSpec = themeColorSpec,
        label = "textTheme"
    )
    val secondary by animateColorAsState(
        targetValue = if (isDark) AstraDarkSecondaryText else AstraLightSecondaryText,
        animationSpec = themeColorSpec,
        label = "secondaryTheme"
    )

    if (showQuickLogSheet) {
        QuickLogActivitySheet(
            isDark = isDark,
            onDismiss = { showQuickLogSheet = false },
            onSaveActivity = { type, title, dist, dur, kcal, steps, notes ->
                viewModel.logQuickActivitySession(
                    activityType = type,
                    title = title,
                    distanceKm = dist,
                    durationMinutes = dur,
                    caloriesKcal = kcal,
                    stepsCount = steps,
                    notes = notes
                )
            },
            onStartLiveTracker = { type ->
                selectedActivityType = type
                viewModel.selectLiveActivityType(type)
                selectedTab = AppTab.ACTIVITY
            }
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 600.dp

        Scaffold(
            containerColor = background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!isWideScreen) {
                    AstraFitBottomNavigation(
                        selectedTab = selectedTab,
                        isDark = isDark,
                        cardColor = card,
                        textColor = textColor,
                        secondaryColor = secondary,
                        onSelectTab = { selectedTab = it },
                        onQuickActionClick = { showQuickLogSheet = true }
                    )
                }
            }
        ) { paddingValues ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                if (isWideScreen) {
                    AstraFitNavigationRail(
                        selectedTab = selectedTab,
                        isDark = isDark,
                        cardColor = card,
                        textColor = textColor,
                        secondaryColor = secondary,
                        onSelectTab = { selectedTab = it }
                    )
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    val workoutsList = (workoutsState as? UiState.Success)?.data.orEmpty()
                    val userProfile = (profileState as? UiState.Success)?.data

                    AnimatedContent(
                        targetState = selectedTab,
                        transitionSpec = {
                            if (reducedMotion) {
                                fadeIn(snap()) togetherWith fadeOut(snap())
                            } else {
                                val forward = targetState.ordinal >= initialState.ordinal
                                val slideOffset = { fullWidth: Int ->
                                    if (forward) (fullWidth * 0.08f).toInt() else -(fullWidth * 0.08f).toInt()
                                }
                                (fadeIn(tween(220, easing = FastOutSlowInEasing)) +
                                    slideInHorizontally(tween(240, easing = FastOutSlowInEasing), slideOffset))
                                    .togetherWith(
                                        fadeOut(tween(150, easing = FastOutSlowInEasing)) +
                                            slideOutHorizontally(tween(180, easing = FastOutSlowInEasing)) { fullWidth ->
                                                if (forward) -(fullWidth * 0.05f).toInt() else (fullWidth * 0.05f).toInt()
                                            }
                                    )
                            }
                        },
                        label = "tabContentTransition"
                    ) { tab ->
                        when (tab) {
                            AppTab.HOME -> HomeScreen(
                                background = background,
                                card = card,
                                text = textColor,
                                secondary = secondary,
                                isDark = isDark,
                                workouts = workoutsList,
                                isWorkoutsLoading = workoutsState is UiState.Loading,
                                profile = userProfile,
                                liveSession = liveSession,
                                categoryTiles = visibleCategoryTiles,
                                selectedCategoryIds = selectedCategoryIds,
                                isCategoryEditMode = isCategoryEditMode,
                                onToggleCategory = { tileId ->
                                    viewModel.toggleCategorySelection(tileId)
                                    if (tileId in setOf("Running", "Gym", "Walking", "Cycling")) {
                                        selectedActivityType = tileId
                                    }
                                },
                                onToggleCategoryEditMode = {
                                    viewModel.toggleCategoryEditMode()
                                },
                                onAddCustomCategory = { name, iconKey ->
                                    viewModel.addCustomCategoryTile(name, iconKey)
                                },
                                onRemoveCategory = { tileId ->
                                    viewModel.removeCategoryTile(tileId)
                                },
                                onStartWorkoutClick = {
                                    selectedTab = AppTab.ACTIVITY
                                },
                                onOpenLiveMapClick = {
                                    viewModel.selectHistoryWorkoutForMap(null)
                                    selectedTab = AppTab.MAP
                                },
                                onOpenSavedRoute = { workoutId ->
                                    viewModel.selectHistoryWorkoutForMap(workoutId)
                                    selectedTab = AppTab.MAP
                                }
                            )

                            AppTab.ACTIVITY -> ActivityScreen(
                                card = card,
                                text = textColor,
                                secondary = secondary,
                                selectedActivityType = selectedActivityType,
                                liveSession = liveSession,
                                gymDraftSets = gymDraftSets,
                                onSelectActivityType = { type ->
                                    selectedActivityType = type
                                    viewModel.selectLiveActivityType(type)
                                },
                                onStartGps = { hasPermission ->
                                    viewModel.selectLiveActivityType(selectedActivityType)
                                    viewModel.startGpsWorkout(context, hasPermission)
                                },
                                onPauseGps = { viewModel.pauseGpsWorkout(context) },
                                onResumeGps = { hasPermission ->
                                    viewModel.resumeGpsWorkout(context, hasPermission)
                                },
                                onFinishGps = { customTitle ->
                                    viewModel.finishAndSaveGpsWorkout(context, customTitle)
                                },
                                onToggleAutoPause = { enabled ->
                                    viewModel.toggleAutoPause(enabled)
                                },
                                onOpenMapScreen = {
                                    viewModel.selectHistoryWorkoutForMap(null)
                                    selectedTab = AppTab.MAP
                                },
                                onAddGymSet = { ex, s, r, w ->
                                    viewModel.addGymSetToDraft(ex, s, r, w)
                                },
                                onRemoveGymSet = { idx ->
                                    viewModel.removeGymSetFromDraft(idx)
                                },
                                onSaveGymWorkout = { title, dur, notes ->
                                    viewModel.saveGymWorkoutSession(title, dur, notes)
                                },
                                onLogQuickSession = { type, title, dist, dur, kcal, steps, notes ->
                                    viewModel.logQuickActivitySession(
                                        activityType = type,
                                        title = title,
                                        distanceKm = dist,
                                        durationMinutes = dur,
                                        caloriesKcal = kcal,
                                        stepsCount = steps,
                                        notes = notes
                                    )
                                }
                            )

                            AppTab.MAP -> MapScreen(
                                card = card,
                                text = textColor,
                                secondary = secondary,
                                isDark = isDark,
                                liveSession = liveSession,
                                recentWorkouts = workoutsList,
                                selectedHistoryWorkoutId = selectedHistoryWorkoutId,
                                onSelectHistoryWorkout = { workoutId ->
                                    viewModel.selectHistoryWorkoutForMap(workoutId)
                                },
                                onShareWorkoutGpx = { workout ->
                                    viewModel.exportWorkoutGpx(context, workout)
                                },
                                onStartGps = { hasPermission ->
                                    viewModel.startGpsWorkout(context, hasPermission)
                                },
                                onPauseGps = {
                                    viewModel.pauseGpsWorkout(context)
                                },
                                onResumeGps = { hasPermission ->
                                    viewModel.resumeGpsWorkout(context, hasPermission)
                                },
                                onFinishGps = {
                                    viewModel.finishAndSaveGpsWorkout(context)
                                },
                                onRefreshCurrentLocation = {
                                    viewModel.refreshCurrentGpsFix(context)
                                }
                            )

                            AppTab.PROGRESS -> ProgressScreen(
                                card = card,
                                text = textColor,
                                secondary = secondary,
                                isDark = isDark,
                                workoutsState = workoutsState,
                                profile = userProfile,
                                selectedCategoryIds = selectedCategoryIds,
                                aiCoachState = aiCoachState,
                                onRequestAiCoach = { question ->
                                    viewModel.generateAiCoachInsights(question)
                                },
                                onDeleteWorkout = { workoutId ->
                                    viewModel.deleteWorkout(workoutId)
                                },
                                onEditGoalClick = {
                                    selectedTab = AppTab.PROFILE
                                },
                                onOpenSavedRoute = { workoutId ->
                                    viewModel.selectHistoryWorkoutForMap(workoutId)
                                    selectedTab = AppTab.MAP
                                },
                                onShareWorkoutGpx = { workout ->
                                    viewModel.exportWorkoutGpx(context, workout)
                                }
                            )

                            AppTab.PROFILE -> ProfileScreen(
                                card = card,
                                text = textColor,
                                secondary = secondary,
                                isDark = isDark,
                                userEmail = userEmail,
                                profile = userProfile,
                                updateCheckResult = updateCheckResult,
                                updateDownloadState = updateDownloadState,
                                onThemeChange = onThemeChange,
                                onSaveProfile = { name, distGoal, kcalGoal, owner, repo, channel ->
                                    viewModel.saveUserProfileSettings(
                                        displayName = name,
                                        weeklyDistanceGoalKm = distGoal,
                                        weeklyCalorieGoalKcal = kcalGoal,
                                        githubOwner = owner,
                                        githubRepo = repo,
                                        releaseChannel = channel
                                    )
                                },
                                onChannelChange = { channel ->
                                    viewModel.updateReleaseChannel(channel)
                                },
                                onCheckForUpdate = { owner, repo, channel ->
                                    viewModel.checkForGitHubUpdate(
                                        currentVersionCode = BuildConfig.VERSION_CODE,
                                        currentVersionName = BuildConfig.VERSION_NAME,
                                        ownerOverride = owner,
                                        repoOverride = repo,
                                        channelOverride = channel
                                    )
                                },
                                onDownloadUpdate = { releaseInfo ->
                                    viewModel.downloadReleaseApk(context, releaseInfo)
                                },
                                onInstallUpdate = {
                                    viewModel.installDownloadedApk(context)
                                },
                                onSignOut = if (useCloudBackend) {
                                    {
                                        signOutUser(
                                            credentialManager = credentialManager,
                                            scope = scope,
                                            onSignOutComplete = onSignedOut
                                        )
                                    }
                                } else {
                                    null
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
