package com.example.cashcompass.data

import java.util.Date
import java.text.SimpleDateFormat
import java.util.Locale

data class Transaction(
    val id: Long = System.currentTimeMillis(),
    var title: String,
    var amount: Double,
    var type: TransactionType,
    var category: TransactionCategory,
    var date: Date = Date()
) {
    fun getFormattedDate(): String {
        return SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(date)
    }

    fun getFormattedAmount(): String {
        return String.format("%.2f", amount)
    }

    companion object {
        fun validate(title: String, amount: String): Boolean {
            return title.isNotBlank() && amount.toDoubleOrNull() != null && amount.toDoubleOrNull()!! > 0
        }
    }
}

enum class TransactionType {
    INCOME,
    EXPENSE
}

enum class TransactionCategory {
    FOOD,
    TRANSPORT,
    BILLS,
    ENTERTAINMENT,
    SHOPPING,
    HEALTH,
    EDUCATION,
    OTHER;

    companion object {
        fun fromString(value: String): TransactionCategory {
            return try {
                valueOf(value)
            } catch (e: IllegalArgumentException) {
                OTHER
            }
        }
    }
} 