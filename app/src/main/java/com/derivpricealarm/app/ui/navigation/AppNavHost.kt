
package com.derivpricealarm.app.ui.navigation

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.derivpricealarm.app.AlarmType
import com.derivpricealarm.app.MarketSymbol
import com.derivpricealarm.app.ui.screens.*

@Composable
fun AppNavHost(
    navController: NavHostController,
    appState: DemoAppState,
    modifier: Modifier = Modifier
) {
    var demoMessage by remember {
        mutableStateOf<String?>(null)
    }

    var soundPickerCallback by remember {
        mutableStateOf<((String?) -> Unit)?>(null)
    }

    NavHost(
        navController = navController,
        startDestination = AppRoute.Home.route,
        modifier = modifier
    ) {

        // HOME

        composable(AppRoute.Home.route) {
            HomeScreen(
                prices = appState.prices,
                alarms = appState.alarms,
                connectedCount = appState.connectedCount,

                onSettingsClick = {
                    navController.navigate(
                        AppRoute.Settings.route
                    ) {
                        launchSingleTop = true
                    }
                },

                onInstrumentClick = { market ->
                    navController.navigate(
                        AppRoute.Alarms.createRoute(
                            market.symbol
                        )
                    )
                },

                onCreateAlarm = {
                    navController.navigate(
                        AppRoute.CreateAlarm.createRoute()
                    )
                },

                onEditAlarm = { id ->
                    navController.navigate(
                        AppRoute.EditAlarm.createRoute(id)
                    )
                },

                onDeleteAlarm = appState::removeAlarm,

                onAlarmActiveChange =
                    appState::setAlarmActive,

                onViewAllAlarms = {
                    navController.navigate(
                        AppRoute.Alarms.createRoute()
                    )
                }
            )
        }

        // ALARMS

        composable(
            route = AppRoute.Alarms.route,
            arguments = listOf(
                navArgument("symbol") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { entry ->

            val symbol =
                entry.arguments?.getString("symbol")

            val initialMarket = symbol?.let {
                MarketSymbol.fromSymbol(it)
            }

            AlarmsScreen(
                alarms = appState.alarms,
                initialMarket = initialMarket,

                onCreateAlarm = {
                    navController.navigate(
                        AppRoute.CreateAlarm.createRoute(
                            initialMarket?.symbol
                        )
                    )
                },

                onEditAlarm = { id ->
                    navController.navigate(
                        AppRoute.EditAlarm.createRoute(id)
                    )
                },

                onDeleteAlarm = appState::removeAlarm,

                onAlarmActiveChange =
                    appState::setAlarmActive
            )
        }

        // CREATE ALARM

        composable(
            route = AppRoute.CreateAlarm.route,
            arguments = listOf(
                navArgument("symbol") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { entry ->

            val symbol =
                entry.arguments?.getString("symbol")

            val initialMarket = symbol?.let {
                MarketSymbol.fromSymbol(it)
            }

            AlarmFormScreen(
                prices = appState.prices,
                initialMarket = initialMarket,

                onSave = { market, type, price ->
                    appState.addAlarm(
                        market,
                        type,
                        price
                    )

                    navController.popBackStack()
                }
            )
        }

        // EDIT ALARM

        composable(
            route = AppRoute.EditAlarm.route,
            arguments = listOf(
                navArgument("alarmId") {
                    type = NavType.StringType
                }
            )
        ) { entry ->

            val alarmId =
                entry.arguments?.getString("alarmId")

            val alarm = appState.alarms.find {
                it.id == alarmId
            }

            if (alarm != null) {
                AlarmFormScreen(
                    prices = appState.prices,
                    existingAlarm = alarm,

                    onSave = { market, type, price ->
                        appState.updateAlarm(
                            alarm.id,
                            market,
                            type,
                            price
                        )

                        navController.popBackStack()
                    }
                )
            } else {
                LaunchedEffect(alarmId) {
                    navController.popBackStack()
                }
            }
        }

        // SETTINGS

        composable(AppRoute.Settings.route) {
            SettingsScreen(
                settings = appState.settings,
                connectedCount = appState.connectedCount,
                batteryOptimizationIgnored =
                    appState.batteryOptimizationIgnored,

                inSoundName = appState.getSoundName(
                    appState.settings.inAlarmSound
                ),

                tpSoundName = appState.getSoundName(
                    appState.settings.tpAlarmSound
                ),

                appVersion = "0.2.0",

                onDarkModeChange =
                    appState::setDarkMode,

                onConnectionWarningChange =
                    appState::setConnectionWarning,

                onSoundClick = { type ->
                    navController.navigate(
                        AppRoute.Sounds.createRoute(type)
                    )
                },

                onBatteryOptimizationClick = {
                    demoMessage =
                        "La configuración de batería se " +
                                "integrará con Android en la fase 8."
                }
            )
        }

        // SOUND SETTINGS

        composable(
            route = AppRoute.Sounds.route,
            arguments = listOf(
                navArgument("alarmType") {
                    type = NavType.StringType
                }
            )
        ) { entry ->

            val typeName =
                entry.arguments?.getString("alarmType")

            val alarmType = AlarmType.entries.find {
                it.name == typeName
            }

            if (alarmType != null) {
                SoundSettingsScreen(
                    alarmType = alarmType,

                    currentPreference =
                        appState.getAlarmSound(alarmType),

                    onSelectCustomSound = { _, callback ->
                        soundPickerCallback = callback
                    },

                    onSave = { preference ->
                        appState.setAlarmSound(
                            alarmType,
                            preference
                        )

                        navController.popBackStack()
                    }
                )
            } else {
                LaunchedEffect(typeName) {
                    navController.popBackStack()
                }
            }
        }

        // TRIGGERED ALARM - RESERVED FOR PHASE 9

        composable(AppRoute.TriggeredAlarm.route) {
            PlaceholderScreen(
                title = "Alarma disparada",
                description =
                    "Esta pantalla se implementará en la fase 9.",
                actions = listOf(
                    NavigationAction(
                        label = "Regresar",
                        onClick = {
                            navController.popBackStack()
                        }
                    )
                )
            )
        }
    }

    // SIMULATED ANDROID ACTION

    demoMessage?.let { message ->
        AlertDialog(
            onDismissRequest = {
                demoMessage = null
            },
            title = {
                Text("Acción simulada")
            },
            text = {
                Text(message)
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        demoMessage = null
                    }
                ) {
                    Text("Aceptar")
                }
            }
        )
    }

    // SIMULATED CUSTOM SOUND PICKER

    soundPickerCallback?.let { callback ->
        AlertDialog(
            onDismissRequest = {
                callback(null)
                soundPickerCallback = null
            },
            title = {
                Text("Seleccionar sonido")
            },
            text = {
                Text(
                    "Simulación del selector de sonidos de Android."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        callback(
                            "content://preview/alarm/1"
                        )
                        soundPickerCallback = null
                    }
                ) {
                    Text("Seleccionar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        callback(null)
                        soundPickerCallback = null
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}
