package com.meyastra.astrafit.tracking

import com.meyastra.astrafit.analytics.speed.SpeedAnalyticsTracker
import com.meyastra.astrafit.analytics.sprint.SprintDetector
import com.meyastra.astrafit.analytics.zones.SpeedZoneAnalyzer
import com.meyastra.astrafit.data.models.GpsCoordinatePoint
import com.meyastra.astrafit.domain.calculator.SpeedCalculator
import com.meyastra.astrafit.domain.model.CompletedWorkoutSummary
import com.meyastra.astrafit.domain.model.GhostPacerConfig
import com.meyastra.astrafit.domain.model.GhostPacerMode
import com.meyastra.astrafit.domain.model.GpsSignalStatus
import com.meyastra.astrafit.domain.model.KilometerSplit
import com.meyastra.astrafit.domain.model.PaceUnit
import com.meyastra.astrafit.domain.model.RecordedLocationPoint
import com.meyastra.astrafit.domain.model.SpeedSamplePoint
import com.meyastra.astrafit.domain.model.SpeedSettings
import com.meyastra.astrafit.domain.model.SpeedZoneMetrics
import com.meyastra.astrafit.domain.model.SpeedZoneType
import com.meyastra.astrafit.domain.model.SprintSegment
import com.meyastra.astrafit.domain.model.WorkoutControlState
import com.meyastra.astrafit.tracking.filter.GpsFilterEngine
import com.meyastra.astrafit.tracking.filter.RawGpsFix
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.roundToLong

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
    val controlState: WorkoutControlState = WorkoutControlState.IDLE,
    val startTimeMs: Long = 0L,
    val elapsedSeconds: Long = 0L, // Active elapsed time (excludes paused time)
    val totalWallSeconds: Long = 0L, // Includes paused time
    val distanceKm: Double = 0.0,
    val caloriesKcal: Long = 0L,
    val stepsCount: Long = 0L,
    val stepSource: StepSource = StepSource.GPS_ESTIMATE,
    val currentSpeedKmh: Double = 0.0,
    val maxSpeedKmh: Double = 0.0,
    val minMovingSpeedKmh: Double = 0.0,
    val currentAccelerationMs2: Double = 0.0,
    val peakAccelerationMs2: Double = 0.0,
    val elevationGainMeters: Double = 0.0,
    val currentAltitudeMeters: Double = 0.0,
    val gpsAccuracyMeters: Float? = null,
    val gpsSignalStatus: GpsSignalStatus = GpsSignalStatus.WAITING,
    val currentSpeedZone: SpeedZoneType = SpeedZoneType.WALKING,
    val zoneBreakdown: List<SpeedZoneMetrics> = SpeedZoneType.entries.map { SpeedZoneMetrics(it) },
    val isCurrentlySprinting: Boolean = false,
    val sprints: List<SprintSegment> = emptyList(),
    val kilometerSplits: List<KilometerSplit> = emptyList(),
    val speedHistory: List<SpeedSamplePoint> = emptyList(),
    val bestPaceSecondsPerKm: Long = 0L,
    val consistencyScore: Int = 0,
    val autoPauseEnabled: Boolean = true,
    val isAutoPaused: Boolean = false,
    val isBackgroundServiceActive: Boolean = false,
    val lastKnownLat: Double? = null,
    val lastKnownLng: Double? = null,
    val routePoints: List<GpsCoordinatePoint> = emptyList(),
    val locationStatusMessage: String = "Waiting for GPS signal",
    val ghostConfig: GhostPacerConfig = GhostPacerConfig(),
    val ghostDistanceKm: Double = 0.0,
    val ghostDeltaMeters: Int = 0,
    val ghostDeltaSeconds: Int = 0,
    val ghostCurrentPoint: GpsCoordinatePoint? = null
) {
    val averageSpeedKmh: Double
        get() = SpeedCalculator.calculateAverageSpeedKmh(distanceKm, elapsedSeconds)

    val averagePaceSecondsPerKm: Long
        get() = SpeedCalculator.speedKmhToPaceSecondsPerKm(averageSpeedKmh)

    val currentPaceSecondsPerKm: Long
        get() = if (gpsSignalStatus == GpsSignalStatus.SIGNAL_LOST || gpsSignalStatus == GpsSignalStatus.WAITING) {
            0L
        } else {
            SpeedCalculator.speedKmhToPaceSecondsPerKm(currentSpeedKmh)
        }

    val formattedPace: String
        get() = SpeedCalculator.formatPaceSeconds(averagePaceSecondsPerKm, PaceUnit.MIN_PER_KM)

    fun formattedCurrentPace(paceUnit: PaceUnit): String {
        val sec = currentPaceSecondsPerKm.takeIf { it > 0L } ?: averagePaceSecondsPerKm
        return SpeedCalculator.formatPaceSeconds(sec, paceUnit)
    }

    fun formattedAveragePace(paceUnit: PaceUnit): String {
        return SpeedCalculator.formatPaceSeconds(averagePaceSecondsPerKm, paceUnit)
    }

    val formattedDuration: String
        get() = SpeedCalculator.formatDuration(elapsedSeconds)

    fun formattedGhostDelta(isKhmer: Boolean): String {
        return if (ghostDeltaMeters >= 0) {
            if (isKhmer) {
                String.format(Locale.US, "+%dm លឿនជាងមុន (%+ds)", ghostDeltaMeters, ghostDeltaSeconds)
            } else {
                String.format(Locale.US, "+%dm ahead (%+ds)", ghostDeltaMeters, ghostDeltaSeconds)
            }
        } else {
            val secBehind = abs(ghostDeltaSeconds)
            if (isKhmer) {
                String.format(Locale.US, "%dm យឺតជាងមុន (+%ds)", ghostDeltaMeters, secBehind)
            } else {
                String.format(Locale.US, "%dm behind (+%ds)", ghostDeltaMeters, secBehind)
            }
        }
    }

    fun formattedGhostShortBadge(isKhmer: Boolean): String {
        return if (ghostDeltaMeters >= 0) {
            if (isKhmer) "+${ghostDeltaMeters}m លឿន" else "+${ghostDeltaMeters}m"
        } else {
            if (isKhmer) "${ghostDeltaMeters}m យឺត" else "${ghostDeltaMeters}m"
        }
    }

    val currentCadenceSpm: Int
        get() {
            if (activityType.equals("Cycling", ignoreCase = true) ||
                activityType.equals("Gym", ignoreCase = true)
            ) return 0
            val speedBasedSpm = if (currentSpeedKmh >= 1.2) {
                // Biomechanical cadence curve: ~95 SPM at 4 km/h walk up to ~182 SPM at 16 km/h run
                (82.0 + currentSpeedKmh * 6.3).roundToInt().coerceIn(76, 205)
            } else {
                0
            }
            val sensorAvgSpm = if (elapsedSeconds >= 8L && stepsCount > 0L) {
                ((stepsCount * 60.0) / elapsedSeconds.toDouble()).roundToInt().coerceIn(60, 215)
            } else {
                0
            }
            return when {
                speedBasedSpm > 0 && sensorAvgSpm > 0 -> ((speedBasedSpm + sensorAvgSpm) / 2)
                speedBasedSpm > 0 -> speedBasedSpm
                else -> sensorAvgSpm
            }
        }

    val averageCadenceSpm: Int
        get() {
            if (elapsedSeconds >= 5L && stepsCount > 0L) {
                return ((stepsCount * 60.0) / elapsedSeconds.toDouble()).roundToInt().coerceIn(0, 220)
            }
            return currentCadenceSpm
        }
}

