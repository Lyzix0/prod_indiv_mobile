package com.example.prodfinalind.ui

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.prodfinalind.ui.navigation.BottomNavigationBar
import com.example.prodfinalind.ui.navigation.Destinations


@Composable
fun LoanHubApp(navController: NavHostController,
               startDestination: String = Destinations.MY_REQUESTS) {
    Column {
        val tweenTransition = 120

        NavHost(
            navController = navController,
            startDestination = startDestination, modifier = Modifier.weight(1f),

            // анимации перехода экранов
            enterTransition = {
                fadeIn(animationSpec = tween(tweenTransition))
            },
            exitTransition = {
                fadeOut(animationSpec = tween(tweenTransition))
            },
        ) {
            composable(Destinations.MY_REQUESTS) { HomeScreen() }
            composable(Destinations.LOANS) { DetailsScreen() }
        }
        BottomNavigationBar(navController = navController)
    }
}


@Composable
fun HomeScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text("Первый экран")
    }
}


@Composable
fun DetailsScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text("Второй экран")
    }
}

