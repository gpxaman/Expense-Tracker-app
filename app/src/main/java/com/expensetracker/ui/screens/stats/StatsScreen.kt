package com.expensetracker.ui.screens.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.expensetracker.ui.components.BarChart
import com.expensetracker.ui.components.DonutChart
import com.expensetracker.ui.theme.AccentBlue
import com.expensetracker.ui.theme.ExpenseRed
import com.expensetracker.ui.theme.IncomeGreen
import com.expensetracker.ui.theme.LightGrayBorder
import com.expensetracker.ui.theme.MediumGray
import com.expensetracker.ui.theme.NearBlack
import com.expensetracker.ui.theme.OffWhite
import com.expensetracker.util.DateUtils
import androidx.compose.ui.graphics.Color

@Composable
fun StatsScreen(
    uiState: StatsUiState,
    onNavigateMonth: (Int) -> Unit,
    onToggleType: () -> Unit,
    modifier: Modifier = Modifier,
    currencySymbol: String = "\u20B9"
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(OffWhite)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = { onNavigateMonth(-1) }) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Previous month",
                    tint = NearBlack
                )
            }
            Text(
                text = DateUtils.getMonthYearString(uiState.selectedYear, uiState.selectedMonth),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = NearBlack
            )
            IconButton(onClick = { onNavigateMonth(1) }) {
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = "Next month",
                    tint = NearBlack
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = LightGrayBorder.copy(alpha = 0.3f)
            ) {
                Row(
                    modifier = Modifier.padding(4.dp)
                ) {
                    TypeToggle(
                        text = "Expenses",
                        isSelected = uiState.showExpenses,
                        color = ExpenseRed,
                        onClick = { if (!uiState.showExpenses) onToggleType() }
                    )
                    TypeToggle(
                        text = "Income",
                        isSelected = !uiState.showExpenses,
                        color = IncomeGreen,
                        onClick = { if (uiState.showExpenses) onToggleType() }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = if (uiState.showExpenses) "Expenses by Category" else "Income by Category",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = NearBlack
                )
                Spacer(modifier = Modifier.height(16.dp))
                DonutChart(
                    categories = uiState.categoryBreakdown,
                    currencySymbol = currencySymbol
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Daily Spending",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = NearBlack
                )
                Spacer(modifier = Modifier.height(16.dp))
                BarChart(
                    dailyTotals = uiState.dailyTotals,
                    currencySymbol = currencySymbol
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun TypeToggle(
    text: String,
    isSelected: Boolean,
    color: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clickable(onClick = onClick),
        color = if (isSelected) color else OffWhite,
        shape = RoundedCornerShape(16.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (isSelected) OffWhite else NearBlack,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
        )
    }
}
