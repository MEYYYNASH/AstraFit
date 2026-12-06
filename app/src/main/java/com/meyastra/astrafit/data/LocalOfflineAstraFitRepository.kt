package com.meyastra.astrafit.data

import android.content.Context
import com.google.firebase.Timestamp
import com.meyastra.astrafit.data.models.UserProfile
import com.meyastra.astrafit.data.models.WorkoutSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.Date
import java.util.UUID

interface WorkoutDataRepository {
    val isCloudBacked: Boolean
    fun observeWorkouts(userId: String): Flow<List<WorkoutSession>>
    fun observeUserProfile(userId: String): Flow<UserProfile?>
    suspend fun saveUserProfile(
        displayName: String,
        weeklyDistanceGoalKm: Double,
        weeklyCalorieGoalKcal: Long,
        githubOwner: String,
        githubRepo: String,
        releaseChannel: String,
        selectedCategoriesCsv: String,
        customCategoriesCsv: String,
        isExisting: Boolean
    ): Result<Unit>
    suspend fun addWorkout(workout: WorkoutSession): Result<Unit>
    suspend fun updateWorkoutNotes(workoutId: String, notes: String): Result<Unit>
    suspend fun deleteWorkout(workoutId: String): Result<Unit>
}

/**
 * Fallback on-device repository used ONLY when an APK is built without google-services.json
 * (e.g. a GitHub Actions build where GOOGLE_SERVICES_JSON_BASE64 was not configured).
 * Keeps GPS tracking, saved map routes, step history, and settings working without crashing.
 */
class LocalOfflineAstraFitRepository(context: Context) : WorkoutDataRepository {

    override val isCloudBacked: Boolean = false

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val workoutsFlow = MutableStateFlow(loadWorkouts())
    private val profileFlow = MutableStateFlow(loadProfile())

    override fun observeWorkouts(userId: String): Flow<List<WorkoutSession>> = workoutsFlow.asStateFlow()

    override fun observeUserProfile(userId: String): Flow<UserProfile?> = profileFlow.asStateFlow()

    override suspend fun saveUserProfile(
        displayName: String,
        weeklyDistanceGoalKm: Double,
        weeklyCalorieGoalKcal: Long,
        githubOwner: String,
        githubRepo: String,
        releaseChannel: String,
        selectedCategoriesCsv: String,
        customCategoriesCsv: String,
        isExisting: Boolean
    ): Result<Unit> {
        return runCatching {
            val now = Timestamp(Date())
            val updated = UserProfile(
                userId = LOCAL_USER_ID,
                displayName = displayName.trim().ifBlank { "AstraFit Athlete" }.take(80),
                weeklyDistanceGoalKm = weeklyDistanceGoalKm.coerceIn(0.0, 1000.0),
                weeklyCalorieGoalKcal = weeklyCalorieGoalKcal.coerceIn(0L, 100000L),
                githubOwner = githubOwner.trim().ifBlank { "MEYYYNASH" }.take(100),
                githubRepo = githubRepo.trim().ifBlank { "AstraFit" }.take(100),
                releaseChannel = if (releaseChannel == "Beta") "Beta" else "Stable",
                selectedCategoriesCsv = selectedCategoriesCsv.take(2000),
                customCategoriesCsv = customCategoriesCsv.take(2000),
                createdAt = profileFlow.value?.createdAt ?: now,
                updatedAt = now
            )
            persistProfile(updated)
            profileFlow.value = updated
        }
    }

    override suspend fun addWorkout(workout: WorkoutSession): Result<Unit> {
        return runCatching {
            val now = Timestamp(Date())
            val saved = workout.copy(
                id = workout.id.ifBlank { "local_${UUID.randomUUID()}" },
                userId = LOCAL_USER_ID,
                activityType = workout.activityType.trim().ifBlank { "Running" }.take(60),
                title = workout.title.trim().ifBlank { "${workout.activityType} Session" }.take(120),
                distanceKm = workout.distanceKm.coerceIn(0.0, 2000.0),
                durationMinutes = workout.durationMinutes.coerceIn(0L, 10080L),
                caloriesKcal = workout.caloriesKcal.coerceIn(0L, 50000L),
                stepsCount = workout.stepsCount.coerceIn(0L, 500000L),
                paceMinPerKm = workout.paceMinPerKm.take(40),
                routeSummary = workout.routeSummary.take(8000),
                gymSetsSummary = workout.gymSetsSummary.take(4000),
                notes = workout.notes.take(2000),
                createdAt = workout.createdAt ?: now,
                updatedAt = now
            )
            val next = listOf(saved) + workoutsFlow.value
            persistWorkouts(next)
            workoutsFlow.value = next
        }
    }

