package com.example.cashcompass.utils

import android.content.Context
import com.google.android.material.dialog.MaterialAlertDialogBuilder

object DialogUtils {
    fun showBudgetAlertDialog(
        context: Context,
        category: String,
        currentSpending: Double,
        budget: Double,
        onDismiss: () -> Unit = {}
    ) {
        val percentage = (currentSpending / budget * 100).toInt()
        val message = when {
            percentage >= 100 -> "You've exceeded your budget for $category by ${percentage - 100}%!"
            percentage >= 80 -> "You're close to exceeding your budget for $category (${percentage}% used)"
            else -> "You've used $percentage% of your $category budget"
        }

        MaterialAlertDialogBuilder(context)
            .setTitle("Budget Alert")
            .setMessage(message)
            .setPositiveButton("OK") { dialog, _ ->
                dialog.dismiss()
                onDismiss()
            }
            .setCancelable(false)
            .show()
    }
} 