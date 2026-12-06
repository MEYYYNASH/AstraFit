package com.meyastra.astrafit.domain.model

import com.meyastra.astrafit.data.models.GpsCoordinatePoint

enum class SpeedUnit(val symbol: String, val label: String) {
    KMH("km/h", "Kilometers / hour"),
    MPH("mph", "Miles / hour"),
    MS("m/s", "Meters / second")
}

enum class PaceUnit(val symbol: String, val label: String) {
    MIN_PER_KM("/km", "min / km"),
    MIN_PER_MILE("/mi", "min / mile")
}

enum class GpsAccuracyMode(
    val label: String,
    val description: String,
    val intervalMs: Long,
    val minIntervalMs: Long,
    val minDistanceMeters: Float,
    val maxAcceptableAccuracyMeters: Float
) {
    HIGH_ACCURACY(
        label = "High Accuracy",
        description = "1s updates · Best for running & sprints",
        intervalMs = 1200L,
        minIntervalMs = 800L,
        minDistanceMeters = 1.5f,
        maxAcceptableAccuracyMeters = 28f
    ),
    BALANCED(
        label = "Balanced",
        description = "2s updates · Great for everyday workouts",
        intervalMs = 2000L,
        minIntervalMs = 1200L,
        minDistanceMeters = 2.5f,
        maxAcceptableAccuracyMeters = 38f
    ),
    BATTERY_SAVER(
        label = "Battery Saver",
        description = "4s updates · Extended long rides & walks",
        intervalMs = 4000L,
        minIntervalMs = 2500L,
        minDistanceMeters = 5.0f,
        maxAcceptableAccuracyMeters = 50f
    )
}

enum class GpsSignalStatus(val label: String) {
    WAITING("Waiting for GPS"),
    EXCELLENT("GPS Excellent"),
    GOOD("GPS Good"),
    WEAK("GPS Weak"),
    SIGNAL_LOST("GPS Signal Lost"),
    GPS_DISABLED("GPS Disabled"),
    PERMISSION_DENIED("Permission Needed"),
    INDOOR_MODE("Indoor Gym Mode")
}

enum class WorkoutControlState {
    IDLE,
    PREPARING,
    TRACKING,
    PAUSED,
    FINISHED
}

enum class SpeedZoneType(
    val displayName: String,
    val colorHex: Long
) {
    WALKING("Walking", 0xFF38BDF8),
    JOGGING("Jogging", 0xFF22C55E),
    RUNNING("Running", 0xFFF59E0B),
    SPRINT("Sprint", 0xFFEF4444)
}

data class SpeedZoneThresholds(
    val walkingMaxKmh: Double = 6.0,
    val joggingMaxKmh: Double = 9.0,
    val runningMaxKmh: Double = 14.0
) {
    fun normalized(): SpeedZoneThresholds {
        val w = walkingMaxKmh.coerceIn(2.0, 25.0)
        val j = joggingMaxKmh.coerceIn(w + 1.0, 40.0)
        val r = runningMaxKmh.coerceIn(j + 1.5, 65.0)
        return SpeedZoneThresholds(walkingMaxKmh = w, joggingMaxKmh = j, runningMaxKmh = r)
    }

    companion object {
        val RUNNING_DEFAULT = SpeedZoneThresholds(
            walkingMaxKmh = 6.0,
            joggingMaxKmh = 9.0,
            runningMaxKmh = 14.0
        )
        val WALKING_DEFAULT = SpeedZoneThresholds(
            walkingMaxKmh = 4.0,
            joggingMaxKmh = 5.5,
            runningMaxKmh = 7.0
        )
        val CYCLING_DEFAULT = SpeedZoneThresholds(
            walkingMaxKmh = 12.0,
            joggingMaxKmh = 20.0,
            runningMaxKmh = 30.0
        )
    }
}

data class SpeedZoneMetrics(
    val zone: SpeedZoneType,
    val durationSeconds: Long = 0L,
    val distanceKm: Double = 0.0,
    val percentage: Float = 0f
)

data class SpeedSamplePoint(
    val timestampMs: Long,
    val elapsedActiveSeconds: Long,
    val speedKmh: Double,
    val altitudeMeters: Double = 0.0,
    val accuracyMeters: Float = 0f
)

data class SprintSegment(
    val index: Int,
    val startElapsedSeconds: Long,
    val endElapsedSeconds: Long,
    val durationSeconds: Long,
    val peakSpeedKmh: Double,
    val averageSpeedKmh: Double,
    val distanceMeters: Double
)

data class KilometerSplit(
    val kilometerNumber: Int,
    val splitDurationSeconds: Long,
    val averageSpeedKmh: Double,
    val paceSecondsPerKm: Long,
    val elevationDeltaMeters: Double = 0.0
)

