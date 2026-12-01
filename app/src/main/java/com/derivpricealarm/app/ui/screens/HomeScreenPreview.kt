
package com.derivpricealarm.app.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import com.derivpricealarm.app.AlarmType
import com.derivpricealarm.app.PriceAlarm
import com.derivpricealarm.app.ui.theme.DerivPriceAlarmTheme

@Composable
private fun HomePreviewContent() {

    val prices = mapOf(

        "BOOM1000" to 12458.321,

        "BOOM900" to 8721.456,

        "CRASH900" to 9342.781,

        "CRASH600" to 6124.562
    )

    var alarms by remember {

        mutableStateOf(

            listOf(

                PriceAlarm(

                    id = "preview-1",

                    symbol = "BOOM1000",

                    targetPrice = 12450.0,

                    alarmType = AlarmType.IN
                ),

                PriceAlarm(

                    id = "preview-2",

                    symbol = "CRASH900",

                    targetPrice = 9350.0,

                    alarmType = AlarmType.IN
                ),

                PriceAlarm(

                    id = "preview-3",

                    symbol = "BOOM900",

                    targetPrice = 8750.0,

                    alarmType = AlarmType.TP
                ),

                PriceAlarm(

                    id = "preview-4",

                    symbol = "BOOM1000",

                    targetPrice = 12500.0,

                    alarmType = AlarmType.TP
                )
            )
        )
    }

    HomeScreen(

        prices = prices,

        alarms = alarms,

        connectedCount = 4,

        onSettingsClick = {},

        onInstrumentClick = {},

        onCreateAlarm = {},

        onEditAlarm = {},

        onViewAllAlarms = {},

        onDeleteAlarm = { id ->

            alarms = alarms.filterNot {
                it.id == id
            }
        },

        onAlarmActiveChange = { id, enabled ->

            alarms = alarms.map { alarm ->

                if (alarm.id == id) {

                    alarm.copy(

                        isActive = enabled,

                        isTriggered = if (enabled) {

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
    )
}

@Preview(
    name = "Home - Dark",
    showBackground = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun DarkHomePreview() {

    DerivPriceAlarmTheme(
        darkTheme = true
    ) {

        HomePreviewContent()
    }
}

@Preview(
    name = "Home - Light",
    showBackground = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun LightHomePreview() {

    DerivPriceAlarmTheme(
        darkTheme = false
    ) {

        HomePreviewContent()
    }
}
