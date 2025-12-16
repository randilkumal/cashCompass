package com.example.cashcompass.ui.settings

import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.cashcompass.CashCompassApplication
import com.example.cashcompass.databinding.FragmentSettingsBinding
import com.example.cashcompass.ui.ViewModelFactory
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class SettingsFragment : Fragment() {
    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: SettingsViewModel by viewModels { 
        ViewModelFactory((requireActivity().application as CashCompassApplication).preferencesManager) 
    }

    private val currencySymbols = listOf(
        "$", "€", "£", "¥", "₹", "₽", "₩", "₴", "₫", "₱", "₲", "₴", "₸", "₺", "₼", "₾", "₿"
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupObservers()
        setupUI()
        setupCurrencyDropdown()
    }

    private fun setupCurrencyDropdown() {
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, currencySymbols)
        binding.currencySymbol.setAdapter(adapter)
    }

    private fun setupObservers() {
        viewModel.monthlyBudget.observe(viewLifecycleOwner) { budget ->
            binding.monthlyBudget.setText(budget.toString())
        }

        viewModel.currencySymbol.observe(viewLifecycleOwner) { symbol ->
            binding.currencySymbol.setText(symbol, false)
        }

        viewModel.notificationsEnabled.observe(viewLifecycleOwner) { enabled ->
            binding.notificationSwitch.isChecked = enabled
            binding.reminderTimeButton.isEnabled = enabled
        }

        viewModel.budgetAlertsEnabled.observe(viewLifecycleOwner) { enabled ->
            binding.budgetAlertSwitch.isChecked = enabled
        }

        viewModel.dailyReminderTime.observe(viewLifecycleOwner) { timeInMillis ->
            if (timeInMillis > 0) {
                val calendar = Calendar.getInstance().apply { setTimeInMillis(timeInMillis) }
                val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
                binding.reminderTimeButton.text = "Reminder Time: ${timeFormat.format(calendar.time)}"
            } else {
                binding.reminderTimeButton.text = "Set Reminder Time"
            }
        }

        viewModel.backupStatus.observe(viewLifecycleOwner) { status ->
            binding.backupStatus.text = status
        }
    }

    private fun setupUI() {
        binding.saveSettings.setOnClickListener {
            saveSettings()
        }

        binding.notificationSwitch.setOnCheckedChangeListener { _, isChecked ->
            viewModel.setNotificationEnabled(isChecked)
        }

        binding.budgetAlertSwitch.setOnCheckedChangeListener { _, isChecked ->
            viewModel.setBudgetAlertsEnabled(isChecked)
        }

        binding.reminderTimeButton.setOnClickListener {
            showTimePicker()
        }

        binding.backupButton.setOnClickListener {
            showBackupDialog()
        }

        binding.restoreButton.setOnClickListener {
            showRestoreDialog()
        }
    }

    private fun showTimePicker() {
        val calendar = Calendar.getInstance()
        val currentTime = viewModel.dailyReminderTime.value ?: System.currentTimeMillis()
        calendar.setTimeInMillis(currentTime)

        TimePickerDialog(
            requireContext(),
            { _, hourOfDay, minute ->
                calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
                calendar.set(Calendar.MINUTE, minute)
                viewModel.setDailyReminderTime(calendar.timeInMillis)
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            false
        ).show()
    }

    private fun saveSettings() {
        val budgetText = binding.monthlyBudget.text.toString()
        val currencySymbol = binding.currencySymbol.text.toString()

        if (budgetText.isBlank()) {
            Toast.makeText(requireContext(), "Please enter a monthly budget", Toast.LENGTH_SHORT).show()
            return
        }

        if (currencySymbol.isBlank()) {
            Toast.makeText(requireContext(), "Please select a currency symbol", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val budget = budgetText.toDouble()
            if (budget < 0) {
                Toast.makeText(requireContext(), "Budget cannot be negative", Toast.LENGTH_SHORT).show()
                return
            }

            viewModel.saveMonthlyBudget(budget)
            viewModel.saveCurrencySymbol(currencySymbol)
            Toast.makeText(requireContext(), "Settings saved successfully", Toast.LENGTH_SHORT).show()
        } catch (e: NumberFormatException) {
            Toast.makeText(requireContext(), "Please enter a valid budget amount", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showBackupDialog() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Create Backup")
            .setMessage("Do you want to create a backup of your transactions?")
            .setPositiveButton("Backup") { _, _ ->
                val transactions = (requireActivity().application as CashCompassApplication)
                    .preferencesManager.getTransactions()
                
                viewModel.createBackup(transactions)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showRestoreDialog() {
        val backupFiles = viewModel.getBackupFiles()
        
        if (backupFiles.isEmpty()) {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("No Backups Available")
                .setMessage("There are no backup files available to restore from.")
                .setPositiveButton("OK", null)
                .show()
            return
        }

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Restore Backup")
            .setMessage("Do you want to restore your transactions from the latest backup? This will overwrite your current transactions.")
            .setPositiveButton("Restore") { _, _ ->
                val result = viewModel.restoreBackup()
                
                result.fold(
                    onSuccess = { transactions ->
                        (requireActivity().application as CashCompassApplication)
                            .preferencesManager.saveTransactions(transactions)
                        Toast.makeText(requireContext(), "Backup restored successfully", Toast.LENGTH_SHORT).show()
                    },
                    onFailure = { error ->
                        Toast.makeText(requireContext(), "Failed to restore backup: ${error.message}", Toast.LENGTH_SHORT).show()
                    }
                )
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
} 