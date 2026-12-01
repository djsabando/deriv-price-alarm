package com.derivpricealarm.app

import android.Manifest
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.ViewModelProvider
import com.derivpricealarm.app.ui.navigation.LiveAppScaffold
import com.derivpricealarm.app.ui.screens.TriggeredAlarmScreen
import com.derivpricealarm.app.ui.theme.DerivPriceAlarmTheme
import com.derivpricealarm.app.ui.viewmodel.AppViewModel

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: AppViewModel

    private var bindingRequested = false

    private val serviceConnection =
        object : ServiceConnection {

            override fun onServiceConnected(
                name: ComponentName?,
                service: IBinder?
            ) {

                val binder =
                    service as PriceMonitoringService.LocalBinder

                viewModel.attachService(
                    binder.getService()
                )
            }

            override fun onServiceDisconnected(
                name: ComponentName?
            ) {

                viewModel.detachService()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        viewModel = ViewModelProvider(this)[
            AppViewModel::class.java
        ]


        setContent {

            val appState by
            viewModel.uiState.collectAsState()

            DerivPriceAlarmTheme(
                darkTheme = appState.settings.darkModeEnabled
            ) {

                LiveAppScaffold(
                    appState = appState,
                    viewModel = viewModel
                )

                if (
                    appState.isServiceBound &&
                    appState.isAlarmSessionActive &&
                    !AlarmScreenCoordinator.isAlarmActivityVisible
                ) {

                    Dialog(
                        onDismissRequest = {},

                        properties = DialogProperties(
                            dismissOnBackPress = false,
                            dismissOnClickOutside = false,
                            usePlatformDefaultWidth = false
                        )
                    ) {

                        TriggeredAlarmScreen(

                            triggeredAlarms =
                                appState.triggeredAlarms,

                            isAlarmSoundPlaying =
                                appState.isAlarmSoundPlaying,

                            hasAlarmAudioFailed =
                                appState.hasAlarmAudioFailed,

                            connectedCount =
                                appState.connectedCount,

                            onStopAlarm = {
                                viewModel.stopAlarmSound()
                            }
                        )
                    }
                }
            }
        }


        requestNotificationPermission()

        startMonitoringService()

        bindMonitoringService()

        if (savedInstanceState == null) {
            checkBatteryOptimization()
        }
    }

    private fun startMonitoringService() {

        val intent = Intent(
            this,
            PriceMonitoringService::class.java
        )

        startForegroundService(intent)
    }

    private fun bindMonitoringService() {

        if (bindingRequested) return

        val intent = Intent(
            this,
            PriceMonitoringService::class.java
        )

        bindingRequested = bindService(
            intent,
            serviceConnection,
            Context.BIND_AUTO_CREATE
        )
    }

    private fun requestNotificationPermission() {

        if (
            Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.TIRAMISU
        ) {

            if (
                checkSelfPermission(
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {

                requestPermissions(
                    arrayOf(
                        Manifest.permission.POST_NOTIFICATIONS
                    ),
                    100
                )
            }
        }
    }

    private fun checkBatteryOptimization() {

        viewModel.refreshBatteryOptimizationStatus()

        if (
            viewModel.uiState.value
                .batteryOptimizationIgnored
        ) return

        AlertDialog.Builder(this)

            .setTitle("Optimización de batería")

            .setMessage(
                "Para mejorar el monitoreo de precios " +
                        "con la pantalla apagada, se recomienda " +
                        "desactivar la optimización de batería " +
                        "para Deriv Price Alarm."
            )

            .setPositiveButton("Configurar") { _, _ ->

                try {

                    startActivity(
                        Intent(
                            Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS
                        )
                    )

                } catch (exception: Exception) {

                    Toast.makeText(
                        this,
                        "No se pudieron abrir los ajustes de batería",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }

            .setNegativeButton("Más tarde", null)

            .show()
    }

    override fun onResume() {

        super.onResume()

        AlarmScreenCoordinator.isMainActivityResumed = true

        viewModel.refreshBatteryOptimizationStatus()
    }

    override fun onPause() {

        AlarmScreenCoordinator.isMainActivityResumed = false

        super.onPause()
    }

    override fun onDestroy() {

        viewModel.detachService()

        if (bindingRequested) {

            unbindService(serviceConnection)

            bindingRequested = false
        }

        super.onDestroy()
    }
}