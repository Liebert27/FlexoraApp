package com.example.pedro3tia.Profile

import android.app.TimePickerDialog
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SimpleAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.example.pedro3tia.databinding.FragmentProfileBinding
import java.util.Locale

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val dataListWithDesc = mutableListOf<MutableMap<String, String>>()
    private lateinit var adapter: SimpleAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val sharedPref = requireActivity().getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        val username = sharedPref.getString("username", "")
        binding.txtUsername.text = "Halo, $username"

        val savedTarget = sharedPref.getString("target_latihan", "3 kali dalam seminggu")
            ?: "3 kali dalam seminggu"
        val savedReminder = sharedPref.getString("pengingat_jam", "07:00") ?: "07:00"
        val savedLevel = sharedPref.getString("tingkat_kesulitan", "Pemula") ?: "Pemula"

        dataListWithDesc.clear()
        dataListWithDesc.addAll(
            listOf(
                mutableMapOf("title" to "Tentang Aplikasi", "desc" to "Home Workout Assistant, olahraga di rumah tanpa alat khusus"),
                mutableMapOf("title" to "Target Latihan", "desc" to savedTarget),
                mutableMapOf("title" to "Pengingat Latihan", "desc" to "Setiap hari pukul $savedReminder"),
                mutableMapOf("title" to "Tingkat Kesulitan", "desc" to savedLevel),
                mutableMapOf("title" to "Bantuan", "desc" to "Pertanyaan yang sering diajukan"),
                mutableMapOf("title" to "Versi Aplikasi", "desc" to "1.0")
            )
        )

        adapter = SimpleAdapter(
            requireContext(),
            dataListWithDesc,
            android.R.layout.simple_list_item_2,
            arrayOf("title", "desc"),
            intArrayOf(android.R.id.text1, android.R.id.text2)
        )
        binding.listViewItems.adapter = adapter
        binding.listViewItems.setOnItemClickListener { _, _, position, _ ->
            when (position) {
                0 -> showInfoDialog(
                    "Tentang Flexora",
                    "Flexora adalah aplikasi panduan home workout yang menggabungkan latihan kekuatan (Calisthenics) dan fleksibilitas (Pilates) tanpa memerlukan alat khusus.\n\nDikembangkan oleh Kelompok 6 (3 TI A) — Pedro Al Buchori & Armida Resti Ayu."
                )
                1 -> showTargetDialog(sharedPref)
                2 -> showReminderDialog(sharedPref)
                3 -> showLevelDialog(sharedPref)
                4 -> showInfoDialog(
                    "Bantuan & FAQ",
                    "1. Bagaimana cara memulai latihan?\nBuka menu Program, pilih Calisthenics atau Pilates, lalu tekan tombol Mulai Latihan.\n\n" +
                        "2. Di mana riwayat latihan tersimpan?\nSetiap sesi selesai otomatis tersimpan di menu Progres → tombol Laporan.\n\n" +
                        "3. Bagaimana cara belanja alat latihan?\nBuka menu Flexora Store dari tombol Store di pojok kanan atas atau kartu di Beranda."
                )
                5 -> showInfoDialog(
                    "Versi Aplikasi",
                    "Flexora v1.0\nProject UAS Pemrograman Mobile\nPoliteknik Caltex Riau"
                )
            }
        }
    }

    private fun showInfoDialog(title: String, message: String) {
        AlertDialog.Builder(requireContext())
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("Tutup", null)
            .show()
    }

    private fun showTargetDialog(sharedPref: android.content.SharedPreferences) {
        val options = arrayOf(
            "2 kali dalam seminggu",
            "3 kali dalam seminggu",
            "5 kali dalam seminggu",
            "Setiap hari"
        )
        val current = sharedPref.getString("target_latihan", options[1])
        val checked = options.indexOf(current).coerceAtLeast(0)

        AlertDialog.Builder(requireContext())
            .setTitle("Pilih Target Latihan")
            .setSingleChoiceItems(options, checked) { dialog, which ->
                val selected = options[which]
                sharedPref.edit().putString("target_latihan", selected).apply()
                dataListWithDesc[1]["desc"] = selected
                adapter.notifyDataSetChanged()
                Toast.makeText(requireContext(), "Target diubah: $selected", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showReminderDialog(sharedPref: android.content.SharedPreferences) {
        val current = sharedPref.getString("pengingat_jam", "07:00") ?: "07:00"
        val parts = current.split(":")
        val hour = parts.getOrNull(0)?.toIntOrNull() ?: 7
        val minute = parts.getOrNull(1)?.toIntOrNull() ?: 0

        TimePickerDialog(
            requireContext(),
            { _, selectedHour, selectedMinute ->
                val formatted = String.format(Locale.getDefault(), "%02d:%02d", selectedHour, selectedMinute)
                sharedPref.edit().putString("pengingat_jam", formatted).apply()
                dataListWithDesc[2]["desc"] = "Setiap hari pukul $formatted"
                adapter.notifyDataSetChanged()
                Toast.makeText(requireContext(), "Pengingat diatur pukul $formatted", Toast.LENGTH_SHORT).show()
            },
            hour,
            minute,
            true
        ).show()
    }

    private fun showLevelDialog(sharedPref: android.content.SharedPreferences) {
        val options = arrayOf("Pemula", "Menengah", "Lanjutan")
        val current = sharedPref.getString("tingkat_kesulitan", options[0])
        val checked = options.indexOf(current).coerceAtLeast(0)

        AlertDialog.Builder(requireContext())
            .setTitle("Pilih Tingkat Kesulitan")
            .setSingleChoiceItems(options, checked) { dialog, which ->
                val selected = options[which]
                sharedPref.edit().putString("tingkat_kesulitan", selected).apply()
                dataListWithDesc[3]["desc"] = selected
                adapter.notifyDataSetChanged()
                Toast.makeText(requireContext(), "Tingkat kesulitan: $selected", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}