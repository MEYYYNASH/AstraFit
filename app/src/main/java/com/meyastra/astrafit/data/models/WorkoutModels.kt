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
    val githubOwner: String = "MEYYYNASH",
    val githubRepo: String = "AstraFit",
    val releaseChannel: String = "Stable",
    val selectedCategoriesCsv: String = "Running,Gym,Self-care,Chores,Learning,Fitness",
    val customCategoriesCsv: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class CustomCategoryTile(
    val id: String,
    val title: String,
    val iconKey: String,
    val isBuiltIn: Boolean = true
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

object DefaultCategoriesCatalog {
    val builtInTiles = listOf(
        CustomCategoryTile("Running", "Running", "running", isBuiltIn = true),
        CustomCategoryTile("Gym", "Gym", "fitness", isBuiltIn = true),
        CustomCategoryTile("Walking", "Walking", "walking", isBuiltIn = true),
        CustomCategoryTile("Cycling", "Cycling", "cycling", isBuiltIn = true),
        CustomCategoryTile("Work", "Work", "work", isBuiltIn = true),
        CustomCategoryTile("Self-care", "Self-care", "self_care", isBuiltIn = true),
        CustomCategoryTile("People", "People", "people", isBuiltIn = true),
        CustomCategoryTile("Hobbies", "Hobbies", "hobbies", isBuiltIn = true),
        CustomCategoryTile("Chores", "Chores", "chores", isBuiltIn = true),
        CustomCategoryTile("Learning", "Learning", "learning", isBuiltIn = true),
        CustomCategoryTile("Fun", "Fun", "fun", isBuiltIn = true),
        CustomCategoryTile("Rest", "Rest", "rest", isBuiltIn = true),
        CustomCategoryTile("Nature", "Nature", "nature", isBuiltIn = true),
        CustomCategoryTile("Health", "Health", "health", isBuiltIn = true),
        CustomCategoryTile("Family", "Family", "family", isBuiltIn = true),
        CustomCategoryTile("Productivity", "Productivity", "productivity", isBuiltIn = true),
        CustomCategoryTile("Finances", "Finances", "finances", isBuiltIn = true),
        CustomCategoryTile("Fitness", "Fitness", "fitness", isBuiltIn = true),
        CustomCategoryTile("Spirituality", "Spirituality", "spirituality", isBuiltIn = true)
    )

    fun parseCustomTiles(csv: String): List<CustomCategoryTile> {
        if (csv.isBlank()) return emptyList()
        return csv.split(",").mapNotNull { entry ->
            val parts = entry.trim().split(":")
            val name = parts.getOrNull(0)?.trim().orEmpty()
            val iconKey = parts.getOrNull(1)?.trim().ifNullOrBlank { "star" }
            if (name.isNotBlank()) {
                CustomCategoryTile(
                    id = name,
                    title = name,
                    iconKey = iconKey,
                    isBuiltIn = false
                )
            } else null
        }
    }

    fun encodeCustomTiles(tiles: List<CustomCategoryTile>): String {
        return tiles.filter { !it.isBuiltIn }
            .joinToString(",") { "${it.title.replace(",", "").replace(":", "")}:${it.iconKey}" }
    }

    private fun String?.ifNullOrBlank(fallback: () -> String): String =
        if (this.isNullOrBlank()) fallback() else this
}
