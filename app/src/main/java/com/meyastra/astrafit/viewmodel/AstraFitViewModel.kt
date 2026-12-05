package com.meyastra.astrafit.viewmodel

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.os.Looper
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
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
import com.meyastra.astrafit.data.AstraFitRepository
import com.meyastra.astrafit.data.models.CustomCategoryTile
import com.meyastra.astrafit.data.models.DefaultCategoriesCatalog
import com.meyastra.astrafit.data.models.GpsCoordinatePoint
import com.meyastra.astrafit.data.models.GymExerciseSet
import com.meyastra.astrafit.data.models.UserProfile
import com.meyastra.astrafit.data.models.WorkoutSession
import com.meyastra.astrafit.updater.GitHubReleaseUpdater
import com.meyastra.astrafit.updater.ReleaseInfo
import com.meyastra.astrafit.updater.UpdateCheckResult
import com.meyastra.astrafit.updater.UpdateDownloadState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.math.sqrt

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

enum class ActiveTrackerState {
    IDLE, RUNNING, PAUSED
}

data class LiveGpsSessionState(
    val activityType: String = "Running",
    val trackerState: ActiveTrackerState = ActiveTrackerState.IDLE,
    val elapsedSeconds: Long = 0L,
    val distanceKm: Double = 0.0,
    val caloriesKcal: Long = 0L,
    val stepsCount: Long = 0L,
    val currentSpeedKmh: Double = 0.0,
    val lastKnownLat: Double? = null,
    val lastKnownLng: Double? = null,
    val routePoints: List<GpsCoordinatePoint> = emptyList(),
    val locationStatusMessage: String = "Ready for real GPS lock"
) {
    val formattedPace: String
        get() {
            if (distanceKm < 0.02 || elapsedSeconds <= 0L) return "--:-- /km"
            val totalMin = (elapsedSeconds / 60.0) / distanceKm
            if (totalMin > 59.0) return "--:-- /km"
            val mins = totalMin.toInt()
            val secs = ((totalMin - mins) * 60).toInt()
            return String.format(Locale.US, "%d:%02d /km", mins, secs)
        }

    val formattedDuration: String
        get() {
            val hrs = elapsedSeconds / 3600
            val mins = (elapsedSeconds % 3600) / 60
            val secs = elapsedSeconds % 60
            return if (hrs > 0) {
                String.format(Locale.US, "%02d:%02d:%02d", hrs, mins, secs)
            } else {
                String.format(Locale.US, "%02d:%02d", mins, secs)
            }
        }
}

