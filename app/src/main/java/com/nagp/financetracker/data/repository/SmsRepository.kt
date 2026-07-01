package com.nagp.financetracker.data.repository

import com.nagp.financetracker.data.db.CategoryDao
import com.nagp.financetracker.data.db.TransactionDao
import com.nagp.financetracker.data.db.entities.TransactionEntity
import com.nagp.financetracker.data.db.entities.toDomain
import com.nagp.financetracker.data.preferences.UserPreferencesDataStore
import com.nagp.financetracker.data.sms.CategoryEngine
import com.nagp.financetracker.data.sms.SmsReader
import com.nagp.financetracker.data.sms.TransactionParser
import com.nagp.financetracker.domain.model.DefaultCategories
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SmsRepository @Inject constructor(
    private val smsReader: SmsReader,
    private val transactionDao: TransactionDao,
    private val categoryDao: CategoryDao,
    private val preferencesDataStore: UserPreferencesDataStore
) {
    /**
     * Reads banking SMS since the last sync, parses them, categorizes them,
     * and inserts into the database. Returns the number of new transactions saved.
     *
     * OTPs are discarded in [SmsReader] before they ever reach this function.
     */
    suspend fun syncSms(): Int {
        val prefs = preferencesDataStore.userPreferences.first()
        val rawMessages = smsReader.readBankingSms(sinceTimestampMs = prefs.lastSyncTimestampMs)

        if (rawMessages.isEmpty()) return 0

        val allCategories = categoryDao.getAllCategories()
            .first()
            .map { it.toDomain() }
            .ifEmpty { DefaultCategories.all }

        val entities = rawMessages.mapNotNull { raw ->
            val parsed = TransactionParser.parse(raw.body, raw.address) ?: return@mapNotNull null

            val category = CategoryEngine.categorize(
                merchant = parsed.merchant,
                amount = parsed.amount,
                isDebit = parsed.isDebit,
                categories = allCategories,
                salaryMinAmount = prefs.salaryMinAmount,
                salarySenderHint = prefs.salarySenderHint,
                sender = raw.address
            )

            TransactionEntity(
                smsId = raw.id,
                amount = parsed.amount,
                isDebit = parsed.isDebit,
                merchant = parsed.merchant,
                category = category,
                bankSender = raw.address,
                last4Digits = parsed.last4Digits,
                timestamp = raw.timestampMs
            )
        }

        val inserted = transactionDao.insertAll(entities)
        val newCount = inserted.count { it > 0 }

        // Update the last sync timestamp to the most recent SMS processed
        val latestTimestamp = rawMessages.maxOfOrNull { it.timestampMs }
        if (latestTimestamp != null && latestTimestamp > prefs.lastSyncTimestampMs) {
            preferencesDataStore.setLastSyncTimestamp(latestTimestamp)
        }

        return newCount
    }
}
