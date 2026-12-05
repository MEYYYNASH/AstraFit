package com.meyastra.astrafit.tracking

import com.meyastra.astrafit.data.models.GpsCoordinatePoint
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.math.sqrt

enum class ActiveTrackerState {
    IDLE, RUNNING, PAUSED
}

enum class StepSource(val label: String) {
    HARDWARE_SENSOR("Step Sensor"),
    GPS_ESTIMATE("GPS Est."),
    NOT_APPLICABLE("Cycling")
}

data class LiveGpsSessionState(
    val activityType: String = "Running",
    val trackerState: ActiveTrackerState = ActiveTrackerState.IDLE,
    val elapsedSeconds: Long = 0L,
    val distanceKm: Double = 0.0,
    val caloriesKcal: Long = 0L,
    val stepsCount: Long = 0L,
    val stepSource: StepSource = StepSource.GPS_ESTIMATE,
    val currentSpeedKmh: Double = 0.0,
    val maxSpeedKmh: Double = 0.0,
    val autoPauseEnabled: Boolean = true,
    val isAutoPaused: Boolean = false,
    val isBackgroundServiceActive: Boolean = false,
    val lastKnownLat: Double? = null,
    val lastKnownLng: Double? = null,
    val routePoints: List<GpsCoordinatePoint> = emptyList(),
    val locationStatusMessage: String = "Ready for GPS & step tracking"
) {
    val averageSpeedKmh: Double
        get() {
            if (distanceKm <= 0.01 || elapsedSeconds <= 5L) return 0.0
            return (distanceKm / (elapsedSeconds / 3600.0)).coerceIn(0.0, 90.0)
        }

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

/**
 * Process-scoped state holder shared between WorkoutTrackingService (background Foreground Service)
 * and AstraFitViewModel so tracking telemetry, route coordinates, and real hardware step counts
 * survive Activity backgrounding and configuration changes cleanly.
 */
object WorkoutTrackingEngine {

    private val _sessionState = MutableStateFlow(LiveGpsSessionState())
    val sessionState: StateFlow<LiveGpsSessionState> = _sessionState.asStateFlow()

    private var hardwareStepBaseline: Long? = null
    private var accumulatedHardwareSteps: Long = 0L
    private var stationarySeconds: Int = 0

    fun selectActivityType(activityType: String) {
        val current = _sessionState.value
        if (current.trackerState == ActiveTrackerState.IDLE) {
            val source = if (activityType.equals("Cycling", ignoreCase = true)) {
                StepSource.NOT_APPLICABLE
            } else {
                current.stepSource
            }
            _sessionState.value = current.copy(
                activityType = activityType,
                stepSource = source
            )
        }
    }

    fun toggleAutoPause(enabled: Boolean) {
        _sessionState.value = _sessionState.value.copy(
            autoPauseEnabled = enabled,
            isAutoPaused = if (!enabled) false else _sessionState.value.isAutoPaused
        )
    }

    fun markStarted(
        activityType: String,
        hasLocationPermission: Boolean,
        hasHardwareStepSensor: Boolean,
        backgroundServiceActive: Boolean
    ) {
        val current = _sessionState.value
        val isFreshStart = current.trackerState == ActiveTrackerState.IDLE
        if (isFreshStart) {
            hardwareStepBaseline = null
            accumulatedHardwareSteps = 0L
            stationarySeconds = 0
        }

        val stepSource = when {
            activityType.equals("Cycling", ignoreCase = true) -> StepSource.NOT_APPLICABLE
            hasHardwareStepSensor -> StepSource.HARDWARE_SENSOR
            else -> StepSource.GPS_ESTIMATE
        }

        _sessionState.value = current.copy(
            activityType = activityType,
            trackerState = ActiveTrackerState.RUNNING,
            stepSource = stepSource,
            isAutoPaused = false,
            isBackgroundServiceActive = backgroundServiceActive,
            locationStatusMessage = if (hasLocationPermission) {
                if (backgroundServiceActive) "Background GPS & sensor active" else "Live GPS tracking active"
            } else {
                "Timer active · Enable GPS for route map"
            }
        )
    }

    fun markPaused(reason: String = "Workout paused") {
        val current = _sessionState.value
        if (current.trackerState != ActiveTrackerState.RUNNING) return
        hardwareStepBaseline = null
        stationarySeconds = 0
        _sessionState.value = current.copy(
            trackerState = ActiveTrackerState.PAUSED,
            currentSpeedKmh = 0.0,
            isAutoPaused = false,
            locationStatusMessage = reason
        )
    }

    fun markServiceStopped() {
        _sessionState.value = _sessionState.value.copy(isBackgroundServiceActive = false)
    }

    fun onTickSecond() {
        val state = _sessionState.value
        if (state.trackerState != ActiveTrackerState.RUNNING) return

        // Auto-pause check if moving below ~0.9 km/h for 12+ seconds after initial movement
        if (state.autoPauseEnabled && state.routePoints.size >= 3 && state.currentSpeedKmh < 0.9) {
            stationarySeconds++
            if (stationarySeconds >= 12 && !state.isAutoPaused) {
                _sessionState.value = state.copy(
                    isAutoPaused = true,
                    currentSpeedKmh = 0.0,
                    locationStatusMessage = "Auto-paused (stationary)"
                )
                return
            }
            if (state.isAutoPaused) return
        } else {
            stationarySeconds = 0
        }

        val newElapsed = state.elapsedSeconds + 1L
        val kcalRatePerSec = when (state.activityType) {
            "Running" -> 0.18
            "Cycling" -> 0.15
            "Walking" -> 0.08
            else -> 0.12
        }
        val estimatedCalories = (newElapsed * kcalRatePerSec).roundToLong() +
            (state.distanceKm * 62.0).roundToLong()

        _sessionState.value = state.copy(
            elapsedSeconds = newElapsed,
            caloriesKcal = estimatedCalories
        )
    }

    /**
     * Handles Android Sensor.TYPE_STEP_COUNTER (cumulative steps since device boot).
     */
    fun onHardwareCumulativeSteps(totalStepsSinceBoot: Long) {
        val current = _sessionState.value
        if (current.trackerState != ActiveTrackerState.RUNNING) return
        if (current.activityType.equals("Cycling", ignoreCase = true)) return

        val baseline = hardwareStepBaseline
        if (baseline == null) {
            hardwareStepBaseline = totalStepsSinceBoot
            _sessionState.value = current.copy(stepSource = StepSource.HARDWARE_SENSOR)
            return
        }

        val delta = (totalStepsSinceBoot - baseline).coerceAtLeast(0L)
        if (delta > 0L) {
            accumulatedHardwareSteps += delta
            hardwareStepBaseline = totalStepsSinceBoot
            stationarySeconds = 0
            _sessionState.value = current.copy(
                stepsCount = accumulatedHardwareSteps,
                stepSource = StepSource.HARDWARE_SENSOR,
                isAutoPaused = false
            )
        }
    }

    /**
     * Handles Android Sensor.TYPE_STEP_DETECTOR (fires once per detected footstep).
     */
    fun onHardwareSingleStepDetected() {
        val current = _sessionState.value
        if (current.trackerState != ActiveTrackerState.RUNNING) return
        if (current.activityType.equals("Cycling", ignoreCase = true)) return

        accumulatedHardwareSteps += 1L
        stationarySeconds = 0
        _sessionState.value = current.copy(
            stepsCount = accumulatedHardwareSteps,
            stepSource = StepSource.HARDWARE_SENSOR,
            isAutoPaused = false
        )
    }

    fun onPassiveLocationFix(lat: Double, lng: Double) {
        val current = _sessionState.value
        _sessionState.value = current.copy(
            lastKnownLat = lat,
            lastKnownLng = lng,
            locationStatusMessage = if (current.trackerState == ActiveTrackerState.IDLE) {
                String.format(Locale.US, "GPS Locked: %.4f, %.4f", lat, lng)
            } else {
                current.locationStatusMessage
            }
        )
    }

    fun onNewGpsLocation(
        lat: Double,
        lng: Double,
        speedMetersPerSec: Float = 0f,
        accuracyMeters: Float = 10f
    ) {
        val current = _sessionState.value
        if (current.trackerState != ActiveTrackerState.RUNNING) {
            onPassiveLocationFix(lat, lng)
            return
        }

        // Reject noisy indoor/tunnel GPS fixes (> 45m accuracy) once we already have a lock
        if (current.routePoints.isNotEmpty() && accuracyMeters > 45f) {
            return
        }

        val existingPoints = current.routePoints
        val deltaKm = if (existingPoints.isNotEmpty()) {
            val prev = existingPoints.last()
            haversineKm(prev.latitude, prev.longitude, lat, lng)
        } else {
            0.0
        }

        // Ignore tiny stationary GPS jitter (< 3m) or teleportation spikes (> 1.5km in 2s)
        val isFirstPoint = existingPoints.isEmpty()
        val validMovement = deltaKm in 0.003..1.5
        val validDeltaKm = if (validMovement) deltaKm else 0.0

        val speedKmh = when {
            speedMetersPerSec > 0.35f -> (speedMetersPerSec * 3.6).coerceIn(0.0, 95.0)
            validDeltaKm > 0.0 && current.elapsedSeconds > 0L ->
                (validDeltaKm / (2.0 / 3600.0)).coerceIn(0.0, 85.0)
            else -> 0.0
        }

        val resumedFromAutoPause = current.isAutoPaused && (speedKmh >= 1.5 || validDeltaKm >= 0.006)
        if (resumedFromAutoPause || speedKmh >= 1.2) {
            stationarySeconds = 0
        }

        val updatedDistKm = current.distanceKm + validDeltaKm
        val updatedPoints = if (isFirstPoint || validMovement) {
            existingPoints + GpsCoordinatePoint(latitude = lat, longitude = lng)
        } else {
            existingPoints
        }

        val updatedSteps = when (current.stepSource) {
            StepSource.HARDWARE_SENSOR -> current.stepsCount
            StepSource.NOT_APPLICABLE -> 0L
            StepSource.GPS_ESTIMATE -> current.stepsCount + (validDeltaKm * 1312.0).roundToLong()
        }

        _sessionState.value = current.copy(
            distanceKm = updatedDistKm,
            stepsCount = updatedSteps,
            currentSpeedKmh = speedKmh,
            maxSpeedKmh = maxOf(current.maxSpeedKmh, speedKmh),
            isAutoPaused = if (resumedFromAutoPause) false else current.isAutoPaused,
            lastKnownLat = lat,
            lastKnownLng = lng,
            routePoints = updatedPoints,
            locationStatusMessage = String.format(
                Locale.US,
                "GPS Lock · %.4f, %.4f (%d pts)",
                lat,
                lng,
                updatedPoints.size
            )
        )
    }

    fun resetAfterSave(): LiveGpsSessionState {
        val finished = _sessionState.value
        hardwareStepBaseline = null
        accumulatedHardwareSteps = 0L
        stationarySeconds = 0
        _sessionState.value = LiveGpsSessionState(
            activityType = finished.activityType,
            autoPauseEnabled = finished.autoPauseEnabled,
            lastKnownLat = finished.lastKnownLat,
            lastKnownLng = finished.lastKnownLng
        )
        return finished
    }

    fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }
}
