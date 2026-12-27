package com.example.spendwise.data.repository

import com.example.spendwise.data.local.BudgetDao
import com.example.spendwise.data.local.BudgetEntity
import kotlinx.coroutines.flow.Flow

class BudgetRepository(
    private val budgetDao: BudgetDao
) {
    fun getBudgetsForMonth(
        userId: String,
        month: String
    ): Flow<List<BudgetEntity>> {
        return budgetDao.getBudgetsForMonth(userId, month)
    }

    suspend fun addBudget(budget: BudgetEntity) {
        budgetDao.insertBudget(budget)
    }

    suspend fun updateBudget(budget: BudgetEntity) {
        budgetDao.updateBudget(budget)
    }

    suspend fun deleteBudget(budget: BudgetEntity) {
        budgetDao.deleteBudget(budget)
    }

    suspend fun getBudgetById(id: Int): BudgetEntity? {
        return budgetDao.getBudgetById(id)
    }
}