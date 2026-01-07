package com.example.dayly.fragment

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.dayly.EditProfileActivity
import com.example.dayly.LoginActivity
import com.example.dayly.databinding.FragmentProfileBinding

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. Ambil Data Session
        val sharedPref = requireActivity().getSharedPreferences("user_session", Context.MODE_PRIVATE)
        binding.tvProfilNama.text = sharedPref.getString("nama", "-")
        binding.tvProfilEmail.text = sharedPref.getString("email", "-")
        binding.tvProfilJabatan.text = sharedPref.getString("jabatan", "-")
        binding.tvProfilNik.text = sharedPref.getString("nik", "-")

        // 2. Tombol Edit Data
        binding.btnEditData.setOnClickListener {
            startActivity(Intent(requireContext(), EditProfileActivity::class.java))
        }

        // 3. Tombol Logout
        binding.btnLogout.setOnClickListener {
            val editor = sharedPref.edit()
            editor.clear()
            editor.apply()

            val intent = Intent(requireContext(), LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }

    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}