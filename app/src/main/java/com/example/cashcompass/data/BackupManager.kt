package com.example.cashcompass.data

import android.content.Context
import android.os.Build
import android.os.Environment
import android.util.Log
import com.google.gson.Gson
import java.io.File
import java.io.FileReader
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BackupManager(private val context: Context) {
    private val gson = Gson()
    private val TAG = "BackupManager"
    private val BACKUP_DIR = "CashCompassBackups"

    init {
        // Create backup directory if it doesn't exist
        getBackupDirectory().mkdirs()
    }

    private fun getBackupDirectory(): File {
        // Use app-specific external storage for backups
        // This doesn't require runtime permissions on Android 10+
        val backupDir = File(context.getExternalFilesDir(null), BACKUP_DIR)
        if (!backupDir.exists()) {
            backupDir.mkdirs()
        }
        return backupDir
    }

    fun backupTransactions(transactions: List<Transaction>): Result<File> {
        return try {
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val backupFile = File(getBackupDirectory(), "transactions_backup_$timestamp.json")
            
            FileWriter(backupFile).use { writer ->
                gson.toJson(transactions, writer)
            }
            
            Log.d(TAG, "Backup created successfully at: ${backupFile.absolutePath}")
            Result.success(backupFile)
        } catch (e: Exception) {
            Log.e(TAG, "Error creating backup", e)
            Result.failure(e)
        }
    }

    fun restoreTransactions(): Result<List<Transaction>> {
        return try {
            // Get the most recent backup file
            val backupFiles = getBackupFiles()
            if (backupFiles.isEmpty()) {
                Log.w(TAG, "No backup files found")
                return Result.failure(IllegalStateException("No backup files found"))
            }

            val latestBackup = backupFiles.first()
            Log.d(TAG, "Restoring from backup: ${latestBackup.name}")

            FileReader(latestBackup).use { reader ->
                val type = object : com.google.gson.reflect.TypeToken<List<Transaction>>() {}.type
                val transactions = gson.fromJson<List<Transaction>>(reader, type)
                Log.d(TAG, "Restored ${transactions.size} transactions")
                Result.success(transactions)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error restoring backup", e)
            Result.failure(e)
        }
    }

    fun getBackupFiles(): List<File> {
        return getBackupDirectory().listFiles { file ->
            file.name.startsWith("transactions_backup_") && file.name.endsWith(".json")
        }?.sortedByDescending { it.lastModified() } ?: emptyList()
    }

    fun deleteBackup(file: File): Boolean {
        return try {
            if (file.exists() && file.name.startsWith("transactions_backup_")) {
                file.delete()
            } else {
                false
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error deleting backup", e)
            false
        }
    }
} 