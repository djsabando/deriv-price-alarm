
package com.derivpricealarm.app.ui.navigation

import androidx.compose.runtime.*
import com.derivpricealarm.app.AlarmType
import com.derivpricealarm.app.MarketSymbol
import com.derivpricealarm.app.PriceAlarm
import com.derivpricealarm.app.settings.AppSettings
import com.derivpricealarm.app.settings.AlarmSoundPreference

class DemoAppState {

    var prices by mutableStateOf(
        mapOf(
            "BOOM1000" to 12458.321,
            "BOOM900" to 8721.456,
            "CRASH900" to 9342.781,
            "CRASH600" to 6124.562
        )
    )
        private set

    var alarms by mutableStateOf(
        listOf(
            PriceAlarm(
                symbol = "BOOM1000",
                targetPrice = 12450.0,
                alarmType = AlarmType.IN
            ),
            PriceAlarm(
                symbol = "BOOM900",
                targetPrice = 8750.0,
                alarmType = AlarmType.TP
            ),
            PriceAlarm(
                symbol = "CRASH900",
                targetPrice = 9350.0,
                alarmType = AlarmType.IN
            ),
            PriceAlarm(
                symbol = "CRASH600",
                targetPrice = 6100.0,
                alarmType = AlarmType.TP,
                isActive = false,
                isTriggered = true
            )
        )
    )
        private set

    var settings by mutableStateOf(AppSettings())
        private set

    var connectedCount by mutableIntStateOf(4)
        private set

    var batteryOptimizationIgnored by mutableStateOf(true)
        private set

    // CREATE ALARM

    fun addAlarm(
        market: MarketSymbol,
        alarmType: AlarmType,
        targetPrice: Double
    ) {
        alarms = listOf(
            PriceAlarm(
                symbol = market.symbol,
                targetPrice = targetPrice,
                alarmType = alarmType
            )
        ) + alarms
    }

    // EDIT ALARM

    fun updateAlarm(
        id: String,
        market: MarketSymbol,
        alarmType: AlarmType,
        targetPrice: Double
    ) {
        alarms = alarms.map { alarm ->
            if (alarm.id == id) {
                alarm.copy(
                    symbol = market.symbol,
                    alarmType = alarmType,
                    targetPrice = targetPrice
                )
            } else {
                alarm
            }
        }
    }

    // DELETE ALARM

    fun removeAlarm(id: String) {
        alarms = alarms.filterNot {
            it.id == id
        }
    }

    // ENABLE / DISABLE ALARM

    fun setAlarmActive(
        id: String,
        active: Boolean
    ) {
        alarms = alarms.map { alarm ->
            if (alarm.id == id) {
                alarm.copy(
                    isActive = active,
                    isTriggered = if (active) {
                        false
                    } else {
                        alarm.isTriggered
                    }
                )
            } else {
                alarm
            }
        }
    }

    // THEME

    fun setDarkMode(enabled: Boolean) {
        settings = settings.copy(
            darkModeEnabled = enabled
        )
    }

    // CONNECTION WARNING

    fun setConnectionWarning(enabled: Boolean) {
        settings = settings.copy(
            connectionWarningEnabled = enabled
        )
    }

    // SOUND PREFERENCES

    fun setAlarmSound(
        alarmType: AlarmType,
        preference: AlarmSoundPreference
    ) {
        settings = when (alarmType) {
            AlarmType.IN -> settings.copy(
                inAlarmSound = preference
            )

            AlarmType.TP -> settings.copy(
                tpAlarmSound = preference
            )
        }
    }

    fun getAlarmSound(
        alarmType: AlarmType
    ): AlarmSoundPreference {
        return when (alarmType) {
            AlarmType.IN -> settings.inAlarmSound
            AlarmType.TP -> settings.tpAlarmSound
        }
    }

    fun getSoundName(
        preference: AlarmSoundPreference
    ): String {
        return when (preference) {
            AlarmSoundPreference.Bundled ->
                "Sonido de la aplicación"

            AlarmSoundPreference.SystemDefault ->
                "Alarma del sistema"

            is AlarmSoundPreference.Custom ->
                "Sonido personalizado"
        }
    }
}
