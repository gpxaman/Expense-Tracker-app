package com.expensetracker.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import com.expensetracker.data.preferences.PreferencesManager
import com.expensetracker.data.repository.TransactionRepository
import com.expensetracker.ui.screens.home.HomeScreen
import com.expensetracker.ui.screens.home.HomeViewModel
import com.expensetracker.ui.screens.stats.StatsScreen
import com.expensetracker.ui.screens.stats.StatsViewModel
import com.expensetracker.ui.screens.settings.SettingsScreen
import com.expensetracker.ui.theme.NearBlack
import com.expensetracker.ui.theme.OffWhite

enum class BottomNavItem(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("Home", Icons.Filled.Home, Icons.Outlined.Home),
    STATS("Stats", Icons.Filled.BarChart, Icons.Outlined.BarChart),
    SETTINGS("Settings", Icons.Filled.Settings, Icons.Outlined.Settings)
}

@Composable
fun BottomNavBar(
    selectedTab: BottomNavItem,
    onTabSelected: (BottomNavItem) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        modifier = modifier,
        containerColor = OffWhite,
        tonalElevation = androidx.compose.ui.unit.dp.times(0)
    ) {
        BottomNavItem.entries.forEach { item ->
            val isSelected = selectedTab == item
            NavigationBarItem(
                selected = isSelected,
                onClick = { onTabSelected(item) },
                icon = {
                    Icon(
                        imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.label
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                    )
                },
                colors = androidx.compose.material3.NavigationBarItemDefaults.colors(
                    selectedIconColor = NearBlack,
                    unselectedIconColor = NearBlack.copy(alpha = 0.4f),
                    selectedTextColor = NearBlack,
                    unselectedTextColor = NearBlack.copy(alpha = 0.4f),
                    indicatorColor = OffWhite
                )
            )
        }
    }
}

@Composable
fun MainNavigation(
    selectedTab: BottomNavItem,
    homeViewModel: HomeViewModel,
    statsViewModel: StatsViewModel,
    repository: TransactionRepository,
    preferencesManager: PreferencesManager,
    currencySymbol: String,
    onAddTransaction: () -> Unit,
    onTransactionClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    when (selectedTab) {
        BottomNavItem.HOME -> {
            HomeScreen(
                uiState = homeViewModel.uiState.value,
                onNavigateMonth = { homeViewModel.navigateMonth(it) },
                onAddTransaction = onAddTransaction,
                onTransactionClick = { transaction -> onTransactionClick(transaction.id) },
                onDeleteTransaction = { homeViewModel.deleteTransaction(it) },
                modifier = modifier,
                currencySymbol = currencySymbol
            )
        }
        BottomNavItem.STATS -> {
            StatsScreen(
                uiState = statsViewModel.uiState.value,
                onNavigateMonth = { statsViewModel.navigateMonth(it) },
                onToggleType = { statsViewModel.toggleType() },
                modifier = modifier,
                currencySymbol = currencySymbol
            )
        }
        BottomNavItem.SETTINGS -> {
            SettingsScreen(
                repository = repository,
                preferencesManager = preferencesManager,
                modifier = modifier
            )
        }
    }
}
