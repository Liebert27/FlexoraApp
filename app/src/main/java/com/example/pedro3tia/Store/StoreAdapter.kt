package com.example.pedro3tia.Store

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.pedro3tia.R
import com.example.pedro3tia.databinding.ItemStoreBinding

class StoreAdapter(
    private val storeList: List<StoreModel>,
    private val onItemClick: (StoreModel) -> Unit
) : RecyclerView.Adapter<StoreAdapter.StoreViewHolder>() {

    inner class StoreViewHolder(val binding: ItemStoreBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StoreViewHolder {
        val binding = ItemStoreBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return StoreViewHolder(binding)
    }

    override fun onBindViewHolder(holder: StoreViewHolder, position: Int) {
        val item = storeList[position]
        with(holder.binding) {
            tvNamaProduk.text = item.nama
            tvHargaProduk.text = item.harga
            tvKeteranganProduk.text = item.keterangan
            Glide.with(holder.itemView.context)
                .load(item.gambarUrl)
                .placeholder(R.drawable.ic_store)
                .error(R.drawable.ic_store)
                .into(imgProduk)
            root.setOnClickListener { onItemClick(item) }
        }
    }

    override fun getItemCount(): Int = storeList.size
}
