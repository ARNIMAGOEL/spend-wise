package com.example.spendwise.data.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.spendwise.data.notification.BudgetNotificationHelper

class BudgetReminderWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {

        BudgetNotificationHelper.showBudgetReminder(applicationContext)

        return Result.success()
    }
}