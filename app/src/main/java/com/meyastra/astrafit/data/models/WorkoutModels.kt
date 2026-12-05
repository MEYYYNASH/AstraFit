package com.meyastra.astrafit.data.models

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class WorkoutSession(
    @DocumentId val id: String = "",
    val userId: String = "",
    val activityType: String = "Running",
    val title: String = "",
    val distanceKm: Double = 0.0,
    val durationMinutes: Long = 0L,
    val caloriesKcal: Long = 0L,
    val stepsCount: Long = 0L,
    val paceMinPerKm: String = "--",
    val routeSummary: String = "",
    val gymSetsSummary: String = "",
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "AstraFit Athlete",
    val weeklyDistanceGoalKm: Double = 25.0,
    val weeklyCalorieGoalKcal: Long = 2000L,
    val githubOwner: String = "meyastra",
    val githubRepo: String = "AstraFit",
    val releaseChannel: String = "Stable",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class GymExerciseSet(
    val exerciseName: String,
    val sets: Int,
    val reps: Int,
    val weightKg: Double
) {
    fun formatLine(): String = "$exerciseName: ${sets}x${reps} @ ${weightKg}kg"
}

data class GpsCoordinatePoint(
    val latitude: Double,
    val longitude: Double,
    val timestampMs: Long = System.currentTimeMillis()
)
