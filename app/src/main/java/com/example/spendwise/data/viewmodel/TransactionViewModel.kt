
package com.example.spendwise.ui.transactions

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.spendwise.data.local.DatabaseProvider
import com.example.spendwise.data.local.entity.TransactionEntity
import com.example.spendwise.data.repository.FirestoreRepository
import com.example.spendwise.data.repository.TransactionRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class TransactionUiState {

    data object Idle : TransactionUiState()

    data object Loading : TransactionUiState()

    data object Success : TransactionUiState()

    data class Error(
        val message: String
    ) : TransactionUiState()
}

class TransactionViewModel(application: Application) : AndroidViewModel(application) {

    private val database =
        DatabaseProvider.getDatabase(application)

    private val repository =
        TransactionRepository(database.transactionDao())

    private val auth =
        FirebaseAuth.getInstance()

    private val _transactions =
        MutableStateFlow<List<TransactionEntity>>(emptyList())

    val transactions: StateFlow<List<TransactionEntity>> =
        _transactions.asStateFlow()

    private val _searchQuery =
        MutableStateFlow("")

    val searchQuery: StateFlow<String> =
        _searchQuery.asStateFlow()

    private val _filter =
        MutableStateFlow("ALL")

    val filter: StateFlow<String> =
        _filter.asStateFlow()

    private val _uiState =
        MutableStateFlow<TransactionUiState>(
            TransactionUiState.Idle
        )

    val uiState: StateFlow<TransactionUiState> =
        _uiState.asStateFlow()

    init {
        loadTransactions()
    }

    fun loadTransactions() {

        val userId =
            auth.currentUser?.uid ?: return

        viewModelScope.launch {

            try {

                repository
                    .getAllTransactions(userId)
                    .collect { list ->
                        _transactions.value = list
                    }

            } catch (e: Exception) {

                _uiState.value =
                    TransactionUiState.Error(
                        e.message ?: "Failed to load transactions"
                    )
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateFilter(filter: String) {
        _filter.value = filter
    }

    fun syncFromFirestore() {

        val userId =
            auth.currentUser?.uid

        if (userId == null) {

            _uiState.value =
                TransactionUiState.Error(
                    "No user is logged in"
                )

            return
        }

        viewModelScope.launch {

            _uiState.value =
                TransactionUiState.Loading

            try {

                val firestoreTransactions =
                    FirestoreRepository()
                        .getUserTransactions(userId)

                repository.insertTransactions(
                    firestoreTransactions
                )

                println(
                    "SPENDWISE: Firestore → Room sync SUCCESS: " +
                            "${firestoreTransactions.size} transactions"
                )

                _uiState.value =
                    TransactionUiState.Success

            } catch (e: Exception) {

                println(
                    "SPENDWISE: Firestore → Room sync FAILED: " +
                            e.message
                )

                _uiState.value =
                    TransactionUiState.Error(
                        e.message ?: "Sync failed"
                    )
            }
        }
    }

    fun insertTransaction(
        title: String,
        amount: Double,
        type: String,
        category: String,
        note: String,
        date: Long,
        onComplete: () -> Unit
    ) {

        val userId =
            auth.currentUser?.uid

        if (userId == null) {

            _uiState.value =
                TransactionUiState.Error(
                    "Please log in again"
                )

            return
        }

        val transaction =
            TransactionEntity(
                userId = userId,
                title = title,
                amount = amount,
                type = type,
                category = category,
                date = date,
                note = note
            )

        viewModelScope.launch {

            _uiState.value =
                TransactionUiState.Loading

            try {

                // Save locally first
                repository.insertTransaction(
                    transaction
                )

                println(
                    "SPENDWISE: Room save SUCCESS"
                )

                // Then upload to Firestore
                FirestoreRepository()
                    .uploadTransaction(transaction)

                println(
                    "SPENDWISE: Firestore upload SUCCESS"
                )

                _uiState.value =
                    TransactionUiState.Success

                onComplete()

            } catch (e: Exception) {

                println(
                    "SPENDWISE: Transaction save FAILED: " +
                            e.message
                )

                _uiState.value =
                    TransactionUiState.Error(
                        e.message ?: "Failed to save transaction"
                    )
            }
        }
    }

    fun getTransaction(
        transactionId: String
    ) =
        kotlinx.coroutines.flow.flow {

            val userId =
                auth.currentUser?.uid

            if (userId != null) {

                emit(
                    repository.getTransactionById(
                        transactionId,
                        userId
                    )
                )

            } else {

                emit(null)
            }
        }

    fun updateTransaction(
        transaction: TransactionEntity,
        onComplete: () -> Unit = {}
    ) {

        viewModelScope.launch {

            _uiState.value =
                TransactionUiState.Loading

            try {

                repository.updateTransaction(
                    transaction
                )

                FirestoreRepository()
                    .uploadTransaction(transaction)

                println(
                    "SPENDWISE: Transaction update SUCCESS"
                )

                _uiState.value =
                    TransactionUiState.Success

                onComplete()

            } catch (e: Exception) {

                println(
                    "SPENDWISE: Transaction update FAILED: " +
                            e.message
                )

                _uiState.value =
                    TransactionUiState.Error(
                        e.message ?: "Failed to update transaction"
                    )
            }
        }
    }

    fun deleteTransaction(
        transaction: TransactionEntity
    ) {

        viewModelScope.launch {

            _uiState.value =
                TransactionUiState.Loading

            try {

                repository.deleteTransaction(
                    transaction
                )

                // Delete from Firestore as well
                FirestoreRepository()
                    .deleteTransaction(transaction)

                println(
                    "SPENDWISE: Transaction delete SUCCESS"
                )

                _uiState.value =
                    TransactionUiState.Success

            } catch (e: Exception) {

                println(
                    "SPENDWISE: Transaction delete FAILED: " +
                            e.message
                )

                _uiState.value =
                    TransactionUiState.Error(
                        e.message ?: "Failed to delete transaction"
                    )
            }
        }
    }

    fun getFilteredTransactions():
            List<TransactionEntity> {

        val query =
            searchQuery.value.lowercase()

        val currentFilter =
            filter.value

        return transactions.value.filter { transaction ->

            val matchesSearch =
                transaction.title
                    .lowercase()
                    .contains(query) ||

                        transaction.category
                            .lowercase()
                            .contains(query)

            val matchesFilter =
                currentFilter == "ALL" ||
                        transaction.type == currentFilter

            matchesSearch && matchesFilter
        }
    }

    fun clearError() {

        if (_uiState.value is TransactionUiState.Error) {

            _uiState.value =
                TransactionUiState.Idle
        }
    }
}
