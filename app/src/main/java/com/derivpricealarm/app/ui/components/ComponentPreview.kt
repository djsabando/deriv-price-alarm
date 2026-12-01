
package com.derivpricealarm.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.derivpricealarm.app.AlarmType
import com.derivpricealarm.app.MarketSymbol
import com.derivpricealarm.app.PriceAlarm
import com.derivpricealarm.app.ui.theme.AppDimensions
import com.derivpricealarm.app.ui.theme.DerivPriceAlarmTheme

@Composable
private fun ComponentPreviewContent() {

    Column(

        modifier = Modifier
            .fillMaxSize()
            .background(
                MaterialTheme.colorScheme.background
            )
            .verticalScroll(rememberScrollState())
            .padding(AppDimensions.ScreenPadding),

        verticalArrangement =
            Arrangement.spacedBy(
                AppDimensions.SpaceLarge
            )

    ) {

        ConnectionStatusCard(
            connectedCount = 4
        )

        SectionHeader(
            title = "Instrumentos"
        )

        Row(

            horizontalArrangement =
                Arrangement.spacedBy(
                    AppDimensions.SpaceSmall
                )

        ) {

            InstrumentCard(

                market = MarketSymbol.BOOM_1000,

                price = 12458.321,

                activeAlarmCount = 2,

                onClick = {},

                modifier = Modifier.weight(1f)
            )

            InstrumentCard(

                market = MarketSymbol.BOOM_900,

                price = 8721.456,

                activeAlarmCount = 1,

                onClick = {},

                modifier = Modifier.weight(1f)
            )
        }

        Row(

            horizontalArrangement =
                Arrangement.spacedBy(
                    AppDimensions.SpaceSmall
                )

        ) {

            InstrumentCard(

                market = MarketSymbol.CRASH_900,

                price = 9342.781,

                activeAlarmCount = 3,

                onClick = {},

                modifier = Modifier.weight(1f)
            )

            InstrumentCard(

                market = MarketSymbol.CRASH_600,

                price = null,

                activeAlarmCount = 0,

                onClick = {},

                modifier = Modifier.weight(1f)
            )
        }

        SectionHeader(

            title = "Mis alarmas",

            actionText = "Ver todas",

            onAction = {}
        )

        AlarmCard(

            alarm = PriceAlarm(

                id = "preview-1",

                symbol = "BOOM1000",

                targetPrice = 12450.0,

                alarmType = AlarmType.IN
            ),

            onActiveChange = {},

            onEdit = {},

            onDelete = {}
        )

        AlarmCard(

            alarm = PriceAlarm(

                id = "preview-2",

                symbol = "CRASH900",

                targetPrice = 9300.0,

                alarmType = AlarmType.TP,

                isActive = false
            ),

            onActiveChange = {},

            onEdit = {},

            onDelete = {}
        )

        AlarmCard(

            alarm = PriceAlarm(

                id = "preview-3",

                symbol = "BOOM900",

                targetPrice = 8700.0,

                alarmType = AlarmType.IN,

                isActive = false,

                isTriggered = true
            ),

            onActiveChange = {},

            onEdit = {},

            onDelete = {}
        )

        PrimaryButton(

            text = "Nueva alarma",

            icon = Icons.Default.Add,

            onClick = {}
        )

        EmptyState(

            title = "No tienes alarmas",

            description =
                "Crea tu primera alarma para comenzar."
        )
    }
}

@Preview(
    name = "Components - Dark",
    showBackground = true,
    widthDp = 393,
    heightDp = 1100
)
@Composable
private fun DarkComponentsPreview() {

    DerivPriceAlarmTheme(
        darkTheme = true
    ) {

        ComponentPreviewContent()
    }
}

@Preview(
    name = "Components - Light",
    showBackground = true,
    widthDp = 393,
    heightDp = 1100
)
@Composable
private fun LightComponentsPreview() {

    DerivPriceAlarmTheme(
        darkTheme = false
    ) {

        ComponentPreviewContent()
    }
}
