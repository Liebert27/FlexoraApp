package com.example.pedro3tia.Home

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ListView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.example.pedro3tia.Komunitas.KomunitasActivity
import com.example.pedro3tia.PilatesDetailActivity
import com.example.pedro3tia.ProgramDetailActivity
import com.example.pedro3tia.Pustaka.PustakaGerakanActivity
import com.example.pedro3tia.Store.StoreActivity
import com.example.pedro3tia.Workout.CalisthenicsWorkoutData
import com.example.pedro3tia.Workout.PilatesWorkoutData
import com.example.pedro3tia.Workout.WorkoutSessionActivity
import com.example.pedro3tia.databinding.FragmentHomeBinding

class HomeFragment : Fragment() {
    private lateinit var binding: FragmentHomeBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // ikon dari URL internet
        fun loadIcon(target: ImageView, url: String) {
            Glide.with(this).load(url).into(target)
        }

        // Banner utama -> Pustaka Gerakan
        binding.btnMulaiLatihan.setOnClickListener {
            startActivity(Intent(requireContext(), PustakaGerakanActivity::class.java))
        }

        // Kolom Search -> dialog pencarian cepat program & gerakan
        binding.cardSearch.setOnClickListener {
            showQuickSearchDialog()
        }

        // Pilih Fokus Latihan
        binding.cardFocusStrength.setOnClickListener {
            startActivity(Intent(requireContext(), ProgramDetailActivity::class.java))
        }
        binding.cardFocusFlex.setOnClickListener {
            startActivity(Intent(requireContext(), PilatesDetailActivity::class.java))
        }
        binding.cardFocusCore.setOnClickListener {
            val intent = Intent(requireContext(), WorkoutSessionActivity::class.java).apply {
                putExtra(WorkoutSessionActivity.EXTRA_START_INDEX, 2) // Plank
            }
            startActivity(intent)
        }

        // Program Pilihan
        binding.cardProgramCalisthenics.setOnClickListener {
            startActivity(Intent(requireContext(), ProgramDetailActivity::class.java))
        }
        binding.cardProgramPilates.setOnClickListener {
            startActivity(Intent(requireContext(), PilatesDetailActivity::class.java))
        }

        // Latihan Hari Ini (Push-up) -> langsung mulai sesi
        binding.btnMulai.setOnClickListener {
            val intent = Intent(requireContext(), WorkoutSessionActivity::class.java).apply {
                putExtra(WorkoutSessionActivity.EXTRA_START_INDEX, 0) // Push-up
            }
            startActivity(intent)
        }

        // Flexora Store
        binding.cardFlexoraStore.setOnClickListener {
            startActivity(Intent(requireContext(), StoreActivity::class.java))
        }

        // Komunitas Flexora (Supabase REST API)
        binding.cardKomunitasFlexora.setOnClickListener {
            startActivity(Intent(requireContext(), KomunitasActivity::class.java))
        }

        loadIcon(binding.imgSearch,
            "https://img.icons8.com/ios/100/9AA5AE/search--v1.png")
        loadIcon(binding.imgFocusStrength,
            "https://img.icons8.com/ios/100/B7F34A/dumbbell.png")
        loadIcon(binding.imgFocusFlex,
            "https://img.icons8.com/ios/100/B7F34A/stretching.png")
        loadIcon(binding.imgFocusCore,
            "https://img.icons8.com/ios/100/B7F34A/balance.png")
    }

    private fun showQuickSearchDialog() {
        val ctx = requireContext()

        // Daftar item yang bisa dicari (label -> aksi saat dipilih)
        val allItems = mutableListOf<Pair<String, () -> Unit>>()
        allItems.add("Program: Bodyweight Foundations (Calisthenics)" to {
            startActivity(Intent(ctx, ProgramDetailActivity::class.java))
        })
        allItems.add("Program: Flexibility & Mobility (Pilates)" to {
            startActivity(Intent(ctx, PilatesDetailActivity::class.java))
        })

        CalisthenicsWorkoutData.getExercises().forEachIndexed { idx, ex ->
            allItems.add("Calisthenics: ${ex.name} (${ex.setsInfo})" to {
                val intent = Intent(ctx, WorkoutSessionActivity::class.java).apply {
                    putExtra(WorkoutSessionActivity.EXTRA_START_INDEX, idx)
                }
                startActivity(intent)
            })
        }

        PilatesWorkoutData.getExercises().forEachIndexed { idx, ex ->
            allItems.add("Pilates: ${ex.name} (${ex.setsInfo})" to {
                val intent = Intent(ctx, WorkoutSessionActivity::class.java).apply {
                    putExtra(WorkoutSessionActivity.EXTRA_START_INDEX, idx)
                    putExtra(WorkoutSessionActivity.EXTRA_PROGRAM, WorkoutSessionActivity.PROGRAM_PILATES)
                }
                startActivity(intent)
            })
        }

        val filtered = allItems.toMutableList()
        val adapter = ArrayAdapter(
            ctx,
            android.R.layout.simple_list_item_1,
            filtered.map { it.first }.toMutableList()
        )

        val paddingPx = (16 * resources.displayMetrics.density).toInt()
        val container = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(paddingPx, paddingPx / 2, paddingPx, 0)
        }

        val etSearch = EditText(ctx).apply {
            hint = "Ketik nama program atau gerakan..."
            isSingleLine = true
        }
        val listView = ListView(ctx).apply {
            this.adapter = adapter
        }

        container.addView(etSearch)
        container.addView(listView)

        val dialog = AlertDialog.Builder(ctx)
            .setTitle("Cari Program & Gerakan")
            .setView(container)
            .setNegativeButton("Tutup", null)
            .create()

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s.toString().trim().lowercase()
                filtered.clear()
                filtered.addAll(
                    if (query.isEmpty()) allItems
                    else allItems.filter { it.first.lowercase().contains(query) }
                )
                adapter.clear()
                adapter.addAll(filtered.map { it.first })
                adapter.notifyDataSetChanged()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        listView.setOnItemClickListener { _, _, position, _ ->
            dialog.dismiss()
            filtered.getOrNull(position)?.second?.invoke()
        }

        dialog.show()
    }
}