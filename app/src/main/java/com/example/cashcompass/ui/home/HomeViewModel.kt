package com.example.cashcompass.ui.home

import android.app.Application
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cashcompass.data.PreferencesManager
import com.example.cashcompass.data.Transaction
import com.example.cashcompass.data.TransactionType
import com.example.cashcompass.data.TransactionCategory
import com.example.cashcompass.notifications.NotificationManager
import kotlinx.coroutines.launch
import java.util.*

class HomeViewModel(
    private val preferencesManager: PreferencesManager,
    private val notificationManager: NotificationManager
) : ViewModel() {
    private val _transactions = MutableLiveData<List<Transaction>>()
    val transactions: LiveData<List<Transaction>> = _transactions

    private val _totalBalance = MutableLiveData<Double>()
    val totalBalance: LiveData<Double> = _totalBalance

    private val _totalIncome = MutableLiveData<Double>()
    val totalIncome: LiveData<Double> = _totalIncome

    private val _totalExpenses = MutableLiveData<Double>()
    val totalExpenses: LiveData<Double> = _totalExpenses

    private val _categorySummaries = MutableLiveData<List<CategorySummary>>()
    val categorySummaries: LiveData<List<CategorySummary>> = _categorySummaries

    private val _monthlyBudget = MutableLiveData<Double>()
    val monthlyBudget: LiveData<Double> = _monthlyBudget

    private val _budgetWarning = MutableLiveData<String?>()
    val budgetWarning: LiveData<String?> = _budgetWarning

    init {
        loadTransactions()
        loadBudget()
    }

    private fun loadBudget() {
        _monthlyBudget.value = preferencesManager.getMonthlyBudget()
        updateBudgetWarning()
    }

    private fun updateBudgetWarning() {
        val budget = _monthlyBudget.value ?: 0.0
        val expenses = _totalExpenses.value ?: 0.0

        _budgetWarning.value = when {
            budget <= 0 -> null
            expenses >= budget -> {
                if (preferencesManager.isNotificationEnabled()) {
                    notificationManager.showBudgetAlert(
                        preferencesManager.getContext(),
                        "Monthly Budget",
                        expenses,
                        budget
                    )
                }
                "You have exceeded your monthly budget!"
            }
            expenses >= budget * 0.9 -> {
                if (preferencesManager.isNotificationEnabled()) {
                    notificationManager.showBudgetAlert(
                        preferencesManager.getContext(),
                        "Monthly Budget",
                        expenses,
                        budget
                    )
                }
                "You are close to exceeding your monthly budget!"
            }
            else -> null
        }
    }

    fun setMonthlyBudget(budget: Double) {
        preferencesManager.saveMonthlyBudget(budget)
        _monthlyBudget.value = budget
        updateBudgetWarning()
    }

    private fun checkBudgetWarnings() {
        val monthlyBudget = preferencesManager.getMonthlyBudget()
        val currentMonth = Calendar.getInstance().get(Calendar.MONTH)
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)

        val monthlySpending = transactions.value?.filter { transaction ->
            val transactionCalendar = Calendar.getInstance().apply {
                time = transaction.date
            }
            transaction.type == TransactionType.EXPENSE &&
            transactionCalendar.get(Calendar.MONTH) == currentMonth &&
            transactionCalendar.get(Calendar.YEAR) == currentYear
        }?.sumOf { it.amount } ?: 0.0

        if (monthlyBudget > 0) {
            val percentage = (monthlySpending / monthlyBudget) * 100
            when {
                percentage >= 100 -> {
                    notificationManager.showBudgetAlert(
                        preferencesManager.getContext(),
                        "Monthly Budget",
                        monthlySpending,
                        monthlyBudget
                    )
                }
                percentage >= 80 -> {
                    notificationManager.showBudgetAlert(
                        preferencesManager.getContext(),
                        "Monthly Budget",
                        monthlySpending,
                        monthlyBudget
                    )
                }
            }
        }
    }

    fun loadTransactions() {
        viewModelScope.launch {
            val transactions = preferencesManager.getTransactions()
            _transactions.value = transactions
            
            val currentMonth = Calendar.getInstance().get(Calendar.MONTH)
            val currentYear = Calendar.getInstance().get(Calendar.YEAR)

            // Calculate totals
            var totalIncome = 0.0
            var totalExpenses = 0.0
            val categoryTotals = mutableMapOf<TransactionCategory, Double>()

            for (transaction in transactions) {
                val transactionCalendar = Calendar.getInstance().apply {
                    time = transaction.date
                }
                
                if (transactionCalendar.get(Calendar.MONTH) == currentMonth &&
                    transactionCalendar.get(Calendar.YEAR) == currentYear) {
                    when (transaction.type) {
                        TransactionType.INCOME -> totalIncome += transaction.amount
                        TransactionType.EXPENSE -> {
                            totalExpenses += transaction.amount
                            categoryTotals[transaction.category] = 
                                (categoryTotals[transaction.category] ?: 0.0) + transaction.amount
                        }
                    }
                }
            }

            // Update LiveData
            _totalBalance.value = totalIncome - totalExpenses
            _totalIncome.value = totalIncome
            _totalExpenses.value = totalExpenses

            // Calculate category summaries
            val totalSpent = categoryTotals.values.sum()
            val summaries = categoryTotals.map { (category, amount) ->
                CategorySummary(
                    category = category,
                    amount = amount,
                    percentage = if (totalSpent > 0) (amount / totalSpent) * 100 else 0.0
                )
            }.sortedByDescending { it.amount }

            _categorySummaries.value = summaries

            // Check budget warnings
            val monthlyBudget = preferencesManager.getMonthlyBudget()
            if (monthlyBudget > 0) {
                val percentage = (totalExpenses / monthlyBudget) * 100
                if (percentage >= 100) {
                    _budgetWarning.value = "You've exceeded your monthly budget!"
                } else if (percentage >= 80) {
                    _budgetWarning.value = "You're approaching your monthly budget limit"
                } else {
                    _budgetWarning.value = null
                }
            }
        }
    }

    fun addTransaction(transaction: Transaction) {
        val currentTransactions = _transactions.value?.toMutableList() ?: mutableListOf()
        currentTransactions.add(transaction)
        preferencesManager.saveTransactions(currentTransactions)
        loadTransactions()
    }

    fun deleteTransaction(transaction: Transaction) {
        val currentTransactions = _transactions.value?.toMutableList() ?: mutableListOf()
        currentTransactions.removeIf { it.id == transaction.id }
        preferencesManager.saveTransactions(currentTransactions)
        loadTransactions()
    }
} 