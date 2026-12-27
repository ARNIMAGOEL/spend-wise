package com.example.spendwise
import com.example.spendwise.ui.transactions.TransactionViewModel
import android.Manifest
import com.example.spendwise.ui.theme.SpendWiseTheme
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.spendwise.data.notification.BudgetNotificationHelper
import com.example.spendwise.data.notification.NotificationHelper
import com.example.spendwise.data.worker.WorkManagerScheduler
import com.example.spendwise.navigation.SpendWiseNavGraph


class MainActivity : ComponentActivity() {

    private val notificationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted ->

            if (isGranted) {
                println("SPENDWISE: Notification permission GRANTED")

            } else {
                println("SPENDWISE: Notification permission DENIED")
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        println("SPENDWISE: MAIN ACTIVITY IS RUNNING")

        WorkManagerScheduler.scheduleTransactionSync(this)
        WorkManagerScheduler.scheduleBudgetReminder(this)

        println("SPENDWISE: WorkManager scheduling started")

        NotificationHelper.createNotificationChannel(this)

        if (
            android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(
                Manifest.permission.POST_NOTIFICATIONS
            )
        }

        setContent {
            SpendWiseApp()
        }
    }
}

@Composable
fun SpendWiseApp() {

    val navController = rememberNavController()

    val transactionViewModel: TransactionViewModel = viewModel()

    LaunchedEffect(Unit) {
        println("SPENDWISE: MainActivity sync STARTED")
        transactionViewModel.syncFromFirestore()
    }

    SpendWiseTheme {
        Surface(
            modifier = Modifier.fillMaxSize()
        ) {
            SpendWiseNavGraph(
                navController = navController
            )
        }
    }
}