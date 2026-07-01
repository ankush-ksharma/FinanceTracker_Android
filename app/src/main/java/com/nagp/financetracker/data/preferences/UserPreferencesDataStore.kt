package com.nagp.financetracker.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

// File-level delegate ensures a single DataStore instance per process
private val Context.dataStore: DataStore<Preferences>
        by preferencesDataStore(name = "user_preferences")

data class UserPreferences(
    val monthStartDay: Int = 1,
    val salaryMinAmount: Double = 10000.0,
    val salarySenderHint: String = "",
    val lastSyncTimestampMs: Long = 0L
)

@Singleton
class UserPreferencesDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val dataStore get() = context.dataStore

    val userPreferences: Flow<UserPreferences> = dataStore.data.map { prefs ->
        UserPreferences(
            monthStartDay = prefs[Keys.MONTH_START_DAY] ?: 1,
            salaryMinAmount = prefs[Keys.SALARY_MIN_AMOUNT] ?: 10000.0,
            salarySenderHint = prefs[Keys.SALARY_SENDER_HINT] ?: "",
            lastSyncTimestampMs = prefs[Keys.LAST_SYNC_TIMESTAMP_MS] ?: 0L
        )
    }

    suspend fun setMonthStartDay(day: Int) {
        require(day in 1..28) { "Month start day must be between 1 and 28" }
        dataStore.edit { it[Keys.MONTH_START_DAY] = day }
    }

    suspend fun setSalaryMinAmount(amount: Double) {
        dataStore.edit { it[Keys.SALARY_MIN_AMOUNT] = amount }
    }

    suspend fun setSalarySenderHint(hint: String) {
        dataStore.edit { it[Keys.SALARY_SENDER_HINT] = hint }
    }

    suspend fun setLastSyncTimestamp(timestampMs: Long) {
        dataStore.edit { it[Keys.LAST_SYNC_TIMESTAMP_MS] = timestampMs }
    }

    private object Keys {
        val MONTH_START_DAY = intPreferencesKey("month_start_day")
        val SALARY_MIN_AMOUNT = doublePreferencesKey("salary_min_amount")
        val SALARY_SENDER_HINT = stringPreferencesKey("salary_sender_hint")
        val LAST_SYNC_TIMESTAMP_MS = longPreferencesKey("last_sync_timestamp_ms")
    }
}
