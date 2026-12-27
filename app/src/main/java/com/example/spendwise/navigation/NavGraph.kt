package com.example.spendwise.navigation
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.spendwise.ui.analytics.AnalyticsScreen
import com.example.spendwise.ui.auth.LoginScreen
import com.example.spendwise.ui.auth.RegisterScreen
import com.example.spendwise.ui.budget.BudgetScreen
import com.example.spendwise.ui.home.HomeScreen
import com.example.spendwise.ui.settings.SettingsScreen
import com.example.spendwise.ui.transactions.AddTransactionScreen
import com.example.spendwise.ui.transactions.TransactionsScreen
import com.example.spendwise.viewmodel.AuthViewModel
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.spendwise.ui.transactions.EditTransactionScreen
@Composable
fun SpendWiseNavGraph(
    navController: NavHostController
) {

    val authViewModel: AuthViewModel = viewModel()

    val startDestination =
        if (authViewModel.isUserLoggedIn()) {
            Screen.Home.route
        } else {
            Screen.Login.route
        }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {

        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) {
                            inclusive = true
                        }
                    }
                },
                onRegisterClick = {
                    navController.navigate(Screen.Register.route)
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Register.route) {
                            inclusive = true
                        }
                    }
                },
                onLoginClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                onAddTransaction = {
                    navController.navigate(Screen.AddTransaction.route)
                },
                onViewTransactions = {
                    navController.navigate(Screen.Transactions.route)
                },
                onViewBudget = {
                    navController.navigate(Screen.Budgets.route)
                },
                onViewAnalytics = {
                    navController.navigate(Screen.Analytics.route)
                },
                onViewSettings = {
                    navController.navigate(Screen.Settings.route)
                }
            )
        }

        composable(Screen.Transactions.route) {
            TransactionsScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onAddTransaction = {
                    navController.navigate(Screen.AddTransaction.route)
                },
                onEditTransaction = { transactionId ->
                    navController.navigate(
                        Screen.EditTransaction.createRoute(transactionId)
                    )
                }
            )
        }
        composable(
            route = Screen.EditTransaction.route,
            arguments = listOf(
                navArgument("transactionId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->

            val transactionId =
                backStackEntry.arguments?.getString("transactionId") ?: ""

            EditTransactionScreen(
                transactionId = transactionId,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
        composable(Screen.AddTransaction.route) {
            AddTransactionScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Budgets.route) {
            BudgetScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Analytics.route) {
            AnalyticsScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) {
                            inclusive = true
                        }
                    }
                }
            )
        }
    }
}