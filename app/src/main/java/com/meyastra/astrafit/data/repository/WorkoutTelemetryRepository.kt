package com.meyastra.astrafit.data.repository

import android.content.Context
import com.meyastra.astrafit.data.database.AstraFitRoomDatabase
import com.meyastra.astrafit.data.database.FavoriteMusicTrackEntity
import com.meyastra.astrafit.data.database.GymRoutineTemplateEntity
import com.meyastra.astrafit.data.database.LocationPointEntity
import com.meyastra.astrafit.data.database.SpeedZoneEntity
import com.meyastra.astrafit.data.database.WorkoutEntity
import com.meyastra.astrafit.data.database.WorkoutTelemetryDao
import com.meyastra.astrafit.data.models.GpsCoordinatePoint
import com.meyastra.astrafit.data.models.GymExerciseSet
import com.meyastra.astrafit.data.models.GymExerciseSetCodec
import com.meyastra.astrafit.domain.calculator.SpeedCalculator
import com.meyastra.astrafit.domain.model.CompletedWorkoutSummary
import com.meyastra.astrafit.domain.model.KilometerSplit
import com.meyastra.astrafit.domain.model.RecordedLocationPoint
import com.meyastra.astrafit.domain.model.SpeedSamplePoint
import com.meyastra.astrafit.domain.model.SpeedZoneMetrics
import com.meyastra.astrafit.domain.model.SpeedZoneType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class WorkoutTelemetryRepository(
    private val dao: WorkoutTelemetryDao
) {
    constructor(context: Context) : this(AstraFitRoomDatabase.getInstance(context).workoutTelemetryDao())

    val allSavedWorkouts: Flow<List<WorkoutEntity>> = dao.observeAllWorkouts()
    val favoriteMusicTracks: Flow<List<FavoriteMusicTrackEntity>> = dao.observeFavoriteTracks()
    val gymRoutineTemplates: Flow<List<GymRoutineTemplateEntity>> = dao.observeGymTemplates()

    suspend fun addFavoriteMusicTrack(
        title: String,
        artist: String,
        workoutCategory: String,
        bpm: Int = 140
    ): Long = withContext(Dispatchers.IO) {
        dao.insertFavoriteTrack(
            FavoriteMusicTrackEntity(
                title = title.trim().ifBlank { "Power Track" },
                artist = artist.trim().ifBlank { "Unknown Artist" },
                workoutCategory = workoutCategory.trim().ifBlank { "Gym PR" },
                bpm = bpm.coerceIn(60, 240)
            )
        )
    }

    suspend fun deleteFavoriteMusicTrack(trackId: Long) = withContext(Dispatchers.IO) {
        dao.deleteFavoriteTrackById(trackId)
    }

    suspend fun seedStarterFavoriteTracksIfEmpty() = withContext(Dispatchers.IO) {
        if (dao.countFavoriteTracks() == 0) {
            dao.insertFavoriteTrack(
                FavoriteMusicTrackEntity(
                    title = "Till I Collapse",
                    artist = "Eminem",
                    workoutCategory = "Gym PR",
                    bpm = 171
                )
            )
            dao.insertFavoriteTrack(
                FavoriteMusicTrackEntity(
                    title = "Stronger",
                    artist = "Kanye West",
                    workoutCategory = "Running",
                    bpm = 104
                )
            )
            dao.insertFavoriteTrack(
                FavoriteMusicTrackEntity(
                    title = "Can't Hold Us",
                    artist = "Macklemore & Ryan Lewis",
                    workoutCategory = "Sprint",
                    bpm = 146
                )
            )
        }
    }

    suspend fun saveGymRoutineTemplate(
        name: String,
        categoryTag: String,
        estimatedDurationMinutes: Long,
        exercises: List<GymExerciseSet>
    ): Long = withContext(Dispatchers.IO) {
        dao.insertGymTemplate(
            GymRoutineTemplateEntity(
                name = name.trim().ifBlank { "Custom Gym Routine" },
                categoryTag = categoryTag.trim().ifBlank { "Custom" },
                estimatedDurationMinutes = estimatedDurationMinutes.coerceIn(10L, 240L),
                exercisesJson = GymExerciseSetCodec.encode(exercises),
                isStarterPreset = false,
                lastUsedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun markGymTemplateUsed(templateId: Long) = withContext(Dispatchers.IO) {
        dao.markGymTemplateUsed(templateId, System.currentTimeMillis())
    }

    suspend fun deleteGymRoutineTemplate(templateId: Long) = withContext(Dispatchers.IO) {
        dao.deleteGymTemplateById(templateId)
    }

    suspend fun seedStarterGymTemplatesIfEmpty() = withContext(Dispatchers.IO) {
        if (dao.countGymTemplates() == 0) {
            dao.insertGymTemplate(
                GymRoutineTemplateEntity(
                    name = "Push Day Power",
                    categoryTag = "Push",
                    estimatedDurationMinutes = 50L,
                    exercisesJson = GymExerciseSetCodec.encode(
                        listOf(
                            GymExerciseSet("Bench Press", 4, 8, 60.0),
                            GymExerciseSet("Overhead Press", 3, 10, 40.0),
                            GymExerciseSet("Incline Dumbbell Press", 3, 12, 22.5),
                            GymExerciseSet("Tricep Rope Pushdown", 3, 15, 20.0)
                        )
                    ),
                    isStarterPreset = true
                )
            )
            dao.insertGymTemplate(
                GymRoutineTemplateEntity(
                    name = "Pull & Back Builder",
                    categoryTag = "Pull",
                    estimatedDurationMinutes = 45L,
                    exercisesJson = GymExerciseSetCodec.encode(
                        listOf(
                            GymExerciseSet("Pull-Ups", 4, 8, 0.0),
                            GymExerciseSet("Barbell Row", 4, 10, 55.0),
                            GymExerciseSet("Lat Pulldown", 3, 12, 45.0),
                            GymExerciseSet("Dumbbell Bicep Curl", 3, 12, 15.0)
                        )
                    ),
                    isStarterPreset = true
                )
            )
            dao.insertGymTemplate(
                GymRoutineTemplateEntity(
                    name = "Leg Day Strength",
                    categoryTag = "Legs",
                    estimatedDurationMinutes = 55L,
                    exercisesJson = GymExerciseSetCodec.encode(
                        listOf(
                            GymExerciseSet("Barbell Squat", 4, 8, 80.0),
                            GymExerciseSet("Romanian Deadlift", 3, 10, 70.0),
                            GymExerciseSet("Leg Press", 3, 12, 120.0),
                            GymExerciseSet("Calf Raises", 4, 15, 40.0)
                        )
                    ),
                    isStarterPreset = true
                )
            )
        }
    }

    suspend fun saveWorkoutSummary(
        summary: CompletedWorkoutSummary,
        recordedPoints: List<RecordedLocationPoint>
    ): Long = withContext(Dispatchers.IO) {
        val workoutEntity = WorkoutEntity(
            activityType = summary.activityType,
            title = summary.title,
            startTime = summary.startTimeMs,
            endTime = summary.endTimeMs,
            duration = summary.totalDurationSeconds,
            activeDuration = summary.activeDurationSeconds,
            distance = summary.distanceKm,
            averageSpeed = summary.averageSpeedKmh,
            maximumSpeed = summary.maximumSpeedKmh,
            minimumMovingSpeed = summary.minimumMovingSpeedKmh,
            averagePace = summary.averagePaceSecondsPerKm,
            bestPace = summary.bestPaceSecondsPerKm,
            calories = summary.caloriesKcal,
            elevationGain = summary.elevationGainMeters,
            stepsCount = summary.stepsCount,
            sprintsCount = summary.sprints.size,
            consistencyScore = summary.consistencyScore,
            peakAcceleration = summary.peakAccelerationMs2
        )

        val locationEntities = recordedPoints.map { pt ->
            LocationPointEntity(
                workoutId = 0L,
                latitude = pt.latitude,
                longitude = pt.longitude,
                altitude = pt.altitudeMeters,
                speed = pt.speedKmh,
                accuracy = pt.accuracyMeters,
                timestamp = pt.timestampMs
            )
        }

        val zoneEntities = summary.zoneBreakdown.map { z ->
            SpeedZoneEntity(
                workoutId = 0L,
                zoneName = z.zone.name,
                duration = z.durationSeconds,
                distance = z.distanceKm
            )
        }

        dao.saveCompleteWorkout(workoutEntity, locationEntities, zoneEntities)
    }

    suspend fun loadWorkoutSummary(workoutId: Long): CompletedWorkoutSummary? = withContext(Dispatchers.IO) {
        val entity = dao.getWorkoutById(workoutId) ?: return@withContext null
        val points = dao.getLocationPointsForWorkout(workoutId)
        val zones = dao.getSpeedZonesForWorkout(workoutId)

        val totalZoneSec = zones.sumOf { it.duration }.coerceAtLeast(1L)
        val hasZoneDur = zones.any { it.duration > 0L }
        val zoneMetrics = SpeedZoneType.entries.map { zoneType ->
            val match = zones.firstOrNull { it.zoneName.equals(zoneType.name, ignoreCase = true) }
            val dur = match?.duration ?: 0L
            val dist = match?.distance ?: 0.0
            SpeedZoneMetrics(
                zone = zoneType,
                durationSeconds = dur,
                distanceKm = dist,
                percentage = if (hasZoneDur) ((dur.toFloat() / totalZoneSec) * 100f).coerceIn(0f, 100f) else 0f
            )
        }

        val startMs = entity.startTime
        val speedHistory = points.map { pt ->
            SpeedSamplePoint(
                timestampMs = pt.timestamp,
                elapsedActiveSeconds = ((pt.timestamp - startMs) / 1000L).coerceAtLeast(0L),
                speedKmh = pt.speed,
                altitudeMeters = pt.altitude,
                accuracyMeters = pt.accuracy
            )
        }

        val routePoints = points.map {
            GpsCoordinatePoint(
                latitude = it.latitude,
                longitude = it.longitude,
                timestampMs = it.timestamp,
                speedKmh = it.speed
            )
        }
        val reconstructedSplits = reconstructKilometerSplits(points)

        CompletedWorkoutSummary(
            workoutId = entity.id,
            title = entity.title,
            activityType = entity.activityType,
            startTimeMs = entity.startTime,
            endTimeMs = entity.endTime,
            totalDurationSeconds = entity.duration,
            activeDurationSeconds = entity.activeDuration,
            distanceKm = entity.distance,
            averageSpeedKmh = entity.averageSpeed,
            maximumSpeedKmh = entity.maximumSpeed,
            minimumMovingSpeedKmh = entity.minimumMovingSpeed,
            averagePaceSecondsPerKm = entity.averagePace,
            bestPaceSecondsPerKm = entity.bestPace,
            caloriesKcal = entity.calories,
            elevationGainMeters = entity.elevationGain,
            stepsCount = entity.stepsCount,
            consistencyScore = entity.consistencyScore,
            peakAccelerationMs2 = entity.peakAcceleration,
            zoneBreakdown = zoneMetrics,
            sprints = emptyList(),
            kilometerSplits = reconstructedSplits,
            speedHistory = speedHistory,
            routePoints = routePoints
        )
    }

    suspend fun deleteWorkout(workoutId: Long) = withContext(Dispatchers.IO) {
        dao.deleteWorkoutById(workoutId)
    }

    private fun reconstructKilometerSplits(points: List<LocationPointEntity>): List<KilometerSplit> {
        if (points.size < 2) return emptyList()
        val splits = mutableListOf<KilometerSplit>()
        var cumulativeKm = 0.0
        var lastKmBoundary = 0.0
        var lastSplitTs = points.first().timestamp
        var lastSplitAlt = points.first().altitude

        for (i in 1 until points.size) {
            val prev = points[i - 1]
            val curr = points[i]
            val deltaKm = SpeedCalculator.haversineDistanceKm(
                prev.latitude, prev.longitude, curr.latitude, curr.longitude
            )
            if (deltaKm in 0.0..1.0) {
                cumulativeKm += deltaKm
                val nextKm = splits.size + 1
                if (cumulativeKm >= nextKm.toDouble()) {
                    val splitSec = ((curr.timestamp - lastSplitTs) / 1000L).coerceAtLeast(1L)
                    val splitDist = (cumulativeKm - lastKmBoundary).coerceAtLeast(0.5)
                    val avgSpd = SpeedCalculator.calculateAverageSpeedKmh(splitDist, splitSec)
                    splits.add(
                        KilometerSplit(
                            kilometerNumber = nextKm,
                            splitDurationSeconds = splitSec,
                            averageSpeedKmh = avgSpd,
                            paceSecondsPerKm = (splitSec / splitDist).toLong().coerceIn(60L, 3599L),
                            elevationDeltaMeters = curr.altitude - lastSplitAlt
                        )
                    )
                    lastKmBoundary = nextKm.toDouble()
                    lastSplitTs = curr.timestamp
                    lastSplitAlt = curr.altitude
                }
            }
        }
        return splits
    }
}
