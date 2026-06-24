package com.expensetracker.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.expensetracker.model.Category
import com.expensetracker.model.TransactionType

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val amount: Double,
    val type: TransactionType,
    val category: Category,
    val note: String = "",
    val date: Long,
    val createdAt: Long = System.currentTimeMillis()
)
