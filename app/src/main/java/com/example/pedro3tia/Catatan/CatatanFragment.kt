package com.example.pedro3tia.Catatan

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.pedro3tia.Data.AppDatabase
import com.example.pedro3tia.Data.Entity.CatatanEntity
import com.example.pedro3tia.databinding.FragmentCatatanBinding
import kotlinx.coroutines.launch

class CatatanFragment : Fragment() {

    private var _binding: FragmentCatatanBinding? = null
    private val binding get() = _binding!!
    private lateinit var db: AppDatabase
    private lateinit var adapter: CatatanAdapter
    private val catatanList = mutableListOf<CatatanEntity>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCatatanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = AppDatabase.getInstance(requireContext())

        adapter = CatatanAdapter(
            catatanList,
            onItemClick = { catatan -> bukaForm(catatan.id) },
            onDelete = { catatan -> deleteCatatan(catatan) }
        )
        binding.rvCatatan.layoutManager = LinearLayoutManager(requireContext())
        binding.rvCatatan.adapter = adapter

        // Tombol tambah: buka form dalam mode tambah
        binding.fabAddCatatan.setOnClickListener {
            startActivity(Intent(requireContext(), CatatanFormActivity::class.java))
        }
    }

    // Data dimuat ulang setiap halaman tampil lagi (misalnya setelah menyimpan di form)
    override fun onResume() {
        super.onResume()
        if (_binding != null) fetchCatatan()
    }

    // Buka form dalam mode ubah: kirim id catatan lewat Intent
    private fun bukaForm(id: Int) {
        val intent = Intent(requireContext(), CatatanFormActivity::class.java)
        intent.putExtra("id", id)
        startActivity(intent)
    }

    private fun fetchCatatan() {
        viewLifecycleOwner.lifecycleScope.launch {
            val result = db.catatanDao().getAll()
            catatanList.clear()
            catatanList.addAll(result)
            adapter.notifyDataSetChanged()

            // Tampilkan pesan kalau belum ada catatan
            if (catatanList.isEmpty()) {
                binding.tvKosong.visibility = View.VISIBLE
            } else {
                binding.tvKosong.visibility = View.GONE
            }
        }
    }

    private fun deleteCatatan(catatan: CatatanEntity) {
        viewLifecycleOwner.lifecycleScope.launch {
            db.catatanDao().delete(catatan)
            fetchCatatan()
        }
    }

    override fun onDestroyView() {
        binding.rvCatatan.adapter = null
        _binding = null
        super.onDestroyView()
    }
}
