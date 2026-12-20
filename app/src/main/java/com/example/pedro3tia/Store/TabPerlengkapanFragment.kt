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

class TabPerlengkapanFragment : Fragment() {
    private var _binding: FragmentTabListBinding? = null
    private val binding get() = _binding!!

    private val perlengkapanList = listOf(
        StoreModel(
            nama = "Tali Skipping Speed Jump Rope",
            harga = "Rp 42.000",
            keterangan = "Ringan & cepat • Kardio harian",
            gambarUrl = "https://down-id.img.susercontent.com/file/id-11134207-7rbk9-m8ikyjga9k6651",
            shopeeUrl = "https://shopee.co.id/search?keyword=skipping+rope+speed+jump+rope"
        ),
        StoreModel(
            nama = "Botol Minum Sport 1 Liter",
            harga = "Rp 48.000",
            keterangan = "BPA Free • Penanda waktu minum",
            gambarUrl = "https://down-id.img.susercontent.com/file/id-11134207-7rask-m447duxddfnu24",
            shopeeUrl = "https://shopee.co.id/search?keyword=botol+minum+olahraga+1+liter"
        ),
        StoreModel(
            nama = "Sarung Tangan Fitness Anti Slip",
            harga = "Rp 39.000",
            keterangan = "Pelindung telapak tangan saat latihan",
            gambarUrl = "https://down-id.img.susercontent.com/file/id-11134207-7rasf-m150fw5848px1e",
            shopeeUrl = "https://shopee.co.id/search?keyword=sarung+tangan+gym+fitness"
        ),
        StoreModel(
            nama = "Kaos Olahraga Dry-Fit Breathable",
            harga = "Rp 65.000",
            keterangan = "Cepat kering & menyerap keringat",
            gambarUrl = "https://down-id.img.susercontent.com/file/id-11134207-7ras9-m3hqjlavgy6ned",
            shopeeUrl = "https://shopee.co.id/search?keyword=baju+olahraga+dry+fit"
        ),
        StoreModel(
            nama = "Sepatu Training & Running Ringan",
            harga = "Rp 225.000",
            keterangan = "Sol empuk • Cocok untuk Jumping Jack",
            gambarUrl = "https://down-id.img.susercontent.com/file/id-11134207-7ra0t-mb8dmpj1igm1db",
            shopeeUrl = "https://shopee.co.id/search?keyword=sepatu+running+training+pria+wanita"
        ),
        StoreModel(
            nama = "Handuk Olahraga Microfiber",
            harga = "Rp 29.000",
            keterangan = "Lembut & cepat kering • Ukuran gym",
            gambarUrl = "https://down-id.img.susercontent.com/file/id-11134207-7rasl-m1fn6u5sp1hr15",
            shopeeUrl = "https://shopee.co.id/search?keyword=handuk+olahraga+gym+microfiber"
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

        val storeAdapter = StoreAdapter(perlengkapanList) { selectedItem ->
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
