package com.example.pedro3tia.Pustaka

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import com.example.pedro3tia.R
import com.example.pedro3tia.Workout.CalisthenicsWorkoutData
import com.example.pedro3tia.Workout.PilatesWorkoutData
import com.example.pedro3tia.Workout.WorkoutSessionActivity
import com.example.pedro3tia.databinding.FragmentTabListBinding

class TabGerakanFragment : Fragment() {
    private var _binding: FragmentTabListBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTabListBinding.inflate(inflater, container, false)
        return binding.root
    }

    private val pustakaList = listOf(
        PustakaModel("Push-up", "Calisthenics • 3 set • 12 repetisi", R.drawable.pushup),
        PustakaModel("Bodyweight Squat", "Calisthenics • 3 set • 15 repetisi", R.drawable.bodyweight_squat),
        PustakaModel("Plank", "Calisthenics • 3 set • 40 detik", R.drawable.plank),
        PustakaModel("Sit-up", "Calisthenics • 3 set • 15 repetisi", R.drawable.situp),
        PustakaModel("Jumping Jack", "Calisthenics • 3 set • 30 detik", R.drawable.jumping_jack),
        PustakaModel("The Hundred", "Pilates • 2 set • 40 detik", R.drawable.pilates_hundred_1),
        PustakaModel("Roll Up", "Pilates • 2 set • 8 repetisi", R.drawable.pilates_roll_up_1),
        PustakaModel("Single Leg Circle", "Pilates • 2 set • 30 detik", R.drawable.pilates_leg_circle_1),
        PustakaModel("Shoulder Bridge", "Pilates • 2 set • 10 repetisi", R.drawable.pilates_bridge_1),
        PustakaModel("Swimming", "Pilates • 2 set • 30 detik", R.drawable.pilates_swimming_1)
    )

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val calisthenics = CalisthenicsWorkoutData.getExercises()
        val pilates = PilatesWorkoutData.getExercises()

        val pustakaAdapter = PustakaAdapter(pustakaList) { selectedItem ->
            val calIndex = calisthenics.indexOfFirst { it.name == selectedItem.judul }
            val pilIndex = pilates.indexOfFirst { it.name == selectedItem.judul }

            val isPilates = pilIndex >= 0
            val exercise = if (isPilates) pilates[pilIndex] else calisthenics.getOrNull(calIndex)
            val startIndex = if (isPilates) pilIndex else calIndex.coerceAtLeast(0)

            val detailMessage = if (exercise != null) {
                val langkah = exercise.steps.mapIndexed { i, step -> "${i + 1}. $step" }.joinToString("\n")
                "Target Otot: ${exercise.targetMuscles}\n" +
                    "Set/Durasi: ${exercise.setsInfo}\n\n" +
                    "Cara Melakukan:\n$langkah\n\n" +
                    "Tips Napas: ${exercise.breathingTip}"
            } else {
                selectedItem.keterangan
            }

            AlertDialog.Builder(requireContext())
                .setTitle(selectedItem.judul)
                .setMessage(detailMessage)
                .setNegativeButton("Tutup", null)
                .setPositiveButton("Mulai Gerakan") { _, _ ->
                    val intent = Intent(requireContext(), WorkoutSessionActivity::class.java).apply {
                        putExtra(WorkoutSessionActivity.EXTRA_START_INDEX, startIndex)
                        if (isPilates) {
                            putExtra(WorkoutSessionActivity.EXTRA_PROGRAM, WorkoutSessionActivity.PROGRAM_PILATES)
                        }
                    }
                    startActivity(intent)
                }
                .show()
        }
        binding.rvList.apply {
            // Mode Grid 2 kolom
            layoutManager = GridLayoutManager(requireContext(), 2)
            // Jika ingin mode Linear: LinearLayoutManager(requireContext())
            adapter = pustakaAdapter
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
