package com.example.dayly

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.dayly.data.database.DaylyDatabase
import com.example.dayly.data.database.User
import com.example.dayly.databinding.ActivityRegisterBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ==========================================
        // 1. CODINGAN TOMBOL SIGN UP (SIMPAN DATA)
        // ==========================================
        binding.btnSimpan.setOnClickListener {
            val nama = binding.etNama.text.toString()
            val username = binding.etUsername.text.toString()
            val email = binding.etEmail.text.toString()
            val password = binding.etPassword.text.toString()
            val nik = binding.etNik.text.toString()
            val jabatan = binding.etJabatan.text.toString()

            if (nama.isNotEmpty() && username.isNotEmpty() && email.isNotEmpty() && password.isNotEmpty()) {
                simpanData(nama, username, email, password, nik, jabatan)
            } else {
                Toast.makeText(this, "Nama, Username, Email, dan Password wajib diisi!", Toast.LENGTH_SHORT).show()
            }
        }

        // ==========================================
        // 2. CODINGAN LINK LOGIN (PINDAH HALAMAN)
        // ==========================================
        binding.tvLoginLink.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish() // Tutup halaman register
        }
    }

    private fun simpanData(nama: String, uname: String, email: String, pass: String, nik: String, jabatan: String) {
        CoroutineScope(Dispatchers.IO).launch {
            val db = DaylyDatabase.getDatabase(applicationContext)

            val cekUser = db.daylyDao().getUserByUsername(uname)
            val cekEmail = db.daylyDao().getUserByEmail(email)

            withContext(Dispatchers.Main) {
                if (cekUser != null) {
                    Toast.makeText(applicationContext, "Username sudah terpakai!", Toast.LENGTH_SHORT).show()
                } else if (cekEmail != null) {
                    Toast.makeText(applicationContext, "Email sudah terdaftar!", Toast.LENGTH_SHORT).show()
                } else {
                    val userBaru = User(
                        nama = nama,
                        username = uname,
                        email = email,
                        password = pass,
                        nik = nik,
                        jabatan = jabatan
                    )

                    CoroutineScope(Dispatchers.IO).launch {
                        db.daylyDao().insertUser(userBaru)
                        withContext(Dispatchers.Main) {
                            Toast.makeText(applicationContext, "Registrasi Berhasil!", Toast.LENGTH_SHORT).show()
                            startActivity(Intent(this@RegisterActivity, LoginActivity::class.java))
                            finish()
                        }
                    }
                }
            }
        }
    }
}