package com.example.cashcompass.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.cashcompass.CashCompassApplication
import com.example.cashcompass.data.PreferencesManager
import com.example.cashcompass.ui.home.HomeViewModel
import com.example.cashcompass.ui.settings.SettingsViewModel
import com.example.cashcompass.ui.transactions.TransactionsViewModel

class ViewModelFactory(private val preferencesManager: PreferencesManager) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val application = preferencesManager.getContext() as CashCompassApplication
        return when {
            modelClass.isAssignableFrom(HomeViewModel::class.java) -> HomeViewModel(
                preferencesManager,
                application.notificationManager
            ) as T
            modelClass.isAssignableFrom(TransactionsViewModel::class.java) -> TransactionsViewModel(preferencesManager) as T
            modelClass.isAssignableFrom(SettingsViewModel::class.java) -> SettingsViewModel(
                preferencesManager,
                application.backupManager,
                application.notificationManager
            ) as T
            else -> throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
} 