package com.nagp.financetracker.ui.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nagp.financetracker.data.preferences.UserPreferencesDataStore
import com.nagp.financetracker.data.repository.TransactionRepository
import com.nagp.financetracker.domain.model.Category
import com.nagp.financetracker.domain.model.Transaction
import com.nagp.financetracker.domain.usecase.GetMonthlyTransactionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TransactionListUiState(
    val transactions: List<Transaction> = emptyList(),
    val categories: List<Category> = emptyList(),
    val selectedCategory: String? = null,
    val isLoading: Boolean = true
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class TransactionListViewModel @Inject constructor(
    private val getMonthlyTransactions: GetMonthlyTransactionsUseCase,
    private val transactionRepository: TransactionRepository,
    private val preferencesDataStore: UserPreferencesDataStore
) : ViewModel() {

    private val _selectedCategory = MutableStateFlow<String?>(null)

    val uiState: StateFlow<TransactionListUiState> = preferencesDataStore.userPreferences
        .flatMapLatest { prefs ->
            val transactionsFlow = _selectedCategory.flatMapLatest { cat ->
                getMonthlyTransactions(prefs.monthStartDay, cat)
            }
            val categoriesFlow = transactionRepository.getAllCategories()

            combine(transactionsFlow, categoriesFlow, _selectedCategory) { txns, cats, cat ->
                TransactionListUiState(
                    transactions = txns,
                    categories = cats,
                    selectedCategory = cat,
                    isLoading = false
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = TransactionListUiState()
        )

    fun selectCategory(category: String?) {
        _selectedCategory.update { category }
    }

    fun recategorize(transaction: Transaction, newCategory: String) {
        viewModelScope.launch {
            transactionRepository.updateTransactionCategory(transaction, newCategory)
        }
    }
}
