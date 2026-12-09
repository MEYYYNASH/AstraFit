package com.meyastra.astrafit.data.database

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "workouts")
data class WorkoutEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val activityType: String,
    val title: String,
    val startTime: Long,
    val endTime: Long,
    val duration: Long,
    val activeDuration: Long,
    val distance: Double,
    val averageSpeed: Double,
    val maximumSpeed: Double,
    val minimumMovingSpeed: Double = 0.0,
    val averagePace: Long,
    val bestPace: Long = 0L,
    val calories: Long,
    val elevationGain: Double,
    val stepsCount: Long = 0L,
    val sprintsCount: Int = 0,
    val consistencyScore: Int = 0,
    val peakAcceleration: Double = 0.0
)

@Entity(
    tableName = "location_points",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutEntity::class,
            parentColumns = ["id"],
            childColumns = ["workoutId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["workoutId"])]
)
data class LocationPointEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val workoutId: Long,
    val latitude: Double,
    val longitude: Double,
    val altitude: Double,
    val speed: Double,
    val accuracy: Float,
    val timestamp: Long
)

@Entity(
    tableName = "speed_zones",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutEntity::class,
            parentColumns = ["id"],
            childColumns = ["workoutId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["workoutId"])]
)
data class SpeedZoneEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val workoutId: Long,
    val zoneName: String,
    val duration: Long,
    val distance: Double
)

@Entity(tableName = "favorite_music_tracks")
data class FavoriteMusicTrackEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val artist: String,
    val workoutCategory: String,
    val bpm: Int = 140,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "gym_routine_templates")
data class GymRoutineTemplateEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val categoryTag: String = "Custom",
    val estimatedDurationMinutes: Long = 45L,
    val exercisesJson: String,
    val isStarterPreset: Boolean = false,
    val lastUsedAt: Long = 0L,
    val createdAt: Long = System.currentTimeMillis()
)
