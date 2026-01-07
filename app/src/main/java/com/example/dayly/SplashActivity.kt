package com.example.dayly

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import com.example.dayly.databinding.ActivitySplashBinding

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. Load Animasi Fade In yang kita buat tadi
        val fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in)

        // 2. Terapkan animasi ke Logo
        binding.logoContainer.startAnimation(fadeIn)

        // 3. Timer untuk pindah halaman setelah 3 detik
        Handler(Looper.getMainLooper()).postDelayed({
            // Pindah ke LoginActivity
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)

            // 4. EFEK FADE OUT (Transisi Halus)
            // Ini membuat Splash menghilang perlahan saat Login muncul
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)

            // Tutup SplashActivity agar user tidak bisa kembali ke splash saat tekan Back
            finish()

        }, 3000) // 3000 ms = 3 detik
    }
}