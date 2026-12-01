
package com.derivpricealarm.app.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import com.derivpricealarm.app.AlarmType
import com.derivpricealarm.app.MarketSymbol
import com.derivpricealarm.app.PriceAlarm
import com.derivpricealarm.app.ui.theme.DerivPriceAlarmTheme


@Composable
private fun AlarmsPreviewContent(
    initialMarket: MarketSymbol? = null
) {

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
                    symbol = "BOOM1000",
                    targetPrice = 12500.0,
                    alarmType = AlarmType.TP
                ),

                PriceAlarm(
                    id = "preview-3",
                    symbol = "BOOM900",
                    targetPrice = 8700.0,
                    alarmType = AlarmType.IN,
                    isActive = false
                ),

                PriceAlarm(
                    id = "preview-4",
                    symbol = "BOOM900",
                    targetPrice = 8750.0,
                    alarmType = AlarmType.TP
                ),

                PriceAlarm(
                    id = "preview-5",
                    symbol = "CRASH900",
                    targetPrice = 9350.0,
                    alarmType = AlarmType.IN
                ),

                PriceAlarm(
                    id = "preview-6",
                    symbol = "CRASH900",
                    targetPrice = 9300.0,
                    alarmType = AlarmType.TP,
                    isActive = false,
                    isTriggered = true
                ),

                PriceAlarm(
                    id = "preview-7",
                    symbol = "CRASH600",
                    targetPrice = 6150.0,
                    alarmType = AlarmType.IN,
                    isActive = false
                ),

                PriceAlarm(
                    id = "preview-8",
                    symbol = "CRASH600",
                    targetPrice = 6100.0,
                    alarmType = AlarmType.TP,
                    isActive = false,
                    isTriggered = true
                )
            )
        )
    }

    AlarmsScreen(

        initialMarket = initialMarket,

        alarms = alarms,

        onCreateAlarm = {},

        onEditAlarm = {},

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
    name = "Alarms - Dark",
    showBackground = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun DarkAlarmsPreview() {

    DerivPriceAlarmTheme(
        darkTheme = true
    ) {

        AlarmsPreviewContent()
    }
}

@Preview(
    name = "Alarms - Light",
    showBackground = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun LightAlarmsPreview() {

    DerivPriceAlarmTheme(
        darkTheme = false
    ) {

        AlarmsPreviewContent()
    }
}

@Preview(
    name = "Alarms - Boom 1000 Filtered",
    showBackground = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun FilteredAlarmsPreview() {
    DerivPriceAlarmTheme(
        darkTheme = true
    ) {
        AlarmsPreviewContent(
            initialMarket = MarketSymbol.BOOM_1000
        )
    }
}
