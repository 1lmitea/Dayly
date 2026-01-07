package com.example.dayly

import android.content.Context
import android.os.Bundle
import android.widget.RadioButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.dayly.data.database.DaylyDatabase
import com.example.dayly.data.database.Presensi
import com.example.dayly.databinding.ActivityInputPresensiBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class InputPresensiActivity : AppCompatActivity() {

    private lateinit var binding: ActivityInputPresensiBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityInputPresensiBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. Set Tanggal Otomatis Hari Ini
        val currentDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        binding.etTanggal.setText(currentDate)

        // 2. Tombol Simpan
        binding.btnSimpanPresensi.setOnClickListener {
            simpanPresensi(currentDate)
        }

        // 3. Tombol Batal
        binding.btnBatal.setOnClickListener {
            finish()
        }
    }

    private fun simpanPresensi(tanggal: String) {
        // Ambil Data User yang sedang Login
        val sharedPref = getSharedPreferences("user_session", Context.MODE_PRIVATE)
        val emailUser = sharedPref.getString("email", "") ?: ""

        if (emailUser.isEmpty()) {
            Toast.makeText(this, "Sesi habis, silakan login ulang", Toast.LENGTH_SHORT).show()
            return
        }

        // Ambil Pilihan Status (Hadir/Sakit/Izin)
        val selectedId = binding.rgStatus.checkedRadioButtonId
        val radioButton = findViewById<RadioButton>(selectedId)
        val status = radioButton.text.toString()

        // Ambil Jam Sekarang
        val jamSekarang = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

        // Siapkan Data
        val dataPresensi = Presensi(
            userEmail = emailUser,
            tanggal = tanggal,
            status = status,
            jam = jamSekarang
        )

        // Simpan ke Database (Background)
        CoroutineScope(Dispatchers.IO).launch {
            val db = DaylyDatabase.getDatabase(applicationContext)
            db.daylyDao().insertPresensi(dataPresensi)

            withContext(Dispatchers.Main) {
                Toast.makeText(applicationContext, "Presensi Berhasil: $status jam $jamSekarang", Toast.LENGTH_LONG).show()
                finish() // Tutup halaman input, balik ke Home
            }
        }
    }
}