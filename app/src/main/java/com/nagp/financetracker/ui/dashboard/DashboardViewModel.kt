package com.nagp.financetracker.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nagp.financetracker.data.preferences.UserPreferencesDataStore
import com.nagp.financetracker.domain.model.MonthlySummary
import com.nagp.financetracker.domain.model.Transaction
import com.nagp.financetracker.domain.usecase.GetMonthlySummaryUseCase
import com.nagp.financetracker.domain.usecase.GetMonthlyTransactionsUseCase
import com.nagp.financetracker.domain.usecase.SyncSmsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DashboardUiState(
    val summary: MonthlySummary? = null,
    val recentTransactions: List<Transaction> = emptyList(),
    val isSyncing: Boolean = false,
    val syncMessage: String? = null,
    val monthStartDay: Int = 1
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val getMonthlySummary: GetMonthlySummaryUseCase,
    private val getMonthlyTransactions: GetMonthlyTransactionsUseCase,
    private val syncSmsUseCase: SyncSmsUseCase,
    private val preferencesDataStore: UserPreferencesDataStore
) : ViewModel() {

    private val _syncState = MutableStateFlow<Pair<Boolean, String?>>(Pair(false, null))

    val uiState: StateFlow<DashboardUiState> = preferencesDataStore.userPreferences
        .flatMapLatest { prefs ->
            val summaryFlow = getMonthlySummary(prefs.monthStartDay)
            val recentFlow = getMonthlyTransactions(prefs.monthStartDay)
                .map { it.take(5) }

            combine(summaryFlow, recentFlow, _syncState) { summary, recent, (syncing, msg) ->
                DashboardUiState(
                    summary = summary,
                    recentTransactions = recent,
                    isSyncing = syncing,
                    syncMessage = msg,
                    monthStartDay = prefs.monthStartDay
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DashboardUiState()
        )

    fun syncSms() {
        viewModelScope.launch {
            _syncState.update { Pair(true, null) }
            when (val result = syncSmsUseCase()) {
                is SyncSmsUseCase.Result.Success -> {
                    val msg = if (result.newTransactions == 0) {
                        "Already up to date"
                    } else {
                        "${result.newTransactions} new transaction(s) imported"
                    }
                    _syncState.update { Pair(false, msg) }
                }
                is SyncSmsUseCase.Result.Error -> {
                    _syncState.update { Pair(false, result.message) }
                }
            }
        }
    }

    fun dismissSyncMessage() {
        _syncState.update { Pair(it.first, null) }
    }
}
