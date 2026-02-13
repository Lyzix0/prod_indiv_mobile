package com.example.prodfinalind.ui.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Icon
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.prodfinalind.domain.Destinations


object NavBarItems {
    val BarItems = listOf(
        BarItem(
            image = Icons.Filled.Home,
            title = "Мои заявки",
            route = Destinations.MY_REQUESTS
        ),
        BarItem(
            image = Icons.Filled.Menu,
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

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    NavigationUi(navController, currentDestination)
}

@Composable
fun NavigationUi(navController: NavController, currentDestination: NavDestination?) {
    // ui сгенирила нейронка
    Box(
        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.background(Color(0xFFF5F5F5), CircleShape).padding(6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            NavBarItems.BarItems.forEach { navItem ->
                val isSelected = currentDestination?.hierarchy?.any { it.route == navItem.route } == true

                val animationDuration = 300

                val animatedBgColor by animateColorAsState(
                    targetValue = if (isSelected) Color(0xFFE0E0E0) else Color.Transparent,
                    animationSpec = tween(durationMillis = animationDuration),
                    label = "bgColor"
                )

                val animatedContentColor by animateColorAsState(
                    targetValue = if (isSelected) Color(0xFF007BFF) else Color.Black,
                    animationSpec = tween(durationMillis = animationDuration),
                    label = "contentColor"
                )

                Box(contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(animatedBgColor)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            val isSelected = currentDestination?.hierarchy?.any { it.route == navItem.route } == true

                            // при нажатии на ту же самую кнопку навигации состояние переходит в изначальное
                            if (isSelected) {
                                navController.navigate(navItem.route) {
                                    popUpTo(navItem.route) { inclusive = true }
                                }
                            } else {
                                navController.navigate(navItem.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                        .padding(horizontal = 24.dp, vertical = 8.dp),
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = navItem.image,
                            contentDescription = navItem.title,
                            tint = animatedContentColor,
                        )
                        Text(text = navItem.title, fontSize = 9.sp,
                            fontWeight = FontWeight.Medium,
                            color = animatedContentColor
                        )
                    }
                }
            }
        }
    }
}