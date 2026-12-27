package com.example.spendwise.data.notification

import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import com.example.spendwise.R

object BudgetNotificationHelper {

    private const val CHANNEL_ID = "spendwise_notifications"
    private const val NOTIFICATION_ID = 1001

    fun showBudgetReminder(context: Context) {

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("SpendWise Budget Reminder")
            .setContentText("Check your spending and stay within your monthly budget.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE)
                    as NotificationManager

        notificationManager.notify(NOTIFICATION_ID, notification)
    }
}