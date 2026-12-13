package com.example.pedro3tia.Data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.pedro3tia.Data.Dao.CatatanDao
import com.example.pedro3tia.Data.Dao.WorkoutReportDao
import com.example.pedro3tia.Data.Entity.CatatanEntity
import com.example.pedro3tia.Data.Entity.WorkoutReportEntity

@Database(
    entities = [CatatanEntity::class, WorkoutReportEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun catatanDao(): CatatanDao
    abstract fun workoutReportDao(): WorkoutReportDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "flexora_database"
                ).fallbackToDestructiveMigration(true)
                    .build().also { INSTANCE = it }
            }
    }
}
