package com.example.dayly

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.dayly.adapter.KinerjaAdapter
import com.example.dayly.adapter.PresensiAdapter
import com.example.dayly.data.database.DaylyDatabase
import com.example.dayly.data.database.Kinerja
import com.example.dayly.databinding.ActivityHistoryBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HistoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHistoryBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Setup Layout RecyclerView
        binding.rvPresensi.layoutManager = LinearLayoutManager(this)
        binding.rvKinerja.layoutManager = LinearLayoutManager(this)

        // Setup Navbar (Footer)
        setupNavbar()

        // Setup Klik Tab
        binding.btnTabPresensi.setOnClickListener { showTabPresensi() }
        binding.btnTabKinerja.setOnClickListener { showTabKinerja() }

        // Cek Default Tab saat pertama dibuka (dari Home)
        val tab = intent.getStringExtra("TAB_OPEN")
        if (tab == "kinerja") showTabKinerja() else showTabPresensi()
    }

    // Refresh data setiap kali halaman tampil (misal setelah Edit)
    override fun onResume() {
        super.onResume()
        loadDataPresensi()
        loadDataKinerja()
    }

    private fun showTabPresensi() {
        // UI Button Toggle
        binding.btnTabPresensi.setBackgroundResource(R.drawable.bg_tab_active)
        binding.btnTabPresensi.setTextColor(Color.WHITE)
        binding.btnTabKinerja.setBackgroundResource(R.drawable.bg_tab_inactive)
        binding.btnTabKinerja.setTextColor(Color.BLACK)

        // VISIBILITY LOGIC
        binding.rvPresensi.visibility = View.VISIBLE
        binding.rvKinerja.visibility = View.GONE

        // Paksa sembunyikan teks kosong milik Kinerja
        binding.tvEmptyKinerja.visibility = View.GONE

        // Cek data presensi lagi
        loadDataPresensi()
    }

    private fun showTabKinerja() {
        // UI Button Toggle
        binding.btnTabKinerja.setBackgroundResource(R.drawable.bg_tab_active)
        binding.btnTabKinerja.setTextColor(Color.WHITE)
        binding.btnTabPresensi.setBackgroundResource(R.drawable.bg_tab_inactive)
        binding.btnTabPresensi.setTextColor(Color.BLACK)

        // VISIBILITY LOGIC
        binding.rvKinerja.visibility = View.VISIBLE
        binding.rvPresensi.visibility = View.GONE

        // Paksa sembunyikan teks kosong milik Presensi
        binding.tvEmptyPresensi.visibility = View.GONE

        // Cek data kinerja lagi
        loadDataKinerja()
    }

    private fun loadDataPresensi() {
        val sharedPref = getSharedPreferences("user_session", Context.MODE_PRIVATE)
        val email = sharedPref.getString("email", "") ?: ""

        CoroutineScope(Dispatchers.IO).launch {
            val db = DaylyDatabase.getDatabase(applicationContext)
            val list = db.daylyDao().getPresensiByUser(email)

            withContext(Dispatchers.Main) {
                // Atur visibilitas teks kosong jika tab presensi aktif
                if (binding.rvPresensi.visibility == View.VISIBLE) {
                    if (list.isEmpty()) {
                        binding.tvEmptyPresensi.visibility = View.VISIBLE
                    } else {
                        binding.tvEmptyPresensi.visibility = View.GONE
                    }
                }
                binding.rvPresensi.adapter = PresensiAdapter(list)
            }
        }
    }

    private fun loadDataKinerja() {
        val sharedPref = getSharedPreferences("user_session", Context.MODE_PRIVATE)
        val email = sharedPref.getString("email", "") ?: ""

        CoroutineScope(Dispatchers.IO).launch {
            val db = DaylyDatabase.getDatabase(applicationContext)
            val list = db.daylyDao().getKinerjaByUser(email)

            withContext(Dispatchers.Main) {
                // Atur visibilitas teks kosong jika tab kinerja aktif
                if (binding.rvKinerja.visibility == View.VISIBLE) {
                    if (list.isEmpty()) {
                        binding.tvEmptyKinerja.visibility = View.VISIBLE
                    } else {
                        binding.tvEmptyKinerja.visibility = View.GONE
                    }
                }

                // Adapter dengan Tombol Edit dan Hapus
                val adapter = KinerjaAdapter(
                    list,
                    onEditClick = { kinerja ->
                        // PINDAH KE HALAMAN EDIT (Bawa data lama)
                        val intent = Intent(this@HistoryActivity, EditKinerjaActivity::class.java)
                        intent.putExtra("ID", kinerja.id)
                        intent.putExtra("EMAIL", kinerja.userEmail)
                        intent.putExtra("TANGGAL", kinerja.tanggal)
                        intent.putExtra("KEGIATAN", kinerja.kegiatan)
                        intent.putExtra("DOKUMEN", kinerja.dokumen)
                        intent.putExtra("PROGRES", kinerja.progres)
                        startActivity(intent)
                    },
                    onDeleteClick = { kinerja ->
                        konfirmasiHapus(kinerja)
                    }
                )
                binding.rvKinerja.adapter = adapter
            }
        }
    }

    private fun konfirmasiHapus(kinerja: Kinerja) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Data")
            .setMessage("Yakin ingin menghapus kinerja: ${kinerja.kegiatan}?")
            .setPositiveButton("Hapus") { _, _ ->
                hapusDataDatabase(kinerja)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun hapusDataDatabase(kinerja: Kinerja) {
        CoroutineScope(Dispatchers.IO).launch {
            val db = DaylyDatabase.getDatabase(applicationContext)
            db.daylyDao().deleteKinerja(kinerja)
            withContext(Dispatchers.Main) {
                Toast.makeText(applicationContext, "Data berhasil dihapus", Toast.LENGTH_SHORT).show()
                loadDataKinerja()
            }
        }
    }

    // --- LOGIKA NAVBAR ---
    private fun setupNavbar() {
        // 1. Tombol Home
        binding.layoutBottomNav.findViewById<View>(R.id.navHome).setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            overridePendingTransition(0, 0)
            finish()
        }

        // 2. Tombol Presensi (Tengah) - INI YANG KEMARIN KURANG
        binding.layoutBottomNav.findViewById<View>(R.id.navInputPresensi).setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.putExtra("OPEN_PRESENSI", true) // <--- Kirim Sinyal
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            overridePendingTransition(0, 0)
            finish()
        }

        // 3. Tombol Profil
        binding.layoutBottomNav.findViewById<View>(R.id.navProfil).setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.putExtra("OPEN_PROFILE", true)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            overridePendingTransition(0, 0)
            finish()
        }
    }
}