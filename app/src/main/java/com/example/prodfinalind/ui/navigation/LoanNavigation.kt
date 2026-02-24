package com.example.prodfinalind.ui.navigation

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.prodfinalind.domain.LoanType
import com.example.prodfinalind.ui.pages.loans.LoanApplication
import com.example.prodfinalind.ui.pages.loans.LoansPage
import com.example.prodfinalind.ui.pages.loans.ShowLoanConfirm
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.navigation
import com.example.prodfinalind.data.local.LoanFields.getFieldsByType
import com.example.prodfinalind.data.local.deleteFile
import com.example.prodfinalind.data.local.getFileNames
import com.example.prodfinalind.domain.Destinations
import com.example.prodfinalind.domain.LoanViewModel
import com.example.prodfinalind.domain.loans


sealed class LoansScreen(val route: String) {
    object Loans : LoansScreen("loans_main") // экран с выбором кредита

    object EnterLoanData : LoansScreen("enter_loan_data/{loanType}/{pageIndex}") {
        // принимает тип кредитной заявки и страницу
        fun createRoute(loanType: LoanType, pageIndex: Int) =
            "enter_loan_data/${loanType.name}/$pageIndex"
    }
    object Summary : LoansScreen("summary/{loanType}") {
        // итоговая табличка
        fun createRoute(loanType: LoanType) = "summary/${loanType.name}"
    }
}


fun NavGraphBuilder.loanGraph(navController: NavHostController, viewModel: LoanViewModel) {
    // навигация по кредитной заявке. Есть основной экран, экраны заполнения (этапы), и предпросмотр
    navigation(startDestination = LoansScreen.Loans.route, route = Destinations.LOANS) {

        composable(LoansScreen.Loans.route) {
            LoansPage(onOpen = { loanType ->
                viewModel.clearData()
                navController.navigate(LoansScreen.EnterLoanData.createRoute(loanType, 0))
            })
        }

        composable(route = LoansScreen.EnterLoanData.route, arguments = listOf(
                navArgument("loanType") { type = NavType.StringType },
                navArgument("pageIndex") { type = NavType.IntType }))
        { backStackEntry ->
            val loanTypeStr = backStackEntry.arguments?.getString("loanType") ?: ""
            val pageIndex = backStackEntry.arguments?.getInt("pageIndex") ?: 0
            val loanType = LoanType.valueOf(loanTypeStr)
            val context = LocalContext.current

            val pages = getFieldsByType(loanType).pages
            val loanItem = loans.find { it.type == loanType }

            LoanApplication(loanType = loanType,
                pageNumber = pageIndex, viewModel = viewModel,
                color = loanItem?.iconColor ?: Color.Gray,
                onNextPage = {
                    // сохранение черновика
                    viewModel.saveData(loanType, context, true)
                    
                    if (pageIndex < pages.size - 1) {
                        navController.navigate(LoansScreen.EnterLoanData.createRoute(loanType, pageIndex + 1))
                    } else {
                        navController.navigate(LoansScreen.Summary.createRoute(loanType))
                    }
                },
                onBackPage = {
                    viewModel.saveData(loanType, context, true)
                    navController.popBackStack()
                }
            )
        }

        composable(route = LoansScreen.Summary.route,
                   arguments = listOf(navArgument("loanType") { type = NavType.StringType }))

        { backStackEntry ->
            val loanTypeStr = backStackEntry.arguments?.getString("loanType") ?: ""
            val loanType = LoanType.valueOf(loanTypeStr)
            val context = LocalContext.current

            ShowLoanConfirm(loanType = loanType, viewModel = viewModel,
                onConfirm = {
                    viewModel.saveData(loanType, context)

                    // удаление черновика, если сохранили файл
                    val draftFiles = getFileNames(context, true)
                    for (x in draftFiles) {
                        if (x.contains(loanType.name)) {
                            deleteFile(x, context)
                        }
                    }

                    navController.navigate(LoansScreen.Loans.route) {
                        popUpTo(LoansScreen.Loans.route) { inclusive = true }
                    }
                },
                onBack = {
                    viewModel.saveData(loanType, context, true)
                    navController.popBackStack()
                }
            )
        }
    }
}