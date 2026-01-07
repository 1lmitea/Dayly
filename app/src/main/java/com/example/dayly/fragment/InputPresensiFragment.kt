package com.example.dayly.fragment

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.dayly.R
import com.example.dayly.data.database.DaylyDatabase
import com.example.dayly.data.database.Presensi
import com.example.dayly.databinding.FragmentInputPresensiBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class InputPresensiFragment : Fragment() {

    private var _binding: FragmentInputPresensiBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInputPresensiBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. Set Tanggal Otomatis
        val currentDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        binding.etTanggal.setText(currentDate)

        // 2. Setup Dropdown (Spinner) Status
        val statusOpsi = arrayOf("Pilih Status", "Hadir", "Sakit", "Izin", "Cuti")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, statusOpsi)
        binding.spStatus.adapter = adapter

        // 3. Aksi Tombol Simpan
        binding.btnSimpanPresensi.setOnClickListener {
            simpanData(currentDate)
        }
    }

    private fun simpanData(tanggal: String) {
        val sharedPref = requireActivity().getSharedPreferences("user_session", Context.MODE_PRIVATE)
        val emailUser = sharedPref.getString("email", "") ?: ""

        if (emailUser.isEmpty()) {
            Toast.makeText(requireContext(), "Sesi habis, login ulang", Toast.LENGTH_SHORT).show()
            return
        }

        // Ambil Data dari Spinner
        val status = binding.spStatus.selectedItem.toString()

        // Validasi jika user belum pilih status
        if (status == "Pilih Status") {
            Toast.makeText(requireContext(), "Silakan pilih status kehadiran!", Toast.LENGTH_SHORT).show()
            return
        }

        val jamSekarang = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

        // Buat Data
        val presensiBaru = Presensi(
            userEmail = emailUser,
            tanggal = tanggal,
            status = status,
            jam = jamSekarang
        )

        // Simpan ke Database
        CoroutineScope(Dispatchers.IO).launch {
            val db = DaylyDatabase.getDatabase(requireContext())
            db.daylyDao().insertPresensi(presensiBaru)

            withContext(Dispatchers.Main) {
                Toast.makeText(requireContext(), "Berhasil Absen: $status", Toast.LENGTH_LONG).show()

                // Balik ke Home
                parentFragmentManager.beginTransaction()
                    .replace(R.id.fragmentContainer, HomeFragment())
                    .commit()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}