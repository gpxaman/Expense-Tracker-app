package com.expensetracker.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.expensetracker.model.Category
import com.expensetracker.model.TransactionType
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Query("SELECT * FROM transactions ORDER BY date DESC, id DESC")
    fun getAllTransactions(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions ORDER BY date DESC, id DESC")
    suspend fun getAllTransactionsList(): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE date >= :startOfMonth AND date < :startOfNextMonth ORDER BY date DESC, id DESC")
    fun getTransactionsForMonth(startOfMonth: Long, startOfNextMonth: Long): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE date >= :startOfMonth AND date < :startOfNextMonth ORDER BY date DESC, id DESC")
    suspend fun getTransactionsForMonthList(startOfMonth: Long, startOfNextMonth: Long): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getTransactionById(id: Long): TransactionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: TransactionEntity): Long

    @Update
    suspend fun update(transaction: TransactionEntity)

    @Delete
    suspend fun delete(transaction: TransactionEntity)

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM transactions")
    suspend fun deleteAll()

    @Query("SELECT SUM(amount) FROM transactions WHERE type = :type AND date >= :startOfMonth AND date < :startOfNextMonth")
    suspend fun getTotalForMonth(type: TransactionType, startOfMonth: Long, startOfNextMonth: Long): Double?

    @Query("SELECT category, SUM(amount) as total FROM transactions WHERE type = :type AND date >= :startOfMonth AND date < :startOfNextMonth GROUP BY category ORDER BY total DESC")
    suspend fun getCategoryTotalsForMonth(type: TransactionType, startOfMonth: Long, startOfNextMonth: Long): List<CategoryTotal>

    @Query("SELECT SUM(amount) FROM transactions WHERE type = :type AND date >= :dayStart AND date < :dayEnd")
    suspend fun getTotalForDay(type: TransactionType, dayStart: Long, dayEnd: Long): Double?

    data class CategoryTotal(
        val category: Category,
        val total: Double
    )
}
