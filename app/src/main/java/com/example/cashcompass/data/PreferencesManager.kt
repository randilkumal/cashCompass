package com.example.cashcompass.data

import android.content.Context
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.content.ContextCompat
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class PreferencesManager(private val context: Context) {
    private val sharedPreferences: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()
    private val TAG = "PreferencesManager"

    fun getContext(): Context = context

    companion object {
        private const val PREFS_NAME = "CashCompassPrefs"
        private const val KEY_TRANSACTIONS = "transactions"
        private const val KEY_MONTHLY_BUDGET = "monthly_budget"
        private const val KEY_CURRENCY_SYMBOL = "currency_symbol"
        private const val KEY_PASSCODE = "passcode"
        private const val KEY_FIRST_RUN = "first_run"
        private const val KEY_NOTIFICATION_ENABLED = "notification_enabled"
        private const val KEY_DAILY_REMINDER_TIME = "daily_reminder_time"
        private const val KEY_BUDGET_ALERTS_ENABLED = "budget_alerts_enabled"
        private const val KEY_NOTIFICATION_PERMISSION_REQUESTED = "notification_permission_requested"
    }

    fun saveTransactions(transactions: List<Transaction>): Boolean {
        return try {
            val json = gson.toJson(transactions)
            sharedPreferences.edit().putString(KEY_TRANSACTIONS, json).apply()
            Log.d(TAG, "Saved ${transactions.size} transactions")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error saving transactions", e)
            false
        }
    }

    fun getTransactions(): List<Transaction> {
        return try {
            val json = sharedPreferences.getString(KEY_TRANSACTIONS, null)
            if (json != null) {
                val type = object : TypeToken<List<Transaction>>() {}.type
                gson.fromJson(json, type)
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error getting transactions", e)
            emptyList()
        }
    }

    fun saveMonthlyBudget(budget: Double): Boolean {
        return try {
            sharedPreferences.edit().putFloat(KEY_MONTHLY_BUDGET, budget.toFloat()).apply()
            Log.d(TAG, "Saved monthly budget: $budget")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error saving monthly budget", e)
            false
        }
    }

    fun getMonthlyBudget(): Double {
        return sharedPreferences.getFloat(KEY_MONTHLY_BUDGET, 0f).toDouble()
    }

    fun setMonthlyBudget(budget: Double) {
        sharedPreferences.edit().putFloat(KEY_MONTHLY_BUDGET, budget.toFloat()).apply()
    }

    fun saveCurrencySymbol(symbol: String): Boolean {
        return try {
            sharedPreferences.edit().putString(KEY_CURRENCY_SYMBOL, symbol).apply()
            Log.d(TAG, "Saved currency symbol: $symbol")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error saving currency symbol", e)
            false
        }
    }

    fun getCurrencySymbol(): String {
        return sharedPreferences.getString(KEY_CURRENCY_SYMBOL, "$") ?: "$"
    }

    fun savePasscode(passcode: String): Boolean {
        return try {
            sharedPreferences.edit().putString(KEY_PASSCODE, passcode).apply()
            Log.d(TAG, "Saved passcode")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error saving passcode", e)
            false
        }
    }

    fun getPasscode(): String? {
        return sharedPreferences.getString(KEY_PASSCODE, null)
    }

    fun isFirstRun(): Boolean {
        val isFirst = sharedPreferences.getBoolean(KEY_FIRST_RUN, true)
        if (isFirst) {
            sharedPreferences.edit().putBoolean(KEY_FIRST_RUN, false).apply()
        }
        return isFirst
    }

    fun setNotificationEnabled(enabled: Boolean): Boolean {
        return try {
            sharedPreferences.edit().putBoolean(KEY_NOTIFICATION_ENABLED, enabled).apply()
            Log.d(TAG, "Set notification enabled: $enabled")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error setting notification enabled", e)
            false
        }
    }

    fun isNotificationEnabled(): Boolean {
        return sharedPreferences.getBoolean(KEY_NOTIFICATION_ENABLED, true)
    }

    fun saveDailyReminderTime(timeInMillis: Long): Boolean {
        return try {
            sharedPreferences.edit().putLong(KEY_DAILY_REMINDER_TIME, timeInMillis).apply()
            Log.d(TAG, "Saved daily reminder time: $timeInMillis")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error saving daily reminder time", e)
            false
        }
    }

    fun getDailyReminderTime(): Long {
        return sharedPreferences.getLong(KEY_DAILY_REMINDER_TIME, 0L)
    }

    fun setBudgetAlertsEnabled(enabled: Boolean): Boolean {
        return try {
            sharedPreferences.edit().putBoolean(KEY_BUDGET_ALERTS_ENABLED, enabled).apply()
            Log.d(TAG, "Set budget alerts enabled: $enabled")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error setting budget alerts enabled", e)
            false
        }
    }

    fun isBudgetAlertsEnabled(): Boolean {
        return sharedPreferences.getBoolean(KEY_BUDGET_ALERTS_ENABLED, true)
    }

    fun clearAllData(): Boolean {
        return try {
            sharedPreferences.edit().clear().apply()
            Log.d(TAG, "Cleared all data")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error clearing data", e)
            false
        }
    }

    fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun isNotificationPermissionRequested(): Boolean {
        return sharedPreferences.getBoolean(KEY_NOTIFICATION_PERMISSION_REQUESTED, false)
    }

    fun setNotificationPermissionRequested(requested: Boolean) {
        sharedPreferences.edit().putBoolean(KEY_NOTIFICATION_PERMISSION_REQUESTED, requested).apply()
    }

    fun canShowNotifications(): Boolean {
        return isNotificationEnabled() && hasNotificationPermission()
    }
} 