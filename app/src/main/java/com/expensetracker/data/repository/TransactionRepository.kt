package com.expensetracker.data.repository

import com.expensetracker.data.db.AppDatabase
import com.expensetracker.data.db.TransactionDao
import com.expensetracker.data.db.TransactionEntity
import com.expensetracker.model.Category
import com.expensetracker.model.TransactionType
import kotlinx.coroutines.flow.Flow

class TransactionRepository(private val database: AppDatabase) {

    private val dao: TransactionDao = database.transactionDao()

    fun getAllTransactions(): Flow<List<TransactionEntity>> = dao.getAllTransactions()

    suspend fun getAllTransactionsList(): List<TransactionEntity> = dao.getAllTransactionsList()

    fun getTransactionsForMonth(startOfMonth: Long, startOfNextMonth: Long): Flow<List<TransactionEntity>> =
        dao.getTransactionsForMonth(startOfMonth, startOfNextMonth)

    suspend fun getTransactionsForMonthList(startOfMonth: Long, startOfNextMonth: Long): List<TransactionEntity> =
        dao.getTransactionsForMonthList(startOfMonth, startOfNextMonth)

    suspend fun getTransactionById(id: Long): TransactionEntity? = dao.getTransactionById(id)

    suspend fun insert(transaction: TransactionEntity): Long = dao.insert(transaction)

    suspend fun update(transaction: TransactionEntity) = dao.update(transaction)

    suspend fun delete(transaction: TransactionEntity) = dao.delete(transaction)

    suspend fun deleteById(id: Long) = dao.deleteById(id)

    suspend fun deleteAll() = dao.deleteAll()

    suspend fun getTotalForMonth(type: TransactionType, startOfMonth: Long, startOfNextMonth: Long): Double =
        dao.getTotalForMonth(type, startOfMonth, startOfNextMonth) ?: 0.0

    suspend fun getCategoryTotalsForMonth(type: TransactionType, startOfMonth: Long, startOfNextMonth: Long): List<TransactionDao.CategoryTotal> =
        dao.getCategoryTotalsForMonth(type, startOfMonth, startOfNextMonth)

    suspend fun getTotalForDay(type: TransactionType, dayStart: Long, dayEnd: Long): Double =
        dao.getTotalForDay(type, dayStart, dayEnd) ?: 0.0
}
