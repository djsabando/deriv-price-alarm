
package com.derivpricealarm.app.ui.navigation

import android.net.Uri
import com.derivpricealarm.app.AlarmType

sealed class AppRoute(val route: String) {

    data object Home : AppRoute("home")

    data object Alarms :
        AppRoute("alarms?symbol={symbol}") {

        fun createRoute(
            symbol: String? = null
        ): String {
            return if (symbol.isNullOrBlank()) {
                "alarms"
            } else {
                "alarms?symbol=${Uri.encode(symbol)}"
            }
        }
    }

    data object Settings : AppRoute("settings")

    data object CreateAlarm :
        AppRoute("create_alarm?symbol={symbol}") {

        fun createRoute(
            symbol: String? = null
        ): String {
            return if (symbol.isNullOrBlank()) {
                "create_alarm"
            } else {
                "create_alarm?symbol=${Uri.encode(symbol)}"
            }
        }
    }

    data object EditAlarm :
        AppRoute("edit_alarm/{alarmId}") {

        fun createRoute(alarmId: String): String {
            return "edit_alarm/${Uri.encode(alarmId)}"
        }
    }

    data object Sounds :
        AppRoute("sounds/{alarmType}") {

        fun createRoute(alarmType: AlarmType): String {
            return "sounds/${alarmType.name}"
        }
    }

    data object TriggeredAlarm :
        AppRoute("triggered_alarm")
}
