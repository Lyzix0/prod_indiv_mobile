package com.example.prodfinalind.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.prodfinalind.domain.LoanType
import com.example.prodfinalind.ui.pages.loans.LoanApplication
import com.example.prodfinalind.ui.pages.loans.LoansPage
import com.example.prodfinalind.ui.pages.loans.ShowLoanConfirm
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.prodfinalind.data.local.LoanFields.getFieldsByType
import com.example.prodfinalind.data.local.getFileNames
import com.example.prodfinalind.data.local.saveFile
import com.example.prodfinalind.domain.LoanApplicationFile
import com.example.prodfinalind.domain.LoanViewModel
import com.example.prodfinalind.domain.loans


sealed class LoansScreen(val route: String) {
    object Loans : LoansScreen("loans")
    object EnterLoanData : LoansScreen("enter_loan_data/{loanType}/{pageIndex}") {
        fun createRoute(loanType: LoanType, pageIndex: Int) =
            "enter_loan_data/${loanType.name}/$pageIndex"
    }
    object Summary : LoansScreen("summary/{loanType}") {
        fun createRoute(loanType: LoanType) = "summary/${loanType.name}"
    }
}

@Composable
fun LoanNavigation(viewModel: LoanViewModel = viewModel()) {
    val navController = rememberNavController()

    val animationDuration = 500

    NavHost(
        navController = navController,
        startDestination = LoansScreen.Loans.route,
    ) {
        composable(LoansScreen.Loans.route) {
            LoansPage(onOpen = { loanType ->
                viewModel.clearData()
                navController.navigate(LoansScreen.EnterLoanData.createRoute(loanType, 0))
            })
        }

        composable(
            // анимации
            enterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(animationDuration)
                )
            },
            exitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(animationDuration)
                )
            },
            popEnterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(animationDuration)
                )
            },
            popExitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(animationDuration)
                )
            },

            route = LoansScreen.EnterLoanData.route,
            arguments = listOf(
                navArgument("loanType") { type = NavType.StringType },
                navArgument("pageIndex") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val loanTypeStr = backStackEntry.arguments?.getString("loanType") ?: ""
            val pageIndex = backStackEntry.arguments?.getInt("pageIndex") ?: 0
            val loanType = LoanType.valueOf(loanTypeStr)
            val pages = getFieldsByType(loanType).pages

            val loanItem = loans.find { it.type == loanType }
            val context = LocalContext.current
            LoanApplication(
                loanType = loanType,
                pageNumber = pageIndex,
                onNextPage = {
                    val formData: Map<String, String> = viewModel.formData.toMutableMap().also { map ->
                        viewModel.formDataRub.forEach { (key) ->
                            map[key] = (viewModel.formDataRub[key] ?: "") + " ₽"
                        }
                    }

                    saveFile(LoanApplicationFile(loanType, formData),
                        context, true)

                    println(getFileNames(context, true))
                    
                    if (pageIndex < pages.size - 1) {
                        navController.navigate(LoansScreen.EnterLoanData.createRoute(loanType, pageIndex + 1))
                    } else {
                        navController.navigate(LoansScreen.Summary.createRoute(loanType))
                    }
                },
                onBackPage = { navController.popBackStack() },
                viewModel = viewModel,
                color = loanItem!!.iconColor
            )
        }

        composable(
            route = LoansScreen.Summary.route,
            arguments = listOf(navArgument("loanType") { type = NavType.StringType }),
            exitTransition = {
                // Выход с анимацией сверху
                slideOutVertically(targetOffsetY = { -it }) + fadeOut()
            },
            popExitTransition = null
        ) { backStackEntry ->
            val loanTypeStr = backStackEntry.arguments?.getString("loanType") ?: ""
            val loanType = LoanType.valueOf(loanTypeStr)

            val context = LocalContext.current

            // соединяем formData и currencyData из viewModel
            val formData: Map<String, String> = viewModel.formData.toMutableMap().also { map ->
                viewModel.formDataRub.forEach { (key) ->
                    map[key] = (viewModel.formDataRub[key] ?: "") + " ₽"
                }
            }

            ShowLoanConfirm(
                loanType = loanType,
                viewModel = viewModel,
                onConfirm = {
                    saveFile(LoanApplicationFile(loanType, formData), context)

                    navController.navigate(LoansScreen.Loans.route) {
                        popUpTo(LoansScreen.Loans.route) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }
    }
}