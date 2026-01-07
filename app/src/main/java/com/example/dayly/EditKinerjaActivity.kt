package com.example.dayly

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.dayly.data.database.DaylyDatabase
import com.example.dayly.data.database.Kinerja
import com.example.dayly.databinding.ActivityEditKinerjaBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class EditKinerjaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditKinerjaBinding
    private var selectedFileName: String = ""
    private var dataId: Int = 0 // ID Kinerja yang mau diedit
    private var currentEmail: String = ""
    private var currentTanggal: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditKinerjaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. Terima Data dari Intent (HistoryActivity)
        dataId = intent.getIntExtra("ID", 0)
        currentEmail = intent.getStringExtra("EMAIL") ?: ""
        currentTanggal = intent.getStringExtra("TANGGAL") ?: ""
        val kegiatan = intent.getStringExtra("KEGIATAN")
        val dokumen = intent.getStringExtra("DOKUMEN")
        val progres = intent.getStringExtra("PROGRES")

        // 2. Tampilkan di Form
        binding.etEditKegiatan.setText(kegiatan)
        binding.etEditProgres.setText(progres)
        binding.etEditLampiran.setText(dokumen)
        selectedFileName = dokumen ?: "-"

        // 3. Logic Ganti File (File Picker)
        binding.etEditLampiran.setOnClickListener {
            openFilePicker()
        }

        // 4. Logic Simpan Update
        binding.btnUpdateKinerja.setOnClickListener {
            updateData()
        }
    }

    private fun updateData() {
        val kegiatanBaru = binding.etEditKegiatan.text.toString()
        val progresBaru = binding.etEditProgres.text.toString()

        if (kegiatanBaru.isEmpty() || progresBaru.isEmpty()) {
            Toast.makeText(this, "Data tidak boleh kosong!", Toast.LENGTH_SHORT).show()
            return
        }

        // Buat Object Kinerja Baru dengan ID yang SAMA
        val updateKinerja = Kinerja(
            id = dataId, // PENTING: ID harus sama agar ter-update, bukan insert baru
            userEmail = currentEmail,
            tanggal = currentTanggal,
            kegiatan = kegiatanBaru,
            dokumen = selectedFileName,
            progres = progresBaru
        )

        CoroutineScope(Dispatchers.IO).launch {
            val db = DaylyDatabase.getDatabase(applicationContext)
            db.daylyDao().updateKinerja(updateKinerja)

            withContext(Dispatchers.Main) {
                Toast.makeText(applicationContext, "Data Berhasil Diperbarui!", Toast.LENGTH_SHORT).show()
                finish() // Kembali ke History
            }
        }
    }

    // --- LOGIC FILE PICKER (Sama seperti Input) ---
    private val filePickerLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uri: Uri? = result.data?.data
            if (uri != null) {
                selectedFileName = getFileNameFromUri(uri)
                binding.etEditLampiran.setText(selectedFileName)
            }
        }
    }

    private fun openFilePicker() {
        val intent = Intent(Intent.ACTION_GET_CONTENT)
        intent.type = "*/*"
        intent.addCategory(Intent.CATEGORY_OPENABLE)
        filePickerLauncher.launch(Intent.createChooser(intent, "Pilih Dokumen Baru"))
    }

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
        return result ?: "dokumen_baru"
    }
}