package com.example.pedro3tia.Data.Dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.example.pedro3tia.Data.Entity.WorkoutReportEntity

@Dao
interface WorkoutReportDao {
    @Query("SELECT * FROM workout_report ORDER BY completedAt DESC")
    suspend fun getAll(): List<WorkoutReportEntity>

    @Query("SELECT * FROM workout_report WHERE id = :id")
    suspend fun getById(id: Int): WorkoutReportEntity?

    @Insert
    suspend fun insert(report: WorkoutReportEntity): Long

    @Delete
    suspend fun delete(report: WorkoutReportEntity)
}
