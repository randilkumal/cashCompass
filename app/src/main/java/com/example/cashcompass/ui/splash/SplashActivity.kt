package com.example.cashcompass.ui.splash

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.example.cashcompass.CashCompassApplication
import com.example.cashcompass.R
import com.example.cashcompass.ui.onboarding.OnboardingActivity

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)


        supportActionBar?.hide()


        Handler(Looper.getMainLooper()).postDelayed({
            // Always go to OnboardingActivity first
            startActivity(Intent(this, OnboardingActivity::class.java))
            finish()
        }, 2000) // 2000 milliseconds = 2 seconds
    }
} 