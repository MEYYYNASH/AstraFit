package com.meyastra.astrafit.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        WorkoutEntity::class,
        LocationPointEntity::class,
        SpeedZoneEntity::class,
        FavoriteMusicTrackEntity::class,
        GymRoutineTemplateEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AstraFitRoomDatabase : RoomDatabase() {

    abstract fun workoutTelemetryDao(): WorkoutTelemetryDao

    companion object {
        @Volatile
        private var INSTANCE: AstraFitRoomDatabase? = null

        fun getInstance(context: Context): AstraFitRoomDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AstraFitRoomDatabase::class.java,
                    "astrafit_telemetry.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
