
package com.derivpricealarm.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.derivpricealarm.app.AlarmType
import com.derivpricealarm.app.MarketSymbol
import com.derivpricealarm.app.TriggeredAlarm
import com.derivpricealarm.app.ui.components.TriggeredAlarmCard
import com.derivpricealarm.app.ui.theme.AppDimensions
import com.derivpricealarm.app.ui.theme.DerivPriceAlarmTheme
import com.derivpricealarm.app.ui.theme.DerivTheme
import androidx.compose.ui.graphics.Color

@Composable
fun TriggeredAlarmScreen(
    triggeredAlarms: List<TriggeredAlarm>,
    isAlarmSoundPlaying: Boolean,
    hasAlarmAudioFailed: Boolean,
    connectedCount: Int,
    onStopAlarm: () -> Unit,
    modifier: Modifier = Modifier
) {

    val isTakeProfit =
        triggeredAlarms.firstOrNull()?.alarmType == AlarmType.TP

    val alarmColor = if (isTakeProfit) {
        DerivTheme.colors.success
    } else {
        DerivTheme.colors.danger
    }

    val alarmContentColor = if (isTakeProfit) {
        MaterialTheme.colorScheme.onSecondary
    } else {
        MaterialTheme.colorScheme.onError
    }

    Surface(
        modifier = modifier.fillMaxSize(),

        color = MaterialTheme.colorScheme.background
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(AppDimensions.ScreenPadding),

            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),

                verticalArrangement = Arrangement.spacedBy(
                    AppDimensions.SpaceMedium
                ),

                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                // ALARM HEADER

                item {

                    TriggeredAlarmHeader(
                        alarmCount = triggeredAlarms.size,
                        isAlarmSoundPlaying = isAlarmSoundPlaying,
                        hasAlarmAudioFailed = hasAlarmAudioFailed,
                        alarmColor = alarmColor
                    )
                }

                // AUDIO FAILURE WARNING

                if (hasAlarmAudioFailed) {

                    item {
                        AlarmAudioWarning()
                    }
                }

                // TRIGGERED ALARMS

                items(triggeredAlarms) { alarm ->

                    TriggeredAlarmCard(
                        alarm = alarm
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(
                    AppDimensions.SpaceLarge
                )
            )

            // GLOBAL STOP BUTTON

            Button(
                onClick = onStopAlarm,

                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(
                        min = AppDimensions.ButtonHeight
                    ),

                shape = MaterialTheme.shapes.small,

                colors = ButtonDefaults.buttonColors(
                    containerColor = alarmColor,
                    contentColor = alarmContentColor
                )
            ) {

                Icon(
                    imageVector = Icons.Default.NotificationsOff,

                    contentDescription = null,

                    modifier = Modifier.size(
                        AppDimensions.IconMedium
                    )
                )

                Spacer(
                    modifier = Modifier.width(
                        AppDimensions.SpaceSmall
                    )
                )

                Text(
                    text = "Detener alarma",

                    style = MaterialTheme.typography.labelLarge
                )
            }

            Spacer(
                modifier = Modifier.height(
                    AppDimensions.SpaceMedium
                )
            )

            // MONITORING STATUS

            AlarmMonitoringFooter(
                connectedCount = connectedCount
            )
        }
    }
}

@Composable
private fun TriggeredAlarmHeader(
    alarmCount: Int,
    isAlarmSoundPlaying: Boolean,
    hasAlarmAudioFailed: Boolean,
    alarmColor: Color
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                vertical = AppDimensions.SpaceLarge
            ),

        horizontalAlignment = Alignment.CenterHorizontally,

        verticalArrangement = Arrangement.spacedBy(
            AppDimensions.SpaceSmall
        )
    ) {

        Surface(
            shape = CircleShape,

            color = alarmColor.copy(
                alpha = 0.12f
            )
        ) {

            Box(
                modifier = Modifier.padding(
                    AppDimensions.SpaceXLarge
                ),

                contentAlignment = Alignment.Center
            ) {

                Icon(
                    imageVector = Icons.Default.NotificationsActive,

                    contentDescription = null,

                    tint = alarmColor,

                    modifier = Modifier.size(
                        AppDimensions.IconXLarge
                    )
                )
            }
        }

        Spacer(
            modifier = Modifier.height(
                AppDimensions.SpaceXSmall
            )
        )

        Text(
            text = "¡Alarma activada!",

            style = MaterialTheme.typography.headlineSmall,

            color = alarmColor,

            textAlign = TextAlign.Center
        )

        Text(
            text = if (alarmCount == 1) {
                "1 alarma disparada"
            } else {
                "$alarmCount alarmas disparadas"
            },

            style = MaterialTheme.typography.bodyMedium,

            color = DerivTheme.colors.secondaryText
        )

        val audioStatus = when {

            hasAlarmAudioFailed ->
                "Error de audio"

            isAlarmSoundPlaying ->
                "Reproduciendo sonido"

            else ->
                "Preparando sonido..."
        }

        Text(
            text = audioStatus,

            style = MaterialTheme.typography.bodySmall,

            color = if (hasAlarmAudioFailed) {
                DerivTheme.colors.warning
            } else {
                DerivTheme.colors.secondaryText
            }
        )
    }
}

