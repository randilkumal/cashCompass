package com.example.cashcompass.ui.passcode

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.cashcompass.CashCompassApplication
import com.example.cashcompass.MainActivity
import com.example.cashcompass.R
import com.example.cashcompass.databinding.ActivityPasscodeBinding

class PasscodeActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPasscodeBinding
    private val defaultPasscode = "1234"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPasscodeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Always set the default passcode
        (application as CashCompassApplication).preferencesManager.savePasscode(defaultPasscode)

        setupUI()
    }

    private fun setupUI() {
        binding.titleText.text = "Enter Passcode"
        binding.passcodeInput.hint = "Enter passcode"

        binding.confirmButton.setOnClickListener {
            val passcode = binding.passcodeInput.text.toString()
            if (passcode.length != 4) {
                Toast.makeText(this, "Please enter a 4-digit passcode", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Verify passcode (always 1234)
            if (passcode == defaultPasscode) {
                try {
                    val intent = Intent(this, MainActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    intent.putExtra("from_passcode", true)
                    startActivity(intent)
                    finish()
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(this, "Error navigating to home screen", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Incorrect passcode", Toast.LENGTH_SHORT).show()
                binding.passcodeInput.text?.clear()
            }
        }
    }

} 