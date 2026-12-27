package com.example.spendwise.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import com.example.spendwise.data.local.BudgetEntity
@Dao
interface BudgetDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBudget(budget: BudgetEntity)

    @Update
    suspend fun updateBudget(budget: BudgetEntity)

    @Delete
    suspend fun deleteBudget(budget: BudgetEntity)

    @Query("SELECT * FROM budgets WHERE userId = :userId AND month = :month")
    fun getBudgetsForMonth(
        userId: String,
        month: String
    ): Flow<List<BudgetEntity>>

    @Query("SELECT * FROM budgets WHERE id = :id")
    suspend fun getBudgetById(id: Int): BudgetEntity?

    @Query("DELETE FROM budgets")
    suspend fun deleteAllBudgets()
}