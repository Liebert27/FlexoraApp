package com.example.pedro3tia.Store

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import com.example.pedro3tia.databinding.FragmentTabListBinding

class TabAlatLatihanFragment : Fragment() {
    private var _binding: FragmentTabListBinding? = null
    private val binding get() = _binding!!

    private val produkList = listOf(
        StoreModel(
            nama = "Matras Yoga & Pilates Anti Slip",
            harga = "Rp 89.000",
            keterangan = "Tebal 8mm • Cocok untuk Plank & Sit-up",
            gambarUrl = "https://down-id.img.susercontent.com/file/id-11134201-81ztf-mfjv1emqvi8a3f",
            shopeeUrl = "https://shopee.co.id/search?keyword=matras+yoga+pilates+anti+slip"
        ),
        StoreModel(
            nama = "Push-up Bar Stand Ergonomis",
            harga = "Rp 55.000",
            keterangan = "Genggaman busa nyaman • Calisthenics",
            gambarUrl = "https://down-id.img.susercontent.com/file/sg-11134201-22110-1kerw3j5jhjv5e",
            shopeeUrl = "https://shopee.co.id/search?keyword=push+up+bar+stand"
        ),
        StoreModel(
            nama = "Pull-up Bar Pintu Adjustable",
            harga = "Rp 145.000",
            keterangan = "Beban maks 150kg • Tanpa bor",
            gambarUrl = "https://down-id.img.susercontent.com/file/id-11134201-23020-du32aw5v2wnvf0",
            shopeeUrl = "https://shopee.co.id/search?keyword=pull+up+bar+pintu"
        ),
        StoreModel(
            nama = "Resistance Band Set (11 in 1)",
            harga = "Rp 75.000",
            keterangan = "Latihan kekuatan & fleksibilitas",
            gambarUrl = "https://down-id.img.susercontent.com/file/id-11134207-7qukz-lfffy57e5h4zf9",
            shopeeUrl = "https://shopee.co.id/search?keyword=resistance+band+set+olahraga"
        ),
        StoreModel(
            nama = "Ab Roller Wheel + Timer",
            harga = "Rp 68.000",
            keterangan = "Melatih otot perut & core",
            gambarUrl = "https://down-id.img.susercontent.com/file/id-11134207-7r98s-llvgnu56g0pt60",
            shopeeUrl = "https://shopee.co.id/search?keyword=ab+roller+wheel"
        ),
        StoreModel(
            nama = "Dumbbell Neoprene 2 Kg",
            harga = "Rp 110.000",
            keterangan = "Lapisan karet lembut • Home workout",
            gambarUrl = "https://down-id.img.susercontent.com/file/id-11134275-7rbk0-m9vbq6tc5nxa45",
            shopeeUrl = "https://shopee.co.id/search?keyword=dumbbell+neoprene+2kg"
        )
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTabListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val storeAdapter = StoreAdapter(produkList) { selectedItem ->
            Toast.makeText(
                requireContext(),
                "Membuka ${selectedItem.nama} di Shopee...",
                Toast.LENGTH_SHORT
            ).show()

            // Implicit Intent untuk membuka link Shopee di browser / aplikasi Shopee
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(selectedItem.shopeeUrl))
            startActivity(intent)
        }

        binding.rvList.apply {
            // Mode Grid 2 kolom (sama seperti TabGerakanFragment)
            layoutManager = GridLayoutManager(requireContext(), 2)
            adapter = storeAdapter
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
