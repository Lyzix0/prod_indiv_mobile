package com.example.prodfinalind.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.prodfinalind.ui.navigation.Destinations


@Composable
fun LoanHubApp(navController: NavHostController,
               startDestination: String = Destinations.MY_REQUESTS) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Destinations.MY_REQUESTS) { HomeScreen() }
        composable(Destinations.LOANS) { DetailsScreen() }
    }
}

@Composable
fun DetailsScreen() {
    Text("!!!!!!!!!!", fontSize = 100.sp)
}

@Composable
fun HomeScreen() {
    Text("????????", fontSize = 100.sp)

}