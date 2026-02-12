package com.example.prodfinalind.ui.navigation

import androidx.compose.foundation.layout.height
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState


object Destinations {
    const val MY_REQUESTS = "myRequests"
    const val LOANS = "loans"
}

object NavBarItems {
    val BarItems = listOf(
        BarItem(
            image = Icons.Filled.Home,
            title = "Мои заявки",
            route = Destinations.MY_REQUESTS
        ),
        BarItem(
            image = Icons.Filled.Home,
            title = "Кредиты",
            route = Destinations.LOANS
        ),
    )
}

data class BarItem(
    val title: String,
    val route: String,
    val image: ImageVector
)


@Composable
fun BottomNavigationBar(navController: NavController) {
    // спи###л ой ну позаимствовал)) тут https://metanit.com/kotlin/jetpack/17.4.php

    NavigationBar(modifier = Modifier.height(100.dp)) {
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route

        NavBarItems.BarItems.forEach { navItem ->
            NavigationBarItem(
                selected = currentRoute == navItem.route,
                onClick = {
                    navController.navigate(navItem.route) {
                        popUpTo(navController.graph.findStartDestination().id) {saveState = true}
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = {
                    Icon(imageVector = navItem.image,
                        contentDescription = navItem.title)
                },
                label = {
                    Text(text = navItem.title)
                }
            )
        }
    }
}

