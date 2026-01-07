package com.example.dayly

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.dayly.data.database.DaylyDatabase
import com.example.dayly.databinding.ActivityEditProfileBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class EditProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditProfileBinding
    private var userEmail: String = ""
    private var currentPassword: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        loadCurrentData()

        binding.btnSimpanData.setOnClickListener {
            saveData()
        }

        setupNavbar()
    }

    private fun loadCurrentData() {
        val sharedPref = getSharedPreferences("user_session", Context.MODE_PRIVATE)
        userEmail = sharedPref.getString("email", "") ?: ""

        // Load data tampilan awal dari Session
        binding.etEditEmail.setText(userEmail)
        binding.etEditNama.setText(sharedPref.getString("nama", ""))
        binding.etEditJabatan.setText(sharedPref.getString("jabatan", ""))
        binding.etEditNik.setText(sharedPref.getString("nik", ""))

        // Load password lama dari DB (Background)
        CoroutineScope(Dispatchers.IO).launch {
            val db = DaylyDatabase.getDatabase(applicationContext)
            val user = db.daylyDao().getUserByEmail(userEmail)
            if (user != null) {
                currentPassword = user.password
            }
        }
    }

    private fun saveData() {
        val namaBaru = binding.etEditNama.text.toString()
        var passwordBaru = binding.etEditPassword.text.toString()
        val nikBaru = binding.etEditNik.text.toString()
        val jabatanBaru = binding.etEditJabatan.text.toString()

        if (namaBaru.isEmpty()) {
            Toast.makeText(this, "Nama tidak boleh kosong", Toast.LENGTH_SHORT).show()
            return
        }

        // Pakai password lama jika field kosong
        if (passwordBaru.isEmpty()) {
            passwordBaru = currentPassword
        }

        CoroutineScope(Dispatchers.IO).launch {
            val db = DaylyDatabase.getDatabase(applicationContext)

            db.daylyDao().updateUserProfile(
                emailKunci = userEmail,
                namaBaru = namaBaru,
                passwordBaru = passwordBaru,
                nikBaru = nikBaru,
                jabatanBaru = jabatanBaru
            )

            withContext(Dispatchers.Main) {
                Toast.makeText(applicationContext, "Profil Diperbarui!", Toast.LENGTH_SHORT).show()

                // Update Session
                val sharedPref = getSharedPreferences("user_session", Context.MODE_PRIVATE)
                val editor = sharedPref.edit()
                editor.putString("nama", namaBaru)
                editor.putString("jabatan", jabatanBaru)
                editor.putString("nik", nikBaru)
                editor.apply()

                finish() // Kembali ke halaman profil
            }
        }
    }

    private fun setupNavbar() {
        // Tombol Home -> Balik ke Menu Utama
        binding.layoutBottomNav.findViewById<View>(R.id.navHome).setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
            finish()
        }
        // Tombol Profil -> Sudah di edit profil, mungkin kembali ke profil view
        binding.layoutBottomNav.findViewById<View>(R.id.navProfil).setOnClickListener {
            finish()
        }
    }
}