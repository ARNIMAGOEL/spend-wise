package com.example.spendwise.navigation

sealed class Screen(val route: String) {

    data object Login : Screen("login")

    data object Register : Screen("register")

    data object Home : Screen("home")

    data object Transactions : Screen("transactions")

    data object AddTransaction : Screen("add_transaction")

    data object Budgets : Screen("budgets")

    data object Analytics : Screen("analytics")

    data object Settings : Screen("settings")

    data object EditTransaction : Screen("edit_transaction/{transactionId}") {
        fun createRoute(transactionId: String) =
            "edit_transaction/$transactionId"
    }
}