    override suspend fun updateWorkoutNotes(workoutId: String, notes: String): Result<Unit> {
        return runCatching {
            val next = workoutsFlow.value.map {
                if (it.id == workoutId) it.copy(notes = notes.take(2000), updatedAt = Timestamp(Date())) else it
            }
            persistWorkouts(next)
            workoutsFlow.value = next
        }
    }

    override suspend fun deleteWorkout(workoutId: String): Result<Unit> {
        return runCatching {
            val next = workoutsFlow.value.filterNot { it.id == workoutId }
            persistWorkouts(next)
            workoutsFlow.value = next
        }
    }

    private fun loadWorkouts(): List<WorkoutSession> {
        val raw = prefs.getString(KEY_WORKOUTS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val obj = arr.getJSONObject(i)
                val createdSec = obj.optLong("createdAtSec", 0L)
                val createdTs = if (createdSec > 0L) Timestamp(createdSec, 0) else null
                WorkoutSession(
                    id = obj.optString("id"),
                    userId = obj.optString("userId", LOCAL_USER_ID),
                    activityType = obj.optString("activityType", "Running"),
                    title = obj.optString("title", "Workout Session"),
                    distanceKm = obj.optDouble("distanceKm", 0.0),
                    durationMinutes = obj.optLong("durationMinutes", 0L),
                    caloriesKcal = obj.optLong("caloriesKcal", 0L),
                    stepsCount = obj.optLong("stepsCount", 0L),
                    paceMinPerKm = obj.optString("paceMinPerKm", "--:-- /km"),
                    routeSummary = obj.optString("routeSummary", ""),
                    gymSetsSummary = obj.optString("gymSetsSummary", ""),
                    notes = obj.optString("notes", ""),
                    createdAt = createdTs,
                    updatedAt = createdTs
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun persistWorkouts(items: List<WorkoutSession>) {
        val arr = JSONArray()
        items.forEach { w ->
            arr.put(
                JSONObject().apply {
                    put("id", w.id)
                    put("userId", w.userId)
                    put("activityType", w.activityType)
                    put("title", w.title)
                    put("distanceKm", w.distanceKm)
                    put("durationMinutes", w.durationMinutes)
                    put("caloriesKcal", w.caloriesKcal)
                    put("stepsCount", w.stepsCount)
                    put("paceMinPerKm", w.paceMinPerKm)
                    put("routeSummary", w.routeSummary)
                    put("gymSetsSummary", w.gymSetsSummary)
                    put("notes", w.notes)
                    put("createdAtSec", w.createdAt?.seconds ?: (System.currentTimeMillis() / 1000L))
                }
            )
        }
        prefs.edit().putString(KEY_WORKOUTS, arr.toString()).apply()
    }

    private fun loadProfile(): UserProfile? {
        val raw = prefs.getString(KEY_PROFILE, null) ?: return null
        return runCatching {
            val obj = JSONObject(raw)
            UserProfile(
                userId = obj.optString("userId", LOCAL_USER_ID),
                displayName = obj.optString("displayName", "AstraFit Athlete"),
                weeklyDistanceGoalKm = obj.optDouble("weeklyDistanceGoalKm", 25.0),
                weeklyCalorieGoalKcal = obj.optLong("weeklyCalorieGoalKcal", 2000L),
                githubOwner = obj.optString("githubOwner", "MEYYYNASH"),
                githubRepo = obj.optString("githubRepo", "AstraFit"),
                releaseChannel = obj.optString("releaseChannel", "Stable"),
                selectedCategoriesCsv = obj.optString("selectedCategoriesCsv", ""),
                customCategoriesCsv = obj.optString("customCategoriesCsv", "")
            )
        }.getOrNull()
    }

    private fun persistProfile(profile: UserProfile) {
        val obj = JSONObject().apply {
            put("userId", profile.userId)
            put("displayName", profile.displayName)
            put("weeklyDistanceGoalKm", profile.weeklyDistanceGoalKm)
            put("weeklyCalorieGoalKcal", profile.weeklyCalorieGoalKcal)
            put("githubOwner", profile.githubOwner)
            put("githubRepo", profile.githubRepo)
            put("releaseChannel", profile.releaseChannel)
            put("selectedCategoriesCsv", profile.selectedCategoriesCsv)
            put("customCategoriesCsv", profile.customCategoriesCsv)
        }
        prefs.edit().putString(KEY_PROFILE, obj.toString()).apply()
    }

    companion object {
        const val LOCAL_USER_ID = "local_device_athlete"
        private const val PREFS_NAME = "astrafit_local_offline_store"
        private const val KEY_WORKOUTS = "workouts_json"
        private const val KEY_PROFILE = "profile_json"
    }
}
