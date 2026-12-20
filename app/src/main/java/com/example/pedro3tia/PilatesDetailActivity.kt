package com.example.pedro3tia

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.pedro3tia.Workout.PilatesAvatarView
import com.example.pedro3tia.Workout.PilatesMove
import com.example.pedro3tia.Workout.WorkoutSessionActivity
import com.example.pedro3tia.databinding.ActivityPilatesDetailBinding

class PilatesDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPilatesDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityPilatesDetailBinding.inflate(layoutInflater)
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

        // Tombol Mulai Latihan -> buka sesi pilates dari gerakan pertama
        binding.btnMulaiLatihan.setOnClickListener {
            startWorkoutAt(0)
        }

        // Avatar tiap gerakan: urutannya sama dengan PilatesWorkoutData
        val avatars = listOf(
            binding.avatarHundred to PilatesMove.HUNDRED,
            binding.avatarRollUp to PilatesMove.ROLL_UP,
            binding.avatarLegCircle to PilatesMove.LEG_CIRCLE,
            binding.avatarBridge to PilatesMove.SHOULDER_BRIDGE,
            binding.avatarSwimming to PilatesMove.SWIMMING
        )
        avatars.forEach { (avatar, move) ->
            avatar.setMove(move)
            // Klik avatar -> avatar bergerak sesuai gerakan pilates, klik lagi -> berhenti
            avatar.setOnClickListener { toggleAvatar(avatar) }
        }

        // Klik kartu gerakan untuk langsung mulai dari gerakan tersebut
        binding.cardHundred.setOnClickListener { startWorkoutAt(0) }
        binding.cardRollUp.setOnClickListener { startWorkoutAt(1) }
        binding.cardLegCircle.setOnClickListener { startWorkoutAt(2) }
        binding.cardBridge.setOnClickListener { startWorkoutAt(3) }
        binding.cardSwimming.setOnClickListener { startWorkoutAt(4) }
    }

    private fun toggleAvatar(avatar: PilatesAvatarView) {
        if (avatar.isPlaying) avatar.stop() else avatar.start()
    }

    private fun startWorkoutAt(startIndex: Int) {
        val intent = Intent(this, WorkoutSessionActivity::class.java).apply {
            putExtra(WorkoutSessionActivity.EXTRA_START_INDEX, startIndex)
            putExtra(WorkoutSessionActivity.EXTRA_PROGRAM, WorkoutSessionActivity.PROGRAM_PILATES)
        }
        startActivity(intent)
    }
}
