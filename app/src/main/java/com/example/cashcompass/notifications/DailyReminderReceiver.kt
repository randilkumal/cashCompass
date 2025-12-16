package com.example.cashcompass.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.cashcompass.CashCompassApplication

class DailyReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val application = context.applicationContext as CashCompassApplication
        if (application.preferencesManager.isNotificationEnabled()) {
            application.notificationManager.showDailyReminder()
        }
    }
} 