
package com.derivpricealarm.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.derivpricealarm.app.ui.theme.DerivTheme

@Composable
fun AppBottomBar(
    navController: NavHostController
) {
    val backStackEntry by
    navController.currentBackStackEntryAsState()

    val currentRoute =
        backStackEntry?.destination?.route

    val items = listOf(
        BottomNavItem(
            destination = AppRoute.Home,
            label = "Inicio",
            icon = Icons.Default.Home
        ),
        BottomNavItem(
            destination = AppRoute.Alarms,
            label = "Alarmas",
            icon = Icons.Default.Notifications
        ),
        BottomNavItem(
            destination = AppRoute.Settings,
            label = "Ajustes",
            icon = Icons.Default.Settings
        )
    )

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        items.forEach { item ->

            val selected =
                currentRoute == item.destination.route

            NavigationBarItem(
                selected = selected,
                onClick = {

                    val targetRoute = when (
                        item.destination
                    ) {
                        AppRoute.Alarms ->
                            AppRoute.Alarms.createRoute()

                        else -> item.destination.route
                    }

                    navController.navigate(targetRoute) {
                        popUpTo(
                            navController.graph
                                .findStartDestination().id
                        ) {
                            inclusive = false
                            saveState = false
                        }

                        launchSingleTop = true
                        restoreState = false
                    }
                },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label
                    )
                },
                label = {
                    Text(item.label)
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor =
                        MaterialTheme.colorScheme.primary,
                    selectedTextColor =
                        MaterialTheme.colorScheme.primary,
                    unselectedIconColor =
                        DerivTheme.colors.secondaryText,
                    unselectedTextColor =
                        DerivTheme.colors.secondaryText,
                    indicatorColor = Color.Transparent
                )
            )
        }
    }
}
