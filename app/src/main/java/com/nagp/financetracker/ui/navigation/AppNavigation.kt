package com.nagp.financetracker.ui.navigation

import android.Manifest
import android.content.pm.PackageManager
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.nagp.financetracker.ui.dashboard.DashboardScreen
import com.nagp.financetracker.ui.permission.PermissionScreen
import com.nagp.financetracker.ui.settings.SettingsScreen
import com.nagp.financetracker.ui.transactions.TransactionListScreen

@Composable
fun AppNavigation() {
    val context = LocalContext.current
    val navController = rememberNavController()

    val hasSmsPermission = ContextCompat.checkSelfPermission(
        context, Manifest.permission.READ_SMS
    ) == PackageManager.PERMISSION_GRANTED

    val startDestination = if (hasSmsPermission) Screen.Dashboard.route else Screen.Permission.route

    NavHost(navController = navController, startDestination = startDestination) {

        composable(Screen.Permission.route) {
            PermissionScreen(
                onPermissionGranted = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Permission.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Dashboard.route) {
            DashboardScreen(
                onNavigateToTransactions = {
                    navController.navigate(Screen.Transactions.route)
                },
                onNavigateToCategory = { category ->
                    navController.navigate(Screen.TransactionsByCategory.createRoute(category))
                },
                onNavigateToSettings = {
                    navController.navigate(Screen.Settings.route)
                }
            )
        }

        composable(Screen.Transactions.route) {
            TransactionListScreen(
                categoryFilter = null,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.TransactionsByCategory.route,
            arguments = listOf(navArgument("category") { type = NavType.StringType })
        ) { backStackEntry ->
            val category = backStackEntry.arguments?.getString("category")
            TransactionListScreen(
                categoryFilter = category,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(onBack = { navController.popBackStack() })
        }
    }
}
