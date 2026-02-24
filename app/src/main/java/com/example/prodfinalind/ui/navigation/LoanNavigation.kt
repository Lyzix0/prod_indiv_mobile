package com.example.prodfinalind.ui.navigation

import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.prodfinalind.domain.LoanType
import com.example.prodfinalind.ui.pages.loans.LoanApplication
import com.example.prodfinalind.ui.pages.loans.LoansPage
import com.example.prodfinalind.ui.pages.loans.ShowLoanConfirm
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.navigation
import com.example.prodfinalind.data.local.LoanFields.getFieldsByType
import com.example.prodfinalind.domain.Destinations
import com.example.prodfinalind.domain.LoanViewModel
import com.example.prodfinalind.domain.loans


sealed class LoansScreen(val route: String) {
    object Loans : LoansScreen("loans_main")
    object EnterLoanData : LoansScreen("enter_loan_data/{loanType}/{pageIndex}") {
        fun createRoute(loanType: LoanType, pageIndex: Int) =
            "enter_loan_data/${loanType.name}/$pageIndex"
    }
    object Summary : LoansScreen("summary/{loanType}") {
        fun createRoute(loanType: LoanType) = "summary/${loanType.name}"
    }
}


fun NavGraphBuilder.loanGraph(navController: NavHostController) {
    navigation(startDestination = LoansScreen.Loans.route, route = Destinations.LOANS) {

        composable(LoansScreen.Loans.route) { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(Destinations.LOANS)
            }
            val viewModel: LoanViewModel = viewModel(parentEntry)

            LoansPage(onOpen = { loanType ->
                viewModel.clearData()
                navController.navigate(LoansScreen.EnterLoanData.createRoute(loanType, 0))
            })
        }

        composable(route = LoansScreen.EnterLoanData.route, arguments = listOf(
                navArgument("loanType") { type = NavType.StringType },
                navArgument("pageIndex") { type = NavType.IntType }))
        { backStackEntry ->

            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(Destinations.LOANS)
            }
            val viewModel: LoanViewModel = viewModel(parentEntry)

            val loanTypeStr = backStackEntry.arguments?.getString("loanType") ?: ""
            val pageIndex = backStackEntry.arguments?.getInt("pageIndex") ?: 0
            val loanType = LoanType.valueOf(loanTypeStr)

            val pages = getFieldsByType(loanType).pages
            val loanItem = loans.find { it.type == loanType }

            LoanApplication(loanType = loanType,
                pageNumber = pageIndex, viewModel = viewModel,
                color = loanItem?.iconColor ?: Color.Gray,
                onNextPage = {
                    if (pageIndex < pages.size - 1) {
                        navController.navigate(LoansScreen.EnterLoanData.createRoute(loanType, pageIndex + 1))
                    } else {
                        navController.navigate(LoansScreen.Summary.createRoute(loanType))
                    }
                },
                onBackPage = { navController.popBackStack() }
            )
        }

        composable(route = LoansScreen.Summary.route,
                   arguments = listOf(navArgument("loanType") { type = NavType.StringType }))

        { backStackEntry ->
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(Destinations.LOANS)
            }
            val viewModel: LoanViewModel = viewModel(parentEntry)

            val loanTypeStr = backStackEntry.arguments?.getString("loanType") ?: ""
            val loanType = LoanType.valueOf(loanTypeStr)

            ShowLoanConfirm(loanType = loanType, viewModel = viewModel,
                onConfirm = {
                    navController.navigate(LoansScreen.Loans.route) {
                        popUpTo(LoansScreen.Loans.route) { inclusive = true }
                    }
                }, onBack = { navController.popBackStack() }
            )
        }
    }
}