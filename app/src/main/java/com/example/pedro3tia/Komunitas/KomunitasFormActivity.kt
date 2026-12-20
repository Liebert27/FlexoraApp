package com.example.pedro3tia.Komunitas

import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.pedro3tia.Data.Api.RetrofitClient
import com.example.pedro3tia.R
import com.example.pedro3tia.databinding.ActivityKomunitasFormBinding
import kotlinx.coroutines.launch

class KomunitasFormActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val binding = ActivityKomunitasFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val isEdit = intent.hasExtra("id")
        val tipsId = intent.getLongExtra("id", 0L)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = if (isEdit) "Edit Tips Komunitas" else "Bagikan Tips Baru"
        binding.toolbar.setNavigationIcon(R.drawable.ic_arrow_back)
        binding.toolbar.setNavigationOnClickListener { finish() }

        binding.btnSaveTips.text = if (isEdit) "Update" else "Simpan"

        if (isEdit) {
            binding.etJudul.setText(intent.getStringExtra("judul"))
            binding.etPenulis.setText(intent.getStringExtra("penulis"))
            binding.etIsi.setText(intent.getStringExtra("isi"))
        } else {
            // Isi otomatis nama penulis dari username yang sedang login
            val username = getSharedPreferences("user_pref", Context.MODE_PRIVATE)
                .getString("username", "")
                .orEmpty()
            if (username.isNotBlank()) {
                binding.etPenulis.setText(username)
            }
        }

        binding.btnSaveTips.setOnClickListener {
            val judul = binding.etJudul.text.toString().trim()
            val penulis = binding.etPenulis.text.toString().trim()
            val isi = binding.etIsi.text.toString().trim()

            if (judul.isBlank() || penulis.isBlank() || isi.isBlank()) {
                Toast.makeText(this, "Isi judul, penulis, dan isi tips!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!RetrofitClient.isConfigured()) {
                Toast.makeText(
                    this,
                    "Isi BASE_URL dan API_KEY di RetrofitClient.kt terlebih dahulu",
                    Toast.LENGTH_LONG
                ).show()
                return@setOnClickListener
            }

            val data = mapOf(
                "judul" to judul,
                "penulis" to penulis,
                "isi" to isi
            )

            binding.btnSaveTips.isEnabled = false
            lifecycleScope.launch {
                try {
                    val api = RetrofitClient.service
                    val response = if (isEdit) {
                        api.editTips(RetrofitClient.API_KEY, "eq.$tipsId", data)
                    } else {
                        api.addTips(RetrofitClient.API_KEY, data)
                    }

                    if (response.isSuccessful) {
                        Toast.makeText(
                            this@KomunitasFormActivity,
                            if (isEdit) "Tips berhasil diperbarui" else "Tips berhasil dibagikan",
                            Toast.LENGTH_SHORT
                        ).show()
                        finish()
                    } else {
                        Toast.makeText(
                            this@KomunitasFormActivity,
                            "Gagal menyimpan: ${response.code()}",
                            Toast.LENGTH_SHORT
                        ).show()
                        binding.btnSaveTips.isEnabled = true
                    }
                } catch (e: Exception) {
                    Toast.makeText(
                        this@KomunitasFormActivity,
                        "Koneksi gagal",
                        Toast.LENGTH_SHORT
                    ).show()
                    binding.btnSaveTips.isEnabled = true
                }
            }
        }
    }
}
