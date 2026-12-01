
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
import com.derivpricealarm.app.settings.AppSettings
import com.derivpricealarm.app.ui.theme.DerivPriceAlarmTheme

@Composable
private fun SettingsPreviewContent(
    initialDarkMode: Boolean = true,
    connectedCount: Int = 4,
    batteryOptimizationIgnored: Boolean = true
) {
    var settings by remember {
        mutableStateOf(
            AppSettings(
                darkModeEnabled = initialDarkMode
            )
        )
    }

    var actionMessage by remember {
        mutableStateOf<String?>(null)
    }

    DerivPriceAlarmTheme(
        darkTheme = settings.darkModeEnabled
    ) {
        SettingsScreen(
            settings = settings,
            connectedCount = connectedCount,
            batteryOptimizationIgnored =
                batteryOptimizationIgnored,

            inSoundName = "Sonido predeterminado",
            tpSoundName = "Sonido predeterminado",
            appVersion = "0.2.0",

            onDarkModeChange = { enabled ->
                settings = settings.copy(
                    darkModeEnabled = enabled
                )
            },

            onConnectionWarningChange = { enabled ->
                settings = settings.copy(
                    connectionWarningEnabled = enabled
                )
            },

            onSoundClick = { type ->
                actionMessage =
                    "Configurar sonido ${type.name}"
            },

            onBatteryOptimizationClick = {
                actionMessage =
                    "Abrir optimización de batería"
            }
        )

        actionMessage?.let { message ->
            AlertDialog(
                onDismissRequest = {
                    actionMessage = null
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
                            actionMessage = null
                        }
                    ) {
                        Text("Aceptar")
                    }
                }
            )
        }
    }
}

// DARK THEME

@Preview(
    name = "Settings - Dark",
    showBackground = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun SettingsDarkPreview() {
    SettingsPreviewContent()
}

// LIGHT THEME

@Preview(
    name = "Settings - Light",
    showBackground = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun SettingsLightPreview() {
    SettingsPreviewContent(
        initialDarkMode = false
    )
}

// PARTIAL CONNECTION

@Preview(
    name = "Settings - Partial Connection",
    showBackground = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun SettingsPartialConnectionPreview() {
    SettingsPreviewContent(
        connectedCount = 2
    )
}

// DISCONNECTED

@Preview(
    name = "Settings - Disconnected",
    showBackground = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun SettingsDisconnectedPreview() {
    SettingsPreviewContent(
        connectedCount = 0
    )
}

// BATTERY RESTRICTIONS

@Preview(
    name = "Settings - Battery Restricted",
    showBackground = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun SettingsBatteryRestrictedPreview() {
    SettingsPreviewContent(
        batteryOptimizationIgnored = false
    )
}
