package com.meyastra.astrafit.analytics.sprint

import com.meyastra.astrafit.domain.model.SprintSegment

/**
 * Automatically detects sustained sprint sessions based on configurable
 * speed threshold (km/h) and minimum duration (seconds).
 */
class SprintDetector {

    private var activeSprintStartSec: Long? = null
    private var activePeakSpeedKmh: Double = 0.0
    private var activeSpeedSumKmh: Double = 0.0
    private var activeSampleCount: Int = 0
    private var activeDistanceMeters: Double = 0.0
    private var belowThresholdGraceSeconds: Int = 0

    private val completedSprints = mutableListOf<SprintSegment>()

    val isCurrentlySprinting: Boolean
        get() = activeSprintStartSec != null

    fun reset() {
        activeSprintStartSec = null
        activePeakSpeedKmh = 0.0
        activeSpeedSumKmh = 0.0
        activeSampleCount = 0
        activeDistanceMeters = 0.0
        belowThresholdGraceSeconds = 0
        completedSprints.clear()
    }

    fun onSpeedSample(
        speedKmh: Double,
        elapsedActiveSeconds: Long,
        deltaDistanceMeters: Double,
        sprintThresholdKmh: Double,
        minDurationSeconds: Int
    ): SprintSegment? {
        val safeThreshold = sprintThresholdKmh.coerceAtLeast(6.0)
        val safeMinDuration = minDurationSeconds.coerceAtLeast(2)

        if (speedKmh >= safeThreshold) {
            belowThresholdGraceSeconds = 0
            if (activeSprintStartSec == null) {
                activeSprintStartSec = elapsedActiveSeconds
                activePeakSpeedKmh = speedKmh
                activeSpeedSumKmh = speedKmh
                activeSampleCount = 1
                activeDistanceMeters = deltaDistanceMeters.coerceAtLeast(0.0)
            } else {
                activePeakSpeedKmh = maxOf(activePeakSpeedKmh, speedKmh)
                activeSpeedSumKmh += speedKmh
                activeSampleCount++
                activeDistanceMeters += deltaDistanceMeters.coerceAtLeast(0.0)
            }
            return null
        }

        // Allow 1-second brief dip tolerance so a single GPS jitter doesn't prematurely cut a sprint
        if (activeSprintStartSec != null) {
            belowThresholdGraceSeconds++
            if (belowThresholdGraceSeconds >= 2) {
                return finalizeActiveSprint(elapsedActiveSeconds, safeMinDuration)
            }
        }
        return null
    }

    fun finishWorkout(elapsedActiveSeconds: Long, minDurationSeconds: Int): SprintSegment? {
        return finalizeActiveSprint(elapsedActiveSeconds, minDurationSeconds.coerceAtLeast(2))
    }

    fun getSprints(): List<SprintSegment> = completedSprints.toList()

    private fun finalizeActiveSprint(endElapsedSeconds: Long, minDurationSeconds: Int): SprintSegment? {
        val start = activeSprintStartSec ?: return null
        val duration = (endElapsedSeconds - start).coerceAtLeast(0L)
        val peak = activePeakSpeedKmh
        val avg = if (activeSampleCount > 0) activeSpeedSumKmh / activeSampleCount else peak
        val dist = activeDistanceMeters

        activeSprintStartSec = null
        activePeakSpeedKmh = 0.0
        activeSpeedSumKmh = 0.0
        activeSampleCount = 0
        activeDistanceMeters = 0.0
        belowThresholdGraceSeconds = 0

        if (duration >= minDurationSeconds) {
            val segment = SprintSegment(
                index = completedSprints.size + 1,
                startElapsedSeconds = start,
                endElapsedSeconds = endElapsedSeconds,
                durationSeconds = duration,
                peakSpeedKmh = peak,
                averageSpeedKmh = avg,
                distanceMeters = dist
            )
            completedSprints.add(segment)
            return segment
        }
        return null
    }
}
