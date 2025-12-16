package com.example.cashcompass.ui.settings

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.cashcompass.data.BackupManager
import com.example.cashcompass.data.PreferencesManager
import com.example.cashcompass.notifications.NotificationManager
import java.io.File

class SettingsViewModel(
    private val preferencesManager: PreferencesManager,
    private val backupManager: BackupManager,
    private val notificationManager: NotificationManager
) : ViewModel() {
    private val _monthlyBudget = MutableLiveData<Double>()
    val monthlyBudget: LiveData<Double> = _monthlyBudget

    private val _currencySymbol = MutableLiveData<String>()
    val currencySymbol: LiveData<String> = _currencySymbol

    private val _notificationsEnabled = MutableLiveData<Boolean>()
    val notificationsEnabled: LiveData<Boolean> = _notificationsEnabled

    private val _budgetAlertsEnabled = MutableLiveData<Boolean>()
    val budgetAlertsEnabled: LiveData<Boolean> = _budgetAlertsEnabled

    private val _dailyReminderTime = MutableLiveData<Long>()
    val dailyReminderTime: LiveData<Long> = _dailyReminderTime

    private val _backupStatus = MutableLiveData<String>()
    val backupStatus: LiveData<String> = _backupStatus

    init {
        loadSettings()
    }

    private fun loadSettings() {
        _monthlyBudget.value = preferencesManager.getMonthlyBudget()
        _currencySymbol.value = preferencesManager.getCurrencySymbol()
        _notificationsEnabled.value = preferencesManager.isNotificationEnabled()
        _budgetAlertsEnabled.value = preferencesManager.isNotificationEnabled()
        _dailyReminderTime.value = preferencesManager.getDailyReminderTime()
    }

    fun saveMonthlyBudget(budget: Double) {
        preferencesManager.saveMonthlyBudget(budget)
        _monthlyBudget.value = budget
    }

    fun saveCurrencySymbol(symbol: String) {
        preferencesManager.saveCurrencySymbol(symbol)
        _currencySymbol.value = symbol
    }

    fun setNotificationEnabled(enabled: Boolean) {
        preferencesManager.setNotificationEnabled(enabled)
        _notificationsEnabled.value = enabled
        
        if (enabled) {
            val reminderTime = _dailyReminderTime.value ?: 0L
            if (reminderTime > 0) {
                notificationManager.scheduleDailyReminder(reminderTime)
            }
        } else {
            notificationManager.cancelDailyReminder()
        }
    }

    fun setBudgetAlertsEnabled(enabled: Boolean) {
        preferencesManager.setBudgetAlertsEnabled(enabled)
        _budgetAlertsEnabled.value = enabled
    }

    fun setDailyReminderTime(timeInMillis: Long) {
        preferencesManager.saveDailyReminderTime(timeInMillis)
        _dailyReminderTime.value = timeInMillis
        
        if (_notificationsEnabled.value == true) {
            notificationManager.scheduleDailyReminder(timeInMillis)
        }
    }

    fun createBackup(transactions: List<com.example.cashcompass.data.Transaction>): Result<File> {
        _backupStatus.value = "Creating backup..."
        val result = backupManager.backupTransactions(transactions)
        
        result.fold(
            onSuccess = { 
                _backupStatus.value = "Backup created successfully at: ${it.absolutePath}"
            },
            onFailure = { 
                _backupStatus.value = "Backup failed: ${it.message}"
            }
        )
        
        return result
    }

    fun restoreBackup(): Result<List<com.example.cashcompass.data.Transaction>> {
        _backupStatus.value = "Restoring backup..."
        val result = backupManager.restoreTransactions()
        
        result.fold(
            onSuccess = { 
                _backupStatus.value = "Restored ${it.size} transactions successfully"
            },
            onFailure = { 
                _backupStatus.value = "Restore failed: ${it.message}"
            }
        )
        
        return result
    }

    fun getBackupFiles(): List<File> {
        return backupManager.getBackupFiles()
    }

    fun deleteBackup(file: File): Boolean {
        val result = backupManager.deleteBackup(file)
        if (result) {
            _backupStatus.value = "Backup deleted successfully"
        } else {
            _backupStatus.value = "Failed to delete backup"
        }
        return result
    }
} 