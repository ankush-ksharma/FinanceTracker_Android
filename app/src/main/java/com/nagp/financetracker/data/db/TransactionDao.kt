package com.nagp.financetracker.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.nagp.financetracker.data.db.entities.TransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(transactions: List<TransactionEntity>): List<Long>

    @Update
    suspend fun update(transaction: TransactionEntity)

    @Query(
        """
        SELECT * FROM transactions
        WHERE timestamp >= :startMs AND timestamp <= :endMs
        ORDER BY timestamp DESC
        """
    )
    fun getTransactionsInPeriod(startMs: Long, endMs: Long): Flow<List<TransactionEntity>>

    @Query(
        """
        SELECT * FROM transactions
        WHERE timestamp >= :startMs AND timestamp <= :endMs AND category = :category
        ORDER BY timestamp DESC
        """
    )
    fun getTransactionsByCategory(
        startMs: Long,
        endMs: Long,
        category: String
    ): Flow<List<TransactionEntity>>

    @Query("SELECT MAX(timestamp) FROM transactions")
    suspend fun getLatestTimestamp(): Long?

    @Query("SELECT COUNT(*) FROM transactions WHERE sms_id = :smsId")
    suspend fun existsBySmsId(smsId: Long): Int

    @Query(
        """
        SELECT category, SUM(amount) as total
        FROM transactions
        WHERE timestamp >= :startMs AND timestamp <= :endMs AND is_debit = 1
        GROUP BY category
        ORDER BY total DESC
        """
    )
    fun getCategoryTotals(startMs: Long, endMs: Long): Flow<List<CategoryTotal>>

    @Query("SELECT * FROM transactions ORDER BY timestamp DESC LIMIT 10")
    fun getRecentTransactions(): Flow<List<TransactionEntity>>

    @Query("DELETE FROM transactions")
    suspend fun deleteAll()
}

data class CategoryTotal(
    val category: String,
    val total: Double
)
