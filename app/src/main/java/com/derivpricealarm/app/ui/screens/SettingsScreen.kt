
package com.derivpricealarm.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.derivpricealarm.app.AlarmType
import com.derivpricealarm.app.MarketSymbol
import com.derivpricealarm.app.settings.AppSettings
import com.derivpricealarm.app.ui.components.SettingsDivider
import com.derivpricealarm.app.ui.components.SettingsItem
import com.derivpricealarm.app.ui.components.SettingsSection
import com.derivpricealarm.app.ui.components.SettingsSwitchItem
import com.derivpricealarm.app.ui.theme.AppDimensions
import com.derivpricealarm.app.ui.theme.DerivTheme

@Composable
fun SettingsScreen(
    settings: AppSettings,
    connectedCount: Int,
    batteryOptimizationIgnored: Boolean,
    inSoundName: String,
    tpSoundName: String,
    appVersion: String,
    onDarkModeChange: (Boolean) -> Unit,
    onConnectionWarningChange: (Boolean) -> Unit,
    onSoundClick: (AlarmType) -> Unit,
    onBatteryOptimizationClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalCount = MarketSymbol.entries.size

    val connectionColor = when {
        connectedCount == totalCount ->
            DerivTheme.colors.success

        connectedCount == 0 ->
            DerivTheme.colors.danger

        else ->
            DerivTheme.colors.warning
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(AppDimensions.ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(
            AppDimensions.SpaceLarge
        )
    ) {

        // HEADER

        Column(
            verticalArrangement = Arrangement.spacedBy(
                AppDimensions.SpaceXSmall
            )
        ) {
            Text(
                text = "Ajustes",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )

            Text(
                text = "Configuración de la aplicación",
                style = MaterialTheme.typography.bodyMedium,
                color = DerivTheme.colors.secondaryText
            )
        }

        // APPEARANCE

        SettingsSection(
            title = "Apariencia"
        ) {
            SettingsSwitchItem(
                title = "Modo oscuro",
                subtitle = if (settings.darkModeEnabled) {
                    "Tema oscuro activado"
                } else {
                    "Tema claro activado"
                },
                icon = if (settings.darkModeEnabled) {
                    Icons.Default.DarkMode
                } else {
                    Icons.Default.LightMode
                },
                checked = settings.darkModeEnabled,
                onCheckedChange = onDarkModeChange
            )
        }

        // SOUNDS

        SettingsSection(
            title = "Sonidos"
        ) {
            SettingsItem(
                title = "Sonido IN",
                subtitle = inSoundName,
                icon = Icons.Default.NotificationsActive,
                iconColor = DerivTheme.colors.inContent,
                onClick = {
                    onSoundClick(AlarmType.IN)
                }
            )

            SettingsDivider()

            SettingsItem(
                title = "Sonido TP",
                subtitle = tpSoundName,
                icon = Icons.Default.NotificationsActive,
                iconColor = DerivTheme.colors.tpContent,
                onClick = {
                    onSoundClick(AlarmType.TP)
                }
            )
        }

        // MONITORING

        SettingsSection(
            title = "Monitoreo"
        ) {
            SettingsItem(
                title = "Estado de conexión",
                subtitle = "$connectedCount/$totalCount " +
                        "instrumentos conectados",
                icon = if (connectedCount == 0) {
                    Icons.Default.WifiOff
                } else {
                    Icons.Default.Wifi
                },
                iconColor = connectionColor
            )

            SettingsDivider()

            SettingsSwitchItem(
                title = "Alerta de desconexión",
                subtitle = if (
                    settings.connectionWarningEnabled
                ) {
                    "Avisar si se pierde el monitoreo"
                } else {
                    "Aviso sonoro desactivado"
                },
                icon = Icons.Default.WifiOff,
                checked = settings.connectionWarningEnabled,
                onCheckedChange = onConnectionWarningChange
            )
        }

        // BATTERY

        SettingsSection(
            title = "Batería"
        ) {
            SettingsItem(
                title = "Optimización de batería",
                subtitle = if (batteryOptimizationIgnored) {
                    "Sin restricciones"
                } else {
                    "Requiere configuración"
                },
                icon = Icons.Default.BatteryChargingFull,
                iconColor = if (batteryOptimizationIgnored) {
                    DerivTheme.colors.success
                } else {
                    DerivTheme.colors.warning
                },
                onClick = onBatteryOptimizationClick
            )
        }

        // ABOUT

        SettingsSection(
            title = "Información"
        ) {
            SettingsItem(
                title = "Deriv Price Alarm",
                subtitle = "Versión $appVersion",
                icon = Icons.Default.Info
            )
        }

        Spacer(
            modifier = Modifier.height(
                AppDimensions.SpaceSmall
            )
        )
    }
}
