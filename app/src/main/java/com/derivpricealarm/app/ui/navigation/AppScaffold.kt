package com.derivpricealarm.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.derivpricealarm.app.ui.state.AppUiState
import com.derivpricealarm.app.ui.viewmodel.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveAppScaffold(
    appState: AppUiState,
    viewModel: AppViewModel
) {

    val navController = rememberNavController()

    val backStackEntry by
    navController.currentBackStackEntryAsState()

    val currentRoute =
        backStackEntry?.destination?.route

    val mainRoutes = setOf(
        AppRoute.Home.route,
        AppRoute.Alarms.route,
        AppRoute.Settings.route
    )

    val showBottomBar =
        currentRoute in mainRoutes

    val showBackButton =
        currentRoute != null &&
                currentRoute !in mainRoutes

    Scaffold(
        containerColor =
            MaterialTheme.colorScheme.background,

        topBar = {
            if (showBackButton) {
                TopAppBar(
                    title = {},
                    navigationIcon = {
                        IconButton(
                            onClick = {
                                navController.popBackStack()
                            }
                        ) {
                            Icon(
                                imageVector =
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Regresar"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor =
                            MaterialTheme.colorScheme.background
                    )
                )
            }
        },

        bottomBar = {
            if (showBottomBar) {
                AppBottomBar(
                    navController = navController
                )
            }
        }
    ) { innerPadding ->

        LiveAppNavHost(
            navController = navController,
            appState = appState,
            viewModel = viewModel,
            modifier = Modifier.padding(innerPadding)
        )
    }
}