package com.nagp.financetracker.ui.navigation

sealed class Screen(val route: String) {
    object Permission : Screen("permission")
    object Dashboard : Screen("dashboard")
    object Transactions : Screen("transactions")
    object TransactionsByCategory : Screen("transactions/{category}") {
        fun createRoute(category: String) = "transactions/$category"
    }
    object Settings : Screen("settings")
}
