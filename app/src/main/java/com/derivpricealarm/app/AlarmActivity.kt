
package com.derivpricealarm.app

import android.content.ComponentName
import android.content.Intent
import android.content.ServiceConnection
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.derivpricealarm.app.settings.AppSettings
import com.derivpricealarm.app.settings.SettingsRepository
import com.derivpricealarm.app.ui.screens.TriggeredAlarmScreen
import com.derivpricealarm.app.ui.theme.DerivPriceAlarmTheme
import kotlinx.coroutines.delay

class AlarmActivity : AppCompatActivity() {

    private var monitoringService by
    mutableStateOf<PriceMonitoringService?>(null)

    private var bindingRequested = false

    private val serviceConnection =
        object : ServiceConnection {

            override fun onServiceConnected(
                name: ComponentName?,
                service: IBinder?
            ) {

                val binder =
                    service as PriceMonitoringService.LocalBinder

                monitoringService = binder.getService()
            }

            override fun onServiceDisconnected(
                name: ComponentName?
            ) {

                monitoringService = null

                finish()
            }

            override fun onNullBinding(
                name: ComponentName?
            ) {

                finish()
            }

            override fun onBindingDied(
                name: ComponentName?
            ) {

                finish()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        configureLockScreen()

        val settingsRepository =
            SettingsRepository(applicationContext)

        setContent {

            val settings by settingsRepository.settings
                .collectAsState(initial = AppSettings())

            var triggeredAlarms by remember {
                mutableStateOf<List<TriggeredAlarm>>(emptyList())
            }

            var isAlarmSoundPlaying by remember {
                mutableStateOf(false)
            }

            var hasAlarmAudioFailed by remember {
                mutableStateOf(false)
            }

            var connectedCount by remember {
                mutableIntStateOf(0)
            }

            BackHandler(enabled = true) {}

            LaunchedEffect(monitoringService) {

                val service = monitoringService

                if (service == null) {

                    delay(5000)

                    if (monitoringService == null) {
                        finish()
                    }

                    return@LaunchedEffect
                }

                while (true) {

                    if (!service.isSessionActive()) {

                        finish()

                        break
                    }

                    triggeredAlarms =
                        service.getTriggeredAlarms()

                    isAlarmSoundPlaying =
                        service.isSoundPlaying()

                    hasAlarmAudioFailed =
                        service.hasAudioFailed()

                    connectedCount =
                        service.getHealthyInstrumentCount()

                    delay(250)
                }
            }

            DerivPriceAlarmTheme(
                darkTheme = settings.darkModeEnabled
            ) {

                if (triggeredAlarms.isNotEmpty()) {

                    TriggeredAlarmScreen(

                        triggeredAlarms = triggeredAlarms,

                        isAlarmSoundPlaying =
                            isAlarmSoundPlaying,

                        hasAlarmAudioFailed =
                            hasAlarmAudioFailed,

                        connectedCount =
                            connectedCount,

                        onStopAlarm = {

                            monitoringService?.stopAlarmSound()

                            finish()
                        }
                    )

                } else {

                    Surface(
                        modifier = Modifier.fillMaxSize(),

                        color = MaterialTheme.colorScheme.background
                    ) {

                        Box(
                            contentAlignment = Alignment.Center
                        ) {

                            CircularProgressIndicator()
                        }
                    }
                }
            }
        }

        bindMonitoringService()
    }

    private fun configureLockScreen() {

        if (
            Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.O_MR1
        ) {

            setShowWhenLocked(true)

            setTurnScreenOn(true)

        } else {

            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                        WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }

        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        )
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
            0
        )

        if (!bindingRequested) {

            finish()
        }
    }

    override fun onStart() {

        super.onStart()

        AlarmScreenCoordinator.isAlarmActivityVisible = true
    }

    override fun onStop() {

        AlarmScreenCoordinator.isAlarmActivityVisible = false

        super.onStop()
    }

    override fun onDestroy() {

        if (bindingRequested) {

            unbindService(serviceConnection)

            bindingRequested = false
        }

        monitoringService = null

        super.onDestroy()
    }
}