interface WorkoutVoiceCallback {
    fun onKilometerSplit(split: KilometerSplit, avgSpeedKmh: Double, avgPaceSecPerKm: Long, settings: SpeedSettings)
    fun onHalfKilometerAndGhostCue(
        halfKmMark: Double,
        avgSpeedKmh: Double,
        avgPaceSecPerKm: Long,
        ghostActive: Boolean,
        ghostDeltaMeters: Int,
        settings: SpeedSettings
    ) {}
    fun onZoneEntered(zone: SpeedZoneType, nowMs: Long, settings: SpeedSettings)
    fun onPeriodicCue(currentSpeedKmh: Double, avgPaceSecPerKm: Long, nowMs: Long, settings: SpeedSettings)
}

/**
 * Process-scoped real-time GPS speed & workout tracking engine shared between
 * WorkoutTrackingService (foreground service) and AstraFitViewModel.
 */
object WorkoutTrackingEngine {

    private val _sessionState = MutableStateFlow(LiveGpsSessionState())
    val sessionState: StateFlow<LiveGpsSessionState> = _sessionState.asStateFlow()

    private val _settings = MutableStateFlow(SpeedSettings())
    val settings: StateFlow<SpeedSettings> = _settings.asStateFlow()

    private val gpsFilter = GpsFilterEngine()
    private val zoneAnalyzer = SpeedZoneAnalyzer()
    private val sprintDetector = SprintDetector()
    private val speedAnalytics = SpeedAnalyticsTracker()
    private val recordedLocationPoints = mutableListOf<RecordedLocationPoint>()

    private var voiceCallback: WorkoutVoiceCallback? = null
    private var hardwareStepBaseline: Long? = null
    private var accumulatedHardwareSteps: Long = 0L
    private var stationarySeconds: Int = 0
    private var hasLocationPermissionFlag: Boolean = false
    private var isGpsProviderEnabledFlag: Boolean = true
    private var previousZone: SpeedZoneType? = null
    private var lastHalfKmIndexAnnounced: Int = 0

