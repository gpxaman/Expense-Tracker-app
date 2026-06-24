package com.expensetracker.ui.screens.stats

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.expensetracker.ExpenseTrackerApp
import com.expensetracker.data.db.TransactionDao
import com.expensetracker.data.db.TransactionEntity
import com.expensetracker.data.repository.TransactionRepository
import com.expensetracker.model.Category
import com.expensetracker.model.TransactionType
import com.expensetracker.util.DateUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar

data class CategoryBreakdown(
    val category: Category,
    val total: Double,
    val percentage: Float
)

data class DailyTotal(
    val day: Int,
    val total: Double
)

data class StatsUiState(
    val selectedYear: Int = Calendar.getInstance().get(Calendar.YEAR),
    val selectedMonth: Int = Calendar.getInstance().get(Calendar.MONTH),
    val showExpenses: Boolean = true,
    val categoryBreakdown: List<CategoryBreakdown> = emptyList(),
    val dailyTotals: List<DailyTotal> = emptyList(),
    val totalAmount: Double = 0.0
)

class StatsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TransactionRepository =
        (application as ExpenseTrackerApp).repository

    private val _uiState = MutableStateFlow(StatsUiState())
    val uiState: StateFlow<StatsUiState> = _uiState.asStateFlow()

    init {
        loadStats()
    }

    fun navigateMonth(direction: Int) {
        _uiState.update { state ->
            val cal = Calendar.getInstance()
            cal.set(state.selectedYear, state.selectedMonth, 1)
            cal.add(Calendar.MONTH, direction)
            state.copy(
                selectedYear = cal.get(Calendar.YEAR),
                selectedMonth = cal.get(Calendar.MONTH)
            )
        }
        loadStats()
    }

    fun toggleType() {
        _uiState.update { it.copy(showExpenses = !it.showExpenses) }
        loadStats()
    }

    fun loadStats() {
        viewModelScope.launch {
            val state = _uiState.value
            val type = if (state.showExpenses) TransactionType.EXPENSE else TransactionType.INCOME
            val startOfMonth = DateUtils.getStartOfMonthMillis(state.selectedYear, state.selectedMonth)
            val startOfNextMonth = DateUtils.getStartOfNextMonthMillis(state.selectedYear, state.selectedMonth)

            val categoryTotals = repository.getCategoryTotalsForMonth(type, startOfMonth, startOfNextMonth)
            val totalAmount = categoryTotals.sumOf { it.total }

            val breakdown = categoryTotals.map { ct ->
                CategoryBreakdown(
                    category = ct.category,
                    total = ct.total,
                    percentage = if (totalAmount > 0) (ct.total / totalAmount).toFloat() else 0f
                )
            }

            val transactions = repository.getTransactionsForMonthList(startOfMonth, startOfNextMonth)
            val typeTransactions = transactions.filter { it.type == type }

            val daysInMonth = DateUtils.getDaysInMonth(state.selectedYear, state.selectedMonth)
            val dailyTotals = (1..daysInMonth).map { day ->
                val cal = Calendar.getInstance()
                cal.set(state.selectedYear, state.selectedMonth, day)
                val dayStart = DateUtils.getStartOfDayMillis(cal.timeInMillis)
                val dayEnd = DateUtils.getEndOfDayMillis(cal.timeInMillis)
                val dayTotal = typeTransactions
                    .filter { it.date in dayStart..dayEnd }
                    .sumOf { it.amount }
                DailyTotal(day = day, total = dayTotal)
            }

            _uiState.update {
                it.copy(
                    categoryBreakdown = breakdown,
                    dailyTotals = dailyTotals,
                    totalAmount = totalAmount
                )
            }
        }
    }
}
