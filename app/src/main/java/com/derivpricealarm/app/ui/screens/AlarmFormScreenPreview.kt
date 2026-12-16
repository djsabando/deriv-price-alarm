
package com.derivpricealarm.app.ui.screens

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
private fun AlarmFormPreviewContent(
    initialMarket: MarketSymbol? = null,
    existingAlarm: PriceAlarm? = null,
    prices: Map<String, Double> = mapOf(
        "BOOM1000" to 12458.321,
        "BOOM900" to 8721.456,
        "CRASH900" to 9342.781,
        "CRASH600" to 6124.562
    )
) {
    var savedMessage by remember {
        mutableStateOf<String?>(null)
    }

    AlarmFormScreen(
        prices = prices,
        initialMarket = initialMarket,
        existingAlarm = existingAlarm,

        onDelete = if (existingAlarm != null) {
            {
                savedMessage = "Eliminación simulada"
            }
        } else {
            null
        },

        onSave = { market, type, price ->

            savedMessage =
                "${market.displayName} · ${type.name}\n" +
                        "Precio objetivo: $price"
        }
    )

    savedMessage?.let { message ->
        AlertDialog(
            onDismissRequest = {
                savedMessage = null
            },
            title = {
                Text("Guardado simulado")
            },
            text = {
                Text(message)
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        savedMessage = null
                    }
                ) {
                    Text("Aceptar")
                }
            }
        )
    }
}

// CREATE - DARK THEME

@Preview(
    name = "Create Alarm - Dark",
    showBackground = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun CreateAlarmDarkPreview() {
    DerivPriceAlarmTheme(darkTheme = true) {
        AlarmFormPreviewContent()
    }
}

// CREATE - LIGHT THEME

@Preview(
    name = "Create Alarm - Light",
    showBackground = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun CreateAlarmLightPreview() {
    DerivPriceAlarmTheme(darkTheme = false) {
        AlarmFormPreviewContent()
    }
}

// PRESELECTED INSTRUMENT

@Preview(
    name = "Create Alarm - Preselected",
    showBackground = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun PreselectedMarketPreview() {
    DerivPriceAlarmTheme(darkTheme = true) {
        AlarmFormPreviewContent(
            initialMarket = MarketSymbol.CRASH_900
        )
    }
}

// EDIT ALARM

@Preview(
    name = "Edit Alarm - Dark",
    showBackground = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun EditAlarmPreview() {
    DerivPriceAlarmTheme(darkTheme = true) {
        AlarmFormPreviewContent(
            existingAlarm = PriceAlarm(
                id = "preview-edit-1",
                symbol = "BOOM900",
                targetPrice = 8750.0,
                alarmType = AlarmType.TP
            )
        )
    }
}

// IMMEDIATE TRIGGER WARNING

@Preview(
    name = "Alarm - Immediate Trigger",
    showBackground = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun ImmediateTriggerPreview() {
    DerivPriceAlarmTheme(darkTheme = true) {
        AlarmFormPreviewContent(
            existingAlarm = PriceAlarm(
                id = "preview-warning-1",
                symbol = "BOOM1000",
                targetPrice = 12500.0,
                alarmType = AlarmType.IN
            )
        )
    }
}

// NO MARKET PRICES AVAILABLE

@Preview(
    name = "Alarm - No Connection",
    showBackground = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun NoConnectionPreview() {
    DerivPriceAlarmTheme(darkTheme = true) {
        AlarmFormPreviewContent(
            prices = emptyMap()
        )
    }
}
