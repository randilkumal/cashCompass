package com.example.cashcompass.ui.onboarding

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.example.cashcompass.CashCompassApplication
import com.example.cashcompass.R
import com.example.cashcompass.databinding.ActivityOnboardingBinding
import com.example.cashcompass.ui.passcode.PasscodeActivity
import com.google.android.material.tabs.TabLayoutMediator

class OnboardingActivity : AppCompatActivity() {
    private lateinit var binding: ActivityOnboardingBinding
    private lateinit var adapter: OnboardingAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupViewPager()
        setupButtons()
    }

    private fun setupViewPager() {
        adapter = OnboardingAdapter(
            listOf(
                OnboardingItem(
                    R.drawable.wallet,
                    "Welcome to CashCompass",
                    "Track your expenses and income with ease"
                ),
                OnboardingItem(
                    R.drawable.chart,
                    "Analyze Your Spending",
                    "Get insights into your spending habits"
                ),
                OnboardingItem(
                    R.drawable.security,
                    "Secure Your Data",
                    "Your financial data is protected with a passcode"
                )
            )
        )

        binding.viewPager.adapter = adapter

        TabLayoutMediator(binding.indicator, binding.viewPager) { _, _ -> }.attach()

        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                binding.nextButton.text = if (position == adapter.itemCount - 1) "Get Started" else "Next"
            }
        })
    }

    private fun setupButtons() {
        binding.nextButton.setOnClickListener {
            if (binding.viewPager.currentItem + 1 < adapter.itemCount) {
                binding.viewPager.currentItem += 1
            } else {

                // Navigate to PasscodeActivity for first-time setup
                startActivity(Intent(this, PasscodeActivity::class.java))
                finish()
            }
        }
    }
}
