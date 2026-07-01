package com.nagp.financetracker.data.repository

import com.nagp.financetracker.data.db.CategoryDao
import com.nagp.financetracker.data.db.TransactionDao
import com.nagp.financetracker.data.db.entities.toDomain
import com.nagp.financetracker.data.db.entities.toEntity
import com.nagp.financetracker.domain.model.Category
import com.nagp.financetracker.domain.model.DefaultCategories
import com.nagp.financetracker.domain.model.Transaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TransactionRepository @Inject constructor(
    private val transactionDao: TransactionDao,
    private val categoryDao: CategoryDao
) {

    fun getTransactionsInPeriod(startMs: Long, endMs: Long): Flow<List<Transaction>> =
        transactionDao.getTransactionsInPeriod(startMs, endMs).map { list ->
            list.map { it.toDomain() }
        }

    fun getTransactionsByCategory(
        startMs: Long,
        endMs: Long,
        category: String
    ): Flow<List<Transaction>> =
        transactionDao.getTransactionsByCategory(startMs, endMs, category).map { list ->
            list.map { it.toDomain() }
        }

    fun getCategoryTotals(startMs: Long, endMs: Long): Flow<Map<String, Double>> =
        transactionDao.getCategoryTotals(startMs, endMs).map { list ->
            list.associate { it.category to it.total }
        }

    fun getRecentTransactions(): Flow<List<Transaction>> =
        transactionDao.getRecentTransactions().map { list ->
            list.map { it.toDomain() }
        }

    suspend fun updateTransactionCategory(transaction: Transaction, newCategory: String) {
        transactionDao.update(
            transaction.copy(
                category = newCategory,
                isManuallyRecategorized = true
            ).toEntity()
        )
    }

    fun getAllCategories(): Flow<List<Category>> =
        categoryDao.getAllCategories().map { list ->
            list.map { it.toDomain() }
        }

    suspend fun seedDefaultCategoriesIfEmpty() {
        if (categoryDao.count() == 0) {
            categoryDao.insertAll(DefaultCategories.all.map { it.toEntity() })
        }
    }

    suspend fun saveCategory(category: Category): Long =
        categoryDao.insert(category.toEntity())

    suspend fun updateCategory(category: Category) =
        categoryDao.update(category.toEntity())

    suspend fun deleteCategory(category: Category) =
        categoryDao.delete(category.toEntity())
}
