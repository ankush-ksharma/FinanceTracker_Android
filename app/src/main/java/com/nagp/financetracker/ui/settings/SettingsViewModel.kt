package com.nagp.financetracker.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nagp.financetracker.data.preferences.UserPreferences
import com.nagp.financetracker.data.preferences.UserPreferencesDataStore
import com.nagp.financetracker.data.repository.TransactionRepository
import com.nagp.financetracker.domain.model.Category
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val preferences: UserPreferences = UserPreferences(),
    val categories: List<Category> = emptyList(),
    val savedMessage: String? = null
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesDataStore: UserPreferencesDataStore,
    private val transactionRepository: TransactionRepository
) : ViewModel() {

    private val _message = MutableStateFlow<String?>(null)

    val uiState: StateFlow<SettingsUiState> = combine(
        preferencesDataStore.userPreferences,
        transactionRepository.getAllCategories(),
        _message
    ) { prefs, categories, msg ->
        SettingsUiState(
            preferences = prefs,
            categories = categories,
            savedMessage = msg
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState()
    )

    fun setMonthStartDay(day: Int) {
        viewModelScope.launch {
            preferencesDataStore.setMonthStartDay(day)
            _message.update { "Billing cycle updated to day $day" }
        }
    }

    fun setSalaryMinAmount(amount: Double) {
        viewModelScope.launch {
            preferencesDataStore.setSalaryMinAmount(amount)
            _message.update { "Salary threshold updated" }
        }
    }

    fun setSalarySenderHint(hint: String) {
        viewModelScope.launch {
            preferencesDataStore.setSalarySenderHint(hint)
        }
    }

    fun saveCategory(category: Category) {
        viewModelScope.launch {
            if (category.id == 0L) {
                transactionRepository.saveCategory(category)
            } else {
                transactionRepository.updateCategory(category)
            }
            _message.update { "Category '${category.name}' saved" }
        }
    }

    fun deleteCategory(category: Category) {
        viewModelScope.launch {
            if (!category.isDefault) {
                transactionRepository.deleteCategory(category)
                _message.update { "Category '${category.name}' deleted" }
            }
        }
    }

    fun dismissMessage() {
        _message.update { null }
    }
}
