package com.example.pedro3tia.Catatan

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.pedro3tia.Data.Entity.CatatanEntity
import com.example.pedro3tia.databinding.ItemCatatanBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CatatanAdapter(
    private val catatanList: List<CatatanEntity>,
    private val onItemClick: (CatatanEntity) -> Unit,
    private val onDelete: (CatatanEntity) -> Unit
) : RecyclerView.Adapter<CatatanAdapter.CatatanViewHolder>() {

    class CatatanViewHolder(val binding: ItemCatatanBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): CatatanViewHolder {
        val binding = ItemCatatanBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return CatatanViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: CatatanViewHolder,
        position: Int
    ) {
        val catatan = catatanList[position]

        // Ubah waktu (Long) menjadi tanggal, misalnya "22 Nov 2026"
        val format = SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("id-ID"))
        val tanggal = format.format(Date(catatan.createdAt))

        holder.binding.tvJudul.text = catatan.judul
        holder.binding.tvInfo.text = "${catatan.kategori} • ${catatan.durasi} menit • $tanggal"
        holder.binding.tvIsi.text = catatan.isi

        // Ketuk kartu: ubah catatan
        holder.binding.root.setOnClickListener { onItemClick(catatan) }

        // Ketuk ikon sampah: hapus catatan (dengan konfirmasi)
        holder.binding.btnHapus.setOnClickListener {
            MaterialAlertDialogBuilder(holder.itemView.context)
                .setTitle("Hapus Catatan")
                .setMessage("Yakin ingin menghapus catatan ini?")
                .setPositiveButton("Ya") { _, _ -> onDelete(catatan) }
                .setNegativeButton("Batal", null)
                .show()
        }
    }

    override fun getItemCount(): Int = catatanList.size
}
