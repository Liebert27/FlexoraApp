package com.example.pedro3tia.Komunitas

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.pedro3tia.Data.Model.TipsLatihan
import com.example.pedro3tia.databinding.ItemKomunitasBinding

class KomunitasAdapter(
    private val onEdit: (TipsLatihan) -> Unit,
    private val onDelete: (TipsLatihan) -> Unit
) : RecyclerView.Adapter<KomunitasAdapter.KomunitasViewHolder>() {

    private val items = mutableListOf<TipsLatihan>()

    class KomunitasViewHolder(val binding: ItemKomunitasBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): KomunitasViewHolder {
        val binding = ItemKomunitasBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return KomunitasViewHolder(binding)
    }

    override fun onBindViewHolder(holder: KomunitasViewHolder, position: Int) {
        val tips = items[position]
        with(holder.binding) {
            tvJudul.text = tips.judul
            tvPenulis.text = "Oleh: ${tips.penulis}"
            tvIsi.text = tips.isi
            btnEdit.setOnClickListener { onEdit(tips) }
            btnDelete.setOnClickListener { onDelete(tips) }
        }
    }

    override fun getItemCount(): Int = items.size

    fun updateTips(newTips: List<TipsLatihan>) {
        items.clear()
        items.addAll(newTips)
        notifyDataSetChanged()
    }
}
