package com.example.pedro3tia.Catatan

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.pedro3tia.Data.AppDatabase
import com.example.pedro3tia.Data.Entity.CatatanEntity
import com.example.pedro3tia.R
import com.example.pedro3tia.databinding.ActivityCatatanFormBinding
import kotlinx.coroutines.launch

class CatatanFormActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCatatanFormBinding
    private lateinit var db: AppDatabase
    private var catatanId = -1      // -1 berarti mode tambah, selain itu mode ubah
    private var createdAtLama = 0L  // tanggal asli catatan saat mode ubah

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityCatatanFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        db = AppDatabase.getInstance(this)

        // Toolbar dengan tombol kembali
        setSupportActionBar(binding.toolbar)
        binding.toolbar.setNavigationIcon(R.drawable.ic_arrow_back)
        binding.toolbar.setNavigationOnClickListener { finish() }

        // Ambil id dari Intent: kalau ada, berarti mode ubah
        catatanId = intent.getIntExtra("id", -1)
        if (catatanId == -1) {
            supportActionBar?.title = "Tambah Catatan"
        } else {
            supportActionBar?.title = "Ubah Catatan"
            binding.btnSimpan.text = "Simpan Perubahan"
            muatCatatan()
        }

        binding.btnSimpan.setOnClickListener { simpanCatatan() }
    }

    // Mode ubah: isi form dengan data catatan yang dipilih
    private fun muatCatatan() {
        lifecycleScope.launch {
            val catatan = db.catatanDao().getById(catatanId)
            if (catatan != null) {
                binding.etJudul.setText(catatan.judul)
                binding.etDurasi.setText(catatan.durasi.toString())
                binding.etIsi.setText(catatan.isi)
                if (catatan.kategori == "Pilates") {
                    binding.chipPilates.isChecked = true
                } else {
                    binding.chipCalisthenics.isChecked = true
                }
                createdAtLama = catatan.createdAt
            }
        }
    }

    private fun simpanCatatan() {
        val judul = binding.etJudul.text.toString().trim()
        val isi = binding.etIsi.text.toString().trim()
        val durasi = binding.etDurasi.text.toString().trim().toIntOrNull()
        val kategori = if (binding.chipPilates.isChecked) "Pilates" else "Calisthenics"

        if (judul.isBlank() || isi.isBlank() || durasi == null || durasi <= 0) {
            Toast.makeText(
                this, "Isi semua kolom dengan benar!", Toast.LENGTH_SHORT
            ).show()
            return
        }

        binding.btnSimpan.isEnabled = false
        lifecycleScope.launch {
            try {
                if (catatanId == -1) {
                    // Mode tambah
                    db.catatanDao().insert(
                        CatatanEntity(
                            judul = judul,
                            kategori = kategori,
                            durasi = durasi,
                            isi = isi
                        )
                    )
                } else {
                    // Mode ubah: id dan tanggal asli tetap dipakai
                    db.catatanDao().update(
                        CatatanEntity(
                            id = catatanId,
                            judul = judul,
                            kategori = kategori,
                            durasi = durasi,
                            isi = isi,
                            createdAt = createdAtLama
                        )
                    )
                }
                finish()
            } catch (e: Exception) {
                binding.btnSimpan.isEnabled = true
                Toast.makeText(
                    this@CatatanFormActivity,
                    "Gagal menyimpan catatan",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}
