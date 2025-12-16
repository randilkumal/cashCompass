package com.example.cashcompass.ui.transactions

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.cashcompass.data.PreferencesManager
import com.example.cashcompass.data.Transaction

class TransactionsViewModel(private val preferencesManager: PreferencesManager) : ViewModel() {
    private val _transactions = MutableLiveData<List<Transaction>>()
    val transactions: LiveData<List<Transaction>> = _transactions

    init {
        loadTransactions()
    }

    private fun loadTransactions() {
        _transactions.value = preferencesManager.getTransactions()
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

    fun editTransaction(updatedTransaction: Transaction) {
        val currentTransactions = _transactions.value?.toMutableList() ?: mutableListOf()
        val index = currentTransactions.indexOfFirst { it.id == updatedTransaction.id }
        if (index != -1) {
            currentTransactions[index] = updatedTransaction
            preferencesManager.saveTransactions(currentTransactions)
            loadTransactions()
        }
    }
} 