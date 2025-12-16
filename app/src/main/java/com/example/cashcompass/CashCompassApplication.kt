package com.example.cashcompass

import android.app.Application
import com.example.cashcompass.data.BackupManager
import com.example.cashcompass.data.PreferencesManager
import com.example.cashcompass.notifications.NotificationManager

class CashCompassApplication : Application() {
    lateinit var preferencesManager: PreferencesManager
        private set
    
    lateinit var backupManager: BackupManager
        private set
    
    lateinit var notificationManager: NotificationManager
        private set

    override fun onCreate() {
        super.onCreate()
        preferencesManager = PreferencesManager(this)
        backupManager = BackupManager(this)
        notificationManager = NotificationManager(this)
    }
} 