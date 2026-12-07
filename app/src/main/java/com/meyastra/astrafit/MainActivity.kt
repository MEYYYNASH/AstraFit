package com.meyastra.astrafit

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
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
import com.meyastra.astrafit.data.repository.WorkoutTelemetryRepository
import com.meyastra.astrafit.ui.components.AmbientGlassBackground
import com.meyastra.astrafit.ui.components.AnimalBottomNavigation
import com.meyastra.astrafit.ui.components.AnimalStyleBackground
import com.meyastra.astrafit.ui.components.AppTab
import com.meyastra.astrafit.ui.components.AstraFitBottomNavigation
import com.meyastra.astrafit.ui.components.AstraFitNavigationRail
import com.meyastra.astrafit.ui.components.QuickLogActivitySheet
import com.meyastra.astrafit.ui.components.rememberReducedMotion
import com.meyastra.astrafit.ui.i18n.AstraLanguage
import com.meyastra.astrafit.ui.screens.ActivityScreen
import com.meyastra.astrafit.ui.screens.FirstTimeSetupScreen
import com.meyastra.astrafit.ui.screens.HomeScreen
import com.meyastra.astrafit.ui.screens.MapScreen
import com.meyastra.astrafit.ui.screens.ProfileScreen
import com.meyastra.astrafit.ui.screens.ProgressScreen
import com.meyastra.astrafit.ui.screens.SettingsScreen
import com.meyastra.astrafit.ui.settings.SpeedSettingsScreen
import com.meyastra.astrafit.ui.summary.WorkoutSummaryScreen
import com.meyastra.astrafit.ui.theme.AnimalStyleId
import com.meyastra.astrafit.ui.theme.AnimalStylePrefs
import com.meyastra.astrafit.ui.theme.AstraAppearancePrefs
import com.meyastra.astrafit.ui.theme.AstraFitTheme
import com.meyastra.astrafit.ui.theme.AstraMascotSticker
import com.meyastra.astrafit.ui.theme.AstraThemePreset
import com.meyastra.astrafit.ui.theme.CustomAstraThemeConfig
import com.meyastra.astrafit.ui.theme.LocalAstraPalette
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
fun AstraFitRootApp(
    forceLocalOfflineMode: Boolean = true,
    skipOnboardingForTest: Boolean = false
) {
    val context = LocalContext.current
    val reducedMotion = rememberReducedMotion()
    var selectedTheme by remember(context) {
        mutableStateOf(AstraAppearancePrefs.loadTheme(context))
    }
    var customThemeConfig by remember(context) {
        mutableStateOf(AstraAppearancePrefs.loadCustomThemeConfig(context))
    }
    var selectedLanguage by remember(context) {
        mutableStateOf(AstraAppearancePrefs.loadLanguage(context))
    }
    var selectedMascot by remember(context) {
        mutableStateOf(AstraAppearancePrefs.loadMascotSticker(context))
    }
    var isGlassUiEnabled by remember(context) {
        mutableStateOf(AstraAppearancePrefs.loadGlassUiEnabled(context))
    }
    var customNickname by remember(context) {
        mutableStateOf(AstraAppearancePrefs.loadCustomNickname(context))
    }
    var selectedAnimalStyle by remember(context) {
        mutableStateOf(AnimalStylePrefs.loadAnimalStyle(context))
    }
    var useAnimalStyleTheme by remember(context) {
        mutableStateOf(AnimalStylePrefs.isAnimalStyleActive(context))
    }
    var animalReplayTrigger by remember { mutableStateOf(0) }

    val onSelectTheme: (AstraThemePreset) -> Unit = { preset ->
        selectedTheme = preset
        useAnimalStyleTheme = false
        AstraAppearancePrefs.saveTheme(context, preset)
        AnimalStylePrefs.setAnimalStyleActive(context, false)
    }
    val onApplyCustomTheme: (CustomAstraThemeConfig) -> Unit = { updatedConfig ->
        customThemeConfig = updatedConfig
        selectedTheme = AstraThemePreset.CUSTOM_STUDIO
        useAnimalStyleTheme = false
        AstraAppearancePrefs.saveCustomThemeConfig(context, updatedConfig)
        AstraAppearancePrefs.saveTheme(context, AstraThemePreset.CUSTOM_STUDIO)
        AnimalStylePrefs.setAnimalStyleActive(context, false)
    }
    val onSelectLanguage: (AstraLanguage) -> Unit = { language ->
        selectedLanguage = language
        AstraAppearancePrefs.saveLanguage(context, language)
    }
    val onSelectMascot: (AstraMascotSticker) -> Unit = { mascot ->
        selectedMascot = mascot
        AstraAppearancePrefs.saveMascotSticker(context, mascot)
        val mapped = AnimalStyleId.fromLegacyMascot(mascot)
        selectedAnimalStyle = mapped
        useAnimalStyleTheme = true
        animalReplayTrigger += 1
        AnimalStylePrefs.saveAnimalStyle(context, mapped)
    }
    val onSelectAnimalStyle: (AnimalStyleId) -> Unit = { animal ->
        selectedAnimalStyle = animal
        useAnimalStyleTheme = true
        animalReplayTrigger += 1
        AnimalStylePrefs.saveAnimalStyle(context, animal)
    }
    val onToggleGlassUi: (Boolean) -> Unit = { enabled ->
        isGlassUiEnabled = enabled
        AstraAppearancePrefs.saveGlassUiEnabled(context, enabled)
    }
    val onSaveNickname: (String) -> Unit = { nickname ->
        customNickname = nickname.trim()
        AstraAppearancePrefs.saveCustomNickname(context, customNickname)
    }

    val isDark = if (useAnimalStyleTheme) {
        selectedAnimalStyle.tokens.isDark
    } else if (selectedTheme == AstraThemePreset.CUSTOM_STUDIO) {
        customThemeConfig.isDark
    } else {
        selectedTheme.isDark
    }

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

    AstraFitTheme(
        preset = selectedTheme,
        customConfig = customThemeConfig,
        language = selectedLanguage,
        mascotSticker = selectedMascot,
        isGlassUiEnabled = isGlassUiEnabled,
        animalStyle = selectedAnimalStyle,
        useAnimalStyleTheme = useAnimalStyleTheme,
        animalReplayTrigger = animalReplayTrigger
    ) {
        val activeUser = currentUser
        if (!firebaseReady || activeUser == null) {
            AstraFitAuthenticatedApp(
                currentUserId = LocalOfflineAstraFitRepository.LOCAL_USER_ID,
                userEmail = "Local Device Mode",
                selectedTheme = selectedTheme,
                customThemeConfig = customThemeConfig,
                selectedLanguage = selectedLanguage,
                selectedMascot = selectedMascot,
                selectedAnimalStyle = selectedAnimalStyle,
                useAnimalStyleTheme = useAnimalStyleTheme,
                isGlassUiEnabled = isGlassUiEnabled,
                customNickname = customNickname,
                useCloudBackend = false,
                skipOnboardingForTest = skipOnboardingForTest,
                onSelectTheme = onSelectTheme,
                onApplyCustomTheme = onApplyCustomTheme,
                onSelectLanguage = onSelectLanguage,
                onSelectMascot = onSelectMascot,
                onSelectAnimalStyle = onSelectAnimalStyle,
                onToggleGlassUi = onToggleGlassUi,
                onSaveNickname = onSaveNickname,
                onThemeChange = { wantDark ->
                    if (selectedTheme == AstraThemePreset.CUSTOM_STUDIO) {
                        onApplyCustomTheme(customThemeConfig.copy(isDark = wantDark))
                    } else {
                        onSelectTheme(AstraThemePreset.toggledDarkVariant(selectedTheme, wantDark))
                    }
                },
                onSignedOut = {}
            )
        } else {
            val uid = activeUser.uid
            key(uid) {
                AstraFitAuthenticatedApp(
                    currentUserId = uid,
                    userEmail = activeUser.email,
                    selectedTheme = selectedTheme,
                    customThemeConfig = customThemeConfig,
                    selectedLanguage = selectedLanguage,
                    selectedMascot = selectedMascot,
                    selectedAnimalStyle = selectedAnimalStyle,
                    useAnimalStyleTheme = useAnimalStyleTheme,
                    isGlassUiEnabled = isGlassUiEnabled,
                    customNickname = customNickname,
                    useCloudBackend = true,
                    skipOnboardingForTest = skipOnboardingForTest,
                    onSelectTheme = onSelectTheme,
                    onApplyCustomTheme = onApplyCustomTheme,
                    onSelectLanguage = onSelectLanguage,
                    onSelectMascot = onSelectMascot,
                    onSelectAnimalStyle = onSelectAnimalStyle,
                    onToggleGlassUi = onToggleGlassUi,
                    onSaveNickname = onSaveNickname,
                    onThemeChange = { wantDark ->
                        if (selectedTheme == AstraThemePreset.CUSTOM_STUDIO) {
                            onApplyCustomTheme(customThemeConfig.copy(isDark = wantDark))
                        } else {
                            onSelectTheme(AstraThemePreset.toggledDarkVariant(selectedTheme, wantDark))
                        }
                    },
                    onSignedOut = { currentUser = null }
                )
            }
        }
    }
}

