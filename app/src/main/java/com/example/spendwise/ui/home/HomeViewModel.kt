package com.example.spendwise.ui.home
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.spendwise.data.local.DatabaseProvider
import com.example.spendwise.data.local.entity.TransactionEntity
import com.example.spendwise.data.repository.TransactionRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn

class HomeViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val database =
        DatabaseProvider.getDatabase(application)

    private val repository =
        TransactionRepository(database.transactionDao())

    private val userId =
        FirebaseAuth.getInstance().currentUser?.uid

    val transactions: StateFlow<List<TransactionEntity>> =
        if (userId != null) {

            repository
                .getAllTransactions(userId)
                .stateIn(
                    viewModelScope,
                    SharingStarted.WhileSubscribed(5000),
                    emptyList()
                )

        } else {

            flowOf<List<TransactionEntity>>(emptyList())
                .stateIn(
                    viewModelScope,
                    SharingStarted.WhileSubscribed(5000),
                    emptyList()
                )
        }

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

            flowOf<Double>(0.0)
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
}

