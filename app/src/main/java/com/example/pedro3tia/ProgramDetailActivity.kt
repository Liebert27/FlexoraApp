package com.example.pedro3tia

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.pedro3tia.Workout.WorkoutSessionActivity
import com.example.pedro3tia.databinding.ActivityProgramDetailBinding

class ProgramDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityProgramDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityProgramDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Kembali ke halaman Program
        binding.btnBack.setOnClickListener {
            finish()
        }

        // Tombol Mulai Latihan -> buka sesi latihan dari gerakan pertama
        binding.btnMulaiLatihan.setOnClickListener {
            startWorkoutAt(0)
        }

        // Klik kartu gerakan tertentu untuk langsung mulai dari gerakan tersebut
        binding.cardPushup.setOnClickListener { startWorkoutAt(0) }
        binding.cardSquat.setOnClickListener { startWorkoutAt(1) }
        binding.cardPlank.setOnClickListener { startWorkoutAt(2) }
        binding.cardSitup.setOnClickListener { startWorkoutAt(3) }
        binding.cardJumpingJack.setOnClickListener { startWorkoutAt(4) }
    }

    private fun startWorkoutAt(startIndex: Int) {
        val intent = Intent(this, WorkoutSessionActivity::class.java).apply {
            putExtra(WorkoutSessionActivity.EXTRA_START_INDEX, startIndex)
        }
        startActivity(intent)
    }
}