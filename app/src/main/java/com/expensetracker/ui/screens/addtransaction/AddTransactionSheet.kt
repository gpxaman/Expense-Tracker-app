package com.expensetracker.ui.screens.addtransaction

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.expensetracker.data.db.TransactionEntity
import com.expensetracker.model.Category
import com.expensetracker.model.TransactionType
import com.expensetracker.ui.components.CategoryPicker
import com.expensetracker.ui.theme.AccentBlue
import com.expensetracker.ui.theme.ExpenseRed
import com.expensetracker.ui.theme.IncomeGreen
import com.expensetracker.ui.theme.LightGrayBorder
import com.expensetracker.ui.theme.MediumGray
import com.expensetracker.ui.theme.NearBlack
import com.expensetracker.ui.theme.OffWhite
import com.expensetracker.util.DateUtils
import androidx.compose.ui.graphics.Color

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionSheet(
    existingTransaction: TransactionEntity? = null,
    onSave: (TransactionEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val isEditing = existingTransaction != null
    var type by remember { mutableStateOf(existingTransaction?.type ?: TransactionType.EXPENSE) }
    var amountText by remember {
        mutableStateOf(
            if (existingTransaction != null) {
                String.format("%.2f", existingTransaction.amount)
            } else ""
        )
    }
    var selectedCategory by remember {
        mutableStateOf(existingTransaction?.category ?: Category.FOOD)
    }
    var note by remember { mutableStateOf(existingTransaction?.note ?: "") }
    var showDatePicker by remember { mutableStateOf(false) }
    var selectedDate by remember {
        mutableStateOf(existingTransaction?.date ?: System.currentTimeMillis())
    }

    val categories = if (type == TransactionType.EXPENSE) Category.expenseCategories() else Category.incomeCategories()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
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
                        text = "Expense",
                        isSelected = type == TransactionType.EXPENSE,
                        color = ExpenseRed,
                        onClick = {
                            type = TransactionType.EXPENSE
                            if (selectedCategory !in Category.expenseCategories()) {
                                selectedCategory = Category.FOOD
                            }
                        }
                    )
                    TypeToggle(
                        text = "Income",
                        isSelected = type == TransactionType.INCOME,
                        color = IncomeGreen,
                        onClick = {
                            type = TransactionType.INCOME
                            if (selectedCategory !in Category.incomeCategories()) {
                                selectedCategory = Category.SALARY
                            }
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = amountText,
            onValueChange = { value ->
                if (value.isEmpty() || value.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                    amountText = value
                }
            },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(
                    text = "Enter amount",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MediumGray
                )
            },
            textStyle = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold,
                color = NearBlack
            ),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AccentBlue,
                unfocusedBorderColor = LightGrayBorder,
                cursorColor = AccentBlue
            )
        )

        Spacer(modifier = Modifier.height(20.dp))

        CategoryPicker(
            categories = categories,
            selectedCategory = selectedCategory,
            onCategorySelected = { selectedCategory = it }
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = note,
            onValueChange = { note = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Add a note (optional)", color = MediumGray) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = AccentBlue,
                unfocusedBorderColor = LightGrayBorder,
                cursorColor = AccentBlue
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showDatePicker = true },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.CalendarMonth,
                contentDescription = "Select date",
                tint = MediumGray,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (DateUtils.getStartOfDayMillis(selectedDate) == DateUtils.getStartOfDayMillis(System.currentTimeMillis())) {
                    "Today"
                } else {
                    DateUtils.formatDateForDisplay(selectedDate)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = NearBlack
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                val amount = amountText.toDoubleOrNull() ?: return@Button
                val transaction = TransactionEntity(
                    id = existingTransaction?.id ?: 0,
                    amount = amount,
                    type = type,
                    category = selectedCategory,
                    note = note.trim(),
                    date = selectedDate
                )
                onSave(transaction)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
            shape = RoundedCornerShape(12.dp),
            enabled = amountText.isNotBlank() && amountText.toDoubleOrNull() != null && (amountText.toDoubleOrNull() ?: 0.0) > 0
        ) {
            Text(
                text = if (isEditing) "Update" else "Save",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = selectedDate)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { selectedDate = it }
                    showDatePicker = false
                }) {
                    Text("OK", color = AccentBlue)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel", color = MediumGray)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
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
            .clip(RoundedCornerShape(16.dp))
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
