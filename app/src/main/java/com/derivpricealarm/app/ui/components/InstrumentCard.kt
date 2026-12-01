
package com.derivpricealarm.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.derivpricealarm.app.MarketSymbol
import com.derivpricealarm.app.ui.theme.AppDimensions
import com.derivpricealarm.app.ui.theme.DerivTheme
import java.util.Locale

@Composable
fun InstrumentCard(

    market: MarketSymbol,

    price: Double?,

    activeAlarmCount: Int,

    onClick: () -> Unit,

    modifier: Modifier = Modifier

) {

    val formattedPrice = if (
        price != null &&
        price.isFinite() &&
        price > 0
    ) {

        String.format(
            Locale.US,
            "%.3f",
            price
        )

    } else {

        "---"
    }

    Card(

        onClick = onClick,

        modifier = modifier,

        colors = CardDefaults.cardColors(

            containerColor =
                MaterialTheme.colorScheme.surface
        )

    ) {

        Column(

            modifier = Modifier
                .fillMaxWidth()
                .padding(AppDimensions.CardPadding),

            verticalArrangement =
                Arrangement.spacedBy(
                    AppDimensions.SpaceMedium
                )

        ) {

            Row(

                verticalAlignment =
                    Alignment.CenterVertically,

                horizontalArrangement =
                    Arrangement.spacedBy(
                        AppDimensions.SpaceSmall
                    )

            ) {

                MarketIcon(

                    market = market,

                    size = AppDimensions.IconSmall
                )

                Text(

                    text = market.displayName,

                    style =
                        MaterialTheme.typography.titleMedium
                )
            }

            Text(

                text = formattedPrice,

                style =
                    MaterialTheme.typography.titleLarge,

                color =
                    MaterialTheme.colorScheme.onSurface
            )

            Text(

                text = if (activeAlarmCount == 1) {

                    "1 alarma activa"

                } else {

                    "$activeAlarmCount alarmas activas"
                },

                style =
                    MaterialTheme.typography.bodySmall,

                color = if (activeAlarmCount > 0) {

                    DerivTheme.colors.success

                } else {

                    DerivTheme.colors.secondaryText
                }
            )
        }
    }
}

