package com.example.prodfinalind.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.prodfinalind.domain.LoanViewModel
import com.example.prodfinalind.ui.pages.my_applications.MyApplicationsPage


sealed class ApplicationsScreen(val route: String) {
    object List : ApplicationsScreen("applications_list")
    object Details : ApplicationsScreen("application_details/{fileName}") {
        fun createRoute(fileName: String) = "application_details/$fileName"
    }
}

@Composable
fun ApplicationsNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = ApplicationsScreen.List.route,
    ) {
        composable(ApplicationsScreen.List.route) {
            MyApplicationsPage(onOpen = { fileName ->
                navController.navigate(ApplicationsScreen.Details.createRoute(fileName))
            })
        }
    }
}