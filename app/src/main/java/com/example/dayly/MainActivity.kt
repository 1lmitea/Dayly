package com.example.dayly

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.dayly.databinding.ActivityMainBinding
import com.example.dayly.fragment.HomeFragment
import com.example.dayly.fragment.InputPresensiFragment
import com.example.dayly.fragment.ProfileFragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. CEK SINYAL NAVIGASI
        val openProfile = intent.getBooleanExtra("OPEN_PROFILE", false)
        val openPresensi = intent.getBooleanExtra("OPEN_PRESENSI", false) // <--- TAMBAHAN PENTING

        if (openProfile) {
            replaceFragment(ProfileFragment())
        } else if (openPresensi) {
            replaceFragment(InputPresensiFragment()) // <--- LOGIKA BUKA PRESENSI
        } else {
            replaceFragment(HomeFragment())
        }

        // 2. SETUP NAVIGASI BAWAH
        binding.bottomNav.navHome.setOnClickListener {
            replaceFragment(HomeFragment())
        }
        binding.bottomNav.navInputPresensi.setOnClickListener {
            replaceFragment(InputPresensiFragment())
        }
        binding.bottomNav.navProfil.setOnClickListener {
            replaceFragment(ProfileFragment())
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)

        if (intent.getBooleanExtra("OPEN_PROFILE", false)) {
            replaceFragment(ProfileFragment())
        } else if (intent.getBooleanExtra("OPEN_PRESENSI", false)) { // <--- TAMBAHAN PENTING
            replaceFragment(InputPresensiFragment())
        }
        // Jika tidak ada sinyal khusus, biarkan di halaman terakhir
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
}