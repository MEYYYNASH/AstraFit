package com.meyastra.astrafit.analytics.speed

import com.meyastra.astrafit.domain.calculator.SpeedCalculator
import com.meyastra.astrafit.domain.model.KilometerSplit
import com.meyastra.astrafit.domain.model.SpeedSamplePoint

/**
 * Tracks speed history samples for live charting, kilometer splits,
 * minimum moving speed, best pace, acceleration, and consistency score.
 */
class SpeedAnalyticsTracker {

    private val speedHistory = mutableListOf<SpeedSamplePoint>()
    private val movingSpeedSamples = mutableListOf<Double>()
    private val kmSplits = mutableListOf<KilometerSplit>()

    private var lastSplitDistanceKm = 0.0
    private var lastSplitElapsedSec = 0L
    private var lastSplitAltitudeMeters: Double? = null

    private var lastSampleTimeMs = 0L
    private var lastSampleSpeedKmh = 0.0

    var currentAccelerationMs2: Double = 0.0
        private set
    var peakAccelerationMs2: Double = 0.0
        private set
    var minMovingSpeedKmh: Double = 0.0
        private set
    var bestPaceSecondsPerKm: Long = 0L
        private set

    fun reset() {
        speedHistory.clear()
        movingSpeedSamples.clear()
        kmSplits.clear()
        lastSplitDistanceKm = 0.0
        lastSplitElapsedSec = 0L
        lastSplitAltitudeMeters = null
        lastSampleTimeMs = 0L
        lastSampleSpeedKmh = 0.0
        currentAccelerationMs2 = 0.0
        peakAccelerationMs2 = 0.0
        minMovingSpeedKmh = 0.0
        bestPaceSecondsPerKm = 0L
    }

    /**
     * Records a validated speed observation and returns a newly completed KilometerSplit if one was crossed.
     */
    fun recordSample(
        timestampMs: Long,
        elapsedActiveSeconds: Long,
        totalDistanceKm: Double,
        speedKmh: Double,
        altitudeMeters: Double,
        accuracyMeters: Float
    ): KilometerSplit? {
        if (lastSampleTimeMs > 0L && timestampMs > lastSampleTimeMs) {
            val deltaSec = (timestampMs - lastSampleTimeMs) / 1000.0
            currentAccelerationMs2 = SpeedCalculator.calculateAccelerationMs2(
                previousSpeedKmh = lastSampleSpeedKmh,
                currentSpeedKmh = speedKmh,
                deltaTimeSeconds = deltaSec
            )
            if (currentAccelerationMs2 > peakAccelerationMs2) {
                peakAccelerationMs2 = currentAccelerationMs2
            }
        }
        lastSampleTimeMs = timestampMs
        lastSampleSpeedKmh = speedKmh

        speedHistory.add(
            SpeedSamplePoint(
                timestampMs = timestampMs,
                elapsedActiveSeconds = elapsedActiveSeconds,
                speedKmh = speedKmh,
                altitudeMeters = altitudeMeters,
                accuracyMeters = accuracyMeters
            )
        )
        // Cap in-memory chart points smoothly for multi-hour workouts by downsampling oldest stride
        if (speedHistory.size > 480) {
            val compacted = speedHistory.filterIndexed { index, _ -> index % 2 == 0 || index >= speedHistory.size - 120 }
            speedHistory.clear()
            speedHistory.addAll(compacted)
        }

        if (speedKmh >= 1.8) {
            movingSpeedSamples.add(speedKmh)
            minMovingSpeedKmh = if (minMovingSpeedKmh == 0.0) speedKmh else minOf(minMovingSpeedKmh, speedKmh)
            val paceSec = SpeedCalculator.speedKmhToPaceSecondsPerKm(speedKmh)
            if (paceSec > 0L && (bestPaceSecondsPerKm == 0L || paceSec < bestPaceSecondsPerKm)) {
                bestPaceSecondsPerKm = paceSec
            }
        }

        if (lastSplitAltitudeMeters == null && altitudeMeters != 0.0) {
            lastSplitAltitudeMeters = altitudeMeters
        }

        // Check if we crossed a full kilometer split boundary
        val nextKmIndex = kmSplits.size + 1
        if (totalDistanceKm >= nextKmIndex.toDouble()) {
            val splitDuration = (elapsedActiveSeconds - lastSplitElapsedSec).coerceAtLeast(1L)
            val splitDist = (totalDistanceKm - lastSplitDistanceKm).coerceAtLeast(0.5)
            val avgSpeed = SpeedCalculator.calculateAverageSpeedKmh(splitDist, splitDuration)
            val paceSec = (splitDuration / splitDist).toLong().coerceIn(60L, 3599L)
            val elevDelta = if (lastSplitAltitudeMeters != null && altitudeMeters != 0.0) {
                altitudeMeters - (lastSplitAltitudeMeters ?: altitudeMeters)
            } else {
                0.0
            }

            val split = KilometerSplit(
                kilometerNumber = nextKmIndex,
                splitDurationSeconds = splitDuration,
                averageSpeedKmh = avgSpeed,
                paceSecondsPerKm = paceSec,
                elevationDeltaMeters = elevDelta
            )
            kmSplits.add(split)
            lastSplitDistanceKm = nextKmIndex.toDouble()
            lastSplitElapsedSec = elapsedActiveSeconds
            lastSplitAltitudeMeters = altitudeMeters
            return split
        }

        return null
    }

    fun getSpeedHistory(): List<SpeedSamplePoint> = speedHistory.toList()

    fun getKilometerSplits(): List<KilometerSplit> = kmSplits.toList()

    fun getConsistencyScore(): Int = SpeedCalculator.calculateConsistencyScore(movingSpeedSamples)
}
