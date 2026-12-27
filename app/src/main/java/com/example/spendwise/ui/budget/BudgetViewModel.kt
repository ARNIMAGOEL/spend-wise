
package com.example.spendwise.ui.budget

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.spendwise.data.local.BudgetEntity
import com.example.spendwise.data.local.DatabaseProvider
import com.example.spendwise.data.repository.BudgetRepository
import com.example.spendwise.data.repository.TransactionRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

sealed class BudgetUiState {
    data object Idle : BudgetUiState()
    data object Loading : BudgetUiState()
    data object Success : BudgetUiState()
    data class Error(val message: String) : BudgetUiState()
}

class BudgetViewModel(application: Application) : AndroidViewModel(application) {

    private val database =
        DatabaseProvider.getDatabase(application)

    private val budgetRepository =
        BudgetRepository(database.budgetDao())

    private val transactionRepository =
        TransactionRepository(database.transactionDao())

    private val auth =
        FirebaseAuth.getInstance()

    private val _budgets =
        MutableStateFlow<List<BudgetEntity>>(emptyList())

    val budgets: StateFlow<List<BudgetEntity>> =
        _budgets.asStateFlow()

    private val _categoryExpenses =
        MutableStateFlow<Map<Int, Double>>(emptyMap())

    val categoryExpenses: StateFlow<Map<Int, Double>> =
        _categoryExpenses.asStateFlow()

    private val _uiState =
        MutableStateFlow<BudgetUiState>(
            BudgetUiState.Idle
        )

    val uiState: StateFlow<BudgetUiState> =
        _uiState.asStateFlow()

    private val currentMonth: String
        get() =
            SimpleDateFormat(
                "yyyy-MM",
                Locale.getDefault()
            ).format(Date())

    init {
        observeBudgets()
        observeTransactions()
    }

    private fun observeBudgets() {

        val userId =
            auth.currentUser?.uid ?: return

        viewModelScope.launch {

            try {

                budgetRepository
                    .getBudgetsForMonth(
                        userId,
                        currentMonth
                    )
                    .collect { budgetList ->

                        _budgets.value =
                            budgetList

                        loadExpenses(
                            userId,
                            budgetList
                        )
                    }

            } catch (e: Exception) {

                _uiState.value =
                    BudgetUiState.Error(
                        e.message
                            ?: "Failed to load budgets"
                    )
            }
        }
    }

    private fun observeTransactions() {

        val userId =
            auth.currentUser?.uid ?: return

        viewModelScope.launch {

            try {

                transactionRepository
                    .getAllTransactions(userId)
                    .collect {

                        loadExpenses(
                            userId,
                            _budgets.value
                        )
                    }

            } catch (e: Exception) {

                _uiState.value =
                    BudgetUiState.Error(
                        e.message
                            ?: "Failed to load spending data"
                    )
            }
        }
    }

    private suspend fun loadExpenses(
        userId: String,
        budgetList: List<BudgetEntity>
    ) {

        try {

            val calendar =
                Calendar.getInstance()

            calendar.set(
                Calendar.DAY_OF_MONTH,
                1
            )

            calendar.set(
                Calendar.HOUR_OF_DAY,
                0
            )

            calendar.set(
                Calendar.MINUTE,
                0
            )

            calendar.set(
                Calendar.SECOND,
                0
            )

            calendar.set(
                Calendar.MILLISECOND,
                0
            )

            val startDate =
                calendar.timeInMillis

            calendar.add(
                Calendar.MONTH,
                1
            )

            val endDate =
                calendar.timeInMillis

            val expenses =
                mutableMapOf<Int, Double>()

            budgetList.forEach { budget ->

                val spent =
                    transactionRepository
                        .getCategoryExpense(
                            userId = userId,
                            category = budget.category,
                            startDate = startDate,
                            endDate = endDate
                        )

                expenses[budget.id] =
                    spent
            }

            _categoryExpenses.value =
                expenses

        } catch (e: Exception) {

            _uiState.value =
                BudgetUiState.Error(
                    e.message
                        ?: "Failed to calculate expenses"
                )
        }
    }

    fun addBudget(
        category: String,
        amount: Double
    ) {

        val userId =
            auth.currentUser?.uid

        if (userId == null) {

            _uiState.value =
                BudgetUiState.Error(
                    "Please log in again"
                )

            return
        }

        viewModelScope.launch {

            _uiState.value =
                BudgetUiState.Loading

            try {

                budgetRepository.addBudget(
                    BudgetEntity(
                        userId = userId,
                        category = category.trim(),
                        amount = amount,
                        month = currentMonth
                    )
                )

                _uiState.value =
                    BudgetUiState.Success

            } catch (e: Exception) {

                _uiState.value =
                    BudgetUiState.Error(
                        e.message
                            ?: "Failed to create budget"
                    )
            }
        }
    }

    fun updateBudget(
        budget: BudgetEntity,
        category: String,
        amount: Double
    ) {

        viewModelScope.launch {

            _uiState.value =
                BudgetUiState.Loading

            try {

                budgetRepository.updateBudget(
                    budget.copy(
                        category = category.trim(),
                        amount = amount
                    )
                )

                _uiState.value =
                    BudgetUiState.Success

            } catch (e: Exception) {

                _uiState.value =
                    BudgetUiState.Error(
                        e.message
                            ?: "Failed to update budget"
                    )
            }
        }
    }

    fun deleteBudget(
        budget: BudgetEntity
    ) {

        viewModelScope.launch {

            _uiState.value =
                BudgetUiState.Loading

            try {

                budgetRepository.deleteBudget(
                    budget
                )

                _uiState.value =
                    BudgetUiState.Success

            } catch (e: Exception) {

                _uiState.value =
                    BudgetUiState.Error(
                        e.message
                            ?: "Failed to delete budget"
                    )
            }
        }
    }

    fun clearError() {

        if (_uiState.value
                    is BudgetUiState.Error
        ) {
            _uiState.value =
                BudgetUiState.Idle
        }
    }
}
