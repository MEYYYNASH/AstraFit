package com.meyastra.astrafit.tracking.filter

import com.meyastra.astrafit.domain.calculator.SpeedCalculator
import com.meyastra.astrafit.domain.model.GpsAccuracyMode
import com.meyastra.astrafit.domain.model.GpsSignalStatus

data class RawGpsFix(
    val latitude: Double,
    val longitude: Double,
    val altitudeMeters: Double,
    val hasAltitude: Boolean,
    val speedMetersPerSec: Float,
    val hasSpeed: Boolean,
    val speedAccuracyMetersPerSec: Float?,
    val accuracyMeters: Float,
    val timestampMs: Long
)

data class FilteredGpsFix(
    val accepted: Boolean,
    val isStationary: Boolean,
    val recordRoutePoint: Boolean,
    val latitude: Double,
    val longitude: Double,
    val altitudeMeters: Double,
    val deltaDistanceKm: Double,
    val deltaElevationGainMeters: Double,
    val smoothedSpeedKmh: Double,
    val confirmedMaxCandidateKmh: Double,
    val accuracyMeters: Float,
    val signalStatus: GpsSignalStatus,
    val timestampMs: Long,
    val rejectionReason: String? = null
)

/**
 * GPS noise & spike filter engine.
 * - Rejects poor accuracy points once a fix is established.
 * - Rejects impossible GPS jumps based on activity speed ceilings.
 * - Prefers valid Doppler GPS speed and uses distance/time fallback when unavailable.
 * - Suppresses stationary GPS drift (< 2.5m).
 * - Requires 2 consecutive high-speed samples before confirming a new Maximum Speed peak.
 */
class GpsFilterEngine {

    private var lastAcceptedLat: Double? = null
    private var lastAcceptedLng: Double? = null
    private var lastAcceptedTimestampMs: Long = 0L
    private var lastFilteredAltitudeMeters: Double? = null
    private var smoothedSpeedKmh: Double = 0.0
    private var previousSampleSpeedKmh: Double = 0.0
    private var lastValidFixWallTimeMs: Long = 0L

    fun reset() {
        lastAcceptedLat = null
        lastAcceptedLng = null
        lastAcceptedTimestampMs = 0L
        lastFilteredAltitudeMeters = null
        smoothedSpeedKmh = 0.0
        previousSampleSpeedKmh = 0.0
        lastValidFixWallTimeMs = 0L
    }

    fun evaluateSignalStatus(
        nowMs: Long,
        lastAccuracyMeters: Float?,
        hasLocationPermission: Boolean,
        isGpsProviderEnabled: Boolean,
        isIndoorMode: Boolean
    ): GpsSignalStatus {
        if (isIndoorMode) return GpsSignalStatus.INDOOR_MODE
        if (!hasLocationPermission) return GpsSignalStatus.PERMISSION_DENIED
        if (!isGpsProviderEnabled) return GpsSignalStatus.GPS_DISABLED
        if (lastValidFixWallTimeMs == 0L || lastAccuracyMeters == null) return GpsSignalStatus.WAITING
        if (nowMs - lastValidFixWallTimeMs > 12_000L) return GpsSignalStatus.SIGNAL_LOST
        return classifyAccuracy(lastAccuracyMeters)
    }

    fun classifyAccuracy(accuracyMeters: Float): GpsSignalStatus = when {
        accuracyMeters <= 10f -> GpsSignalStatus.EXCELLENT
        accuracyMeters <= 22f -> GpsSignalStatus.GOOD
        accuracyMeters <= 42f -> GpsSignalStatus.WEAK
        else -> GpsSignalStatus.SIGNAL_LOST
    }

