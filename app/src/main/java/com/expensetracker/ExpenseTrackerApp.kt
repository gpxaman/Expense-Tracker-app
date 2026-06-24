package com.expensetracker

import android.app.Application
import com.expensetracker.data.db.AppDatabase
import com.expensetracker.data.repository.TransactionRepository

class ExpenseTrackerApp : Application() {

    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val repository: TransactionRepository by lazy { TransactionRepository(database) }
}
