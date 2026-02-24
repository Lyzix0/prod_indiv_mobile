package com.example.prodfinalind.ui.navigation

import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.navArgument
import com.example.prodfinalind.data.local.getFileData
import com.example.prodfinalind.data.local.loanApplicationFileFromString
import com.example.prodfinalind.domain.Destinations
import com.example.prodfinalind.domain.LoanViewModel
import com.example.prodfinalind.ui.pages.my_applications.ApplicationPage
import com.example.prodfinalind.ui.pages.my_applications.MyApplicationsPage


sealed class ApplicationsScreen(val route: String) {
    object List : ApplicationsScreen("applications_list") // список всех заявок с черновиками
    object Details : ApplicationsScreen("application_details/{fileName}") {
        // открывает табличку заполненную. Ее можно отредактировать
        fun createRoute(fileName: String) = "application_details/$fileName"
    }
}

fun NavGraphBuilder.applicationsGraph(navController: NavHostController,
                                      viewModel: LoanViewModel) {
    navigation(
        startDestination = ApplicationsScreen.List.route,
        route = Destinations.MY_REQUESTS
    ) {
        composable(
            route = ApplicationsScreen.List.route,
        ) {
            val context = LocalContext.current

            MyApplicationsPage(
                // открытие файла
                onOpenFile = { fileName ->
                    navController.navigate(ApplicationsScreen.Details.createRoute(fileName))
                },
                // открытие черновика
                onOpenDraft = { draftName ->
                    val fileData = getFileData(draftName, context)

                    val applicationFile = fileData?.let { loanApplicationFileFromString(it) }

                    if (applicationFile != null) {
                        viewModel.clearData()

                        applicationFile.data.forEach { (key, value) ->
                            val cleanValue = value.replace(" ₽", "")
                            viewModel.formData[key] = cleanValue

                            if (value.endsWith(" ₽")) {
                                viewModel.formDataRub[key] = cleanValue
                            }
                        }

                        navController.navigate(
                            LoansScreen.EnterLoanData.createRoute(applicationFile.loanType, 0)
                        ) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
            )
        }

        composable(
            route = ApplicationsScreen.Details.route,
            arguments = listOf(navArgument("fileName") { type = NavType.StringType })

        ) { backStackEntry ->
            val fileName = backStackEntry.arguments?.getString("fileName") ?: ""
            val context = LocalContext.current

            ApplicationPage(
                fileName = fileName,
                onBack = { navController.popBackStack() },
                onEdit = {
                    // при редактировании переходим по нижней навигации и начинаем заполнять заного заявку.
                    // отличие только в том, что поля некоторые уже заполнены
                    val fileData = getFileData(fileName, context)
                    val applicationFile = loanApplicationFileFromString(fileData!!)

                    if (applicationFile != null) {
                        viewModel.clearData()

                        applicationFile.data.forEach { (key, value) ->
                            val cleanValue = value.replace(" ₽", "")
                            viewModel.formData[key] = cleanValue

                            // если валюта (уже в рублях)
                            if (value.endsWith(" ₽")) {
                                viewModel.formDataRub[key] = cleanValue
                            }
                        }

                        navController.navigate(
                            LoansScreen.EnterLoanData.createRoute(applicationFile.loanType, 0)
                        ) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            )
        }
    }
}