@Composable
private fun AlarmAudioWarning() {

    Surface(
        modifier = Modifier.fillMaxWidth(),

        shape = MaterialTheme.shapes.medium,

        color = DerivTheme.colors.warning.copy(
            alpha = 0.12f
        )
    ) {

        Row(
            modifier = Modifier.padding(
                AppDimensions.CardPadding
            ),

            verticalAlignment = Alignment.CenterVertically,

            horizontalArrangement = Arrangement.spacedBy(
                AppDimensions.SpaceMedium
            )
        ) {

            Icon(
                imageVector = Icons.Default.Warning,

                contentDescription = null,

                tint = DerivTheme.colors.warning,

                modifier = Modifier.size(
                    AppDimensions.IconMedium
                )
            )

            Column(
                modifier = Modifier.weight(1f),

                verticalArrangement = Arrangement.spacedBy(
                    AppDimensions.SpaceXSmall
                )
            ) {

                Text(
                    text = "No se pudo reproducir el sonido",

                    style = MaterialTheme.typography.titleSmall,

                    color = DerivTheme.colors.warning
                )

                Text(
                    text = "Las alarmas disparadas se conservan. " +
                            "El monitoreo continúa.",

                    style = MaterialTheme.typography.bodySmall,

                    color = DerivTheme.colors.secondaryText
                )
            }
        }
    }
}

@Composable
private fun AlarmMonitoringFooter(
    connectedCount: Int
) {

    val totalCount = MarketSymbol.entries.size

    val allConnected = connectedCount == totalCount

    val statusColor = when {

        allConnected ->
            DerivTheme.colors.success

        connectedCount == 0 ->
            DerivTheme.colors.danger

        else ->
            DerivTheme.colors.warning
    }

    val statusText = when {

        allConnected ->
            "Monitoreo activo"

        connectedCount == 0 ->
            "Sin conexión"

        else ->
            "Conexión parcial"
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,

        horizontalArrangement = Arrangement.spacedBy(
            AppDimensions.SpaceSmall
        )
    ) {

        Surface(
            modifier = Modifier.size(
                AppDimensions.SpaceSmall
            ),

            shape = CircleShape,

            color = statusColor
        ) {}

        Text(
            text = "$statusText · $connectedCount/$totalCount instrumentos",

            style = MaterialTheme.typography.bodySmall,

            color = DerivTheme.colors.secondaryText,

            textAlign = TextAlign.Center
        )
    }
}


@Preview(
    name = "Triggered Alarm - Dark",
    showBackground = true,
    widthDp = 360,
    heightDp = 800
)
@Composable
private fun TriggeredAlarmScreenDarkPreview() {

    TriggeredAlarmScreenPreview(
        darkTheme = true,
        audioFailed = false
    )
}

@Preview(
    name = "Triggered Alarm - Light",
    showBackground = true,
    widthDp = 360,
    heightDp = 800
)
@Composable
private fun TriggeredAlarmScreenLightPreview() {

    TriggeredAlarmScreenPreview(
        darkTheme = false,
        audioFailed = false
    )
}

@Preview(
    name = "Triggered Alarm - Audio Failure",
    showBackground = true,
    widthDp = 360,
    heightDp = 800
)
@Composable
private fun TriggeredAlarmScreenFailurePreview() {

    TriggeredAlarmScreenPreview(
        darkTheme = true,
        audioFailed = true
    )
}

@Composable
private fun TriggeredAlarmScreenPreview(
    darkTheme: Boolean,
    audioFailed: Boolean,
    alarmType: AlarmType = AlarmType.IN
) {

    DerivPriceAlarmTheme(
        darkTheme = darkTheme
    ) {

        TriggeredAlarmScreen(
            triggeredAlarms = listOf(

                TriggeredAlarm(
                    alarmId = "preview-1",
                    market = MarketSymbol.BOOM_1000,
                    alarmType = alarmType,

                    targetPrice = if (alarmType == AlarmType.IN) {
                        12450.000
                    } else {
                        12460.000
                    },

                    detectedPrice = if (alarmType == AlarmType.IN) {
                        12449.820
                    } else {
                        12460.250
                    }
                )
            ),

            isAlarmSoundPlaying = !audioFailed,

            hasAlarmAudioFailed = audioFailed,

            connectedCount = 4,

            onStopAlarm = {}
        )
    }

}

@Preview(
    name = "Triggered Alarm - TP Dark",
    showBackground = true,
    widthDp = 360,
    heightDp = 800
)
@Composable
private fun TriggeredAlarmScreenTpDarkPreview() {

    TriggeredAlarmScreenPreview(
        darkTheme = true,
        audioFailed = false,
        alarmType = AlarmType.TP
    )
}

@Preview(
    name = "Triggered Alarm - TP Light",
    showBackground = true,
    widthDp = 360,
    heightDp = 800
)
@Composable
private fun TriggeredAlarmScreenTpLightPreview() {

    TriggeredAlarmScreenPreview(
        darkTheme = false,
        audioFailed = false,
        alarmType = AlarmType.TP
    )
}

