package com.example.spendwise.data.worker

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import SyncWorker

object WorkManagerScheduler {

    fun scheduleTransactionSync(context: Context) {

        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val syncRequest =
            PeriodicWorkRequestBuilder<SyncWorker>(
                15,
                java.util.concurrent.TimeUnit.MINUTES
            )
                .setConstraints(constraints)
                .build()

        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(
                "transaction_sync",
                ExistingPeriodicWorkPolicy.KEEP,
                syncRequest
            )
    }

    fun scheduleBudgetReminder(context: Context) {

        val reminderRequest =
            PeriodicWorkRequestBuilder<BudgetReminderWorker>(
                1,
                java.util.concurrent.TimeUnit.DAYS
            )
                .build()

        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(
                "budget_reminder",
                ExistingPeriodicWorkPolicy.KEEP,
                reminderRequest
            )
    }
}