package com.example.dayly

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.dayly.data.database.DaylyDatabase
import com.example.dayly.databinding.ActivityLoginBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnLogin.setOnClickListener {
            // Input ini bisa berupa Username ATAU Email
            val inputUser = binding.etUsername.text.toString()
            val password = binding.etPassword.text.toString()

            if (inputUser.isNotEmpty() && password.isNotEmpty()) {
                login(inputUser, password)
            } else {
                Toast.makeText(this, "Isi semua data!", Toast.LENGTH_SHORT).show()
            }
        }

        binding.tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun login(input: String, pass: String) {
        CoroutineScope(Dispatchers.IO).launch {
            val db = DaylyDatabase.getDatabase(applicationContext)

            // Panggil fungsi getUser yang sudah direvisi di DAO
            // Dia akan mengecek apakah 'input' == email ATAU 'input' == username
            val user = db.daylyDao().getUser(input, pass)

            withContext(Dispatchers.Main) {
                if (user != null) {
                    Toast.makeText(applicationContext, "Login Berhasil! Halo, ${user.nama}", Toast.LENGTH_SHORT).show()

                    val sharedPref = getSharedPreferences("user_session", Context.MODE_PRIVATE)
                    val editor = sharedPref.edit()
                    editor.putString("email", user.email)
                    editor.putString("nama", user.nama)
                    editor.putString("username", user.username) // Simpan username ke sesi juga
                    editor.putString("jabatan", user.jabatan)
                    editor.putString("nik", user.nik)
                    editor.apply()

                    val intent = Intent(this@LoginActivity, MainActivity::class.java)
                    startActivity(intent)
                    finish()
                } else {
                    Toast.makeText(applicationContext, "Username/Email atau Password Salah!", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}