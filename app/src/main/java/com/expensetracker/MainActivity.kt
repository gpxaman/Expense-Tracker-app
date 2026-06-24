package com.expensetracker

import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.expensetracker.data.db.TransactionEntity
import com.expensetracker.data.preferences.PreferencesManager
import com.expensetracker.ui.navigation.BottomNavBar
import com.expensetracker.ui.navigation.BottomNavItem
import com.expensetracker.ui.navigation.MainNavigation
import com.expensetracker.ui.screens.addtransaction.AddTransactionSheet
import com.expensetracker.ui.screens.home.HomeViewModel
import com.expensetracker.ui.screens.stats.StatsViewModel
import com.expensetracker.ui.theme.AccentBlue
import com.expensetracker.ui.theme.ExpenseTrackerTheme
import com.expensetracker.ui.theme.OffWhite
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var preferencesManager: PreferencesManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        preferencesManager = PreferencesManager(applicationContext)

        setContent {
            ExpenseTrackerTheme {
                val app = application as ExpenseTrackerApp
                val repository = app.repository
                val homeViewModel: HomeViewModel = viewModel()
                val statsViewModel: StatsViewModel = viewModel()
                val currencySymbol by preferencesManager.currencySymbol.collectAsState(initial = "\u20B9")
                val scope = rememberCoroutineScope()

                var selectedTab by rememberSaveable { mutableStateOf(BottomNavItem.HOME) }
                var showBottomSheet by remember { mutableStateOf(false) }
                var editingTransactionId by remember { mutableStateOf<Long?>(null) }

                val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

                val onFabClick = {
                    editingTransactionId = null
                    showBottomSheet = true
                }

                val onSaveTransaction: (TransactionEntity) -> Unit = { transaction ->
                    scope.launch {
                        if (transaction.id == 0L) {
                            repository.insert(transaction)
                        } else {
                            repository.update(transaction)
                        }
                        hapticFeedback()
                        showBottomSheet = false
                        statsViewModel.loadStats()
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        BottomNavBar(
                            selectedTab = selectedTab,
                            onTabSelected = { selectedTab = it }
                        )
                    },
                    floatingActionButton = {
                        FloatingActionButton(
                            onClick = onFabClick,
                            containerColor = AccentBlue,
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Add transaction",
                                tint = OffWhite
                            )
                        }
                    }
                ) { paddingValues ->
                    MainNavigation(
                        selectedTab = selectedTab,
                        homeViewModel = homeViewModel,
                        statsViewModel = statsViewModel,
                        repository = repository,
                        preferencesManager = preferencesManager,
                        currencySymbol = currencySymbol,
                        onAddTransaction = onFabClick,
                        onTransactionClick = { id ->
                            editingTransactionId = id
                            showBottomSheet = true
                        },
                        modifier = Modifier.padding(paddingValues)
                    )
                }

                if (showBottomSheet) {
                    var existingTransaction by remember { mutableStateOf<TransactionEntity?>(null) }
                    LaunchedEffect(editingTransactionId) {
                        if (editingTransactionId != null) {
                            existingTransaction = repository.getTransactionById(editingTransactionId!!)
                        } else {
                            existingTransaction = null
                        }
                    }

                    ModalBottomSheet(
                        onDismissRequest = { showBottomSheet = false },
                        sheetState = sheetState,
                        containerColor = OffWhite,
                        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
                    ) {
                        AddTransactionSheet(
                            existingTransaction = existingTransaction,
                            onSave = onSaveTransaction,
                            onDismiss = { showBottomSheet = false }
                        )
                    }
                }
            }
        }
    }

    private fun hapticFeedback() {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = getSystemService(VIBRATOR_MANAGER_SERVICE) as VibratorManager
            manager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(VIBRATOR_SERVICE) as Vibrator
        }
        vibrator.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
    }
}
