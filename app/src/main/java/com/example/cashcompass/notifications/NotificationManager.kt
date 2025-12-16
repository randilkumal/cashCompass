package com.example.cashcompass.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.cashcompass.MainActivity
import com.example.cashcompass.R
import com.example.cashcompass.data.PreferencesManager
import com.example.cashcompass.utils.DialogUtils
import java.util.Calendar

class NotificationManager(private val context: Context) {
    private val systemNotificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    private val preferencesManager = (context.applicationContext as com.example.cashcompass.CashCompassApplication).preferencesManager

    init {
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val budgetChannel = NotificationChannel(
                CHANNEL_BUDGET,
                "Budget Alerts",
                android.app.NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for budget alerts"
                enableVibration(true)
                enableLights(true)
                lightColor = Color.RED
            }

            val reminderChannel = NotificationChannel(
                CHANNEL_REMINDER,
                "Daily Reminders",
                android.app.NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Daily reminders to record expenses"
                enableVibration(true)
            }

            systemNotificationManager.createNotificationChannels(listOf(budgetChannel, reminderChannel))
        }
    }

    fun showBudgetAlert(context: Context, category: String, currentSpending: Double, budget: Double) {
        if (!preferencesManager.canShowNotifications()) return

        val percentage = (currentSpending / budget * 100).toInt()
        
        // Show dialog for budget alerts
        if (percentage >= 80) {
            DialogUtils.showBudgetAlertDialog(context, category, currentSpending, budget)
        }

        // Show notification for all budget alerts
        val message = when {
            percentage >= 100 -> "You've exceeded your budget for $category!"
            percentage >= 80 -> "You're close to exceeding your budget for $category"
            else -> "You've used $percentage% of your $category budget"
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_BUDGET)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Budget Alert: $category")
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        systemNotificationManager.notify(NOTIFICATION_BUDGET, notification)
    }

    fun showDailyReminder() {
        if (!preferencesManager.canShowNotifications()) return

        val intent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_REMINDER)
            .setSmallIcon(R.drawable.ic_reminder)
            .setContentTitle("Daily Reminder")
            .setContentText("Don't forget to record your expenses today!")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        systemNotificationManager.notify(NOTIFICATION_REMINDER, notification)
    }

    fun scheduleDailyReminder(timeInMillis: Long) {
        if (!preferencesManager.canShowNotifications()) return

        val intent = Intent(context, DailyReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            DAILY_REMINDER_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Cancel any existing alarms
        alarmManager.cancel(pendingIntent)

        // Set the alarm to start at the specified time
        val calendar = Calendar.getInstance().apply {
            setTimeInMillis(timeInMillis)
            // If the time has already passed today, schedule for tomorrow
            if (timeInMillis < System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
            }
        } else {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        }
    }

    fun cancelDailyReminder() {
        val intent = Intent(context, DailyReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            DAILY_REMINDER_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    companion object {
        private const val CHANNEL_BUDGET = "budget_alerts"
        private const val CHANNEL_REMINDER = "daily_reminders"
        private const val NOTIFICATION_BUDGET = 1
        private const val NOTIFICATION_REMINDER = 2
        private const val DAILY_REMINDER_REQUEST_CODE = 100
    }
} 