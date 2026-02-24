package com.example.prodfinalind.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.navArgument
import com.example.prodfinalind.domain.Destinations
import com.example.prodfinalind.ui.pages.my_applications.ApplicationPage
import com.example.prodfinalind.ui.pages.my_applications.MyApplicationsPage


sealed class ApplicationsScreen(val route: String) {
    object List : ApplicationsScreen("applications_list")
    object Details : ApplicationsScreen("application_details/{fileName}") {
        fun createRoute(fileName: String) = "application_details/$fileName"
    }
}

fun NavGraphBuilder.applicationsGraph(navController: NavHostController) {
    navigation(
        startDestination = ApplicationsScreen.List.route,
        route = Destinations.MY_REQUESTS
    ) {
        composable(
            route = ApplicationsScreen.List.route,
            enterTransition = {
                fadeIn(animationSpec = tween(500))
            },
            exitTransition = {
                fadeOut(animationSpec = tween(500))
            }
        ) {
            MyApplicationsPage(
                onOpen = { fileName ->
                    navController.navigate(ApplicationsScreen.Details.createRoute(fileName))
                },
            )
        }

        composable(
            route = ApplicationsScreen.Details.route,
            arguments = listOf(navArgument("fileName") { type = NavType.StringType }),
            enterTransition = {
                slideInVertically(
                    initialOffsetY = { it },
                    animationSpec = tween(500)
                ) + fadeIn(animationSpec = tween(500))
            },
            exitTransition = {
                fadeOut(animationSpec = tween(500))
            },
            popEnterTransition = {
                fadeIn(animationSpec = tween(500))
            },
            popExitTransition = {
                slideOutVertically(
                    targetOffsetY = { it },
                    animationSpec = tween(500)
                ) + fadeOut(animationSpec = tween(500))
            }

        ) { backStackEntry ->
            val fileName = backStackEntry.arguments?.getString("fileName") ?: ""

            ApplicationPage(
                fileName = fileName,
                onBack = { navController.popBackStack() },
                onEdit = {
                    navController.navigate(Destinations.LOANS) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}
