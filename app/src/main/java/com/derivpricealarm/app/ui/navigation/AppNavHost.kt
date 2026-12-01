@file:JvmName("AppNavHostKt")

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
import com.derivpricealarm.app.ui.state.AppUiState
import com.derivpricealarm.app.ui.viewmodel.AppViewModel
import android.app.Activity
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext

@Composable
fun LiveAppNavHost(
    navController: NavHostController,
    appState: AppUiState,
    viewModel: AppViewModel,
    modifier: Modifier = Modifier
) {

    val context = LocalContext.current

    var uiMessage by remember {
        mutableStateOf<String?>(null)
    }

    var soundPickerCallback by remember {
        mutableStateOf<((String?) -> Unit)?>(null)
    }

    val soundPickerLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.StartActivityForResult()
        ) { result ->

            val callback = soundPickerCallback

            soundPickerCallback = null

            if (result.resultCode == Activity.RESULT_OK) {

                @Suppress("DEPRECATION")
                val selectedUri =
                    result.data?.getParcelableExtra<Uri>(
                        RingtoneManager.EXTRA_RINGTONE_PICKED_URI
                    )

                callback?.invoke(selectedUri?.toString())

            } else {

                callback?.invoke(null)
            }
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

                onDeleteAlarm = viewModel::removeAlarm,

                onAlarmActiveChange =
                    viewModel::setAlarmActive,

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

                onDeleteAlarm = viewModel::removeAlarm,

                onAlarmActiveChange =
                    viewModel::setAlarmActive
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

                    val success = viewModel.addAlarm(
                        market,
                        type,
                        price
                    )

                    if (success) {
                        navController.popBackStack()
                    } else {
                        uiMessage =
                            "No se pudo crear la alarma. Inténtalo nuevamente."
                    }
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

                        val success = viewModel.updateAlarm(
                            alarm.id,
                            market,
                            type,
                            price
                        )

                        if (success) {
                            navController.popBackStack()
                        } else {
                            uiMessage =
                                "No se pudo actualizar la alarma. Inténtalo nuevamente."
                        }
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

                inSoundName = viewModel.getSoundName(
                    appState.settings.inAlarmSound
                ),

                tpSoundName = viewModel.getSoundName(
                    appState.settings.tpAlarmSound
                ),

                appVersion = "0.2.0",

                onDarkModeChange =
                    viewModel::setDarkMode,

                onConnectionWarningChange =
                    viewModel::setConnectionWarning,

                onSoundClick = { type ->
                    navController.navigate(
                        AppRoute.Sounds.createRoute(type)
                    )
                },

                onBatteryOptimizationClick = {

                    try {
                        val intent = Intent(
                            Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS
                        )

                        context.startActivity(intent)

                    } catch (exception: Exception) {

                        uiMessage =
                            "No se pudieron abrir los ajustes de batería."
                    }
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
                        viewModel.getAlarmSound(alarmType),

                    onSelectCustomSound = { currentUri, callback ->

                        soundPickerCallback = callback

                        val intent = Intent(
                            RingtoneManager.ACTION_RINGTONE_PICKER
                        ).apply {

                            putExtra(
                                RingtoneManager.EXTRA_RINGTONE_TYPE,
                                RingtoneManager.TYPE_ALARM
                            )

                            putExtra(
                                RingtoneManager.EXTRA_RINGTONE_TITLE,
                                "Seleccionar sonido de alarma"
                            )

                            putExtra(
                                RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT,
                                false
                            )

                            putExtra(
                                RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT,
                                false
                            )

                            putExtra(
                                RingtoneManager.EXTRA_RINGTONE_EXISTING_URI,
                                currentUri?.let { Uri.parse(it) }
                            )
                        }

                        try {

                            soundPickerLauncher.launch(intent)

                        } catch (exception: Exception) {

                            soundPickerCallback = null

                            callback(null)

                            uiMessage =
                                "No se pudo abrir el selector de sonidos."
                        }
                    },

                    onSave = { preference ->
                        viewModel.setAlarmSound(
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

    uiMessage?.let { message ->
        AlertDialog(
            onDismissRequest = {
                uiMessage = null
            },
            title = {
                Text("Deriv Price Alarm")
            },
            text = {
                Text(message)
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        uiMessage = null
                    }
                ) {
                    Text("Aceptar")
                }
            }
        )
    }

}
