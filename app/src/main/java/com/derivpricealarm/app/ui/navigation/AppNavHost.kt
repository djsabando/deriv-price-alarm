@file:JvmName("AppNavHostKt")

package com.derivpricealarm.app.ui.navigation

import android.app.Activity
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.derivpricealarm.app.AlarmType
import com.derivpricealarm.app.MarketSymbol
import com.derivpricealarm.app.ui.screens.AlarmFormScreen
import com.derivpricealarm.app.ui.screens.AlarmsScreen
import com.derivpricealarm.app.ui.screens.HomeScreen
import com.derivpricealarm.app.ui.screens.SettingsScreen
import com.derivpricealarm.app.ui.screens.SoundSettingsScreen
import com.derivpricealarm.app.ui.state.AppUiState
import com.derivpricealarm.app.ui.viewmodel.AppViewModel
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import com.derivpricealarm.app.BuildConfig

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

    val storageErrorMessage =
        "Se detectó un problema en el almacenamiento de alarmas. " +
                "Para proteger los datos originales, no se pueden guardar cambios. " +
                "Las alarmas recuperadas pueden seguir sonando, pero sus cambios " +
                "y los TP automáticos no quedarán guardados."

    LaunchedEffect(appState.isServiceBound, appState.canSaveAlarms) {

        if (appState.isServiceBound && !appState.canSaveAlarms) {
            uiMessage = storageErrorMessage
        }
    }

    fun showAlarmOperationError(fallback: String) {

        uiMessage = if (!appState.canSaveAlarms) {
            storageErrorMessage
        } else {
            fallback
        }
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
        modifier = modifier,

        enterTransition = {
            EnterTransition.None
        },

        exitTransition = {
            ExitTransition.None
        },

        popEnterTransition = {
            EnterTransition.None
        },

        popExitTransition = {
            ExitTransition.None
        }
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

                onEditAlarm = { id ->
                    navController.navigate(
                        AppRoute.EditAlarm.createRoute(id)
                    )
                },

                onDeleteAlarm = { id ->

                    if (!viewModel.removeAlarm(id)) {
                        showAlarmOperationError(
                            "No se pudo eliminar la alarma. Inténtalo nuevamente."
                        )
                    }
                },

                onAlarmActiveChange = { id, enabled ->
                    if (!viewModel.setAlarmActive(id, enabled)) {
                        showAlarmOperationError(
                            "No se pudo cambiar el estado de la alarma. Inténtalo nuevamente."
                        )
                    }
                },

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

                onDeleteAlarm = { id ->

                    if (!viewModel.removeAlarm(id)) {
                        showAlarmOperationError(
                            "No se pudo eliminar la alarma. Inténtalo nuevamente."
                        )
                    }
                },

                onAlarmActiveChange = { id, enabled ->
                    if (!viewModel.setAlarmActive(id, enabled)) {
                        showAlarmOperationError(
                            "No se pudo cambiar el estado de la alarma. Inténtalo nuevamente."
                        )
                    }
                }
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
                        showAlarmOperationError(
                            "No se pudo crear la alarma. Inténtalo nuevamente."
                        )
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

                    onDelete = {
                        if (!viewModel.removeAlarm(alarm.id)) {
                            showAlarmOperationError(
                                "No se pudo eliminar la alarma. Inténtalo nuevamente."
                            )
                        }
                    },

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
                            showAlarmOperationError(
                                "No se pudo actualizar la alarma. Inténtalo nuevamente."
                            )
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

                appVersion = BuildConfig.VERSION_NAME,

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
