package com.meyastra.astrafit.data

import android.content.Context
import android.util.Log
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import com.meyastra.astrafit.data.models.UserProfile
import com.meyastra.astrafit.data.models.WorkoutSession
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write"),
}

fun handleFirestoreError(
    exception: Throwable,
    operationType: OperationType,
    path: String?
): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

    val auth = FirebaseAuth.getInstance()
    val currentUser = auth.currentUser

    val providerInfoList = currentUser?.providerData?.map { provider ->
        JSONObject().apply {
            put("providerId", provider.providerId)
            put("email", provider.email)
        }
    } ?: emptyList()

    val authInfoJson = JSONObject().apply {
        put("userId", currentUser?.uid)
        put("email", currentUser?.email)
        put("emailVerified", currentUser?.isEmailVerified)
        put("tenantId", currentUser?.tenantId)
        put("providerInfo", JSONArray(providerInfoList))
    }

    val errorInfoJson = JSONObject().apply {
        put("error", rootError.message ?: rootError.toString())
        put("operationType", operationType.value)
        put("path", path)
        put("authInfo", authInfoJson)
    }

    val jsonString = errorInfoJson.toString()
    Log.e("FirestoreError", "Firestore Error: $jsonString")
    return jsonString
}

class AstraFitRepository(private val db: FirebaseFirestore) : WorkoutDataRepository {

    override val isCloudBacked: Boolean = true

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth: FirebaseAuth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    override fun observeWorkouts(userId: String): Flow<List<WorkoutSession>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "users/$uid/workouts"
        emitAll(
            db.collection("users").document(uid).collection("workouts")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        WorkoutSession::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    override fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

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
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val safeName = displayName.trim().ifBlank { "AstraFit Athlete" }.take(80)
            val safeDist = weeklyDistanceGoalKm.coerceIn(0.0, 1000.0)
            val safeCal = weeklyCalorieGoalKcal.coerceIn(0L, 100000L)
            val safeOwner = githubOwner.trim().ifBlank { "MEYYYNASH" }.take(100)
            val safeRepo = githubRepo.trim().ifBlank { "AstraFit" }.take(100)
            val safeChannel = if (releaseChannel == "Beta") "Beta" else "Stable"
            val safeSelectedCsv = selectedCategoriesCsv.take(2000)
            val safeCustomCsv = customCategoriesCsv.take(2000)

            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            if (isExisting) {
                docRef.update(
                    mapOf(
                        "displayName" to safeName,
                        "weeklyDistanceGoalKm" to safeDist,
                        "weeklyCalorieGoalKcal" to safeCal,
                        "githubOwner" to safeOwner,
                        "githubRepo" to safeRepo,
                        "releaseChannel" to safeChannel,
                        "selectedCategoriesCsv" to safeSelectedCsv,
                        "customCategoriesCsv" to safeCustomCsv,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to safeName,
                        "weeklyDistanceGoalKm" to safeDist,
                        "weeklyCalorieGoalKcal" to safeCal,
                        "githubOwner" to safeOwner,
                        "githubRepo" to safeRepo,
                        "releaseChannel" to safeChannel,
                        "selectedCategoriesCsv" to safeSelectedCsv,
                        "customCategoriesCsv" to safeCustomCsv,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(
                e,
                if (isExisting) OperationType.UPDATE else OperationType.CREATE,
                docPath
            )
            Result.failure(e)
        }
    }

    override suspend fun addWorkout(workout: WorkoutSession): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/workouts"
        return try {
            val uid = requireUserId()
            val safeType = workout.activityType.trim().ifBlank { "Running" }.take(60)
            val safeTitle = workout.title.trim().ifBlank { "$safeType Session" }.take(120)
            val safeDistance = workout.distanceKm.coerceIn(0.0, 2000.0)
            val safeDuration = workout.durationMinutes.coerceIn(0L, 10080L)
            val safeCalories = workout.caloriesKcal.coerceIn(0L, 50000L)
            val safeSteps = workout.stepsCount.coerceIn(0L, 500000L)
            val safePace = workout.paceMinPerKm.take(40)
            val safeRoute = workout.routeSummary.take(8000)
            val safeGym = workout.gymSetsSummary.take(4000)
            val safeNotes = workout.notes.take(2000)

            val docRef = db.collection("users").document(uid).collection("workouts").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "activityType" to safeType,
                "title" to safeTitle,
                "distanceKm" to safeDistance,
                "durationMinutes" to safeDuration,
                "caloriesKcal" to safeCalories,
                "stepsCount" to safeSteps,
                "paceMinPerKm" to safePace,
                "routeSummary" to safeRoute,
                "gymSetsSummary" to safeGym,
                "notes" to safeNotes,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun updateWorkoutNotes(workoutId: String, notes: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/workouts/$workoutId"
        return try {
            val uid = requireUserId()
            require(workoutId.isNotBlank()) { "Workout ID must not be blank" }
            val docRef = db.collection("users").document(uid).collection("workouts").document(workoutId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "notes" to notes.take(2000),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun deleteWorkout(workoutId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/workouts/$workoutId"
        return try {
            val uid = requireUserId()
            require(workoutId.isNotBlank()) { "Workout ID must not be blank" }
            val docRef = db.collection("users").document(uid).collection("workouts").document(workoutId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
