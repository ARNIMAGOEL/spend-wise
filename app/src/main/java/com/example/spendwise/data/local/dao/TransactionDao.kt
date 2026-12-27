package com.example.spendwise.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.spendwise.data.local.entity.CategoryExpense
import com.example.spendwise.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactions(
        transactions: List<TransactionEntity>
    )

    @Update
    suspend fun updateTransaction(transaction: TransactionEntity)

    @Delete
    suspend fun deleteTransaction(transaction: TransactionEntity)

    @Query("""
        SELECT * FROM transactions
        WHERE userId = :userId
        ORDER BY date DESC
    """)
    fun getAllTransactions(
        userId: String
    ): Flow<List<TransactionEntity>>

    @Query("""
        SELECT * FROM transactions
        WHERE id = :id
        AND userId = :userId
    """)

    suspend fun getTransactionById(id: String, userId: String): TransactionEntity?

    @Query("""
        SELECT * FROM transactions
        WHERE userId = :userId
        AND (
            title LIKE '%' || :query || '%'
            OR category LIKE '%' || :query || '%'
        )
        ORDER BY date DESC
    """)
    fun searchTransactions(
        userId: String,
        query: String
    ): Flow<List<TransactionEntity>>

    @Query("""
        SELECT * FROM transactions
        WHERE userId = :userId
        AND type = :type
        ORDER BY date DESC
    """)
    fun getTransactionsByType(
        userId: String,
        type: String
    ): Flow<List<TransactionEntity>>

    @Query("DELETE FROM transactions")
    suspend fun deleteAllTransactions()

    @Query("""
        SELECT COALESCE(SUM(amount), 0)
        FROM transactions
        WHERE userId = :userId
        AND type = 'INCOME'
    """)
    fun getTotalIncome(
        userId: String
    ): Flow<Double>

    @Query("""
        SELECT COALESCE(SUM(amount), 0)
        FROM transactions
        WHERE userId = :userId
        AND type = 'EXPENSE'
    """)
    fun getTotalExpenses(
        userId: String
    ): Flow<Double>

    @Query("""
        SELECT category, SUM(amount) AS total
        FROM transactions
        WHERE userId = :userId
        AND type = 'EXPENSE'
        GROUP BY category
        ORDER BY total DESC
    """)
    suspend fun getExpensesByCategory(
        userId: String
    ): List<CategoryExpense>

    @Query("""
    SELECT COALESCE(SUM(amount), 0)
    FROM transactions
    WHERE userId = :userId
    AND TRIM(LOWER(category)) = TRIM(LOWER(:category))
    AND type = 'EXPENSE'
    AND date >= :startDate
    AND date < :endDate
""")
    suspend fun getCategoryExpense(
        userId: String,
        category: String,
        startDate: Long,
        endDate: Long
    ): Double
}