    fun processFix(
        fix: RawGpsFix,
        activityType: String,
        accuracyMode: GpsAccuracyMode
    ): FilteredGpsFix {
        val signalStatus = classifyAccuracy(fix.accuracyMeters)
        val hasPrevious = lastAcceptedLat != null && lastAcceptedLng != null

        // Duplicate timestamp guard
        if (hasPrevious && fix.timestampMs <= lastAcceptedTimestampMs) {
            return rejected(fix, signalStatus, "Duplicate timestamp")
        }

        // Accuracy threshold gate (allow slightly looser initial fix so first lock is responsive)
        val maxAccuracy = if (hasPrevious) {
            accuracyMode.maxAcceptableAccuracyMeters
        } else {
            accuracyMode.maxAcceptableAccuracyMeters + 15f
        }
        if (fix.accuracyMeters > maxAccuracy) {
            return rejected(fix, signalStatus, "Inaccurate GPS (${fix.accuracyMeters.toInt()}m)")
        }

        val activityMaxKmh = maxRealisticSpeedKmh(activityType)
        val prevLat = lastAcceptedLat
        val prevLng = lastAcceptedLng

        if (prevLat == null || prevLng == null) {
            lastAcceptedLat = fix.latitude
            lastAcceptedLng = fix.longitude
            lastAcceptedTimestampMs = fix.timestampMs
            lastValidFixWallTimeMs = fix.timestampMs
            if (fix.hasAltitude) {
                lastFilteredAltitudeMeters = fix.altitudeMeters
            }
            val initialSpeed = if (fix.hasSpeed && fix.speedMetersPerSec > 0.45f) {
                (fix.speedMetersPerSec * 3.6).coerceIn(0.0, activityMaxKmh)
            } else {
                0.0
            }
            smoothedSpeedKmh = initialSpeed
            previousSampleSpeedKmh = initialSpeed
            return FilteredGpsFix(
                accepted = true,
                isStationary = initialSpeed < 0.8,
                recordRoutePoint = true,
                latitude = fix.latitude,
                longitude = fix.longitude,
                altitudeMeters = if (fix.hasAltitude) fix.altitudeMeters else 0.0,
                deltaDistanceKm = 0.0,
                deltaElevationGainMeters = 0.0,
                smoothedSpeedKmh = initialSpeed,
                confirmedMaxCandidateKmh = 0.0, // Never set max speed from first cold GPS lock
                accuracyMeters = fix.accuracyMeters,
                signalStatus = signalStatus,
                timestampMs = fix.timestampMs
            )
        }

        val deltaTimeSec = ((fix.timestampMs - lastAcceptedTimestampMs) / 1000.0).coerceAtLeast(0.2)
        val rawDeltaKm = SpeedCalculator.haversineDistanceKm(prevLat, prevLng, fix.latitude, fix.longitude)
        val rawDeltaMeters = rawDeltaKm * 1000.0
        val derivedSpeedKmh = (rawDeltaKm / (deltaTimeSec / 3600.0)).coerceAtLeast(0.0)

        // Reject unrealistic GPS teleportation jumps
        if (derivedSpeedKmh > activityMaxKmh * 1.25 || rawDeltaKm > 1.5) {
            return rejected(fix, signalStatus, "Rejected GPS jump (${rawDeltaMeters.toInt()}m)")
        }

        // Prefer real GPS Doppler speed when reliable, else fallback to distance / time
        val hasTrustworthyGpsSpeed = fix.hasSpeed &&
            fix.speedMetersPerSec >= 0f &&
            (fix.speedAccuracyMetersPerSec == null || fix.speedAccuracyMetersPerSec <= 3.5f)

        val minDriftMeters = maxOf(2.2, (fix.accuracyMeters * 0.25).coerceAtMost(6.0))
        val gpsSpeedKmh = if (hasTrustworthyGpsSpeed) (fix.speedMetersPerSec * 3.6) else -1.0

        val isStationary = rawDeltaMeters < minDriftMeters &&
            (gpsSpeedKmh < 1.1 || !hasTrustworthyGpsSpeed)

        val validDeltaKm = if (!isStationary && rawDeltaMeters >= 2.0) rawDeltaKm else 0.0

        val rawSpeedKmh = when {
            isStationary -> 0.0
            hasTrustworthyGpsSpeed && gpsSpeedKmh <= activityMaxKmh -> gpsSpeedKmh
            validDeltaKm > 0.0 -> derivedSpeedKmh.coerceIn(0.0, activityMaxKmh)
            else -> 0.0
        }

        // Smooth speed with exponential moving average (alpha=0.55 responsive yet spike-resistant)
        val nextSmoothed = if (isStationary) {
            if (smoothedSpeedKmh < 1.2) 0.0 else smoothedSpeedKmh * 0.35
        } else if (smoothedSpeedKmh <= 0.1) {
            rawSpeedKmh
        } else {
            (smoothedSpeedKmh * 0.45) + (rawSpeedKmh * 0.55)
        }.coerceIn(0.0, activityMaxKmh)

        // Spike-protected max speed candidate: take min of current and previous sample so a single spike cannot set max speed
        val confirmedPeakCandidate = if (
            !isStationary &&
            fix.accuracyMeters <= 25f &&
            nextSmoothed >= 1.5 &&
            previousSampleSpeedKmh >= 1.5
        ) {
            minOf(nextSmoothed, previousSampleSpeedKmh)
        } else {
            0.0
        }

        // Filtered elevation gain with 2.0m deadband to prevent vertical GPS noise inflation
        var elevationGain = 0.0
        val currentAlt = if (fix.hasAltitude) fix.altitudeMeters else (lastFilteredAltitudeMeters ?: 0.0)
        if (fix.hasAltitude && fix.accuracyMeters <= 25f) {
            val prevAlt = lastFilteredAltitudeMeters
            if (prevAlt != null) {
                val filteredAlt = (prevAlt * 0.7) + (fix.altitudeMeters * 0.3)
                val diff = filteredAlt - prevAlt
                if (diff >= 1.8 && diff <= 25.0) {
                    elevationGain = diff
                    lastFilteredAltitudeMeters = filteredAlt
                } else if (diff <= -1.8 && diff >= -25.0) {
                    lastFilteredAltitudeMeters = filteredAlt
                }
            } else {
                lastFilteredAltitudeMeters = fix.altitudeMeters
            }
        }

        val recordPoint = validDeltaKm > 0.0
        if (recordPoint) {
            lastAcceptedLat = fix.latitude
            lastAcceptedLng = fix.longitude
        }
        lastAcceptedTimestampMs = fix.timestampMs
        lastValidFixWallTimeMs = fix.timestampMs
        previousSampleSpeedKmh = nextSmoothed
        smoothedSpeedKmh = nextSmoothed

        return FilteredGpsFix(
            accepted = true,
            isStationary = isStationary,
            recordRoutePoint = recordPoint,
            latitude = fix.latitude,
            longitude = fix.longitude,
            altitudeMeters = currentAlt,
            deltaDistanceKm = validDeltaKm,
            deltaElevationGainMeters = elevationGain,
            smoothedSpeedKmh = nextSmoothed,
            confirmedMaxCandidateKmh = confirmedPeakCandidate,
            accuracyMeters = fix.accuracyMeters,
            signalStatus = signalStatus,
            timestampMs = fix.timestampMs
        )
    }

    private fun maxRealisticSpeedKmh(activityType: String): Double = when {
        activityType.equals("Cycling", ignoreCase = true) -> 95.0
        activityType.equals("Walking", ignoreCase = true) -> 18.0
        else -> 42.0 // Running sprint world-class ceiling
    }

    private fun rejected(
        fix: RawGpsFix,
        status: GpsSignalStatus,
        reason: String
    ): FilteredGpsFix = FilteredGpsFix(
        accepted = false,
        isStationary = false,
        recordRoutePoint = false,
        latitude = fix.latitude,
        longitude = fix.longitude,
        altitudeMeters = fix.altitudeMeters,
        deltaDistanceKm = 0.0,
        deltaElevationGainMeters = 0.0,
        smoothedSpeedKmh = smoothedSpeedKmh,
        confirmedMaxCandidateKmh = 0.0,
        accuracyMeters = fix.accuracyMeters,
        signalStatus = status,
        timestampMs = fix.timestampMs,
        rejectionReason = reason
    )
}
