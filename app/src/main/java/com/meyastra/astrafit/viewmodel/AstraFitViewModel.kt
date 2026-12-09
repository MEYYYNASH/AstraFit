package com.meyastra.astrafit.viewmodel

import android.annotation.SuppressLint
import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.LocationServices
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import com.google.firebase.firestore.FirebaseFirestoreException
import com.meyastra.astrafit.data.WorkoutDataRepository
import com.meyastra.astrafit.data.database.FavoriteMusicTrackEntity
import com.meyastra.astrafit.data.database.GymRoutineTemplateEntity
import com.meyastra.astrafit.data.database.WorkoutEntity
import com.meyastra.astrafit.data.models.CustomCategoryTile
import com.meyastra.astrafit.data.models.DefaultCategoriesCatalog
import com.meyastra.astrafit.data.models.GymExerciseSet
import com.meyastra.astrafit.data.models.GymExerciseSetCodec
import com.meyastra.astrafit.data.models.UserProfile
import com.meyastra.astrafit.data.models.WorkoutSession
import com.meyastra.astrafit.data.preferences.SpeedSettingsPreferences
import com.meyastra.astrafit.data.repository.WorkoutTelemetryRepository
import com.meyastra.astrafit.domain.calculator.SpeedCalculator
import com.meyastra.astrafit.domain.model.CompletedWorkoutSummary
import com.meyastra.astrafit.domain.model.PaceUnit
import com.meyastra.astrafit.domain.model.SpeedSettings
import com.meyastra.astrafit.domain.model.SpeedUnit
import com.meyastra.astrafit.tracking.RouteCodec
import com.meyastra.astrafit.tracking.WorkoutTrackingEngine
import com.meyastra.astrafit.tracking.WorkoutTrackingService
import com.meyastra.astrafit.updater.GitHubReleaseUpdater
import com.meyastra.astrafit.updater.ReleaseInfo
import com.meyastra.astrafit.updater.UpdateCheckResult
import com.meyastra.astrafit.updater.UpdateDownloadState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import java.util.Locale
import kotlin.math.roundToLong

typealias ActiveTrackerState = com.meyastra.astrafit.tracking.ActiveTrackerState
typealias LiveGpsSessionState = com.meyastra.astrafit.tracking.LiveGpsSessionState

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface AiCoachUiState {
    data object Idle : AiCoachUiState
    data object Loading : AiCoachUiState
    data class Streaming(val text: String) : AiCoachUiState
    data class Success(val text: String) : AiCoachUiState
    data class Error(val message: String) : AiCoachUiState
}

