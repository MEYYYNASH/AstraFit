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

    // --- Favorite Workout Music / Power Songs ---
    @Query("SELECT * FROM favorite_music_tracks ORDER BY createdAt DESC")
    fun observeFavoriteTracks(): Flow<List<FavoriteMusicTrackEntity>>

    @Query("SELECT COUNT(*) FROM favorite_music_tracks")
    suspend fun countFavoriteTracks(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavoriteTrack(track: FavoriteMusicTrackEntity): Long

    @Query("DELETE FROM favorite_music_tracks WHERE id = :trackId")
    suspend fun deleteFavoriteTrackById(trackId: Long)

    // --- Preset & Custom Gym Routine Templates ---
    @Query(
        "SELECT * FROM gym_routine_templates " +
            "ORDER BY isStarterPreset ASC, lastUsedAt DESC, createdAt DESC"
    )
    fun observeGymTemplates(): Flow<List<GymRoutineTemplateEntity>>

    @Query("SELECT COUNT(*) FROM gym_routine_templates")
    suspend fun countGymTemplates(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGymTemplate(template: GymRoutineTemplateEntity): Long

    @Query("UPDATE gym_routine_templates SET lastUsedAt = :usedAt WHERE id = :templateId")
    suspend fun markGymTemplateUsed(templateId: Long, usedAt: Long)

    @Query("DELETE FROM gym_routine_templates WHERE id = :templateId")
    suspend fun deleteGymTemplateById(templateId: Long)
}
