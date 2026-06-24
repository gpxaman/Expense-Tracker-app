package com.expensetracker.ui.screens.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.expensetracker.ExpenseTrackerApp
import com.expensetracker.data.db.TransactionEntity
import com.expensetracker.data.repository.TransactionRepository
import com.expensetracker.model.TransactionType
import com.expensetracker.util.DateUtils
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar

data class HomeUiState(
    val selectedYear: Int = Calendar.getInstance().get(Calendar.YEAR),
    val selectedMonth: Int = Calendar.getInstance().get(Calendar.MONTH),
    val transactions: List<TransactionEntity> = emptyList(),
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val groupedTransactions: Map<String, List<TransactionEntity>> = emptyMap()
)

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TransactionRepository =
        (application as ExpenseTrackerApp).repository

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val monthParams = MutableStateFlow(
        Pair(
            Calendar.getInstance().get(Calendar.YEAR),
            Calendar.getInstance().get(Calendar.MONTH)
        )
    )

    @OptIn(ExperimentalCoroutinesApi::class)
    init {
        viewModelScope.launch {
            monthParams.flatMapLatest { (year, month) ->
                val startOfMonth = DateUtils.getStartOfMonthMillis(year, month)
                val startOfNextMonth = DateUtils.getStartOfNextMonthMillis(year, month)
                repository.getTransactionsForMonth(startOfMonth, startOfNextMonth)
            }.collect { transactions ->
                val income = transactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
                val expense = transactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
                val grouped = transactions
                    .groupBy { DateUtils.getDateLabel(it.date) }
                    .toMap()

                _uiState.update {
                    it.copy(
                        transactions = transactions,
                        totalIncome = income,
                        totalExpense = expense,
                        groupedTransactions = grouped
                    )
                }
            }
        }
    }

    fun navigateMonth(direction: Int) {
        val (year, month) = monthParams.value
        val cal = Calendar.getInstance()
        cal.set(year, month, 1)
        cal.add(Calendar.MONTH, direction)
        monthParams.value = Pair(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH))
        _uiState.update {
            it.copy(
                selectedYear = cal.get(Calendar.YEAR),
                selectedMonth = cal.get(Calendar.MONTH)
            )
        }
    }

    fun deleteTransaction(id: Long) {
        viewModelScope.launch {
            repository.deleteById(id)
        }
    }
}