    fun setVoiceCallback(callback: WorkoutVoiceCallback?) {
        voiceCallback = callback
    }

    fun updateSettings(newSettings: SpeedSettings) {
        _settings.value = newSettings
        _sessionState.value = _sessionState.value.copy(
            autoPauseEnabled = newSettings.autoPauseEnabled,
            isAutoPaused = if (!newSettings.autoPauseEnabled) false else _sessionState.value.isAutoPaused
        )
    }

    fun selectActivityType(activityType: String) {
        val current = _sessionState.value
        if (current.trackerState == ActiveTrackerState.IDLE) {
            val isGym = activityType.equals("Gym", ignoreCase = true)
            val source = when {
                activityType.equals("Cycling", ignoreCase = true) -> StepSource.NOT_APPLICABLE
                isGym -> StepSource.NOT_APPLICABLE
                else -> current.stepSource
            }
            _sessionState.value = current.copy(
                activityType = activityType,
                stepSource = source,
                gpsSignalStatus = if (isGym) GpsSignalStatus.INDOOR_MODE else current.gpsSignalStatus
            )
        }
    }

    fun toggleAutoPause(enabled: Boolean) {
        _settings.value = _settings.value.copy(autoPauseEnabled = enabled)
        _sessionState.value = _sessionState.value.copy(
            autoPauseEnabled = enabled,
            isAutoPaused = if (!enabled) false else _sessionState.value.isAutoPaused
        )
    }

    fun configureGhostPacer(config: GhostPacerConfig) {
        val current = _sessionState.value
        val ghostSnapshot = computeGhostSnapshot(
            elapsedSeconds = current.elapsedSeconds,
            actualDistanceKm = current.distanceKm,
            liveRoutePoints = current.routePoints,
            lastKnownLat = current.lastKnownLat,
            lastKnownLng = current.lastKnownLng,
            config = config
        )
        _sessionState.value = current.copy(
            ghostConfig = config,
            ghostDistanceKm = ghostSnapshot.distanceKm,
            ghostDeltaMeters = ghostSnapshot.deltaMeters,
            ghostDeltaSeconds = ghostSnapshot.deltaSeconds,
            ghostCurrentPoint = ghostSnapshot.currentPoint
        )
    }

    fun markPreparing(activityType: String) {
        val current = _sessionState.value
        if (current.trackerState != ActiveTrackerState.IDLE) return
        _sessionState.value = current.copy(
            activityType = activityType,
            controlState = WorkoutControlState.PREPARING,
            gpsSignalStatus = if (activityType.equals("Gym", ignoreCase = true)) {
                GpsSignalStatus.INDOOR_MODE
            } else {
                GpsSignalStatus.WAITING
            },
            locationStatusMessage = "Acquiring GPS lock..."
        )
    }

    fun updateGpsProviderState(enabled: Boolean) {
        isGpsProviderEnabledFlag = enabled
        val current = _sessionState.value
        if (!enabled && !current.activityType.equals("Gym", ignoreCase = true)) {
            _sessionState.value = current.copy(
                gpsSignalStatus = GpsSignalStatus.GPS_DISABLED,
                locationStatusMessage = "GPS disabled · Enable device location"
            )
        }
    }