data class RecordedLocationPoint(
    val latitude: Double,
    val longitude: Double,
    val altitudeMeters: Double,
    val speedKmh: Double,
    val accuracyMeters: Float,
    val timestampMs: Long
)

data class SpeedSettings(
    val speedUnit: SpeedUnit = SpeedUnit.KMH,
    val paceUnit: PaceUnit = PaceUnit.MIN_PER_KM,
    val gpsAccuracyMode: GpsAccuracyMode = GpsAccuracyMode.HIGH_ACCURACY,
    val autoPauseEnabled: Boolean = true,
    val keepScreenOn: Boolean = true,
    val voiceCoachEnabled: Boolean = true,
    val announceKilometers: Boolean = true,
    val announceSpeed: Boolean = false,
    val announceZones: Boolean = true,
    val announcePace: Boolean = true,
    val sprintThresholdKmh: Double = 14.0,
    val sprintMinDurationSeconds: Int = 5,
    val runningZones: SpeedZoneThresholds = SpeedZoneThresholds.RUNNING_DEFAULT,
    val walkingZones: SpeedZoneThresholds = SpeedZoneThresholds.WALKING_DEFAULT,
    val cyclingZones: SpeedZoneThresholds = SpeedZoneThresholds.CYCLING_DEFAULT
) {
    fun zonesForActivity(activityType: String): SpeedZoneThresholds = when {
        activityType.equals("Cycling", ignoreCase = true) -> cyclingZones.normalized()
        activityType.equals("Walking", ignoreCase = true) -> walkingZones.normalized()
        else -> runningZones.normalized()
    }

    fun effectiveSprintThresholdKmh(activityType: String): Double = when {
        activityType.equals("Cycling", ignoreCase = true) -> maxOf(sprintThresholdKmh, cyclingZones.runningMaxKmh)
        activityType.equals("Walking", ignoreCase = true) -> walkingZones.runningMaxKmh
        else -> sprintThresholdKmh
    }
}

data class CompletedWorkoutSummary(
    val workoutId: Long = 0L,
    val title: String,
    val activityType: String,
    val startTimeMs: Long,
    val endTimeMs: Long,
    val totalDurationSeconds: Long,
    val activeDurationSeconds: Long,
    val distanceKm: Double,
    val averageSpeedKmh: Double,
    val maximumSpeedKmh: Double,
    val minimumMovingSpeedKmh: Double,
    val averagePaceSecondsPerKm: Long,
    val bestPaceSecondsPerKm: Long,
    val caloriesKcal: Long,
    val elevationGainMeters: Double,
    val stepsCount: Long,
    val consistencyScore: Int,
    val peakAccelerationMs2: Double,
    val zoneBreakdown: List<SpeedZoneMetrics>,
    val sprints: List<SprintSegment>,
    val kilometerSplits: List<KilometerSplit>,
    val speedHistory: List<SpeedSamplePoint>,
    val routePoints: List<GpsCoordinatePoint>
)

enum class GhostPacerMode {
    OFF,
    TARGET_PACE,
    SAVED_ROUTE
}

data class GhostPacerConfig(
    val mode: GhostPacerMode = GhostPacerMode.OFF,
    val targetPaceSecondsPerKm: Long = 300L, // Default 5:00 /km (12.0 km/h)
    val savedRouteId: String? = null,
    val savedRouteTitle: String = "",
    val savedRoutePoints: List<GpsCoordinatePoint> = emptyList(),
    val savedRouteDistanceKm: Double = 0.0,
    val savedRouteDurationSeconds: Long = 0L
) {
    val isActive: Boolean
        get() = mode != GhostPacerMode.OFF

    val targetSpeedKmh: Double
        get() = when (mode) {
            GhostPacerMode.OFF -> 0.0
            GhostPacerMode.TARGET_PACE -> if (targetPaceSecondsPerKm > 0L) {
                (3600.0 / targetPaceSecondsPerKm.toDouble()).coerceIn(2.0, 65.0)
            } else {
                12.0
            }
            GhostPacerMode.SAVED_ROUTE -> if (savedRouteDurationSeconds > 0L && savedRouteDistanceKm > 0.0) {
                (savedRouteDistanceKm / (savedRouteDurationSeconds / 3600.0)).coerceIn(2.0, 65.0)
            } else {
                12.0
            }
        }

    fun summaryLabel(isKhmer: Boolean = false): String = when (mode) {
        GhostPacerMode.OFF -> if (isKhmer) "បិទ Ghost" else "Ghost Off"
        GhostPacerMode.TARGET_PACE -> {
            val min = targetPaceSecondsPerKm / 60L
            val sec = targetPaceSecondsPerKm % 60L
            String.format(java.util.Locale.US, "%d:%02d /km", min, sec)
        }
        GhostPacerMode.SAVED_ROUTE -> savedRouteTitle.ifBlank {
            if (isKhmer) "ផ្លូវចាស់" else "Saved Route"
        }
    }
}
