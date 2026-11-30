
package com.derivpricealarm.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

data class BottomNavItem(

    val destination: AppRoute,

    val label: String,

    val icon: ImageVector

)

val bottomNavItems = listOf(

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
