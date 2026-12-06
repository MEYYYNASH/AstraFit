package com.meyastra.astrafit.analytics.zones

import com.meyastra.astrafit.domain.model.SpeedZoneMetrics
import com.meyastra.astrafit.domain.model.SpeedZoneThresholds
import com.meyastra.astrafit.domain.model.SpeedZoneType

class SpeedZoneAnalyzer {

    private val durationByZone = mutableMapOf<SpeedZoneType, Long>()
    private val distanceByZone = mutableMapOf<SpeedZoneType, Double>()

    init {
        reset()
    }

    fun reset() {
        SpeedZoneType.entries.forEach {
            durationByZone[it] = 0L
            distanceByZone[it] = 0.0
        }
    }

    fun detectZone(speedKmh: Double, thresholds: SpeedZoneThresholds): SpeedZoneType {
        val norm = thresholds.normalized()
        return when {
            speedKmh >= norm.runningMaxKmh -> SpeedZoneType.SPRINT
            speedKmh >= norm.joggingMaxKmh -> SpeedZoneType.RUNNING
            speedKmh >= norm.walkingMaxKmh -> SpeedZoneType.JOGGING
            else -> SpeedZoneType.WALKING
        }
    }

    fun recordSecond(speedKmh: Double, thresholds: SpeedZoneThresholds): SpeedZoneType {
        val zone = detectZone(speedKmh, thresholds)
        durationByZone[zone] = (durationByZone[zone] ?: 0L) + 1L
        return zone
    }

    fun recordDistance(deltaDistanceKm: Double, speedKmh: Double, thresholds: SpeedZoneThresholds) {
        if (deltaDistanceKm <= 0.0) return
        val zone = detectZone(speedKmh, thresholds)
        distanceByZone[zone] = (distanceByZone[zone] ?: 0.0) + deltaDistanceKm
    }

    fun snapshot(): List<SpeedZoneMetrics> {
        val totalSeconds = durationByZone.values.sum().coerceAtLeast(1L)
        val hasAnyDuration = durationByZone.values.any { it > 0L }
        return SpeedZoneType.entries.map { zone ->
            val dur = durationByZone[zone] ?: 0L
            val dist = distanceByZone[zone] ?: 0.0
            val pct = if (hasAnyDuration) {
                ((dur.toFloat() / totalSeconds.toFloat()) * 100f).coerceIn(0f, 100f)
            } else {
                0f
            }
            SpeedZoneMetrics(
                zone = zone,
                durationSeconds = dur,
                distanceKm = dist,
                percentage = pct
            )
        }
    }
}
