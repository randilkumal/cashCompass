package com.example.cashcompass.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.cashcompass.data.TransactionCategory
import com.example.cashcompass.databinding.ItemCategorySummaryBinding

data class CategorySummary(
    val category: TransactionCategory,
    val amount: Double,
    val percentage: Double
)

class CategorySummaryAdapter : RecyclerView.Adapter<CategorySummaryAdapter.CategoryViewHolder>() {
    private var summaries: List<CategorySummary> = emptyList()

    fun submitList(newSummaries: List<CategorySummary>) {
        summaries = newSummaries
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        val binding = ItemCategorySummaryBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CategoryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        holder.bind(summaries[position])
    }

    override fun getItemCount() = summaries.size

    class CategoryViewHolder(
        private val binding: ItemCategorySummaryBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(summary: CategorySummary) {
            binding.categoryName.text = summary.category.name
            binding.categoryAmount.text = String.format("$%.2f", summary.amount)
            binding.categoryPercentage.text = String.format("%.1f%%", summary.percentage)
        }
    }
} 