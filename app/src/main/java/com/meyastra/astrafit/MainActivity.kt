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
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.meyastra.astrafit.auth.AuthScreen
import com.meyastra.astrafit.auth.signOutUser
import com.meyastra.astrafit.data.AstraFitRepository
import com.meyastra.astrafit.ui.components.AppTab
import com.meyastra.astrafit.ui.components.AstraFitBottomNavigation
import com.meyastra.astrafit.ui.components.AstraFitNavigationRail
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
import com.meyastra.astrafit.updater.UpdateDialog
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
fun AstraFitRootApp() {
    var isDark by remember { mutableStateOf(false) }
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose {
            Firebase.auth.removeAuthStateListener(listener)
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
        Crossfade(
            targetState = currentUser,
            animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
            label = "authCrossfade"
        ) { user ->
            if (user == null) {
                AuthScreen(
                    onAuthSuccess = {
                        currentUser = Firebase.auth.currentUser
                    }
                )
            } else {
                val uid = user.uid
                key(uid) {
                    AstraFitAuthenticatedApp(
                        currentUserId = uid,
                        userEmail = user.email,
                        isDark = isDark,
                        onThemeChange = { isDark = it },
                        onSignedOut = { currentUser = null }
                    )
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
    onThemeChange: (Boolean) -> Unit,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: AstraFitViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                AstraFitViewModel(
                    repository = AstraFitRepository(db),
                    currentUserId = currentUserId
                )
            }
        }
    )

    val workoutsState by viewModel.workoutsState.collectAsStateWithLifecycle()
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val liveSession by viewModel.liveGpsState.collectAsStateWithLifecycle()
    val gymDraftSets by viewModel.gymDraftSets.collectAsStateWithLifecycle()
    val aiCoachState by viewModel.aiCoachState.collectAsStateWithLifecycle()
    val updateCheckResult by viewModel.updateCheckResult.collectAsStateWithLifecycle()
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

    val background by animateColorAsState(
        targetValue = if (isDark) AstraDarkBackground else AstraLightBackground,
        animationSpec = tween(durationMillis = 280),
        label = "bgTheme"
    )
    val card by animateColorAsState(
        targetValue = if (isDark) AstraDarkCard else AstraLightCard,
        animationSpec = tween(durationMillis = 280),
        label = "cardTheme"
    )
    val textColor by animateColorAsState(
        targetValue = if (isDark) Color.White else AstraLightPrimaryText,
        animationSpec = tween(durationMillis = 280),
        label = "textTheme"
    )
    val secondary by animateColorAsState(
        targetValue = if (isDark) AstraDarkSecondaryText else AstraLightSecondaryText,
        animationSpec = tween(durationMillis = 280),
        label = "secondaryTheme"
    )

    UpdateDialog(
        result = updateCheckResult,
        onDismiss = { viewModel.dismissUpdateDialog() }
    )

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
                        onQuickActionClick = {
                            selectedTab = if (selectedTab == AppTab.ACTIVITY) AppTab.MAP else AppTab.ACTIVITY
                        }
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
                            onPauseGps = { viewModel.pauseGpsWorkout() },
                            onResumeGps = { hasPermission ->
                                viewModel.resumeGpsWorkout(context, hasPermission)
                            },
                            onFinishGps = { customTitle ->
                                viewModel.finishAndSaveGpsWorkout(customTitle)
                            },
                            onOpenMapScreen = { selectedTab = AppTab.MAP },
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
                            onStartGps = { hasPermission ->
                                viewModel.startGpsWorkout(context, hasPermission)
                            },
                            onPauseGps = {
                                viewModel.pauseGpsWorkout()
                            },
                            onResumeGps = { hasPermission ->
                                viewModel.resumeGpsWorkout(context, hasPermission)
                            },
                            onFinishGps = {
                                viewModel.finishAndSaveGpsWorkout()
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
                            onCheckForUpdate = { owner, repo ->
                                viewModel.checkForGitHubUpdate(
                                    currentVersionCode = BuildConfig.VERSION_CODE,
                                    currentVersionName = BuildConfig.VERSION_NAME,
                                    ownerOverride = owner,
                                    repoOverride = repo
                                )
                            },
                            onSignOut = {
                                signOutUser(
                                    credentialManager = credentialManager,
                                    scope = scope,
                                    onSignOutComplete = onSignedOut
                                )
                            }
                        )
                        }
                    }
                }
            }
        }
    }
}
