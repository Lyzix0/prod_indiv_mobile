package com.example.prodfinalind.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.prodfinalind.ui.pages.my_applications.ApplicationPage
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

        composable(
            route = ApplicationsScreen.Details.route,
            arguments = listOf(navArgument("fileName") { type = NavType.StringType })
        ) { backStackEntry ->
            val fileName = backStackEntry.arguments?.getString("fileName") ?: ""

            ApplicationPage (fileName = fileName, onBack = { navController.popBackStack() })
        }
    }
}

