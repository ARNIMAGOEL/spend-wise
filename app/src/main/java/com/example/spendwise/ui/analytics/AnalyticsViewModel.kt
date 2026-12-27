
package com.example.spendwise.ui.analytics

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.spendwise.data.local.DatabaseProvider
import com.example.spendwise.data.local.entity.CategoryExpense
import com.example.spendwise.data.repository.TransactionRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class AnalyticsUiState {
    data object Loading : AnalyticsUiState()
    data object Success : AnalyticsUiState()
    data class Error(val message: String) : AnalyticsUiState()
}

class AnalyticsViewModel(application: Application) : AndroidViewModel(application) {

    private val database =
        DatabaseProvider.getDatabase(application)

    private val repository =
        TransactionRepository(database.transactionDao())

    private val userId =
        FirebaseAuth.getInstance().currentUser?.uid

    private val _uiState =
        MutableStateFlow<AnalyticsUiState>(
            AnalyticsUiState.Loading
        )

    val uiState: StateFlow<AnalyticsUiState> =
        _uiState

    private val _categoryExpenses =
        MutableStateFlow<List<CategoryExpense>>(emptyList())

    val categoryExpenses: StateFlow<List<CategoryExpense>> =
        _categoryExpenses

    val totalIncome: StateFlow<Double> =
        if (userId != null) {
            repository
                .getTotalIncome(userId)
                .stateIn(
                    viewModelScope,
                    SharingStarted.WhileSubscribed(5000),
                    0.0
                )
        } else {
            flowOf(0.0)
                .stateIn(
                    viewModelScope,
                    SharingStarted.WhileSubscribed(5000),
                    0.0
                )
        }

    val totalExpenses: StateFlow<Double> =
        if (userId != null) {
            repository
                .getTotalExpenses(userId)
                .stateIn(
                    viewModelScope,
                    SharingStarted.WhileSubscribed(5000),
                    0.0
                )
        } else {
            flowOf(0.0)
                .stateIn(
                    viewModelScope,
                    SharingStarted.WhileSubscribed(5000),
                    0.0
                )
        }

    val balance: StateFlow<Double> =
        combine(
            totalIncome,
            totalExpenses
        ) { income, expenses ->
            income - expenses
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            0.0
        )

    init {
        loadCategoryExpenses()
    }

    fun loadCategoryExpenses() {

        val currentUserId = userId

        if (currentUserId == null) {
            _uiState.value =
                AnalyticsUiState.Error(
                    "No user is logged in"
                )
            return
        }

        viewModelScope.launch {

            _uiState.value =
                AnalyticsUiState.Loading

            try {

                val result =
                    repository.getExpensesByCategory(
                        currentUserId
                    )

                _categoryExpenses.value =
                    result

                _uiState.value =
                    AnalyticsUiState.Success

            } catch (e: Exception) {

                _uiState.value =
                    AnalyticsUiState.Error(
                        e.message
                            ?: "Failed to load analytics"
                    )
            }
        }
    }

    fun clearError() {

        if (_uiState.value
                    is AnalyticsUiState.Error
        ) {
            _uiState.value =
                AnalyticsUiState.Success
        }
    }
}
