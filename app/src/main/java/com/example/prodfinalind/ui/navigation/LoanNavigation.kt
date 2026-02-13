package com.example.prodfinalind.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.prodfinalind.ui.pages.LoanApplication
import com.example.prodfinalind.ui.pages.LoansPage


sealed class Screen(val route: String) {
    object Loans : Screen("loans")
    object EnterLoanData : Screen("enter_loan_data")
}

@Composable
fun LoanNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Loans.route
    ) {
        composable(Screen.Loans.route) {
            LoansPage(
                onOpen = {
                    navController.navigate(Screen.EnterLoanData.route)
                }
            )
        }

        composable(Screen.EnterLoanData.route) { LoanApplication() }
    }
}