package com.example.pedro3tia.Workout

import android.content.Intent
import android.os.Bundle
import android.view.animation.OvershootInterpolator
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.pedro3tia.Data.AppDatabase
import com.example.pedro3tia.Data.Entity.WorkoutReportEntity
import com.example.pedro3tia.MainActivity
import com.example.pedro3tia.databinding.ActivityWorkoutCompletedBinding
import kotlinx.coroutines.launch

class WorkoutCompletedActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWorkoutCompletedBinding
    private var savedReportId: Int = -1

    companion object {
        const val EXTRA_PROGRAM_NAME = "extra_program_name"
        const val EXTRA_CATEGORY = "extra_category"
        const val EXTRA_COMPLETED_COUNT = "extra_completed_count"
        const val EXTRA_TOTAL_COUNT = "extra_total_count"
        const val EXTRA_DURATION_SECONDS = "extra_duration_seconds"
        const val EXTRA_CALORIES = "extra_calories"
        const val EXTRA_EXERCISE_SUMMARY = "extra_exercise_summary"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityWorkoutCompletedBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val programName = intent.getStringExtra(EXTRA_PROGRAM_NAME)
            ?: CalisthenicsWorkoutData.PROGRAM_NAME
        val category = intent.getStringExtra(EXTRA_CATEGORY)
            ?: CalisthenicsWorkoutData.PROGRAM_CATEGORY
        val completedCount = intent.getIntExtra(EXTRA_COMPLETED_COUNT, 5)
        val totalCount = intent.getIntExtra(EXTRA_TOTAL_COUNT, 5)
        val durationSeconds = intent.getIntExtra(EXTRA_DURATION_SECONDS, 60)
        val calories = intent.getIntExtra(EXTRA_CALORIES, 150)
        val exerciseSummary = intent.getStringExtra(EXTRA_EXERCISE_SUMMARY).orEmpty()

        // Tampilkan ringkasan statistik
        binding.tvCompletedProgram.text = "$category • $programName"
        binding.tvStatWorkouts.text = "$completedCount/$totalCount"
        binding.tvStatCalories.text = calories.toString()

        if (durationSeconds >= 60) {
            val minutes = (durationSeconds + 30) / 60
            binding.tvStatDuration.text = minutes.toString()
            binding.tvStatDurationUnit.text = "menit"
        } else {
            binding.tvStatDuration.text = durationSeconds.toString()
            binding.tvStatDurationUnit.text = "detik"
        }

        // Animasi piala masuk
        binding.imgTrophy.scaleX = 0.5f
        binding.imgTrophy.scaleY = 0.5f
        binding.imgTrophy.alpha = 0f
        binding.imgTrophy.animate()
            .scaleX(1f)
            .scaleY(1f)
            .alpha(1f)
            .setDuration(600L)
            .setInterpolator(OvershootInterpolator(1.4f))
            .start()

        // Simpan hasil sesi ke Room Database (sekali saja saat pertama kali dibuat)
        if (savedInstanceState == null) {
            saveReportToDatabase(
                programName = programName,
                category = category,
                completedCount = completedCount,
                totalCount = totalCount,
                durationSeconds = durationSeconds,
                calories = calories,
                exerciseSummary = exerciseSummary
            )
        } else {
            savedReportId = savedInstanceState.getInt("saved_report_id", -1)
        }

        // Ke Beranda
        binding.btnGoHome.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            startActivity(intent)
            finish()
        }

        // Lihat Laporan
        binding.btnViewReport.setOnClickListener {
            val intent = Intent(this, WorkoutReportActivity::class.java).apply {
                putExtra(WorkoutReportActivity.EXTRA_HIGHLIGHT_REPORT_ID, savedReportId)
            }
            startActivity(intent)
            finish()
        }
    }

    private fun saveReportToDatabase(
        programName: String,
        category: String,
        completedCount: Int,
        totalCount: Int,
        durationSeconds: Int,
        calories: Int,
        exerciseSummary: String
    ) {
        lifecycleScope.launch {
            val db = AppDatabase.getInstance(this@WorkoutCompletedActivity)
            val entity = WorkoutReportEntity(
                programName = programName,
                category = category,
                completedExercises = completedCount,
                totalExercises = totalCount,
                durationSeconds = durationSeconds,
                calories = calories,
                exerciseSummary = exerciseSummary
            )
            savedReportId = db.workoutReportDao().insert(entity).toInt()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("saved_report_id", savedReportId)
    }
}