class AstraFitViewModel(
    private val repository: AstraFitRepository,
    private val currentUserId: String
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
        setOf("Running", "Gym", "Self-care", "Chores", "Learning", "Fitness")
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

    private val _liveGpsState = MutableStateFlow(LiveGpsSessionState())
    val liveGpsState: StateFlow<LiveGpsSessionState> = _liveGpsState.asStateFlow()

    private val _gymDraftSets = MutableStateFlow<List<GymExerciseSet>>(emptyList())
    val gymDraftSets: StateFlow<List<GymExerciseSet>> = _gymDraftSets.asStateFlow()

    private val _aiCoachState = MutableStateFlow<AiCoachUiState>(AiCoachUiState.Idle)
    val aiCoachState: StateFlow<AiCoachUiState> = _aiCoachState.asStateFlow()

    private val _updateCheckResult = MutableStateFlow<UpdateCheckResult>(UpdateCheckResult.Idle)
    val updateCheckResult: StateFlow<UpdateCheckResult> = _updateCheckResult.asStateFlow()

    private val _updateDownloadState = MutableStateFlow<UpdateDownloadState>(UpdateDownloadState.Idle)
    val updateDownloadState: StateFlow<UpdateDownloadState> = _updateDownloadState.asStateFlow()

    private var timerJob: Job? = null
    private var downloadJob: Job? = null
    private var fusedLocationClient: FusedLocationProviderClient? = null
    private var locationCallback: LocationCallback? = null

    private fun syncCategoriesFromProfile(profile: UserProfile) {
        if (profile.selectedCategoriesCsv.isNotBlank()) {
            val parsedSelected = profile.selectedCategoriesCsv.split(",")
                .map { it.trim() }
                .filter { it.isNotBlank() }
                .toSet()
            if (parsedSelected.isNotEmpty()) {
                _selectedCategoryIds.value = parsedSelected
            }
        }
        if (profile.customCategoriesCsv.isNotBlank()) {
            _customCategoryTiles.value = DefaultCategoriesCatalog.parseCustomTiles(profile.customCategoriesCsv)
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

        // If it's an athletic activity type, also update the active tracker selection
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
        _actionMessage.value = "Added '$cleanTitle' to your personal cards!"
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
                githubOwner = currentProfile?.githubOwner ?: "meyastra",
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
        val currentWorkouts = (workoutsState.value as? UiState.Success)?.data.orEmpty()
        val profile = (profileState.value as? UiState.Success)?.data
        val activeFocusTags = _selectedCategoryIds.value.joinToString(", ")

        val workoutSummary = if (currentWorkouts.isEmpty()) {
            "The user has not recorded any workouts yet, and has selected focus pillars: $activeFocusTags."
        } else {
            currentWorkouts.take(8).joinToString("\n") { w ->
                "- ${w.activityType}: '${w.title}' | ${String.format(Locale.US, "%.2f", w.distanceKm)} km | ${w.durationMinutes} min | ${w.caloriesKcal} kcal | Pace: ${w.paceMinPerKm} | Gym: ${w.gymSetsSummary} | Focus: ${w.notes}"
            }
        }

        val prompt = buildString {
            appendLine("You are the AstraFit High-Thinking Performance & Life Balance Coach.")
            appendLine("Athlete: ${profile?.displayName ?: "AstraFit Athlete"}")
            appendLine("Selected Personal Focus Pillars: $activeFocusTags")
            appendLine("Weekly Goals: ${profile?.weeklyDistanceGoalKm ?: 25.0} km, ${profile?.weeklyCalorieGoalKcal ?: 2000} kcal")
            appendLine("Recent Workout Log:")
            appendLine(workoutSummary)
            if (customQuestion.isNotBlank()) {
                appendLine("\nAthlete Question: $customQuestion")
            } else {
                appendLine("\nAnalyze my recent training volume, recovery readiness, and alignment with my selected focus cards ($activeFocusTags). Give 3 concrete next steps.")
            }
            appendLine("Keep the response concise, motivating, and structured with clear bullet points.")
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
        if (_liveGpsState.value.trackerState == ActiveTrackerState.IDLE) {
            _liveGpsState.value = _liveGpsState.value.copy(activityType = activityType)
        }
    }

    @SuppressLint("MissingPermission")
    fun refreshCurrentGpsFix(context: Context) {
        try {
            val client = LocationServices.getFusedLocationProviderClient(context.applicationContext)
            client.lastLocation.addOnSuccessListener { loc ->
                if (loc != null) {
                    _liveGpsState.value = _liveGpsState.value.copy(
                        lastKnownLat = loc.latitude,
                        lastKnownLng = loc.longitude,
                        locationStatusMessage = String.format(
                            Locale.US,
                            "GPS Locked: %.4f, %.4f",
                            loc.latitude,
                            loc.longitude
                        )
                    )
                }
            }
        } catch (_: Exception) {
        }
    }

    @SuppressLint("MissingPermission")
    fun startGpsWorkout(context: Context, hasLocationPermission: Boolean) {
        val current = _liveGpsState.value
        if (current.trackerState == ActiveTrackerState.RUNNING) return

        _liveGpsState.value = current.copy(
            trackerState = ActiveTrackerState.RUNNING,
            locationStatusMessage = if (hasLocationPermission) {
                "Live GPS tracking active"
            } else {
                "Timer active • Grant GPS for street map track"
            }
        )

        startElapsedTimer()

        if (hasLocationPermission) {
            attachLocationUpdates(context.applicationContext)
        }
    }

    fun pauseGpsWorkout() {
        if (_liveGpsState.value.trackerState != ActiveTrackerState.RUNNING) return
        timerJob?.cancel()
        detachLocationUpdates()
        _liveGpsState.value = _liveGpsState.value.copy(
            trackerState = ActiveTrackerState.PAUSED,
            currentSpeedKmh = 0.0,
            locationStatusMessage = "Workout paused"
        )
    }

    @SuppressLint("MissingPermission")
    fun resumeGpsWorkout(context: Context, hasLocationPermission: Boolean) {
        if (_liveGpsState.value.trackerState != ActiveTrackerState.PAUSED) return
        _liveGpsState.value = _liveGpsState.value.copy(
            trackerState = ActiveTrackerState.RUNNING,
            locationStatusMessage = if (hasLocationPermission) "GPS tracking resumed" else "Timer resumed"
        )
        startElapsedTimer()
        if (hasLocationPermission) {
            attachLocationUpdates(context.applicationContext)
        }
    }

    fun finishAndSaveGpsWorkout(customTitle: String = "") {
        timerJob?.cancel()
        detachLocationUpdates()
        val session = _liveGpsState.value
        val durationMin = (session.elapsedSeconds / 60L).coerceAtLeast(1L)
        val title = customTitle.ifBlank {
            "GPS ${session.activityType} Track"
        }
        val routeEncoded = session.routePoints.takeLast(180).joinToString(";") {
            String.format(Locale.US, "%.5f,%.5f", it.latitude, it.longitude)
        }
        val focusPillarSummary = _selectedCategoryIds.value.take(5).joinToString(", ")

        val workout = WorkoutSession(
            userId = currentUserId,
            activityType = session.activityType,
            title = title,
            distanceKm = (session.distanceKm * 100.0).roundToLong() / 100.0,
            durationMinutes = durationMin,
            caloriesKcal = session.caloriesKcal.coerceAtLeast(durationMin * 6L),
            stepsCount = session.stepsCount,
            paceMinPerKm = session.formattedPace,
            routeSummary = routeEncoded,
            gymSetsSummary = "",
            notes = "Focus: $focusPillarSummary • (${session.routePoints.size} GPS pts)"
        )

        viewModelScope.launch {
            val result = repository.addWorkout(workout)
            result.onSuccess {
                _actionMessage.value = "Saved ${workout.title} to your cloud journal!"
                _liveGpsState.value = LiveGpsSessionState(
                    activityType = session.activityType,
                    lastKnownLat = session.lastKnownLat,
                    lastKnownLng = session.lastKnownLng
                )
            }.onFailure { err ->
                _actionError.value = err.localizedMessage ?: "Failed to save GPS workout."
            }
        }
    }

    private fun startElapsedTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                val state = _liveGpsState.value
                if (state.trackerState == ActiveTrackerState.RUNNING) {
                    val newElapsed = state.elapsedSeconds + 1L
                    val kcalRatePerSec = when (state.activityType) {
                        "Running" -> 0.18
                        "Cycling" -> 0.15
                        "Walking" -> 0.08
                        else -> 0.12
                    }
                    val estimatedCalories = (newElapsed * kcalRatePerSec).roundToLong() +
                        (state.distanceKm * 62.0).roundToLong()
                    _liveGpsState.value = state.copy(
                        elapsedSeconds = newElapsed,
                        caloriesKcal = estimatedCalories
                    )
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun attachLocationUpdates(appContext: Context) {
        try {
            detachLocationUpdates()
            val client = LocationServices.getFusedLocationProviderClient(appContext)
            fusedLocationClient = client

            val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 2000L)
                .setMinUpdateIntervalMillis(1000L)
                .build()

            val callback = object : LocationCallback() {
                override fun onLocationResult(result: LocationResult) {
                    val loc: Location = result.lastLocation ?: return
                    onNewGpsLocation(loc.latitude, loc.longitude, loc.speed)
                }
            }
            locationCallback = callback
            client.requestLocationUpdates(request, callback, Looper.getMainLooper())

            client.lastLocation.addOnSuccessListener { lastLoc ->
                if (lastLoc != null) {
                    onNewGpsLocation(lastLoc.latitude, lastLoc.longitude, lastLoc.speed)
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Unable to attach location updates: ${e.message}", e)
            _liveGpsState.value = _liveGpsState.value.copy(
                locationStatusMessage = "GPS sensor unavailable: ${e.localizedMessage ?: "check settings"}"
            )
        }
    }

    private fun detachLocationUpdates() {
        val client = fusedLocationClient
        val callback = locationCallback
        if (client != null && callback != null) {
            try {
                client.removeLocationUpdates(callback)
            } catch (_: Exception) {
            }
        }
        locationCallback = null
    }

    fun onNewGpsLocation(lat: Double, lng: Double, speedMetersPerSec: Float = 0f) {
        val current = _liveGpsState.value
        val newPoint = GpsCoordinatePoint(latitude = lat, longitude = lng)

        if (current.trackerState != ActiveTrackerState.RUNNING) {
            _liveGpsState.value = current.copy(
                lastKnownLat = lat,
                lastKnownLng = lng
            )
            return
        }

        val existingPoints = current.routePoints
        val deltaKm = if (existingPoints.isNotEmpty()) {
            val prev = existingPoints.last()
            haversineKm(prev.latitude, prev.longitude, lat, lng)
        } else {
            0.0
        }

        val validDeltaKm = if (deltaKm in 0.0005..2.0) deltaKm else 0.0
        val updatedDistKm = current.distanceKm + validDeltaKm
        val addedSteps = if (current.activityType == "Cycling") {
            0L
        } else {
            (validDeltaKm * 1312.0).roundToLong()
        }
        val speedKmh = if (speedMetersPerSec > 0f) {
            speedMetersPerSec * 3.6
        } else if (validDeltaKm > 0 && current.elapsedSeconds > 0) {
            (updatedDistKm / (current.elapsedSeconds / 3600.0)).coerceIn(0.0, 65.0)
        } else {
            current.currentSpeedKmh
        }

        _liveGpsState.value = current.copy(
            distanceKm = updatedDistKm,
            stepsCount = current.stepsCount + addedSteps,
            currentSpeedKmh = speedKmh,
            lastKnownLat = lat,
            lastKnownLng = lng,
            routePoints = existingPoints + newPoint,
            locationStatusMessage = String.format(
                Locale.US,
                "GPS Lock: %.4f, %.4f (%d pts)",
                lat,
                lng,
                existingPoints.size + 1
            )
        )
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
                _actionMessage.value = "Gym workout saved to your cloud journal!"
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
                _actionMessage.value = "Logged ${workout.title}!"
            }.onFailure { err ->
                _actionError.value = err.localizedMessage ?: "Failed to log activity."
            }
        }
    }

    fun deleteWorkout(workoutId: String) {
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
                _actionMessage.value = "Profile & GitHub updater preferences saved."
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
        val owner = ownerOverride?.ifBlank { null } ?: profile?.githubOwner ?: "meyastra"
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
                _updateDownloadState.value = UpdateDownloadState.ReadyToInstall(
                    apkFile = file,
                    versionName = releaseInfo.versionName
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
                githubOwner = currentProfile?.githubOwner ?: "meyastra",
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
        timerJob?.cancel()
        downloadJob?.cancel()
        detachLocationUpdates()
    }

    private fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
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
