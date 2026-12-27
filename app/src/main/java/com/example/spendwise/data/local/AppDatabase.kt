package com.example.spendwise.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.spendwise.data.local.entity.TransactionEntity
import com.example.spendwise.data.local.dao.TransactionDao

@Database(
    entities = [
        TransactionEntity::class,
        BudgetEntity::class
    ],
    version = 4
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun transactionDao(): TransactionDao

    abstract fun budgetDao(): BudgetDao
}