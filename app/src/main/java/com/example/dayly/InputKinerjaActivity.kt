package com.example.dayly

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.dayly.data.database.DaylyDatabase
import com.example.dayly.data.database.Kinerja
import com.example.dayly.databinding.ActivityInputKinerjaBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class InputKinerjaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityInputKinerjaBinding
    private var selectedFileName: String = "-" // Default jika tidak ada file

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInputKinerjaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. Set Tanggal Otomatis Hari Ini
        val currentDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        binding.etTanggalKinerja.setText(currentDate)

        // 2. Setup File Picker (Saat kolom lampiran diklik)
        binding.etLampiran.setOnClickListener {
            openFilePicker()
        }

        // 3. Tombol Simpan
        binding.btnSimpanKinerja.setOnClickListener {
            saveData(currentDate)
        }

        // 4. Link Navbar (Footer)
        setupNavbar()
    }

    // --- LOGIKA FILE PICKER ---
    private val filePickerLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uri: Uri? = result.data?.data
            if (uri != null) {
                // Ambil nama file dari URI
                val fileName = getFileNameFromUri(uri)
                selectedFileName = fileName
                binding.etLampiran.setText(fileName) // Tampilkan nama file di form
            }
        }
    }

    private fun openFilePicker() {
        val intent = Intent(Intent.ACTION_GET_CONTENT)
        intent.type = "*/*" // Bisa pilih semua jenis file (PDF, Doc, Gambar)
        intent.addCategory(Intent.CATEGORY_OPENABLE)
        filePickerLauncher.launch(Intent.createChooser(intent, "Pilih Dokumen"))
    }

    // Fungsi helper untuk mengambil nama file asli
    private fun getFileNameFromUri(uri: Uri): String {
        var result: String? = null
        if (uri.scheme == "content") {
            val cursor = contentResolver.query(uri, null, null, null, null)
            cursor.use {
                if (it != null && it.moveToFirst()) {
                    val index = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (index != -1) result = it.getString(index)
                }
            }
        }
        if (result == null) {
            result = uri.path
            val cut = result?.lastIndexOf('/')
            if (cut != null && cut != -1) result = result?.substring(cut + 1)
        }
        return result ?: "dokumen_terlampir"
    }

    // --- LOGIKA SIMPAN DATA ---
    private fun saveData(tanggal: String) {
        val kegiatan = binding.etKegiatan.text.toString()
        val progres = binding.etProgres.text.toString()

        val sharedPref = getSharedPreferences("user_session", Context.MODE_PRIVATE)
        val emailUser = sharedPref.getString("email", "") ?: ""

        if (kegiatan.isEmpty() || progres.isEmpty()) {
            Toast.makeText(this, "Mohon isi kegiatan dan progres!", Toast.LENGTH_SHORT).show()
            return
        }

        // Buat Object Kinerja
        val kinerjaBaru = Kinerja(
            userEmail = emailUser,
            tanggal = tanggal,
            kegiatan = kegiatan,
            dokumen = selectedFileName,
            progres = progres
        )

        // Simpan ke Database
        CoroutineScope(Dispatchers.IO).launch {
            val db = DaylyDatabase.getDatabase(applicationContext)
            db.daylyDao().insertKinerja(kinerjaBaru)

            withContext(Dispatchers.Main) {
                Toast.makeText(applicationContext, "Kinerja Berhasil Disimpan!", Toast.LENGTH_SHORT).show()
                finish() // Kembali ke halaman sebelumnya
            }
        }
    }

    // --- LOGIKA NAVBAR ---
    private fun setupNavbar() {
        // 1. Tombol Home
        binding.navContainer.findViewById<View>(R.id.navHome).setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            overridePendingTransition(0, 0)
            finish()
        }

        // 2. Tombol Presensi (Tengah) - INI YANG KEMARIN KURANG
        binding.navContainer.findViewById<View>(R.id.navInputPresensi).setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.putExtra("OPEN_PRESENSI", true) // <--- Kirim Sinyal
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            overridePendingTransition(0, 0)
            finish()
        }

        // 3. Tombol Profil
        binding.navContainer.findViewById<View>(R.id.navProfil).setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.putExtra("OPEN_PROFILE", true)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            overridePendingTransition(0, 0)
            finish()
        }
    }
}