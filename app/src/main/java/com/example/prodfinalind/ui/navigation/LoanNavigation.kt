package com.example.prodfinalind.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.prodfinalind.domain.LoanFields.getFieldsByType
import com.example.prodfinalind.domain.LoanType
import com.example.prodfinalind.ui.pages.loans.LoanApplication
import com.example.prodfinalind.ui.pages.loans.LoansPage
import com.example.prodfinalind.ui.pages.loans.ShowLoanConfirm
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.prodfinalind.data.local.LoanDataFiler
import com.example.prodfinalind.domain.LoanViewModel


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
fun LoanNavigation(viewModel: LoanViewModel = viewModel()) {
    val navController = rememberNavController()
    val formData = viewModel.formData
    val animationDuration = 500

    NavHost(
        navController = navController,
        startDestination = Screen.Loans.route,

        // анимации свайпа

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
        }
    ) {
        composable(Screen.Loans.route) {
            LoansPage(onOpen = { loanType ->
                viewModel.clearData()
                navController.navigate(Screen.EnterLoanData.createRoute(loanType, 0))
            })
        }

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

        composable(
            route = Screen.Summary.route,
            arguments = listOf(navArgument("loanType") { type = NavType.StringType })
        ) { backStackEntry ->
            val loanTypeStr = backStackEntry.arguments?.getString("loanType") ?: ""
            val loanType = LoanType.valueOf(loanTypeStr)

            val context = LocalContext.current

            ShowLoanConfirm(
                loanType = loanType,
                formData = formData,
                onConfirm = {
                    var data = ""
                    formData.forEach { (key, value) ->
                        data += "$key;$value\n"
                    }
                    LoanDataFiler().saveFile(loanType.name, data, context)
                    val filename = LoanDataFiler().getFileNames(context)[0]
                    println(filename)
                    println(LoanDataFiler().getFileData(filename, context))

                    navController.navigate(Screen.Loans.route) {
                        popUpTo(Screen.Loans.route) { inclusive = true }
                    }


                },
                onBack = { navController.popBackStack() }
            )
        }
    }
}