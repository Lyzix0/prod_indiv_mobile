package com.example.prodfinalind.ui

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.example.prodfinalind.domain.Destinations
import com.example.prodfinalind.domain.LoanViewModel
import com.example.prodfinalind.ui.navigation.BottomNavigationBar
import com.example.prodfinalind.ui.navigation.applicationsGraph
import com.example.prodfinalind.ui.navigation.loanGraph

@Composable
fun LoanHubApp(navController: NavHostController,
               startDestination: String = Destinations.MY_REQUESTS) {
    Column(Modifier.padding(top = 65.dp, start=14.dp, end=5.dp)) {
        val tweenTransition = 120

        val viewModel: LoanViewModel = viewModel()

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
            // экран моих заявок
            applicationsGraph(navController, viewModel)

            // перемещается к навигации кредитов а там уже сохраняется состояние backstack)))
            loanGraph(navController, viewModel)
        }

        // навигация нижняя
        BottomNavigationBar(navController = navController)
    }
}