    fun markStarted(
        activityType: String,
        hasLocationPermission: Boolean,
        hasHardwareStepSensor: Boolean,
        backgroundServiceActive: Boolean,
        isGpsProviderEnabled: Boolean = true
    ) {
        hasLocationPermissionFlag = hasLocationPermission
        isGpsProviderEnabledFlag = isGpsProviderEnabled
        val current = _sessionState.value
        val isFreshStart = current.trackerState == ActiveTrackerState.IDLE
        val nowMs = System.currentTimeMillis()

        if (isFreshStart) {
            gpsFilter.reset()
            zoneAnalyzer.reset()
            sprintDetector.reset()
            speedAnalytics.reset()
            recordedLocationPoints.clear()
            hardwareStepBaseline = null
            accumulatedHardwareSteps = 0L
            stationarySeconds = 0
            previousZone = null
            lastHalfKmIndexAnnounced = 0
        }

        val isGym = activityType.equals("Gym", ignoreCase = true)
        val stepSource = when {
            activityType.equals("Cycling", ignoreCase = true) -> StepSource.NOT_APPLICABLE
            isGym -> StepSource.NOT_APPLICABLE
            hasHardwareStepSensor -> StepSource.HARDWARE_SENSOR
            else -> StepSource.GPS_ESTIMATE
        }

        val signalStatus = when {
            isGym -> GpsSignalStatus.INDOOR_MODE
            !hasLocationPermission -> GpsSignalStatus.PERMISSION_DENIED
            !isGpsProviderEnabled -> GpsSignalStatus.GPS_DISABLED
            current.gpsAccuracyMeters != null -> gpsFilter.classifyAccuracy(current.gpsAccuracyMeters)
            else -> GpsSignalStatus.WAITING
        }

        _sessionState.value = current.copy(
            activityType = activityType,
            trackerState = ActiveTrackerState.RUNNING,
            controlState = WorkoutControlState.TRACKING,
            startTimeMs = if (isFreshStart) nowMs else current.startTimeMs,
            stepSource = stepSource,
            gpsSignalStatus = signalStatus,
            isAutoPaused = false,
            isBackgroundServiceActive = backgroundServiceActive,
            autoPauseEnabled = _settings.value.autoPauseEnabled,
            locationStatusMessage = when (signalStatus) {
                GpsSignalStatus.INDOOR_MODE -> "Indoor gym timer active (GPS off)"
                GpsSignalStatus.PERMISSION_DENIED -> "Location permission needed for GPS speed"
                GpsSignalStatus.GPS_DISABLED -> "Turn on GPS in device settings"
                GpsSignalStatus.WAITING -> "Acquiring GPS satellites..."
                else -> "Live GPS tracking active"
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
            controlState = WorkoutControlState.PAUSED,
            currentSpeedKmh = 0.0,
            currentAccelerationMs2 = 0.0,
            isCurrentlySprinting = false,
            isAutoPaused = false,
            locationStatusMessage = reason
        )
    }

    fun markServiceStopped() {
        _sessionState.value = _sessionState.value.copy(isBackgroundServiceActive = false)
    }

    fun onTickSecond() {
        val state = _sessionState.value
        val activeSettings = _settings.value
        val nowMs = System.currentTimeMillis()
        val isGym = state.activityType.equals("Gym", ignoreCase = true)

        if (state.trackerState == ActiveTrackerState.PAUSED) {
            _sessionState.value = state.copy(totalWallSeconds = state.totalWallSeconds + 1L)
            return
        }
        if (state.trackerState != ActiveTrackerState.RUNNING) return

        val nextWallSeconds = state.totalWallSeconds + 1L

        // Evaluate signal health (detect signal loss > 12s)
        val signalStatus = gpsFilter.evaluateSignalStatus(
            nowMs = nowMs,
            lastAccuracyMeters = state.gpsAccuracyMeters,
            hasLocationPermission = hasLocationPermissionFlag,
            isGpsProviderEnabled = isGpsProviderEnabledFlag,
            isIndoorMode = isGym
        )

        // Auto-pause when stationary for 10+ seconds during outdoor workouts
        if (!isGym && activeSettings.autoPauseEnabled && state.routePoints.size >= 3 && state.currentSpeedKmh < 0.9) {
            stationarySeconds++
            if (stationarySeconds >= 10 && !state.isAutoPaused) {
                _sessionState.value = state.copy(
                    totalWallSeconds = nextWallSeconds,
                    isAutoPaused = true,
                    currentSpeedKmh = 0.0,
                    currentAccelerationMs2 = 0.0,
                    gpsSignalStatus = signalStatus,
                    locationStatusMessage = "Auto-paused (stationary)"
                )
                return
            }
            if (state.isAutoPaused) {
                _sessionState.value = state.copy(
                    totalWallSeconds = nextWallSeconds,
                    gpsSignalStatus = signalStatus
                )
                return
            }
        } else {
            stationarySeconds = 0
        }

        val newActiveSeconds = state.elapsedSeconds + 1L
        val thresholds = activeSettings.zonesForActivity(state.activityType)

        val currentZone = if (!isGym) {
            zoneAnalyzer.recordSecond(state.currentSpeedKmh, thresholds)
        } else {
            SpeedZoneType.WALKING
        }

        if (!isGym && previousZone != null && currentZone != previousZone && state.currentSpeedKmh >= 1.5) {
            voiceCallback?.onZoneEntered(currentZone, nowMs, activeSettings)
        }
        if (!isGym && state.currentSpeedKmh >= 1.5) {
            previousZone = currentZone
        }

        if (!isGym && newActiveSeconds > 0L && newActiveSeconds % 120L == 0L) {
            voiceCallback?.onPeriodicCue(
                currentSpeedKmh = state.currentSpeedKmh,
                avgPaceSecPerKm = state.averagePaceSecondsPerKm,
                nowMs = nowMs,
                settings = activeSettings
            )
        }

        val estimatedCalories = SpeedCalculator.estimateCaloriesKcal(
            activityType = state.activityType,
            activeSeconds = newActiveSeconds,
            distanceKm = state.distanceKm,
            elevationGainMeters = state.elevationGainMeters
        )

        val decayedSpeed = if (signalStatus == GpsSignalStatus.SIGNAL_LOST) 0.0 else state.currentSpeedKmh
        val ghostSnap = computeGhostSnapshot(
            elapsedSeconds = newActiveSeconds,
            actualDistanceKm = state.distanceKm,
            liveRoutePoints = state.routePoints,
            lastKnownLat = state.lastKnownLat,
            lastKnownLng = state.lastKnownLng,
            config = state.ghostConfig
        )

        _sessionState.value = state.copy(
            elapsedSeconds = newActiveSeconds,
            totalWallSeconds = nextWallSeconds,
            caloriesKcal = estimatedCalories,
            currentSpeedKmh = decayedSpeed,
            gpsSignalStatus = signalStatus,
            currentSpeedZone = currentZone,
            zoneBreakdown = zoneAnalyzer.snapshot(),
            ghostDistanceKm = ghostSnap.distanceKm,
            ghostDeltaMeters = ghostSnap.deltaMeters,
            ghostDeltaSeconds = ghostSnap.deltaSeconds,
            ghostCurrentPoint = ghostSnap.currentPoint,
            locationStatusMessage = if (signalStatus == GpsSignalStatus.SIGNAL_LOST) {
                "GPS signal lost · Waiting for satellites"
            } else {
                state.locationStatusMessage
            }
        )
    }

    fun onHardwareCumulativeSteps(totalStepsSinceBoot: Long) {
        val current = _sessionState.value
        if (current.trackerState != ActiveTrackerState.RUNNING) return
        if (current.activityType.equals("Cycling", ignoreCase = true) ||
            current.activityType.equals("Gym", ignoreCase = true)
        ) return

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

    fun onHardwareSingleStepDetected() {
        val current = _sessionState.value
        if (current.trackerState != ActiveTrackerState.RUNNING) return
        if (current.activityType.equals("Cycling", ignoreCase = true) ||
            current.activityType.equals("Gym", ignoreCase = true)
        ) return

        accumulatedHardwareSteps += 1L
        stationarySeconds = 0
        _sessionState.value = current.copy(
            stepsCount = accumulatedHardwareSteps,
            stepSource = StepSource.HARDWARE_SENSOR,
            isAutoPaused = false
        )
    }

    fun onPassiveLocationFix(lat: Double, lng: Double, accuracyMeters: Float? = null) {
        val current = _sessionState.value
        val sig = accuracyMeters?.let { gpsFilter.classifyAccuracy(it) } ?: GpsSignalStatus.GOOD
        _sessionState.value = current.copy(
            lastKnownLat = lat,
            lastKnownLng = lng,
            gpsAccuracyMeters = accuracyMeters ?: current.gpsAccuracyMeters,
            gpsSignalStatus = if (current.activityType.equals("Gym", ignoreCase = true)) {
                GpsSignalStatus.INDOOR_MODE
            } else {
                sig
            },
            locationStatusMessage = if (current.trackerState == ActiveTrackerState.IDLE) {
                val accPart = accuracyMeters?.let { " ±${it.toInt()}m" } ?: ""
                String.format(Locale.US, "GPS Ready%s · %.4f, %.4f", accPart, lat, lng)
            } else {
                current.locationStatusMessage
            }
        )
    }

    fun onNewGpsLocation(
        lat: Double,
        lng: Double,
        speedMetersPerSec: Float = 0f,
        accuracyMeters: Float = 10f,
        altitudeMeters: Double = 0.0,
        hasAltitude: Boolean = false,
        hasSpeed: Boolean = speedMetersPerSec > 0f,
        speedAccuracyMetersPerSec: Float? = null,
        timestampMs: Long = System.currentTimeMillis()
    ) {
        val current = _sessionState.value
        if (current.activityType.equals("Gym", ignoreCase = true)) return
        if (current.trackerState != ActiveTrackerState.RUNNING) {
            onPassiveLocationFix(lat, lng, accuracyMeters)
            return
        }

        val activeSettings = _settings.value
        val filtered = gpsFilter.processFix(
            fix = RawGpsFix(
                latitude = lat,
                longitude = lng,
                altitudeMeters = altitudeMeters,
                hasAltitude = hasAltitude,
                speedMetersPerSec = speedMetersPerSec,
                hasSpeed = hasSpeed,
                speedAccuracyMetersPerSec = speedAccuracyMetersPerSec,
                accuracyMeters = accuracyMeters,
                timestampMs = timestampMs
            ),
            activityType = current.activityType,
            accuracyMode = activeSettings.gpsAccuracyMode
        )

        if (!filtered.accepted) {
            _sessionState.value = current.copy(
                gpsAccuracyMeters = accuracyMeters,
                gpsSignalStatus = filtered.signalStatus
            )
            return
        }

        val resumedFromAutoPause = current.isAutoPaused &&
            (!filtered.isStationary && (filtered.smoothedSpeedKmh >= 1.5 || filtered.deltaDistanceKm >= 0.005))
        if (resumedFromAutoPause || filtered.smoothedSpeedKmh >= 1.2) {
            stationarySeconds = 0
        }

        val thresholds = activeSettings.zonesForActivity(current.activityType)
        val activeZone = zoneAnalyzer.detectZone(filtered.smoothedSpeedKmh, thresholds)
        if (filtered.deltaDistanceKm > 0.0) {
            zoneAnalyzer.recordDistance(filtered.deltaDistanceKm, filtered.smoothedSpeedKmh, thresholds)
        }

        val updatedDistKm = current.distanceKm + filtered.deltaDistanceKm
        val updatedElevation = current.elevationGainMeters + filtered.deltaElevationGainMeters

        val newSplit = speedAnalytics.recordSample(
            timestampMs = filtered.timestampMs,
            elapsedActiveSeconds = current.elapsedSeconds,
            totalDistanceKm = updatedDistKm,
            speedKmh = filtered.smoothedSpeedKmh,
            altitudeMeters = filtered.altitudeMeters,
            accuracyMeters = filtered.accuracyMeters
        )

        if (newSplit != null) {
            val avgSpd = SpeedCalculator.calculateAverageSpeedKmh(updatedDistKm, current.elapsedSeconds)
            val avgPace = SpeedCalculator.speedKmhToPaceSecondsPerKm(avgSpd)
            voiceCallback?.onKilometerSplit(newSplit, avgSpd, avgPace, activeSettings)
        }

        val currentHalfKmIndex = (updatedDistKm / 0.5).toInt()
        if (currentHalfKmIndex > lastHalfKmIndexAnnounced) {
            lastHalfKmIndexAnnounced = currentHalfKmIndex
            if (currentHalfKmIndex % 2 == 1) {
                val avgSpd = SpeedCalculator.calculateAverageSpeedKmh(updatedDistKm, current.elapsedSeconds)
                val avgPace = SpeedCalculator.speedKmhToPaceSecondsPerKm(avgSpd)
                val ghostPreview = computeGhostSnapshot(
                    elapsedSeconds = current.elapsedSeconds,
                    actualDistanceKm = updatedDistKm,
                    liveRoutePoints = current.routePoints,
                    lastKnownLat = filtered.latitude,
                    lastKnownLng = filtered.longitude,
                    config = current.ghostConfig
                )
                voiceCallback?.onHalfKilometerAndGhostCue(
                    halfKmMark = currentHalfKmIndex * 0.5,
                    avgSpeedKmh = avgSpd,
                    avgPaceSecPerKm = avgPace,
                    ghostActive = current.ghostConfig.isActive,
                    ghostDeltaMeters = ghostPreview.deltaMeters,
                    settings = activeSettings
                )
            }
        }

        sprintDetector.onSpeedSample(
            speedKmh = filtered.smoothedSpeedKmh,
            elapsedActiveSeconds = current.elapsedSeconds,
            deltaDistanceMeters = filtered.deltaDistanceKm * 1000.0,
            sprintThresholdKmh = activeSettings.effectiveSprintThresholdKmh(current.activityType),
            minDurationSeconds = activeSettings.sprintMinDurationSeconds
        )

        val updatedPoints = if (filtered.recordRoutePoint) {
            recordedLocationPoints.add(
                RecordedLocationPoint(
                    latitude = filtered.latitude,
                    longitude = filtered.longitude,
                    altitudeMeters = filtered.altitudeMeters,
                    speedKmh = filtered.smoothedSpeedKmh,
                    accuracyMeters = filtered.accuracyMeters,
                    timestampMs = filtered.timestampMs
                )
            )
            current.routePoints + GpsCoordinatePoint(
                latitude = filtered.latitude,
                longitude = filtered.longitude,
                timestampMs = filtered.timestampMs,
                speedKmh = filtered.smoothedSpeedKmh
            )
        } else {
            current.routePoints
        }

        val updatedSteps = when (current.stepSource) {
            StepSource.HARDWARE_SENSOR -> current.stepsCount
            StepSource.NOT_APPLICABLE -> 0L
            StepSource.GPS_ESTIMATE -> current.stepsCount + (filtered.deltaDistanceKm * 1312.0).roundToLong()
        }

        val updatedMaxSpeed = maxOf(current.maxSpeedKmh, filtered.confirmedMaxCandidateKmh)
        val ghostSnap = computeGhostSnapshot(
            elapsedSeconds = current.elapsedSeconds,
            actualDistanceKm = updatedDistKm,
            liveRoutePoints = updatedPoints,
            lastKnownLat = filtered.latitude,
            lastKnownLng = filtered.longitude,
            config = current.ghostConfig
        )

        _sessionState.value = current.copy(
            distanceKm = updatedDistKm,
            stepsCount = updatedSteps,
            currentSpeedKmh = filtered.smoothedSpeedKmh,
            maxSpeedKmh = updatedMaxSpeed,
            minMovingSpeedKmh = speedAnalytics.minMovingSpeedKmh,
            currentAccelerationMs2 = speedAnalytics.currentAccelerationMs2,
            peakAccelerationMs2 = speedAnalytics.peakAccelerationMs2,
            elevationGainMeters = updatedElevation,
            currentAltitudeMeters = filtered.altitudeMeters,
            gpsAccuracyMeters = filtered.accuracyMeters,
            gpsSignalStatus = filtered.signalStatus,
            currentSpeedZone = activeZone,
            zoneBreakdown = zoneAnalyzer.snapshot(),
            isCurrentlySprinting = sprintDetector.isCurrentlySprinting,
            sprints = sprintDetector.getSprints(),
            kilometerSplits = speedAnalytics.getKilometerSplits(),
            speedHistory = speedAnalytics.getSpeedHistory(),
            bestPaceSecondsPerKm = speedAnalytics.bestPaceSecondsPerKm,
            consistencyScore = speedAnalytics.getConsistencyScore(),
            isAutoPaused = if (resumedFromAutoPause) false else current.isAutoPaused,
            lastKnownLat = filtered.latitude,
            lastKnownLng = filtered.longitude,
            routePoints = updatedPoints,
            ghostDistanceKm = ghostSnap.distanceKm,
            ghostDeltaMeters = ghostSnap.deltaMeters,
            ghostDeltaSeconds = ghostSnap.deltaSeconds,
            ghostCurrentPoint = ghostSnap.currentPoint,
            locationStatusMessage = String.format(
                Locale.US,
                "%s (±%dm) · %d pts",
                filtered.signalStatus.label,
                filtered.accuracyMeters.toInt(),
                updatedPoints.size
            )
        )
    }

    fun finishAndBuildSummary(customTitle: String): Pair<CompletedWorkoutSummary, List<RecordedLocationPoint>> {
        val current = _sessionState.value
        val activeSettings = _settings.value
        sprintDetector.finishWorkout(current.elapsedSeconds, activeSettings.sprintMinDurationSeconds)
        val endMs = System.currentTimeMillis()
        val finalStartMs = if (current.startTimeMs > 0L) current.startTimeMs else (endMs - current.totalWallSeconds * 1000L)
        val finalSprints = sprintDetector.getSprints()
        val finalPoints = recordedLocationPoints.toList()
        val finalZones = zoneAnalyzer.snapshot()
        val avgSpeed = current.averageSpeedKmh
        val avgPace = current.averagePaceSecondsPerKm

        val summary = CompletedWorkoutSummary(
            title = customTitle.ifBlank { "${current.activityType} Session" },
            activityType = current.activityType,
            startTimeMs = finalStartMs,
            endTimeMs = endMs,
            totalDurationSeconds = maxOf(current.totalWallSeconds, current.elapsedSeconds),
            activeDurationSeconds = current.elapsedSeconds,
            distanceKm = current.distanceKm,
            averageSpeedKmh = avgSpeed,
            maximumSpeedKmh = current.maxSpeedKmh,
            minimumMovingSpeedKmh = speedAnalytics.minMovingSpeedKmh,
            averagePaceSecondsPerKm = avgPace,
            bestPaceSecondsPerKm = speedAnalytics.bestPaceSecondsPerKm,
            caloriesKcal = current.caloriesKcal,
            elevationGainMeters = current.elevationGainMeters,
            stepsCount = current.stepsCount,
            consistencyScore = speedAnalytics.getConsistencyScore(),
            peakAccelerationMs2 = speedAnalytics.peakAccelerationMs2,
            zoneBreakdown = finalZones,
            sprints = finalSprints,
            kilometerSplits = speedAnalytics.getKilometerSplits(),
            speedHistory = speedAnalytics.getSpeedHistory(),
            routePoints = current.routePoints
        )

        resetEngineInternal(
            keepActivity = current.activityType,
            keepLat = current.lastKnownLat,
            keepLng = current.lastKnownLng,
            keepAccuracy = current.gpsAccuracyMeters
        )

        return summary to finalPoints
    }

    fun discardSession() {
        val current = _sessionState.value
        resetEngineInternal(
            keepActivity = current.activityType,
            keepLat = current.lastKnownLat,
            keepLng = current.lastKnownLng,
            keepAccuracy = current.gpsAccuracyMeters
        )
    }

    fun resetAfterSave(): LiveGpsSessionState {
        val finished = _sessionState.value
        resetEngineInternal(
            keepActivity = finished.activityType,
            keepLat = finished.lastKnownLat,
            keepLng = finished.lastKnownLng,
            keepAccuracy = finished.gpsAccuracyMeters
        )
        return finished
    }

    private fun resetEngineInternal(
        keepActivity: String,
        keepLat: Double?,
        keepLng: Double?,
        keepAccuracy: Float?
    ) {
        gpsFilter.reset()
        zoneAnalyzer.reset()
        sprintDetector.reset()
        speedAnalytics.reset()
        recordedLocationPoints.clear()
        hardwareStepBaseline = null
        accumulatedHardwareSteps = 0L
        stationarySeconds = 0
        previousZone = null
        lastHalfKmIndexAnnounced = 0
        val preservedGhostConfig = _sessionState.value.ghostConfig
        _sessionState.value = LiveGpsSessionState(
            activityType = keepActivity,
            autoPauseEnabled = _settings.value.autoPauseEnabled,
            lastKnownLat = keepLat,
            lastKnownLng = keepLng,
            gpsAccuracyMeters = keepAccuracy,
            ghostConfig = preservedGhostConfig,
            ghostCurrentPoint = preservedGhostConfig.savedRoutePoints.firstOrNull(),
            gpsSignalStatus = if (keepActivity.equals("Gym", ignoreCase = true)) {
                GpsSignalStatus.INDOOR_MODE
            } else if (keepAccuracy != null) {
                gpsFilter.classifyAccuracy(keepAccuracy)
            } else {
                GpsSignalStatus.WAITING
            }
        )
    }

    private data class GhostRuntimeSnapshot(
        val distanceKm: Double,
        val deltaMeters: Int,
        val deltaSeconds: Int,
        val currentPoint: GpsCoordinatePoint?
    )

    private fun computeGhostSnapshot(
        elapsedSeconds: Long,
        actualDistanceKm: Double,
        liveRoutePoints: List<GpsCoordinatePoint>,
        lastKnownLat: Double?,
        lastKnownLng: Double?,
        config: GhostPacerConfig
    ): GhostRuntimeSnapshot {
        if (!config.isActive) {
            return GhostRuntimeSnapshot(0.0, 0, 0, null)
        }
        val ghostSpeedKmh = config.targetSpeedKmh.coerceIn(2.0, 65.0)
        val ghostDistKm = (elapsedSeconds / 3600.0) * ghostSpeedKmh
        val deltaMeters = ((actualDistanceKm - ghostDistKm) * 1000.0).roundToInt()
        val ghostSpeedMps = (ghostSpeedKmh / 3.6).coerceAtLeast(0.5)
        val deltaSeconds = (-deltaMeters / ghostSpeedMps).roundToInt()

        val refRoute = if (config.savedRoutePoints.size >= 2) {
            config.savedRoutePoints
        } else {
            liveRoutePoints
        }

        val ghostPoint: GpsCoordinatePoint? = when {
            refRoute.size >= 2 -> interpolatePointAlongRoute(refRoute, ghostDistKm)
            refRoute.size == 1 -> refRoute.first()
            lastKnownLat != null && lastKnownLng != null -> {
                // Project Ghost slightly along a northbound heading when starting before route points accumulate
                val latOffset = (ghostDistKm / 111.32)
                GpsCoordinatePoint(
                    latitude = lastKnownLat + latOffset,
                    longitude = lastKnownLng,
                    speedKmh = ghostSpeedKmh
                )
            }
            else -> null
        }

        return GhostRuntimeSnapshot(
            distanceKm = ghostDistKm,
            deltaMeters = deltaMeters,
            deltaSeconds = deltaSeconds,
            currentPoint = ghostPoint
        )
    }

    private fun interpolatePointAlongRoute(
        points: List<GpsCoordinatePoint>,
        targetDistanceKm: Double
    ): GpsCoordinatePoint {
        if (points.isEmpty()) return GpsCoordinatePoint(0.0, 0.0)
        if (points.size == 1 || targetDistanceKm <= 0.0) return points.first()

        // Compute total route length
        val segmentLengths = DoubleArray(points.size - 1)
        var totalRouteKm = 0.0
        for (i in 0 until points.size - 1) {
            val d = haversineKm(
                points[i].latitude, points[i].longitude,
                points[i + 1].latitude, points[i + 1].longitude
            ).coerceAtLeast(0.0001)
            segmentLengths[i] = d
            totalRouteKm += d
        }

        if (totalRouteKm <= 0.0002) return points.last()

        // Loop or clamp along the reference route
        val effectiveDistKm = if (targetDistanceKm <= totalRouteKm) {
            targetDistanceKm
        } else {
            targetDistanceKm % totalRouteKm
        }

        var accumulated = 0.0
        for (i in segmentLengths.indices) {
            val segLen = segmentLengths[i]
            if (accumulated + segLen >= effectiveDistKm) {
                val frac = ((effectiveDistKm - accumulated) / segLen).coerceIn(0.0, 1.0)
                val p0 = points[i]
                val p1 = points[i + 1]
                return GpsCoordinatePoint(
                    latitude = p0.latitude + (p1.latitude - p0.latitude) * frac,
                    longitude = p0.longitude + (p1.longitude - p0.longitude) * frac,
                    speedKmh = p1.speedKmh
                )
            }
            accumulated += segLen
        }
        return points.last()
    }

    fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        return SpeedCalculator.haversineDistanceKm(lat1, lon1, lat2, lon2)
    }
}
