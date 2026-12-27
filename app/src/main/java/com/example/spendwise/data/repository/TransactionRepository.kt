package com.example.spendwise.data.repository

import com.example.spendwise.data.local.dao.TransactionDao
import com.example.spendwise.data.local.entity.CategoryExpense
import com.example.spendwise.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

class TransactionRepository(
    private val transactionDao: TransactionDao
) {

    fun getAllTransactions(userId: String): Flow<List<TransactionEntity>> =
        transactionDao.getAllTransactions(userId)

    suspend fun getTransactionById(
        id: String,
        userId: String
    ): TransactionEntity? =
        transactionDao.getTransactionById(id, userId)

    suspend fun insertTransaction(
        transaction: TransactionEntity
    ) {
        transactionDao.insertTransaction(transaction)
    }

    suspend fun insertTransactions(
        transactions: List<TransactionEntity>
    ) {
        transactionDao.insertTransactions(transactions)
    }

    suspend fun updateTransaction(
        transaction: TransactionEntity
    ) {
        transactionDao.updateTransaction(transaction)
    }

    suspend fun deleteTransaction(
        transaction: TransactionEntity
    ) {
        transactionDao.deleteTransaction(transaction)
    }

    fun searchTransactions(
        userId: String,
        query: String
    ): Flow<List<TransactionEntity>> =
        transactionDao.searchTransactions(userId, query)

    fun getTransactionsByType(
        userId: String,
        type: String
    ): Flow<List<TransactionEntity>> =
        transactionDao.getTransactionsByType(userId, type)

    suspend fun deleteAllTransactions() {
        transactionDao.deleteAllTransactions()
    }

    fun getTotalIncome(
        userId: String
    ): Flow<Double> =
        transactionDao.getTotalIncome(userId)

    fun getTotalExpenses(
        userId: String
    ): Flow<Double> =
        transactionDao.getTotalExpenses(userId)

    suspend fun getExpensesByCategory(
        userId: String
    ): List<CategoryExpense> =
        transactionDao.getExpensesByCategory(userId)

    suspend fun getCategoryExpense(
        userId: String,
        category: String,
        startDate: Long,
        endDate: Long
    ): Double =
        transactionDao.getCategoryExpense(
            userId,
            category,
            startDate,
            endDate
        )
}