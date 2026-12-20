package com.example.pedro3tia.Program

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.example.pedro3tia.PilatesDetailActivity
import com.example.pedro3tia.ProgramDetailActivity
import com.example.pedro3tia.R
import com.example.pedro3tia.Workout.WorkoutSessionActivity
import com.example.pedro3tia.databinding.FragmentProgramBinding

class ProgramFragment : Fragment() {
    private lateinit var binding: FragmentProgramBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentProgramBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // ikon pencarian dari URL internet
        Glide.with(this)
            .load("https://img.icons8.com/ios/100/9AA5AE/search--v1.png")
            .into(binding.imgSearch)

        // ChipGroup: filter program yang ditampilkan
        binding.chipGroupFilter.setOnCheckedStateChangeListener { _, _ ->
            applyFilters()
        }

        // Pencarian real-time program & area tubuh
        binding.etSearchProgram.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                applyFilters()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // Intent: ProgramFragment -> ProgramDetailActivity
        binding.cardCalisthenics.setOnClickListener {
            startActivity(Intent(requireContext(), ProgramDetailActivity::class.java))
        }

        // Intent: ProgramFragment -> PilatesDetailActivity
        binding.cardPilates.setOnClickListener {
            startActivity(Intent(requireContext(), PilatesDetailActivity::class.java))
        }

        // 6 Kartu Fokus Area Tubuh
        binding.cardDada.setOnClickListener {
            showFocusDialog(
                title = "Fokus Dada — Push-up",
                message = "Target otot: Dada, Bahu, Trisep, Core\nRekomendasi: 3 set • 12 repetisi\n\nPosisikan tangan sedikit lebih lebar dari bahu, turunkan dada secara terkontrol, lalu dorong kembali ke atas.",
                workoutIndex = 0
            )
        }
        binding.cardBahu.setOnClickListener {
            showFocusDialog(
                title = "Fokus Bahu — Pike Push-up",
                message = "Target otot: Bahu Depan, Trisep, Punggung Atas\nRekomendasi: 3 set • 10 repetisi\n\nBentuk tubuh seperti huruf V terbalik dengan pinggul terangkat, lalu tekuk siku untuk menurunkan kepala perlahan ke arah lantai.",
                workoutIndex = null
            )
        }
        binding.cardLengan.setOnClickListener {
            showFocusDialog(
                title = "Fokus Lengan — Tricep Dips",
                message = "Target otot: Trisep, Bahu Depan\nRekomendasi: 3 set • 12 repetisi\n\nLetakkan telapak tangan di tepi kursi/bangku kokoh di belakang tubuh, turunkan pinggul perlahan hingga siku 90 derajat, lalu dorong naik.",
                workoutIndex = null
            )
        }
        binding.cardPunggung.setOnClickListener {
            showFocusDialog(
                title = "Fokus Punggung — Superman",
                message = "Target otot: Punggung Bawah, Glutes, Bahu\nRekomendasi: 3 set • 12 repetisi (tahan 2 detik)\n\nBerbaring telungkup dengan tangan lurus ke depan, lalu angkat lengan, dada, dan kaki bersamaan dari lantai.",
                workoutIndex = null
            )
        }
        binding.cardCore.setOnClickListener {
            showFocusDialog(
                title = "Fokus Core — Plank",
                message = "Target otot: Perut, Core, Punggung Bawah\nRekomendasi: 3 set • 40 detik\n\nTopang tubuh dengan lengan bawah dan ujung kaki, kencangkan perut agar punggung tetap lurus selama timer berjalan.",
                workoutIndex = 2
            )
        }
        binding.cardKaki.setOnClickListener {
            showFocusDialog(
                title = "Fokus Kaki — Bodyweight Squat",
                message = "Target otot: Paha Depan, Glutes, Hamstring\nRekomendasi: 3 set • 15 repetisi\n\nBuka kaki selebar bahu, dorong pinggul ke belakang seperti hendak duduk hingga paha sejajar lantai, lalu berdiri tegak.",
                workoutIndex = 1
            )
        }
    }

    private fun applyFilters() {
        val query = binding.etSearchProgram.text.toString().trim().lowercase()
        val checkedId = binding.chipGroupFilter.checkedChipId

        val showCalByChip = checkedId == R.id.chipSemua || checkedId == R.id.chipCalisthenics
        val showPilByChip = checkedId == R.id.chipSemua || checkedId == R.id.chipPilates

        val matchCal = query.isEmpty() ||
            "calisthenics bodyweight foundations pemula kekuatan".contains(query)
        val matchPil = query.isEmpty() ||
            "pilates flexibility mobility pemula fleksibilitas".contains(query)

        binding.cardCalisthenics.visibility =
            if (showCalByChip && matchCal) View.VISIBLE else View.GONE
        binding.cardPilates.visibility =
            if (showPilByChip && matchPil) View.VISIBLE else View.GONE

        // Filter 6 kartu fokus area tubuh berdasarkan kata kunci
        val focusCards = listOf(
            binding.cardDada to "dada push-up pushup",
            binding.cardBahu to "bahu pike push-up",
            binding.cardLengan to "lengan tricep dips",
            binding.cardPunggung to "punggung superman",
            binding.cardCore to "core plank perut",
            binding.cardKaki to "kaki squat"
        )
        focusCards.forEach { (card, keywords) ->
            card.visibility = if (query.isEmpty() || keywords.contains(query)) View.VISIBLE else View.GONE
        }
    }

    private fun showFocusDialog(title: String, message: String, workoutIndex: Int?) {
        val builder = AlertDialog.Builder(requireContext())
            .setTitle(title)
            .setMessage(message)
            .setNegativeButton("Tutup", null)

        if (workoutIndex != null) {
            builder.setPositiveButton("Mulai Gerakan") { _, _ ->
                val intent = Intent(requireContext(), WorkoutSessionActivity::class.java).apply {
                    putExtra(WorkoutSessionActivity.EXTRA_START_INDEX, workoutIndex)
                }
                startActivity(intent)
            }
        } else {
            builder.setPositiveButton("Buka Program") { _, _ ->
                startActivity(Intent(requireContext(), ProgramDetailActivity::class.java))
            }
        }
        builder.show()
    }
}