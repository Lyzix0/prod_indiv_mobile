package com.example.prodfinalind.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.prodfinalind.domain.LoanFields.getFieldsByType
import com.example.prodfinalind.domain.LoanType
import com.example.prodfinalind.ui.pages.LoanApplication
import com.example.prodfinalind.ui.pages.LoansPage
import com.example.prodfinalind.ui.pages.ShowLoanConfirm


sealed class Screen(val route: String) {
    object Loans : Screen("loans")
    object EnterLoanData : Screen("enter_loan_data/{loanType}/{pageIndex}") {
        fun createRoute(loanType: LoanType, pageIndex: Int) =
            "enter_loan_data/${loanType.name}/$pageIndex"
    }
    object Summary : Screen("summary/{loanType}") {
        fun createRoute(loanType: LoanType) = "summary/${loanType.name}"
    }
}

@Composable
fun LoanNavigation() {
    val navController = rememberNavController()
    val formData = remember { mutableMapOf<String, String>() }

    NavHost(
        navController = navController,
        startDestination = Screen.Loans.route
    ) {
        composable(Screen.Loans.route) {
            LoansPage(onOpen = { loanType ->
                navController.navigate(Screen.EnterLoanData.createRoute(loanType, 0))
            })
        }

        // заполнение формы
        composable(
            route = Screen.EnterLoanData.route,
            arguments = listOf(
                navArgument("loanType") { type = NavType.StringType },
                navArgument("pageIndex") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val loanTypeStr = backStackEntry.arguments?.getString("loanType") ?: ""
            val pageIndex = backStackEntry.arguments?.getInt("pageIndex") ?: 0
            val loanType = LoanType.valueOf(loanTypeStr)
            val pages = getFieldsByType(loanType).pages

            LoanApplication(
                loanType = loanType,
                pageNumber = pageIndex,
                onNextPage = {
                    if (pageIndex < pages.size - 1) {
                        navController.navigate(Screen.EnterLoanData.createRoute(loanType, pageIndex + 1))
                    } else {
                        navController.navigate(Screen.Summary.createRoute(loanType))
                    }
                },
                onBackPage = { navController.popBackStack() },
                formData = formData
            )
        }

        // предпросмотр заявки
        composable(
            route = Screen.Summary.route,
            arguments = listOf(navArgument("loanType") { type = NavType.StringType })
        ) { backStackEntry ->
            val loanTypeStr = backStackEntry.arguments?.getString("loanType") ?: ""
            val loanType = LoanType.valueOf(loanTypeStr)

            ShowLoanConfirm(
                loanType = loanType,
                formData = formData,
                onConfirm = {
                    navController.navigate(Screen.Loans.route) {
                        popUpTo(Screen.Loans.route) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }
    }
}