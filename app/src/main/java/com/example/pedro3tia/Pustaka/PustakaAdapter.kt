package com.example.pedro3tia.Pustaka

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.pedro3tia.databinding.ItemPustakaBinding

class PustakaAdapter(
    private val pustakaList: List<PustakaModel>,
    private val onItemClick: (PustakaModel) -> Unit
) : RecyclerView.Adapter<PustakaAdapter.PustakaViewHolder>() {

    inner class PustakaViewHolder(val binding: ItemPustakaBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PustakaViewHolder {
        val binding = ItemPustakaBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return PustakaViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PustakaViewHolder, position: Int) {
        val item = pustakaList[position]
        with(holder.binding) {
            tvJudul.text = item.judul
            tvKeterangan.text = item.keterangan
            Glide.with(holder.itemView.context)
                .load(item.gambar)
                .into(imgPustaka)
            root.setOnClickListener { onItemClick(item) }
        }
    }

    override fun getItemCount(): Int = pustakaList.size
}
