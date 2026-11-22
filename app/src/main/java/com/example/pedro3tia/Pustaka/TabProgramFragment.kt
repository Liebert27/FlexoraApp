package com.example.pedro3tia.Pustaka

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import com.example.pedro3tia.R
import com.example.pedro3tia.databinding.FragmentTabListBinding

class TabProgramFragment : Fragment() {
    private var _binding: FragmentTabListBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTabListBinding.inflate(inflater, container, false)
        return binding.root
    }

    private val pustakaList = listOf(
        PustakaModel("Bodyweight Foundations", "4 Minggu • Pemula", R.drawable.calisthenic),
        PustakaModel("Flexibility & Mobility", "4 Minggu • Pemula", R.drawable.pilates)
    )

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val pustakaAdapter = PustakaAdapter(pustakaList) { selectedItem ->
            Toast.makeText(
                requireContext(),
                "Anda memilih ${selectedItem.judul}",
                Toast.LENGTH_SHORT
            ).show()
        }
        binding.rvList.apply {
            // Mode Grid 2 kolom
            layoutManager = GridLayoutManager(requireContext(), 2)
            // Jika ingin mode Linear: LinearLayoutManager(requireContext())
            adapter = pustakaAdapter
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
