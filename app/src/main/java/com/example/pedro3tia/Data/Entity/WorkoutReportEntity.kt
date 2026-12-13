package com.example.pedro3tia.Data.Entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workout_report")
data class WorkoutReportEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val programName: String,
    val category: String,
    val completedExercises: Int,
    val totalExercises: Int,
    val durationSeconds: Int,
    val calories: Int,
    val exerciseSummary: String, // format: "Push-up:1|Bodyweight Squat:1|Plank:0"
    val completedAt: Long = System.currentTimeMillis()
)
