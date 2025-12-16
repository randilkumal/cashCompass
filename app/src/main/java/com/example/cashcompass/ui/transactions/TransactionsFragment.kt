package com.example.cashcompass.ui.transactions

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.cashcompass.CashCompassApplication
import com.example.cashcompass.R
import com.example.cashcompass.data.Transaction
import com.example.cashcompass.data.TransactionCategory
import com.example.cashcompass.data.TransactionType
import com.example.cashcompass.ui.ViewModelFactory
import com.example.cashcompass.databinding.DialogAddTransactionBinding
import com.example.cashcompass.databinding.FragmentTransactionsBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class TransactionsFragment : Fragment() {
    private var _binding: FragmentTransactionsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TransactionsViewModel by viewModels { ViewModelFactory((requireActivity().application as CashCompassApplication).preferencesManager) }
    private lateinit var adapter: TransactionAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTransactionsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupObservers()
        setupUI()
    }

    private fun setupRecyclerView() {
        adapter = TransactionAdapter(
            onDeleteClick = { transaction ->
                showDeleteConfirmationDialog(transaction)
            },
            onEditClick = { transaction ->
                showEditTransactionDialog(transaction)
            }
        )
        binding.transactionsList.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = this@TransactionsFragment.adapter
        }
    }

    private fun setupObservers() {
        viewModel.transactions.observe(viewLifecycleOwner) { transactions ->
            adapter.submitList(transactions)
        }
    }

    private fun setupUI() {
        binding.fabAddTransaction.setOnClickListener {
            showAddTransactionDialog()
        }
    }

    private fun showAddTransactionDialog() {
        val dialogBinding = DialogAddTransactionBinding.inflate(layoutInflater)
        
        // Setup category dropdown
        val categories = TransactionCategory.values().map { it.name }
        val categoryAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, categories)
        dialogBinding.categoryDropdown.setAdapter(categoryAdapter)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Add Transaction")
            .setView(dialogBinding.root)
            .setPositiveButton("Save") { _, _ ->
                val title = dialogBinding.titleInput.text.toString()
                val amount = dialogBinding.amountInput.text.toString()
                val type = if (dialogBinding.incomeRadio.isChecked) TransactionType.INCOME else TransactionType.EXPENSE
                val category = TransactionCategory.fromString(dialogBinding.categoryDropdown.text.toString())

                if (Transaction.validate(title, amount)) {
                    val transaction = Transaction(
                        title = title,
                        amount = amount.toDouble(),
                        type = type,
                        category = category
                    )
                    viewModel.addTransaction(transaction)
                } else {
                    Toast.makeText(requireContext(), "Please enter valid title and amount", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showDeleteConfirmationDialog(transaction: Transaction) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Delete Transaction")
            .setMessage("Are you sure you want to delete this transaction?")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteTransaction(transaction)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showEditTransactionDialog(transaction: Transaction) {
        val dialogBinding = DialogAddTransactionBinding.inflate(layoutInflater)
        
        // Setup category dropdown
        val categories = TransactionCategory.values().map { it.name }
        val categoryAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, categories)
        dialogBinding.categoryDropdown.setAdapter(categoryAdapter)

        // Pre-fill the fields with existing transaction data
        dialogBinding.titleInput.setText(transaction.title)
        dialogBinding.amountInput.setText(transaction.amount.toString())
        dialogBinding.categoryDropdown.setText(transaction.category.name, false)
        if (transaction.type == TransactionType.INCOME) {
            dialogBinding.incomeRadio.isChecked = true
        } else {
            dialogBinding.expenseRadio.isChecked = true
        }

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Edit Transaction")
            .setView(dialogBinding.root)
            .setPositiveButton("Save") { _, _ ->
                val title = dialogBinding.titleInput.text.toString()
                val amount = dialogBinding.amountInput.text.toString()
                val type = if (dialogBinding.incomeRadio.isChecked) TransactionType.INCOME else TransactionType.EXPENSE
                val category = TransactionCategory.fromString(dialogBinding.categoryDropdown.text.toString())

                if (Transaction.validate(title, amount)) {
                    val updatedTransaction = transaction.copy(
                        title = title,
                        amount = amount.toDouble(),
                        type = type,
                        category = category
                    )
                    viewModel.editTransaction(updatedTransaction)
                } else {
                    Toast.makeText(requireContext(), "Please enter valid title and amount", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
} 