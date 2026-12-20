package com.example.pedro3tia.Komunitas

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.pedro3tia.Data.Api.RetrofitClient
import com.example.pedro3tia.Data.Model.TipsLatihan
import com.example.pedro3tia.R
import com.example.pedro3tia.databinding.ActivityKomunitasBinding
import kotlinx.coroutines.launch

class KomunitasActivity : AppCompatActivity() {

    private lateinit var binding: ActivityKomunitasBinding
    private lateinit var adapter: KomunitasAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityKomunitasBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Toolbar dengan tombol kembali
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Komunitas Flexora"
        binding.toolbar.setNavigationIcon(R.drawable.ic_arrow_back)
        binding.toolbar.setNavigationOnClickListener { finish() }

        adapter = KomunitasAdapter(
            onEdit = { tips -> openForm(tips) },
            onDelete = { tips -> confirmDelete(tips) }
        )

        binding.rvKomunitas.layoutManager = LinearLayoutManager(this)
        binding.rvKomunitas.adapter = adapter

        binding.fabAddTips.setOnClickListener { openForm() }
    }

    override fun onResume() {
        super.onResume()
        loadTips()
    }

    private fun openForm(tips: TipsLatihan? = null) {
        val intent = Intent(this, KomunitasFormActivity::class.java)
        if (tips != null) {
            intent.putExtra("id", tips.id)
            intent.putExtra("judul", tips.judul)
            intent.putExtra("penulis", tips.penulis)
            intent.putExtra("isi", tips.isi)
        }
        startActivity(intent)
    }

    private fun loadTips() {
        if (!RetrofitClient.isConfigured()) {
            binding.progressBar.isVisible = false
            binding.tvEmpty.isVisible = true
            binding.tvEmpty.text = "Supabase belum dikonfigurasi.\nIsi BASE_URL dan API_KEY di RetrofitClient.kt terlebih dahulu."
            return
        }

        binding.progressBar.isVisible = true
        binding.tvEmpty.isVisible = false

        lifecycleScope.launch {
            try {
                val tipsList = RetrofitClient.service.getTips(RetrofitClient.API_KEY)
                binding.progressBar.isVisible = false
                adapter.updateTips(tipsList)
                binding.tvEmpty.isVisible = tipsList.isEmpty()
                if (tipsList.isEmpty()) {
                    binding.tvEmpty.text = "Belum ada tips di Komunitas Flexora.\nTekan tombol + untuk membagikan tips pertamamu!"
                }
            } catch (e: Exception) {
                binding.progressBar.isVisible = false
                binding.tvEmpty.isVisible = adapter.itemCount == 0
                if (adapter.itemCount == 0) {
                    binding.tvEmpty.text = "Gagal memuat data dari Supabase.\nPeriksa koneksi internet atau konfigurasi API."
                }
                Toast.makeText(
                    this@KomunitasActivity,
                    "Gagal memuat tips komunitas",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun confirmDelete(tips: TipsLatihan) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Tips")
            .setMessage("Yakin ingin menghapus tips \"${tips.judul}\"?")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ ->
                lifecycleScope.launch {
                    try {
                        val response = RetrofitClient.service.deleteTips(
                            RetrofitClient.API_KEY,
                            "eq.${tips.id}"
                        )
                        if (response.isSuccessful) {
                            Toast.makeText(
                                this@KomunitasActivity,
                                "Tips berhasil dihapus",
                                Toast.LENGTH_SHORT
                            ).show()
                            loadTips()
                        } else {
                            Toast.makeText(
                                this@KomunitasActivity,
                                "Gagal menghapus: ${response.code()}",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(
                            this@KomunitasActivity,
                            "Koneksi gagal",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
            .show()
    }
}
