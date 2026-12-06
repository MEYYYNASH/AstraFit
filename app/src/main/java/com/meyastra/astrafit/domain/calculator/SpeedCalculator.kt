package com.meyastra.astrafit.domain.calculator

import com.meyastra.astrafit.domain.model.PaceUnit
import com.meyastra.astrafit.domain.model.SpeedUnit
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.math.sqrt

object SpeedCalculator {

    private const val EARTH_RADIUS_KM = 6371.0
    private const val KM_PER_MILE = 1.609344

    fun haversineDistanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2.0 * atan2(sqrt(a), sqrt(1.0 - a))
        return EARTH_RADIUS_KM * c
    }

    fun convertSpeedFromKmh(speedKmh: Double, unit: SpeedUnit): Double {
        val safe = speedKmh.coerceAtLeast(0.0)
        return when (unit) {
            SpeedUnit.KMH -> safe
            SpeedUnit.MPH -> safe / KM_PER_MILE
            SpeedUnit.MS -> safe / 3.6
        }
    }

    fun formatSpeedValue(speedKmh: Double, unit: SpeedUnit): String {
        val converted = convertSpeedFromKmh(speedKmh, unit)
        return String.format(Locale.US, "%.1f", converted)
    }

    fun formatSpeedWithUnit(speedKmh: Double, unit: SpeedUnit): String {
        return "${formatSpeedValue(speedKmh, unit)} ${unit.symbol}"
    }

    fun formatDistance(distanceKm: Double, paceUnit: PaceUnit): String {
        return when (paceUnit) {
            PaceUnit.MIN_PER_KM -> String.format(Locale.US, "%.2f km", distanceKm)
            PaceUnit.MIN_PER_MILE -> String.format(Locale.US, "%.2f mi", distanceKm / KM_PER_MILE)
        }
    }

    fun calculateAverageSpeedKmh(distanceKm: Double, activeSeconds: Long): Double {
        if (distanceKm < 0.005 || activeSeconds < 3L) return 0.0
        return (distanceKm / (activeSeconds / 3600.0)).coerceIn(0.0, 120.0)
    }

    /**
     * Calculates pace in seconds per kilometer from speed (km/h).
     * Returns 0L when stationary or unrealistically slow (< 0.8 km/h).
     */
    fun speedKmhToPaceSecondsPerKm(speedKmh: Double): Long {
        if (speedKmh < 0.8) return 0L
        val secPerKm = (3600.0 / speedKmh).roundToLong()
        return if (secPerKm in 60L..3599L) secPerKm else 0L
    }

    fun formatPaceFromSpeedKmh(speedKmh: Double, paceUnit: PaceUnit): String {
        val secPerKm = speedKmhToPaceSecondsPerKm(speedKmh)
        return formatPaceSeconds(secPerKm, paceUnit)
    }

    fun formatPaceSeconds(secondsPerKm: Long, paceUnit: PaceUnit): String {
        if (secondsPerKm <= 0L) return "--:-- ${paceUnit.symbol}"
        val adjustedSeconds = when (paceUnit) {
            PaceUnit.MIN_PER_KM -> secondsPerKm
            PaceUnit.MIN_PER_MILE -> (secondsPerKm * KM_PER_MILE).roundToLong()
        }
        if (adjustedSeconds > 5999L) return "--:-- ${paceUnit.symbol}"
        val mins = adjustedSeconds / 60L
        val secs = adjustedSeconds % 60L
        return String.format(Locale.US, "%d:%02d %s", mins, secs, paceUnit.symbol)
    }

    fun formatDuration(totalSeconds: Long): String {
        val safe = totalSeconds.coerceAtLeast(0L)
        val hrs = safe / 3600L
        val mins = (safe % 3600L) / 60L
        val secs = safe % 60L
        return if (hrs > 0L) {
            String.format(Locale.US, "%02d:%02d:%02d", hrs, mins, secs)
        } else {
            String.format(Locale.US, "%02d:%02d", mins, secs)
        }
    }

    /**
     * Calculates linear acceleration in m/s² between two speed samples.
     */
    fun calculateAccelerationMs2(
        previousSpeedKmh: Double,
        currentSpeedKmh: Double,
        deltaTimeSeconds: Double
    ): Double {
        if (deltaTimeSeconds < 0.25) return 0.0
        val prevMs = previousSpeedKmh / 3.6
        val currMs = currentSpeedKmh / 3.6
        return ((currMs - prevMs) / deltaTimeSeconds).coerceIn(-10.0, 10.0)
    }

    /**
     * Computes speed/pace consistency score (0..100) using Coefficient of Variation
     * across moving speed samples (>= 1.5 km/h).
     */
    fun calculateConsistencyScore(movingSpeedsKmh: List<Double>): Int {
        val valid = movingSpeedsKmh.filter { it >= 1.5 }
        if (valid.size < 3) return 0
        val mean = valid.average()
        if (mean <= 0.1) return 0
        val variance = valid.sumOf { (it - mean) * (it - mean) } / valid.size
        val stdDev = sqrt(variance)
        val cv = (stdDev / mean).coerceIn(0.0, 1.0)
        return ((1.0 - cv) * 100.0).roundToInt().coerceIn(0, 100)
    }

    /**
     * Estimates calories burned from activity type, active seconds, distance, and elevation gain.
     */
    fun estimateCaloriesKcal(
        activityType: String,
        activeSeconds: Long,
        distanceKm: Double,
        elevationGainMeters: Double
    ): Long {
        if (activeSeconds <= 0L && distanceKm <= 0.0) return 0L
        val basePerSec = when {
            activityType.equals("Running", ignoreCase = true) -> 0.17
            activityType.equals("Cycling", ignoreCase = true) -> 0.14
            activityType.equals("Walking", ignoreCase = true) -> 0.075
            else -> 0.11
        }
        val distFactor = when {
            activityType.equals("Running", ignoreCase = true) -> 62.0
            activityType.equals("Cycling", ignoreCase = true) -> 32.0
            activityType.equals("Walking", ignoreCase = true) -> 48.0
            else -> 0.0
        }
        val climbBonus = (elevationGainMeters.coerceAtLeast(0.0) * 0.12)
        val timeEstimate = activeSeconds * basePerSec
        val distEstimate = distanceKm * distFactor
        val blended = if (distanceKm > 0.05) {
            (distEstimate * 0.72) + (timeEstimate * 0.28) + climbBonus
        } else {
            timeEstimate + climbBonus
        }
        return blended.roundToLong().coerceAtLeast(0L)
    }
}
