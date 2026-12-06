package com.meyastra.astrafit.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutTelemetryDao {

    @Query("SELECT * FROM workouts ORDER BY startTime DESC")
    fun observeAllWorkouts(): Flow<List<WorkoutEntity>>

    @Query("SELECT * FROM workouts WHERE id = :workoutId LIMIT 1")
    suspend fun getWorkoutById(workoutId: Long): WorkoutEntity?

    @Query("SELECT * FROM location_points WHERE workoutId = :workoutId ORDER BY timestamp ASC")
    suspend fun getLocationPointsForWorkout(workoutId: Long): List<LocationPointEntity>

    @Query("SELECT * FROM speed_zones WHERE workoutId = :workoutId ORDER BY id ASC")
    suspend fun getSpeedZonesForWorkout(workoutId: Long): List<SpeedZoneEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkout(workout: WorkoutEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLocationPoints(points: List<LocationPointEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSpeedZones(zones: List<SpeedZoneEntity>)

    @Transaction
    suspend fun saveCompleteWorkout(
        workout: WorkoutEntity,
        points: List<LocationPointEntity>,
        zones: List<SpeedZoneEntity>
    ): Long {
        val insertedId = insertWorkout(workout)
        if (points.isNotEmpty()) {
            insertLocationPoints(points.map { it.copy(workoutId = insertedId) })
        }
        if (zones.isNotEmpty()) {
            insertSpeedZones(zones.map { it.copy(workoutId = insertedId) })
        }
        return insertedId
    }

    @Query("DELETE FROM workouts WHERE id = :workoutId")
    suspend fun deleteWorkoutById(workoutId: Long)
}