class AstraFitViewModel(
    private val repository: WorkoutDataRepository,
    private val currentUserId: String,
    private val telemetryRepository: WorkoutTelemetryRepository? = null
) : ViewModel() {

    val workoutsState: StateFlow<UiState<List<WorkoutSession>>> =
        repository.observeWorkouts(currentUserId)
            .map<List<WorkoutSession>, UiState<List<WorkoutSession>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing workouts", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load workouts"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    val profileState: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId)
            .map<UserProfile?, UiState<UserProfile?>> { profile ->
                if (profile != null) {
                    syncCategoriesFromProfile(profile)
                }
                UiState.Success(profile)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing profile", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load profile"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    private val _selectedCategoryIds = MutableStateFlow(
        DefaultCategoriesCatalog.defaultSelectedIds
    )
    val selectedCategoryIds: StateFlow<Set<String>> = _selectedCategoryIds.asStateFlow()

    private val _customCategoryTiles = MutableStateFlow<List<CustomCategoryTile>>(emptyList())
    val customCategoryTiles: StateFlow<List<CustomCategoryTile>> = _customCategoryTiles.asStateFlow()

    private val _hiddenBuiltInIds = MutableStateFlow<Set<String>>(emptySet())
    val hiddenBuiltInIds: StateFlow<Set<String>> = _hiddenBuiltInIds.asStateFlow()

    private val _isCategoryEditMode = MutableStateFlow(false)
    val isCategoryEditMode: StateFlow<Boolean> = _isCategoryEditMode.asStateFlow()

    private val _actionError = MutableStateFlow<String?>(null)
    val actionError: StateFlow<String?> = _actionError.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    // Observes the process-scoped background Foreground Service tracking engine
    val liveGpsState: StateFlow<LiveGpsSessionState> = WorkoutTrackingEngine.sessionState

    // Speed & GPS Tracking Settings (units, accuracy, voice coach, custom zones)
    val speedSettings: StateFlow<SpeedSettings> = WorkoutTrackingEngine.settings

    // Room-backed local speed workout history
    val savedSpeedWorkouts: StateFlow<List<WorkoutEntity>> =
        (telemetryRepository?.allSavedWorkouts ?: kotlinx.coroutines.flow.flowOf(emptyList()))
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = emptyList()
            )

    // Room-backed local favorite workout music / PR power songs
    val favoriteMusicTracks: StateFlow<List<FavoriteMusicTrackEntity>> =
        (telemetryRepository?.favoriteMusicTracks ?: kotlinx.coroutines.flow.flowOf(emptyList()))
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = emptyList()
            )

    // Room-backed preset & custom gym workout routine templates
    val gymRoutineTemplates: StateFlow<List<GymRoutineTemplateEntity>> =
        (telemetryRepository?.gymRoutineTemplates ?: kotlinx.coroutines.flow.flowOf(emptyList()))
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = emptyList()
            )

    // Active post-workout or history summary sheet
    private val _activeWorkoutSummary = MutableStateFlow<CompletedWorkoutSummary?>(null)
    val activeWorkoutSummary: StateFlow<CompletedWorkoutSummary?> = _activeWorkoutSummary.asStateFlow()

    // Selected historical saved route ID for viewing on MapScreen (null = latest or live)
    private val _selectedHistoryWorkoutId = MutableStateFlow<String?>(null)
    val selectedHistoryWorkoutId: StateFlow<String?> = _selectedHistoryWorkoutId.asStateFlow()

    private val _gymDraftSets = MutableStateFlow<List<GymExerciseSet>>(emptyList())
    val gymDraftSets: StateFlow<List<GymExerciseSet>> = _gymDraftSets.asStateFlow()

    private val _loadedGymTemplateTitle = MutableStateFlow<String?>(null)
    val loadedGymTemplateTitle: StateFlow<String?> = _loadedGymTemplateTitle.asStateFlow()

    private val _loadedGymDurationMinutes = MutableStateFlow<Long?>(null)
    val loadedGymDurationMinutes: StateFlow<Long?> = _loadedGymDurationMinutes.asStateFlow()

    private val _gymTemplateLoadVersion = MutableStateFlow(0)
    val gymTemplateLoadVersion: StateFlow<Int> = _gymTemplateLoadVersion.asStateFlow()

    private val _aiCoachState = MutableStateFlow<AiCoachUiState>(AiCoachUiState.Idle)
    val aiCoachState: StateFlow<AiCoachUiState> = _aiCoachState.asStateFlow()

    private val _updateCheckResult = MutableStateFlow<UpdateCheckResult>(UpdateCheckResult.Idle)
    val updateCheckResult: StateFlow<UpdateCheckResult> = _updateCheckResult.asStateFlow()

    private val _updateDownloadState = MutableStateFlow<UpdateDownloadState>(UpdateDownloadState.Idle)
    val updateDownloadState: StateFlow<UpdateDownloadState> = _updateDownloadState.asStateFlow()

    private var downloadJob: Job? = null

    init {
        viewModelScope.launch {
            runCatching {
                telemetryRepository?.seedStarterFavoriteTracksIfEmpty()
                telemetryRepository?.seedStarterGymTemplatesIfEmpty()
            }
        }
    }

    fun addFavoriteMusicTrack(
        title: String,
        artist: String,
        workoutCategory: String,
        bpm: Int = 140
    ) {
        val repo = telemetryRepository ?: return
        val cleanTitle = title.trim()
        if (cleanTitle.isBlank()) return
        viewModelScope.launch {
            runCatching {
                repo.addFavoriteMusicTrack(cleanTitle, artist, workoutCategory, bpm)
            }.onSuccess {
                _actionMessage.value = "Saved '$cleanTitle' to your Workout Power Songs."
            }.onFailure { err ->
                _actionError.value = err.localizedMessage ?: "Failed to save song."
            }
        }
    }

    fun deleteFavoriteMusicTrack(trackId: Long) {
        val repo = telemetryRepository ?: return
        viewModelScope.launch {
            runCatching {
                repo.deleteFavoriteMusicTrack(trackId)
            }
        }
    }

    fun loadSpeedSettings(context: Context) {
        val loaded = SpeedSettingsPreferences.load(context.applicationContext)
        WorkoutTrackingEngine.updateSettings(loaded)
    }

    fun updateSpeedSettings(context: Context, newSettings: SpeedSettings) {
        SpeedSettingsPreferences.save(context.applicationContext, newSettings)
        WorkoutTrackingEngine.updateSettings(newSettings)
    }

    fun cycleSpeedUnit(context: Context) {
        val current = WorkoutTrackingEngine.settings.value
        val entries = SpeedUnit.entries
        val next = entries[(entries.indexOf(current.speedUnit) + 1) % entries.size]
        updateSpeedSettings(context, current.copy(speedUnit = next))
    }

    fun openSavedWorkoutSummary(workoutId: Long) {
        val repo = telemetryRepository ?: return
        viewModelScope.launch {
            val loaded = repo.loadWorkoutSummary(workoutId)
            if (loaded != null) {
                _activeWorkoutSummary.value = loaded
            } else {
                _actionError.value = "Could not load saved workout summary."
            }
        }
    }

    fun dismissWorkoutSummary() {
        _activeWorkoutSummary.value = null
    }

    private fun syncCategoriesFromProfile(profile: UserProfile) {
        val customTiles = if (profile.customCategoriesCsv.isNotBlank()) {
            DefaultCategoriesCatalog.parseCustomTiles(profile.customCategoriesCsv)
        } else {
            emptyList()
        }
        if (customTiles.isNotEmpty()) {
            _customCategoryTiles.value = customTiles
        }
        val customIds = _customCategoryTiles.value.map { it.id }.toSet()
        if (profile.selectedCategoriesCsv.isNotBlank()) {
            val parsedSelected = profile.selectedCategoriesCsv.split(",")
                .map { it.trim() }
                .filter { it.isNotBlank() }
                .toSet()
            _selectedCategoryIds.value = DefaultCategoriesCatalog.sanitizeSelectedCategories(
                rawIds = parsedSelected,
                customIds = customIds
            )
        }
    }

    fun getAllVisibleCategoryTiles(): List<CustomCategoryTile> {
        val hidden = _hiddenBuiltInIds.value
        val builtInVisible = DefaultCategoriesCatalog.builtInTiles.filter { it.id !in hidden }
        return builtInVisible + _customCategoryTiles.value
    }

    fun toggleCategorySelection(tileId: String) {
        val current = _selectedCategoryIds.value.toMutableSet()
        if (tileId in current) {
            if (current.size > 1) current.remove(tileId)
        } else {
            current.add(tileId)
        }
        _selectedCategoryIds.value = current

        if (tileId in setOf("Running", "Gym", "Walking", "Cycling") || _customCategoryTiles.value.any { it.id == tileId }) {
            selectLiveActivityType(tileId)
        }
        persistCategoryPreferencesSilently()
    }

    fun toggleCategoryEditMode() {
        _isCategoryEditMode.value = !_isCategoryEditMode.value
    }

    fun addCustomCategoryTile(title: String, iconKey: String) {
        val cleanTitle = title.trim().replace(",", "").replace(":", "").take(28)
        if (cleanTitle.isBlank()) return
        val newTile = CustomCategoryTile(
            id = cleanTitle,
            title = cleanTitle,
            iconKey = iconKey,
            isBuiltIn = false
        )
        val currentCustom = _customCategoryTiles.value.filter { !it.id.equals(cleanTitle, ignoreCase = true) }
        _customCategoryTiles.value = currentCustom + newTile
        _selectedCategoryIds.value = _selectedCategoryIds.value + cleanTitle
        _actionMessage.value = "Added '$cleanTitle' to your personal cards."
        persistCategoryPreferencesSilently()
    }

    fun removeCategoryTile(tileId: String) {
        val customMatch = _customCategoryTiles.value.any { it.id == tileId }
        if (customMatch) {
            _customCategoryTiles.value = _customCategoryTiles.value.filter { it.id != tileId }
        } else {
            _hiddenBuiltInIds.value = _hiddenBuiltInIds.value + tileId
        }
        _selectedCategoryIds.value = _selectedCategoryIds.value - tileId
        persistCategoryPreferencesSilently()
    }

    private fun persistCategoryPreferencesSilently() {
        val currentProfile = (profileState.value as? UiState.Success)?.data
        val isExisting = currentProfile != null
        val selectedCsv = _selectedCategoryIds.value.joinToString(",")
        val customCsv = DefaultCategoriesCatalog.encodeCustomTiles(_customCategoryTiles.value)

        viewModelScope.launch {
            repository.saveUserProfile(
                displayName = currentProfile?.displayName ?: "AstraFit Athlete",
                weeklyDistanceGoalKm = currentProfile?.weeklyDistanceGoalKm ?: 25.0,
                weeklyCalorieGoalKcal = currentProfile?.weeklyCalorieGoalKcal ?: 2000L,
                githubOwner = currentProfile?.githubOwner ?: "MEYYYNASH",
                githubRepo = currentProfile?.githubRepo ?: "AstraFit",
                releaseChannel = currentProfile?.releaseChannel ?: "Stable",
                selectedCategoriesCsv = selectedCsv,
                customCategoriesCsv = customCsv,
                isExisting = isExisting
            )
        }
    }

    private fun createAiModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryHighThinkingModel by lazy {
        createAiModel(modelName = "gemini-4-carbon", level = ThinkingLevel.HIGH)
    }

    private val secondaryHydrogenModel by lazy {
        createAiModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackFlashLiteModel by lazy {
        createAiModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientOrUnsupportedModelError(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        val message = e.message.orEmpty().lowercase()
        if ("app check" in message) return false
        if (e is ServerException) {
            if ("not found" in message || "404" in message || "not supported" in message || "billing" in message) {
                return true
            }
            if (NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithHighThinkingFailover(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryHighThinkingModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary high-thinking model timed out; failing over to gemini-4-hydrogen", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientOrUnsupportedModelError(e)) throw e
            Log.w(TAG, "Primary high-thinking model unavailable (${e.message}); failing over to gemini-4-hydrogen", e)
        }

        try {
            return withTimeout(SECONDARY_TIMEOUT_MS) { block(secondaryHydrogenModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Secondary model timed out; failing over to gemini-3.5-flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientOrUnsupportedModelError(e)) throw e
            Log.w(TAG, "Secondary model hit transient error; failing over to gemini-3.5-flash-lite", e)
        }

        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackFlashLiteModel) }
    }

    fun generateAiCoachInsights(customQuestion: String = "") {
        if (!repository.isCloudBacked) {
            _aiCoachState.value = AiCoachUiState.Error(
                "AI Coach requires Firebase configuration (add GOOGLE_SERVICES_JSON_BASE64 in GitHub Secrets and rebuild)."
            )
            return
        }
        val currentWorkouts = (workoutsState.value as? UiState.Success)?.data.orEmpty()
        val profile = (profileState.value as? UiState.Success)?.data
        val activeFocusTags = _selectedCategoryIds.value.joinToString(", ")

        val workoutSummary = if (currentWorkouts.isEmpty()) {
            "The user has not recorded any workouts yet, and has selected focus pillars: $activeFocusTags."
        } else {
            currentWorkouts.take(8).joinToString("\n") { w ->
                "- ${w.activityType}: '${w.title}' | ${String.format(Locale.US, "%.2f", w.distanceKm)} km | ${w.durationMinutes} min | ${w.stepsCount} steps | ${w.caloriesKcal} kcal | Pace: ${w.paceMinPerKm} | Gym: ${w.gymSetsSummary} | Notes: ${w.notes}"
            }
        }

        val prompt = buildString {
            appendLine("You are the AstraFit Performance & Life Balance Coach.")
            appendLine("Athlete: ${profile?.displayName ?: "AstraFit Athlete"}")
            appendLine("Selected Focus Pillars: $activeFocusTags")
            appendLine("Weekly Goals: ${profile?.weeklyDistanceGoalKm ?: 25.0} km, ${profile?.weeklyCalorieGoalKcal ?: 2000} kcal")
            appendLine("Recent Workout Log:")
            appendLine(workoutSummary)
            if (customQuestion.isNotBlank()) {
                appendLine("\nAthlete Question: $customQuestion")
            } else {
                appendLine("\nAnalyze my recent training volume, step consistency, recovery readiness, and alignment with my focus cards ($activeFocusTags). Give 3 concrete next steps.")
            }
            appendLine("Keep the response concise, motivating, and structured with clear bullet points. Do not use emojis.")
        }

        viewModelScope.launch {
            try {
                val fullText = runWithHighThinkingFailover { model ->
                    _aiCoachState.value = AiCoachUiState.Loading
                    val accumulated = StringBuilder()
                    model.generateContentStream(prompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            accumulated.append(delta)
                            _aiCoachState.value = AiCoachUiState.Streaming(accumulated.toString())
                        }
                    }
                    accumulated.toString()
                }
                if (fullText.isNotBlank()) {
                    _aiCoachState.value = AiCoachUiState.Success(fullText)
                } else {
                    _aiCoachState.value = AiCoachUiState.Error("AI Coach returned an empty response.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI Coach generation timed out", e)
                _aiCoachState.value = AiCoachUiState.Error("Coaching analysis timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI Coach generation failed", e)
                _aiCoachState.value = AiCoachUiState.Error(e.localizedMessage ?: "Failed to generate coaching analysis.")
            }
        }
    }

    fun selectLiveActivityType(activityType: String) {
        WorkoutTrackingEngine.selectActivityType(activityType)
    }

    fun toggleAutoPause(enabled: Boolean) {
        WorkoutTrackingEngine.toggleAutoPause(enabled)
    }

    fun configureGhostPacer(config: com.meyastra.astrafit.domain.model.GhostPacerConfig) {
        WorkoutTrackingEngine.configureGhostPacer(config)
    }

    fun selectHistoryWorkoutForMap(workoutId: String?) {
        _selectedHistoryWorkoutId.value = workoutId
    }

    fun exportWorkoutGpx(context: Context, workout: WorkoutSession) {
        val points = RouteCodec.decodeRoute(workout.routeSummary)
        val result = RouteCodec.shareWorkoutGpx(context, workout, points)
        result.onFailure { err ->
            _actionError.value = err.localizedMessage ?: "Unable to export GPX route."
        }
    }

    @SuppressLint("MissingPermission")
    fun refreshCurrentGpsFix(context: Context) {
        try {
            val client = LocationServices.getFusedLocationProviderClient(context.applicationContext)
            client.lastLocation.addOnSuccessListener { loc ->
                if (loc != null) {
                    WorkoutTrackingEngine.onPassiveLocationFix(loc.latitude, loc.longitude)
                }
            }
        } catch (_: Exception) {
        }
    }

    fun startGpsWorkout(context: Context, hasLocationPermission: Boolean) {
        val current = WorkoutTrackingEngine.sessionState.value
        if (current.trackerState == ActiveTrackerState.RUNNING) return

        // Switch map back to live mode when starting a new session
        _selectedHistoryWorkoutId.value = null

        if (hasLocationPermission) {
            WorkoutTrackingService.startOrResume(context.applicationContext, current.activityType)
        } else {
            WorkoutTrackingEngine.markStarted(
                activityType = current.activityType,
                hasLocationPermission = false,
                hasHardwareStepSensor = false,
                backgroundServiceActive = false
            )
            _actionMessage.value = "Grant location permission to record background GPS tracks."
        }
    }

    fun pauseGpsWorkout(context: Context? = null) {
        if (context != null) {
            WorkoutTrackingService.pause(context.applicationContext)
        } else {
            WorkoutTrackingEngine.markPaused()
        }
    }

    fun resumeGpsWorkout(context: Context, hasLocationPermission: Boolean) {
        val current = WorkoutTrackingEngine.sessionState.value
        if (current.trackerState != ActiveTrackerState.PAUSED) return
        if (hasLocationPermission) {
            WorkoutTrackingService.startOrResume(context.applicationContext, current.activityType)
        } else {
            WorkoutTrackingEngine.markStarted(
                activityType = current.activityType,
                hasLocationPermission = false,
                hasHardwareStepSensor = false,
                backgroundServiceActive = false
            )
        }
    }

    fun discardGpsWorkout(context: Context? = null) {
        if (context != null) {
            WorkoutTrackingService.stop(context.applicationContext)
        }
        WorkoutTrackingEngine.discardSession()
        _actionMessage.value = "Workout discarded."
    }

    fun finishAndSaveGpsWorkout(context: Context? = null, customTitle: String = "") {
        if (context != null) {
            WorkoutTrackingService.stop(context.applicationContext)
        }
        val (summary, recordedPoints) = WorkoutTrackingEngine.finishAndBuildSummary(customTitle)
        val durationMin = (summary.activeDurationSeconds / 60L).coerceAtLeast(1L)

        // Show rich post-workout summary immediately
        _activeWorkoutSummary.value = summary

        // Compress the entire route using Douglas-Peucker + Encoded Polyline for cloud/journal sync
        val routeEncoded = RouteCodec.encodeRoute(summary.routePoints)
        val summaryNote = String.format(
            Locale.US,
            "Avg %.1f km/h · Max %.1f km/h · +%dm climb · %d sprints · %d GPS pts",
            summary.averageSpeedKmh,
            summary.maximumSpeedKmh,
            summary.elevationGainMeters.toInt(),
            summary.sprints.size,
            summary.routePoints.size
        )

        val workout = WorkoutSession(
            userId = currentUserId,
            activityType = summary.activityType,
            title = summary.title,
            distanceKm = (summary.distanceKm * 100.0).roundToLong() / 100.0,
            durationMinutes = durationMin,
            caloriesKcal = summary.caloriesKcal.coerceAtLeast(durationMin * 6L),
            stepsCount = summary.stepsCount,
            paceMinPerKm = SpeedCalculator.formatPaceSeconds(summary.averagePaceSecondsPerKm, PaceUnit.MIN_PER_KM),
            routeSummary = routeEncoded,
            gymSetsSummary = "",
            notes = summaryNote
        )

        viewModelScope.launch {
            // Save full GPS coordinates, speed zones, and analytics locally into Room Database
            val savedRoomId = runCatching {
                telemetryRepository?.saveWorkoutSummary(summary, recordedPoints)
            }.getOrNull()
            if (savedRoomId != null && _activeWorkoutSummary.value == summary) {
                _activeWorkoutSummary.value = summary.copy(workoutId = savedRoomId)
            }

            // Also sync workout session into existing AstraFit journal repository
            val result = repository.addWorkout(workout)
            result.onSuccess {
                _actionMessage.value = "Saved ${workout.title} (${recordedPoints.size} GPS pts, Max ${
                    String.format(Locale.US, "%.1f", summary.maximumSpeedKmh)
                } km/h)."
            }.onFailure { err ->
                _actionError.value = err.localizedMessage ?: "Saved locally; cloud sync pending."
            }
        }
    }

    fun addGymSetToDraft(exerciseName: String, sets: Int, reps: Int, weightKg: Double) {
        val cleanName = exerciseName.trim().ifBlank { "Strength Exercise" }
        val newSet = GymExerciseSet(
            exerciseName = cleanName,
            sets = sets.coerceIn(1, 50),
            reps = reps.coerceIn(1, 200),
            weightKg = weightKg.coerceIn(0.0, 1000.0)
        )
        _gymDraftSets.value = _gymDraftSets.value + newSet
    }

    fun removeGymSetFromDraft(index: Int) {
        val current = _gymDraftSets.value.toMutableList()
        if (index in current.indices) {
            current.removeAt(index)
            _gymDraftSets.value = current
        }
    }

    fun saveCurrentGymDraftAsTemplate(
        templateName: String,
        categoryTag: String,
        estimatedDurationMinutes: Long
    ) {
        val repo = telemetryRepository ?: return
        val setsList = _gymDraftSets.value
        if (setsList.isEmpty()) {
            _actionError.value = "Add at least one exercise set before saving a preset template."
            return
        }
        val cleanName = templateName.trim().ifBlank { "Custom Gym Routine" }
        val cleanTag = categoryTag.trim().ifBlank { "Custom" }
        viewModelScope.launch {
            runCatching {
                repo.saveGymRoutineTemplate(
                    name = cleanName,
                    categoryTag = cleanTag,
                    estimatedDurationMinutes = estimatedDurationMinutes,
                    exercises = setsList
                )
            }.onSuccess {
                _actionMessage.value = "Saved '$cleanName' (${setsList.size} exercises) to Gym Presets."
            }.onFailure { err ->
                _actionError.value = err.localizedMessage ?: "Failed to save gym preset."
            }
        }
    }

    fun loadGymRoutineTemplate(
        template: GymRoutineTemplateEntity,
        replaceDraft: Boolean = true
    ) {
        val decoded = GymExerciseSetCodec.decode(template.exercisesJson)
        if (decoded.isEmpty()) {
            _actionError.value = "This template has no exercises to load."
            return
        }
        _gymDraftSets.value = if (replaceDraft) decoded else _gymDraftSets.value + decoded
        if (replaceDraft) {
            _loadedGymTemplateTitle.value = template.name
            _loadedGymDurationMinutes.value = template.estimatedDurationMinutes
            _gymTemplateLoadVersion.value += 1
        }
        _actionMessage.value = if (replaceDraft) {
            "Loaded '${template.name}' (${decoded.size} exercises)."
        } else {
            "Added '${template.name}' exercises to your active workout."
        }
        val repo = telemetryRepository ?: return
        viewModelScope.launch {
            runCatching { repo.markGymTemplateUsed(template.id) }
        }
    }

    fun deleteGymRoutineTemplate(templateId: Long) {
        val repo = telemetryRepository ?: return
        viewModelScope.launch {
            runCatching {
                repo.deleteGymRoutineTemplate(templateId)
            }.onSuccess {
                _actionMessage.value = "Removed preset template."
            }.onFailure { err ->
                _actionError.value = err.localizedMessage ?: "Failed to remove template."
            }
        }
    }

    fun saveGymWorkoutSession(sessionTitle: String, durationMinutes: Long, notes: String) {
        val setsList = _gymDraftSets.value
        if (setsList.isEmpty()) {
            _actionError.value = "Add at least one exercise set before saving your gym workout."
            return
        }
        val totalSets = setsList.sumOf { it.sets }
        val summary = setsList.joinToString(" | ") { it.formatLine() }
        val safeDuration = durationMinutes.coerceIn(5L, 360L)
        val estimatedKcal = (safeDuration * 7L) + (totalSets * 12L)
        val focusPillarSummary = _selectedCategoryIds.value.take(5).joinToString(", ")

        val workout = WorkoutSession(
            userId = currentUserId,
            activityType = "Gym",
            title = sessionTitle.ifBlank { "Gym Strength Session" },
            distanceKm = 0.0,
            durationMinutes = safeDuration,
            caloriesKcal = estimatedKcal,
            stepsCount = totalSets * 45L,
            paceMinPerKm = "$totalSets sets",
            routeSummary = "",
            gymSetsSummary = summary,
            notes = if (notes.isNotBlank()) notes else "Focus: $focusPillarSummary"
        )

        viewModelScope.launch {
            val res = repository.addWorkout(workout)
            res.onSuccess {
                _gymDraftSets.value = emptyList()
                _actionMessage.value = "Gym workout saved to your cloud journal."
            }.onFailure { err ->
                _actionError.value = err.localizedMessage ?: "Failed to save gym workout."
            }
        }
    }

    fun logQuickActivitySession(
        activityType: String,
        title: String,
        distanceKm: Double,
        durationMinutes: Long,
        caloriesKcal: Long,
        stepsCount: Long,
        notes: String
    ) {
        val pace = if (distanceKm > 0.05 && durationMinutes > 0L) {
            val minPerKm = durationMinutes.toDouble() / distanceKm
            val m = minPerKm.toInt()
            val s = ((minPerKm - m) * 60).toInt()
            String.format(Locale.US, "%d:%02d /km", m, s)
        } else {
            "--"
        }

        val workout = WorkoutSession(
            userId = currentUserId,
            activityType = activityType,
            title = title.ifBlank { "$activityType Session" },
            distanceKm = distanceKm,
            durationMinutes = durationMinutes,
            caloriesKcal = caloriesKcal,
            stepsCount = stepsCount,
            paceMinPerKm = pace,
            routeSummary = "",
            gymSetsSummary = "",
            notes = notes
        )

        viewModelScope.launch {
            val res = repository.addWorkout(workout)
            res.onSuccess {
                _actionMessage.value = "Logged ${workout.title}."
            }.onFailure { err ->
                _actionError.value = err.localizedMessage ?: "Failed to log activity."
            }
        }
    }

    fun deleteWorkout(workoutId: String) {
        if (_selectedHistoryWorkoutId.value == workoutId) {
            _selectedHistoryWorkoutId.value = null
        }
        viewModelScope.launch {
            val res = repository.deleteWorkout(workoutId)
            res.onFailure { err ->
                _actionError.value = err.localizedMessage ?: "Failed to delete workout."
            }
        }
    }

    fun saveUserProfileSettings(
        displayName: String,
        weeklyDistanceGoalKm: Double,
        weeklyCalorieGoalKcal: Long,
        githubOwner: String,
        githubRepo: String,
        releaseChannel: String
    ) {
        val isExisting = (profileState.value as? UiState.Success)?.data != null
        val selectedCsv = _selectedCategoryIds.value.joinToString(",")
        val customCsv = DefaultCategoriesCatalog.encodeCustomTiles(_customCategoryTiles.value)

        viewModelScope.launch {
            val res = repository.saveUserProfile(
                displayName = displayName,
                weeklyDistanceGoalKm = weeklyDistanceGoalKm,
                weeklyCalorieGoalKcal = weeklyCalorieGoalKcal,
                githubOwner = githubOwner,
                githubRepo = githubRepo,
                releaseChannel = releaseChannel,
                selectedCategoriesCsv = selectedCsv,
                customCategoriesCsv = customCsv,
                isExisting = isExisting
            )
            res.onSuccess {
                _actionMessage.value = "Profile & preferences saved."
            }.onFailure { err ->
                _actionError.value = err.localizedMessage ?: "Failed to update profile."
            }
        }
    }

    fun checkForGitHubUpdate(
        currentVersionCode: Int,
        currentVersionName: String,
        ownerOverride: String? = null,
        repoOverride: String? = null,
        channelOverride: String? = null
    ) {
        val profile = (profileState.value as? UiState.Success)?.data
        val profileOwner = profile?.githubOwner?.takeUnless { it.equals("meyastra", ignoreCase = true) }
        val owner = ownerOverride?.ifBlank { null } ?: profileOwner ?: "MEYYYNASH"
        val repo = repoOverride?.ifBlank { null } ?: profile?.githubRepo ?: "AstraFit"
        val channel = channelOverride?.ifBlank { null } ?: profile?.releaseChannel ?: "Stable"

        downloadJob?.cancel()
        _updateDownloadState.value = UpdateDownloadState.Idle

        viewModelScope.launch {
            _updateCheckResult.value = UpdateCheckResult.Checking
            val result = GitHubReleaseUpdater.checkForUpdateWithStatus(
                currentVersionCode = currentVersionCode,
                currentVersionName = currentVersionName,
                owner = owner,
                repo = repo,
                channel = channel
            )
            _updateCheckResult.value = result
        }
    }

    fun downloadReleaseApk(context: Context, releaseInfo: ReleaseInfo) {
        if (_updateDownloadState.value is UpdateDownloadState.Downloading) return
        val appContext = context.applicationContext
        downloadJob?.cancel()
        downloadJob = viewModelScope.launch {
            _updateDownloadState.value = UpdateDownloadState.Downloading(
                progress = 0f,
                percent = 0,
                downloadedBytes = 0L,
                totalBytes = releaseInfo.apkSizeBytes
            )
            val result = GitHubReleaseUpdater.downloadApk(
                context = appContext,
                releaseInfo = releaseInfo
            ) { progress, percent, downloaded, total ->
                _updateDownloadState.value = UpdateDownloadState.Downloading(
                    progress = progress,
                    percent = percent,
                    downloadedBytes = downloaded,
                    totalBytes = total
                )
            }
            result.onSuccess { file ->
                _updateDownloadState.value = UpdateDownloadState.Verifying
                val verification = GitHubReleaseUpdater.verifyDownloadedApk(
                    context = appContext,
                    apkFile = file,
                    releaseInfo = releaseInfo
                )
                _updateDownloadState.value = UpdateDownloadState.ReadyToInstall(
                    apkFile = file,
                    versionName = releaseInfo.versionName,
                    verification = verification,
                    hasSignatureMismatch = verification.hasSignatureMismatch
                )
            }.onFailure { err ->
                if (err is CancellationException) throw err
                _updateDownloadState.value = UpdateDownloadState.Error(
                    err.localizedMessage ?: "APK download failed."
                )
            }
        }
    }

    fun installDownloadedApk(context: Context) {
        val ready = _updateDownloadState.value as? UpdateDownloadState.ReadyToInstall ?: return
        val res = GitHubReleaseUpdater.launchApkInstaller(context, ready.apkFile)
        res.onFailure { err ->
            _actionError.value = err.localizedMessage ?: "Unable to launch package installer."
        }
    }

    fun resetUpdateDownload() {
        downloadJob?.cancel()
        _updateDownloadState.value = UpdateDownloadState.Idle
    }

    fun updateReleaseChannel(channel: String) {
        val normalized = if (channel.equals("Beta", ignoreCase = true)) "Beta" else "Stable"
        downloadJob?.cancel()
        _updateDownloadState.value = UpdateDownloadState.Idle
        _updateCheckResult.value = UpdateCheckResult.Idle

        val currentProfile = (profileState.value as? UiState.Success)?.data
        val isExisting = currentProfile != null
        val selectedCsv = _selectedCategoryIds.value.joinToString(",")
        val customCsv = DefaultCategoriesCatalog.encodeCustomTiles(_customCategoryTiles.value)

        viewModelScope.launch {
            repository.saveUserProfile(
                displayName = currentProfile?.displayName ?: "AstraFit Athlete",
                weeklyDistanceGoalKm = currentProfile?.weeklyDistanceGoalKm ?: 25.0,
                weeklyCalorieGoalKcal = currentProfile?.weeklyCalorieGoalKcal ?: 2000L,
                githubOwner = currentProfile?.githubOwner?.takeUnless { it.equals("meyastra", ignoreCase = true) } ?: "MEYYYNASH",
                githubRepo = currentProfile?.githubRepo ?: "AstraFit",
                releaseChannel = normalized,
                selectedCategoriesCsv = selectedCsv,
                customCategoriesCsv = customCsv,
                isExisting = isExisting
            )
        }
    }

    fun dismissUpdateDialog() {
        _updateCheckResult.value = UpdateCheckResult.Idle
    }

    fun clearMessages() {
        _actionError.value = null
        _actionMessage.value = null
    }

    override fun onCleared() {
        super.onCleared()
        downloadJob?.cancel()
        // Intentionally do NOT stop WorkoutTrackingService here so background GPS & step tracking continues!
    }

    companion object {
        private const val TAG = "AstraFitVM"
        private const val PRIMARY_TIMEOUT_MS = 20_000L
        private const val SECONDARY_TIMEOUT_MS = 20_000L
        private const val FALLBACK_TIMEOUT_MS = 25_000L

        private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
        private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
        private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
            "unavailable",
            "overloaded",
            "high demand",
            "resource exhausted",
            "resource_exhausted",
            "quota",
            "rate limit",
            "too many requests",
            "deadline exceeded"
        )
    }
}
