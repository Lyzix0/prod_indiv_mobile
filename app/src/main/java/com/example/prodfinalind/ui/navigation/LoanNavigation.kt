package com.example.prodfinalind.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.prodfinalind.domain.LoanType
import com.example.prodfinalind.ui.pages.LoanApplication
import com.example.prodfinalind.ui.pages.LoansPage


sealed class Screen(val route: String) {
    object Loans : Screen("loans")

    // переход по определенному типу кредитования
    object EnterLoanData : Screen("enter_loan_data/{loanType}") {
        fun createRoute(loanType: LoanType) = "enter_loan_data/$loanType"
    }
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
                onOpen = { loanType ->
                    navController.navigate(Screen.EnterLoanData.createRoute(loanType))
                }
            )
        }

        composable(
            route = Screen.EnterLoanData.route,
            arguments = listOf(navArgument("loanType") { type = NavType.StringType })
        ) { backStackEntry ->

            val loanType = backStackEntry.arguments?.getString("loanType") ?: ""

            LoanApplication(loanType = LoanType.valueOf(loanType))
        }
    }
}