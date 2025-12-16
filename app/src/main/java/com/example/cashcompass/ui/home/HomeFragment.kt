package com.example.cashcompass.ui.home

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.cashcompass.CashCompassApplication
import com.example.cashcompass.R
import com.example.cashcompass.data.Transaction
import com.example.cashcompass.data.TransactionCategory
import com.example.cashcompass.data.TransactionType
import com.example.cashcompass.databinding.FragmentHomeBinding
import com.example.cashcompass.databinding.DialogSetBudgetBinding
import com.example.cashcompass.ui.ViewModelFactory
import com.github.mikephil.charting.animation.Easing
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.formatter.PercentFormatter
import com.github.mikephil.charting.utils.ColorTemplate
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModels { ViewModelFactory((requireActivity().application as CashCompassApplication).preferencesManager) }
    private lateinit var categoryAdapter: CategorySummaryAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupObservers()
        setupUI()
    }

    override fun onResume() {
        super.onResume()
        // Reload data when fragment becomes visible
        viewModel.loadTransactions()
    }

    private fun setupRecyclerView() {
        categoryAdapter = CategorySummaryAdapter()
        binding.categoryList.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = categoryAdapter
        }
    }

    private fun setupObservers() {
        viewModel.totalBalance.observe(viewLifecycleOwner) { balance ->
            binding.totalBalance.text = String.format("$%.2f", balance)
        }

        viewModel.totalIncome.observe(viewLifecycleOwner) { income ->
            binding.totalIncome.text = String.format("$%.2f", income)
        }

        viewModel.totalExpenses.observe(viewLifecycleOwner) { expenses ->
            binding.totalExpenses.text = String.format("$%.2f", expenses)
        }

        viewModel.monthlyBudget.observe(viewLifecycleOwner) { budget ->
            binding.monthlyBudget.text = String.format("$%.2f", budget)
            updateBudgetProgress(budget)
        }

        viewModel.budgetWarning.observe(viewLifecycleOwner) { warning ->
            binding.budgetWarning.text = warning
            binding.budgetWarning.visibility = if (warning != null) View.VISIBLE else View.GONE
        }

        viewModel.transactions.observe(viewLifecycleOwner) { transactions ->
            updateCategoryChart(transactions)
            updateBalanceChart(transactions)
        }

        viewModel.categorySummaries.observe(viewLifecycleOwner) { summaries ->
            categoryAdapter.submitList(summaries)
        }
    }

    private fun setupUI() {
        // Setup balance chart
        binding.balanceChart.apply {
            description.isEnabled = false
            isDrawHoleEnabled = true
            setHoleColor(Color.WHITE)
            setTransparentCircleRadius(61f)
            setTransparentCircleColor(Color.WHITE)
            setTransparentCircleAlpha(110)
            holeRadius = 58f
            transparentCircleRadius = 61f
            setDrawCenterText(true)
            centerText = "Income vs Expenses"
            setCenterTextSize(14f)
            rotationAngle = 0f
            isRotationEnabled = true
            isHighlightPerTapEnabled = true
            setEntryLabelColor(Color.WHITE)
            setEntryLabelTextSize(12f)
            setDrawEntryLabels(false)
            legend.isEnabled = true
            legend.textSize = 12f
            legend.formSize = 12f
            legend.formToTextSpace = 5f
            legend.xEntrySpace = 10f
            legend.yEntrySpace = 5f
            legend.verticalAlignment = com.github.mikephil.charting.components.Legend.LegendVerticalAlignment.BOTTOM
            legend.horizontalAlignment = com.github.mikephil.charting.components.Legend.LegendHorizontalAlignment.CENTER
            legend.orientation = com.github.mikephil.charting.components.Legend.LegendOrientation.HORIZONTAL
            animateY(1400, Easing.EaseInOutQuad)
        }

        binding.setBudgetButton.setOnClickListener {
            showSetBudgetDialog()
        }
    }

    private fun showSetBudgetDialog() {
        val dialogBinding = DialogSetBudgetBinding.inflate(layoutInflater)
        
        // Pre-fill with current budget if exists
        viewModel.monthlyBudget.value?.let { budget ->
            if (budget > 0) {
                dialogBinding.budgetInput.setText(budget.toString())
            }
        }

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Set Monthly Budget")
            .setView(dialogBinding.root)
            .setPositiveButton("Save") { _, _ ->
                val budgetText = dialogBinding.budgetInput.text.toString()
                if (budgetText.isNotEmpty()) {
                    try {
                        val budget = budgetText.toDouble()
                        if (budget > 0) {
                            viewModel.setMonthlyBudget(budget)
                        } else {
                            Toast.makeText(requireContext(), "Budget must be greater than 0", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: NumberFormatException) {
                        Toast.makeText(requireContext(), "Please enter a valid amount", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun updateBudgetProgress(budget: Double) {
        val expenses = viewModel.totalExpenses.value ?: 0.0
        val progress = if (budget > 0) (expenses / budget * 100).toInt() else 0
        binding.budgetProgress.progress = progress.coerceAtMost(100)
    }

    private fun updateCategoryChart(transactions: List<Transaction>) {
        val categoryTotals = mutableMapOf<TransactionCategory, Float>()
        
        // Calculate totals for each category
        transactions.filter { it.type == TransactionType.EXPENSE }
            .forEach { transaction ->
                val currentTotal = categoryTotals[transaction.category] ?: 0f
                categoryTotals[transaction.category] = currentTotal + transaction.amount.toFloat()
            }

        if (categoryTotals.isEmpty()) {
            binding.categoryChart.clear()
            binding.categoryChart.invalidate()
            return
        }

        // Create pie chart entries
        val entries = categoryTotals.map { (category, amount) ->
            PieEntry(amount, category.name)
        }

        val dataSet = PieDataSet(entries, "Expenses by Category").apply {
            colors = ColorTemplate.MATERIAL_COLORS.toList()
            valueTextSize = 12f
            valueTextColor = Color.WHITE
            valueFormatter = PercentFormatter(binding.categoryChart)
            valueLinePart1Length = 0.4f
            valueLinePart2Length = 0.4f
            yValuePosition = PieDataSet.ValuePosition.OUTSIDE_SLICE
        }

        binding.categoryChart.data = PieData(dataSet).apply {
            setValueTextSize(12f)
            setValueTextColor(Color.WHITE)
            setValueFormatter(PercentFormatter(binding.categoryChart))
        }
        
        binding.categoryChart.invalidate()
    }

    private fun updateBalanceChart(transactions: List<Transaction>) {
        var income = 0.0
        var expenses = 0.0
        
        transactions.forEach { transaction ->
            when (transaction.type) {
                TransactionType.INCOME -> income += transaction.amount
                TransactionType.EXPENSE -> expenses += transaction.amount
            }
        }
        
        val total = income + expenses

        if (total <= 0) {
            binding.balanceChart.clear()
            binding.balanceChart.invalidate()
            return
        }

        val entries = listOf(
            PieEntry(income.toFloat(), "Income"),
            PieEntry(expenses.toFloat(), "Expenses")
        )

        val dataSet = PieDataSet(entries, "Income vs Expenses").apply {
            colors = listOf(
                Color.parseColor("#4CAF50"),  // Green for income
                Color.parseColor("#F44336")   // Red for expenses
            )
            valueTextSize = 12f
            valueTextColor = Color.WHITE
            valueFormatter = PercentFormatter(binding.balanceChart)
            valueLinePart1Length = 0.4f
            valueLinePart2Length = 0.4f
            yValuePosition = PieDataSet.ValuePosition.OUTSIDE_SLICE
        }

        binding.balanceChart.data = PieData(dataSet).apply {
            setValueTextSize(12f)
            setValueTextColor(Color.WHITE)
            setValueFormatter(PercentFormatter(binding.balanceChart))
        }
        
        binding.balanceChart.invalidate()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
} 