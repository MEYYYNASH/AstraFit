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
    val selectedCategoriesCsv: String = "Running,Gym,Cycling,Recovery",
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

object GymExerciseSetCodec {
    fun encode(exercises: List<GymExerciseSet>): String {
        val array = org.json.JSONArray()
        exercises.forEach { item ->
            val obj = org.json.JSONObject()
            obj.put("name", item.exerciseName)
            obj.put("sets", item.sets)
            obj.put("reps", item.reps)
            obj.put("weightKg", item.weightKg)
            array.put(obj)
        }
        return array.toString()
    }

    fun decode(rawJson: String): List<GymExerciseSet> {
        if (rawJson.isBlank()) return emptyList()
        return runCatching {
            val array = org.json.JSONArray(rawJson)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val name = obj.optString("name").trim()
                    if (name.isNotBlank()) {
                        add(
                            GymExerciseSet(
                                exerciseName = name,
                                sets = obj.optInt("sets", 3).coerceIn(1, 50),
                                reps = obj.optInt("reps", 10).coerceIn(1, 200),
                                weightKg = obj.optDouble("weightKg", 0.0).coerceIn(0.0, 1000.0)
                            )
                        )
                    }
                }
            }
        }.getOrDefault(emptyList())
    }
}

data class GpsCoordinatePoint(
    val latitude: Double,
    val longitude: Double,
    val timestampMs: Long = System.currentTimeMillis(),
    val speedKmh: Double = 0.0
)

object DefaultCategoriesCatalog {
    val defaultSelectedIds: Set<String> = setOf("Running", "Gym", "Cycling", "Recovery")

    private val legacyNonFitnessIds: Set<String> = setOf(
        "Work", "Self-care", "People", "Hobbies", "Chores", "Learning",
        "Fun", "Rest", "Nature", "Health", "Family", "Productivity",
        "Finances", "Fitness", "Spirituality"
    )

    val builtInTiles = listOf(
        CustomCategoryTile("Running", "Running", "running", isBuiltIn = true),
        CustomCategoryTile("Cycling", "Cycling", "cycling", isBuiltIn = true),
        CustomCategoryTile("Walking", "Walking", "walking", isBuiltIn = true),
        CustomCategoryTile("Gym", "Gym", "fitness", isBuiltIn = true),
        CustomCategoryTile("Sprinting", "Sprinting", "sprint", isBuiltIn = true),
        CustomCategoryTile("Trail", "Trail", "trail", isBuiltIn = true),
        CustomCategoryTile("HIIT", "HIIT", "hiit", isBuiltIn = true),
        CustomCategoryTile("Mobility", "Mobility", "mobility", isBuiltIn = true),
        CustomCategoryTile("Recovery", "Recovery", "recovery", isBuiltIn = true)
    )

    fun sanitizeSelectedCategories(
        rawIds: Set<String>,
        customIds: Set<String> = emptySet()
    ): Set<String> {
        val validBuiltIn = builtInTiles.map { it.id }.toSet()
        val cleaned = rawIds.filterTo(linkedSetOf()) { id ->
            id !in legacyNonFitnessIds && (id in validBuiltIn || id in customIds)
        }
        return cleaned.ifEmpty { defaultSelectedIds }
    }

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
