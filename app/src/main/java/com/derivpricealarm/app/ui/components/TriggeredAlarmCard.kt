
package com.derivpricealarm.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.derivpricealarm.app.AlarmType
import com.derivpricealarm.app.MarketSymbol
import com.derivpricealarm.app.TriggeredAlarm
import com.derivpricealarm.app.ui.theme.AppDimensions
import com.derivpricealarm.app.ui.theme.DerivPriceAlarmTheme
import com.derivpricealarm.app.ui.theme.DerivTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TriggeredAlarmCard(
    alarm: TriggeredAlarm,
    modifier: Modifier = Modifier
) {

    val direction = if (alarm.isAscending) "≥" else "≤"

    val targetPrice = String.format(
        Locale.US,
        "%.3f",
        alarm.targetPrice
    )

    val detectedPrice = String.format(
        Locale.US,
        "%.3f",
        alarm.detectedPrice
    )

    val formattedTime = remember(alarm.triggeredAt) {
        SimpleDateFormat(
            "HH:mm:ss",
            Locale.getDefault()
        ).format(Date(alarm.triggeredAt))
    }

    Card(
        modifier = modifier.fillMaxWidth(),

        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),

        shape = MaterialTheme.shapes.large
    ) {

        Column(
            modifier = Modifier.padding(
                AppDimensions.CardPadding
            ),

            verticalArrangement = Arrangement.spacedBy(
                AppDimensions.SpaceMedium
            )
        ) {

            // INSTRUMENT HEADER

            Row(
                modifier = Modifier.fillMaxWidth(),

                verticalAlignment = Alignment.CenterVertically,

                horizontalArrangement = Arrangement.spacedBy(
                    AppDimensions.SpaceMedium
                )
            ) {

                MarketIcon(
                    market = alarm.market,
                    size = AppDimensions.IconLarge
                )

                Column(
                    modifier = Modifier.weight(1f),

                    verticalArrangement = Arrangement.spacedBy(
                        AppDimensions.SpaceXSmall
                    )
                ) {

                    Text(
                        text = alarm.market.displayName,

                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = alarm.alarmType.displayName,

                        style = MaterialTheme.typography.bodySmall,

                        color = DerivTheme.colors.secondaryText
                    )
                }

                AlarmTypeBadge(
                    alarmType = alarm.alarmType
                )
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant
            )

            // PRICE INFORMATION

            Row(
                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement = Arrangement.spacedBy(
                    AppDimensions.SpaceMedium
                )
            ) {

                Column(
                    modifier = Modifier.weight(1f),

                    verticalArrangement = Arrangement.spacedBy(
                        AppDimensions.SpaceXSmall
                    )
                ) {

                    Text(
                        text = "Precio objetivo",

                        style = MaterialTheme.typography.bodySmall,

                        color = DerivTheme.colors.secondaryText
                    )

                    Text(
                        text = "$direction $targetPrice",

                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),

                    verticalArrangement = Arrangement.spacedBy(
                        AppDimensions.SpaceXSmall
                    )
                ) {

                    Text(
                        text = "Precio detectado",

                        style = MaterialTheme.typography.bodySmall,

                        color = DerivTheme.colors.secondaryText
                    )

                    Text(
                        text = detectedPrice,

                        style = MaterialTheme.typography.titleMedium,

                        color = DerivTheme.colors.success
                    )
                }
            }

            // TRIGGER TIME

            Row(
                verticalAlignment = Alignment.CenterVertically,

                horizontalArrangement = Arrangement.spacedBy(
                    AppDimensions.SpaceSmall
                )
            ) {

                Icon(
                    imageVector = Icons.Default.AccessTime,

                    contentDescription = null,

                    tint = DerivTheme.colors.secondaryText,

                    modifier = Modifier.size(
                        AppDimensions.IconSmall
                    )
                )

                Text(
                    text = "Disparada a las $formattedTime",

                    style = MaterialTheme.typography.bodySmall,

                    color = DerivTheme.colors.secondaryText
                )
            }
        }
    }
}


@Preview(
    name = "Triggered Alarms - Dark",
    showBackground = true,
    widthDp = 360
)
@Composable
private fun TriggeredAlarmCardDarkPreview() {

    TriggeredAlarmCardsPreview(darkTheme = true)
}

@Preview(
    name = "Triggered Alarms - Light",
    showBackground = true,
    widthDp = 360
)
@Composable
private fun TriggeredAlarmCardLightPreview() {

    TriggeredAlarmCardsPreview(darkTheme = false)
}

@Composable
private fun TriggeredAlarmCardsPreview(
    darkTheme: Boolean
) {

    DerivPriceAlarmTheme(
        darkTheme = darkTheme
    ) {

        Surface(
            color = MaterialTheme.colorScheme.background
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(AppDimensions.ScreenPadding),

                verticalArrangement = Arrangement.spacedBy(
                    AppDimensions.SpaceMedium
                )
            ) {

                TriggeredAlarmCard(
                    alarm = TriggeredAlarm(
                        alarmId = "preview-1",
                        market = MarketSymbol.BOOM_1000,
                        alarmType = AlarmType.IN,
                        targetPrice = 12450.000,
                        detectedPrice = 12449.820
                    )
                )

                TriggeredAlarmCard(
                    alarm = TriggeredAlarm(
                        alarmId = "preview-2",
                        market = MarketSymbol.CRASH_900,
                        alarmType = AlarmType.TP,
                        targetPrice = 8320.000,
                        detectedPrice = 8319.950
                    )
                )
            }
        }
    }
}

