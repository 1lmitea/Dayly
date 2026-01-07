package com.example.dayly.fragment

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.dayly.HistoryActivity
import com.example.dayly.InputKinerjaActivity
import com.example.dayly.databinding.FragmentHomeBinding

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. DATA SESSION
        val sharedPref = requireActivity().getSharedPreferences("user_session", Context.MODE_PRIVATE)
        val nama = sharedPref.getString("nama", "User")
        val jabatan = sharedPref.getString("jabatan", "-")
        val nik = sharedPref.getString("nik", "-")

        // 2. SET TEXT UI
        binding.tvWelcomeName.text = nama
        binding.tvCardName.text = nama
        binding.tvCardJabatan.text = jabatan
        binding.tvCardNik.text = "NIK: $nik"

        // 3. MENU NAVIGASI

        // Menu Tambah Kinerja -> Ke Halaman Input Kinerja
        binding.menuKinerja.setOnClickListener {
            val intent = Intent(requireContext(), InputKinerjaActivity::class.java)
            startActivity(intent)
        }

        // Menu Riwayat Presensi -> Ke HistoryActivity (Tab Presensi)
        binding.menuRiwayatPresensi.setOnClickListener {
            val intent = Intent(requireContext(), HistoryActivity::class.java)
            intent.putExtra("TAB_OPEN", "presensi") // Buka tab presensi
            startActivity(intent)
        }

        // Menu Riwayat Kinerja -> Ke HistoryActivity (Tab Kinerja)
        binding.menuRiwayatKinerja.setOnClickListener {
            val intent = Intent(requireContext(), HistoryActivity::class.java)
            intent.putExtra("TAB_OPEN", "kinerja") // Buka tab kinerja
            startActivity(intent)
        }

    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}