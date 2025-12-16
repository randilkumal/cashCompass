package com.example.cashcompass.ui.transactions

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.cashcompass.data.Transaction
import com.example.cashcompass.data.TransactionType
import com.example.cashcompass.databinding.ItemTransactionBinding

class TransactionAdapter(
    private val onDeleteClick: (Transaction) -> Unit,
    private val onEditClick: (Transaction) -> Unit
) : ListAdapter<Transaction, TransactionAdapter.TransactionViewHolder>(TransactionDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val binding = ItemTransactionBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TransactionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class TransactionViewHolder(
        private val binding: ItemTransactionBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(transaction: Transaction) {
            binding.transactionTitle.text = transaction.title
            binding.transactionCategory.text = transaction.category.name
            binding.transactionDate.text = transaction.getFormattedDate()
            binding.transactionAmount.text = transaction.getFormattedAmount()
            binding.transactionAmount.setTextColor(
                binding.root.context.getColor(
                    if (transaction.type == TransactionType.INCOME)
                        com.example.cashcompass.R.color.income_green
                    else
                        com.example.cashcompass.R.color.expense_red
                )
            )

            binding.deleteButton.setOnClickListener {
                onDeleteClick(transaction)
            }

            binding.editButton.setOnClickListener {
                onEditClick(transaction)
            }
        }
    }

    private class TransactionDiffCallback : DiffUtil.ItemCallback<Transaction>() {
        override fun areItemsTheSame(oldItem: Transaction, newItem: Transaction): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Transaction, newItem: Transaction): Boolean {
            return oldItem == newItem
        }
    }
} 