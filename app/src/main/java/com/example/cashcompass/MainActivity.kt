package com.example.cashcompass

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.findNavController
import androidx.navigation.ui.setupWithNavController
import com.example.cashcompass.databinding.ActivityMainBinding
import com.example.cashcompass.ui.onboarding.OnboardingActivity
import com.example.cashcompass.ui.passcode.PasscodeActivity

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Check if it's first run
        if ((application as CashCompassApplication).preferencesManager.isFirstRun()) {
            startActivity(Intent(this, OnboardingActivity::class.java))
            finish()
            return
        }

        // Check if passcode is required and we're not coming from PasscodeActivity
        val isFromPasscode = intent.getBooleanExtra("from_passcode", false)
        if (!isFromPasscode && (application as CashCompassApplication).preferencesManager.getPasscode() != null) {
            startActivity(Intent(this, PasscodeActivity::class.java))
            finish()
            return
        }

        // Post the navigation setup to ensure view is ready
        binding.root.post {
            try {
                setupNavigation()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun setupNavigation() {
        val navController = findNavController(R.id.nav_host_fragment)
        binding.bottomNavigation.setupWithNavController(navController)
    }
}