@Composable
fun AstraFitAuthenticatedApp(
    currentUserId: String,
    userEmail: String?,
    selectedTheme: AstraThemePreset,
    customThemeConfig: CustomAstraThemeConfig = CustomAstraThemeConfig(),
    selectedLanguage: AstraLanguage = AstraLanguage.ENGLISH,
    selectedMascot: AstraMascotSticker = AstraMascotSticker.PANDA,
    selectedAnimalStyle: AnimalStyleId = AnimalStyleId.PANDA,
    useAnimalStyleTheme: Boolean = true,
    isGlassUiEnabled: Boolean = true,
    customNickname: String = "",
    useCloudBackend: Boolean = true,
    skipOnboardingForTest: Boolean = false,
    onSelectTheme: (AstraThemePreset) -> Unit,
    onApplyCustomTheme: (CustomAstraThemeConfig) -> Unit = {},
    onSelectLanguage: (AstraLanguage) -> Unit = {},
    onSelectMascot: (AstraMascotSticker) -> Unit = {},
    onSelectAnimalStyle: (AnimalStyleId) -> Unit = {},
    onToggleGlassUi: (Boolean) -> Unit = {},
    onSaveNickname: (String) -> Unit = {},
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
                    currentUserId = currentUserId,
                    telemetryRepository = WorkoutTelemetryRepository(app)
                )
            }
        }
    )

    LaunchedEffect(Unit) {
        viewModel.loadSpeedSettings(context)
    }

    val workoutsState by viewModel.workoutsState.collectAsStateWithLifecycle()
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val liveSession by viewModel.liveGpsState.collectAsStateWithLifecycle()
    val speedSettings by viewModel.speedSettings.collectAsStateWithLifecycle()
    val savedSpeedWorkouts by viewModel.savedSpeedWorkouts.collectAsStateWithLifecycle()
    val favoriteMusicTracks by viewModel.favoriteMusicTracks.collectAsStateWithLifecycle()
    val activeWorkoutSummary by viewModel.activeWorkoutSummary.collectAsStateWithLifecycle()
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
    var showSpeedSettings by remember { mutableStateOf(false) }
    var showFullSettings by remember { mutableStateOf(false) }
    var showFirstTimeSetup by remember(skipOnboardingForTest) {
        mutableStateOf(!skipOnboardingForTest && !AstraAppearancePrefs.isOnboardingCompleted(context))
    }
    val snackbarHostState = remember { SnackbarHostState() }

    BackHandler(enabled = !showFirstTimeSetup && !showSpeedSettings && !showFullSettings && activeWorkoutSummary == null && selectedTab != AppTab.HOME) {
        selectedTab = AppTab.HOME
    }

    LaunchedEffect(actionError, actionMessage) {
        val msg = actionError ?: actionMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessages()
        }
    }

    val palette = LocalAstraPalette.current
    val isDark = palette.isDark
    val background = palette.background
    val card = palette.card
    val textColor = palette.text
    val secondary = palette.secondary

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

    AnimatedContent(
        targetState = showFirstTimeSetup,
        transitionSpec = {
            if (reducedMotion) {
                fadeIn(snap()) togetherWith fadeOut(snap())
            } else {
                (fadeIn(tween(340, easing = FastOutSlowInEasing)) +
                    scaleIn(tween(360, easing = FastOutSlowInEasing), initialScale = 0.95f))
                    .togetherWith(
                        fadeOut(tween(240, easing = FastOutSlowInEasing)) +
                            scaleOut(tween(260, easing = FastOutSlowInEasing), targetScale = 1.03f)
                    )
            }
        },
        label = "firstTimeSetupToMainTransition"
    ) { isShowingSetup ->
        if (isShowingSetup) {
            FirstTimeSetupScreen(
                selectedTheme = selectedTheme,
                categoryTiles = visibleCategoryTiles,
                selectedCategoryIds = selectedCategoryIds,
                isCategoryEditMode = isCategoryEditMode,
                onSelectTheme = onSelectTheme,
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
                onFinishSetup = {
                    AstraAppearancePrefs.setOnboardingCompleted(context, true)
                    showFirstTimeSetup = false
                }
            )
        } else {
            val renderMainShell: @Composable () -> Unit = {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isWideScreen = maxWidth >= 600.dp
                val density = LocalDensity.current
                val slideUpOffsetPx = with(density) { 12.dp.roundToPx() }

                Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = {
                        SnackbarHost(
                            hostState = snackbarHostState,
                            modifier = Modifier
                                .navigationBarsPadding()
                                .padding(bottom = if (isWideScreen) 12.dp else 84.dp)
                        )
                    }
                ) { paddingValues ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = paddingValues.calculateTopPadding())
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
                                        (fadeIn(tween(240, easing = FastOutSlowInEasing)) +
                                            slideInVertically(tween(260, easing = FastOutSlowInEasing)) { slideUpOffsetPx })
                                            .togetherWith(
                                                fadeOut(tween(150, easing = FastOutSlowInEasing))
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
                                savedSpeedWorkouts = savedSpeedWorkouts,
                                speedSettings = speedSettings,
                                isWorkoutsLoading = workoutsState is UiState.Loading,
                                profile = userProfile,
                                customNickname = customNickname,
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
                                onQuickLaunchActivity = { sportId ->
                                    selectedActivityType = sportId
                                    viewModel.selectLiveActivityType(sportId)
                                    selectedTab = AppTab.ACTIVITY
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
                                speedSettings = speedSettings,
                                savedSpeedWorkouts = savedSpeedWorkouts,
                                recentWorkouts = workoutsList,
                                favoriteMusicTracks = favoriteMusicTracks,
                                gymDraftSets = gymDraftSets,
                                onSelectActivityType = { type ->
                                    selectedActivityType = type
                                    viewModel.selectLiveActivityType(type)
                                },
                                onConfigureGhostPacer = { config ->
                                    viewModel.configureGhostPacer(config)
                                },
                                onCycleSpeedUnit = {
                                    viewModel.cycleSpeedUnit(context)
                                },
                                onOpenSpeedSettings = {
                                    showSpeedSettings = true
                                },
                                onOpenSavedSummary = { workoutId ->
                                    viewModel.openSavedWorkoutSummary(workoutId)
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
                                onDiscardGps = {
                                    viewModel.discardGpsWorkout(context)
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
                                onAddFavoriteTrack = { title, artist, cat, bpm ->
                                    viewModel.addFavoriteMusicTrack(title, artist, cat, bpm)
                                },
                                onDeleteFavoriteTrack = { trackId ->
                                    viewModel.deleteFavoriteMusicTrack(trackId)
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
                                onConfigureGhostPacer = { config ->
                                    viewModel.configureGhostPacer(config)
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
                                savedSpeedWorkouts = savedSpeedWorkouts,
                                liveSession = liveSession,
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
                                    showFullSettings = true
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
                                selectedTheme = selectedTheme,
                                customThemeConfig = customThemeConfig,
                                selectedLanguage = selectedLanguage,
                                selectedMascot = selectedMascot,
                                selectedAnimalStyle = selectedAnimalStyle,
                                customNickname = customNickname,
                                userEmail = userEmail,
                                profile = userProfile,
                                onSaveNickname = { newNickname ->
                                    onSaveNickname(newNickname)
                                    viewModel.saveUserProfileSettings(
                                        displayName = newNickname,
                                        weeklyDistanceGoalKm = userProfile?.weeklyDistanceGoalKm ?: 25.0,
                                        weeklyCalorieGoalKcal = userProfile?.weeklyCalorieGoalKcal ?: 2000L,
                                        githubOwner = userProfile?.githubOwner ?: "MEYYYNASH",
                                        githubRepo = userProfile?.githubRepo ?: "AstraFit",
                                        releaseChannel = userProfile?.releaseChannel ?: "Stable"
                                    )
                                },
                                onSelectMascot = onSelectMascot,
                                onSelectAnimalStyle = onSelectAnimalStyle,
                                onOpenFullSettings = { showFullSettings = true },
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

                            // 10 Unique Animal Bottom Navigations (or classic glass nav when using Theme Studio)
                            if (!isWideScreen && !showSpeedSettings && !showFullSettings && activeWorkoutSummary == null) {
                                Box(
                                    modifier = Modifier.align(Alignment.BottomCenter)
                                ) {
                                    if (useAnimalStyleTheme) {
                                        AnimalBottomNavigation(
                                            selectedTab = selectedTab,
                                            onSelectTab = { selectedTab = it },
                                            onQuickActionClick = { showQuickLogSheet = true }
                                        )
                                    } else {
                                        AstraFitBottomNavigation(
                                            selectedTab = selectedTab,
                                            isDark = isDark,
                                            cardColor = card,
                                            textColor = textColor,
                                            secondaryColor = secondary,
                                            onSelectTab = { selectedTab = it },
                                            onQuickActionClick = { showQuickLogSheet = true },
                                            liveSession = liveSession,
                                            speedUnit = speedSettings.speedUnit,
                                            onTogglePauseResume = {
                                                if (liveSession.trackerState == com.meyastra.astrafit.viewmodel.ActiveTrackerState.RUNNING) {
                                                    viewModel.pauseGpsWorkout(context)
                                                } else if (liveSession.trackerState == com.meyastra.astrafit.viewmodel.ActiveTrackerState.PAUSED) {
                                                    viewModel.resumeGpsWorkout(context, true)
                                                }
                                            },
                                            onOpenLiveWorkout = {
                                                selectedTab = AppTab.ACTIVITY
                                            }
                                        )
                                    }
                                }
                            }

                            if (showFullSettings && !showSpeedSettings) {
                                SettingsScreen(
                                    text = textColor,
                                    secondary = secondary,
                                    isDark = isDark,
                                    selectedTheme = selectedTheme,
                                    customThemeConfig = customThemeConfig,
                                    selectedLanguage = selectedLanguage,
                                    selectedMascot = selectedMascot,
                                    selectedAnimalStyle = selectedAnimalStyle,
                                    isGlassUiEnabled = isGlassUiEnabled,
                                    customNickname = customNickname,
                                    profile = userProfile,
                                    updateCheckResult = updateCheckResult,
                                    updateDownloadState = updateDownloadState,
                                    onSelectTheme = onSelectTheme,
                                    onApplyCustomTheme = onApplyCustomTheme,
                                    onSelectLanguage = onSelectLanguage,
                                    onSelectMascot = onSelectMascot,
                                    onSelectAnimalStyle = onSelectAnimalStyle,
                                    onToggleGlassUi = onToggleGlassUi,
                                    onThemeChange = onThemeChange,
                                    onOpenSpeedSettings = { showSpeedSettings = true },
                                    onReplaySetup = {
                                        showFullSettings = false
                                        showFirstTimeSetup = true
                                    },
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
                                    onBack = { showFullSettings = false }
                                )
                            }

                            if (showSpeedSettings) {
                                SpeedSettingsScreen(
                                    settings = speedSettings,
                                    background = background,
                                    card = card,
                                    text = textColor,
                                    secondary = secondary,
                                    onUpdateSettings = { updated ->
                                        viewModel.updateSpeedSettings(context, updated)
                                    },
                                    onBack = { showSpeedSettings = false }
                                )
                            }

                            val summaryToShow = activeWorkoutSummary
                            if (summaryToShow != null) {
                                WorkoutSummaryScreen(
                                    summary = summaryToShow,
                                    settings = speedSettings,
                                    isDark = isDark,
                                    background = background,
                                    card = card,
                                    text = textColor,
                                    secondary = secondary,
                                    onDone = { viewModel.dismissWorkoutSummary() }
                                )
                            }
                }
            }
        }
            }
            }
            if (useAnimalStyleTheme) {
                AnimalStyleBackground { renderMainShell() }
            } else {
                AmbientGlassBackground { renderMainShell() }
            }
        }
    }
}
