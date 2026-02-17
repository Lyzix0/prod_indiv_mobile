package com.example.prodfinalind.ui

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.prodfinalind.data.UserTipsApi
import com.example.prodfinalind.domain.Destinations
import com.example.prodfinalind.ui.navigation.BottomNavigationBar
import com.example.prodfinalind.ui.navigation.LoanNavigation
import com.example.prodfinalind.ui.pages.MyApplications
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory


object RetrofitClient {
    private const val BASE_URL = "https://suggestions.dadata.ru/suggestions/api/"

    val api: UserTipsApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(UserTipsApi::class.java)
    }
}


@Composable
fun LoanHubApp(navController: NavHostController,
               startDestination: String = Destinations.MY_REQUESTS) {
    Column(Modifier.padding(top = 80.dp, start=14.dp, end=5.dp)) {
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
            composable(Destinations.MY_REQUESTS) { MyApplications() }

            // перемещается к навигации кредитов а там уже сохраняется состояние backstack)))
            composable(Destinations.LOANS) { LoanNavigation() }
        }

        // навигация нижняя
        BottomNavigationBar(navController = navController)
    }
}


