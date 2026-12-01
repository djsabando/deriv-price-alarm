
package com.derivpricealarm.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.derivpricealarm.app.ui.theme.AppDimensions
import com.derivpricealarm.app.ui.theme.DerivTheme

@Composable
fun ConnectionStatusCard(

    connectedCount: Int,

    modifier: Modifier = Modifier,

    totalCount: Int = 4

) {

    val statusColor = when {

        connectedCount == totalCount ->
            DerivTheme.colors.success

        connectedCount == 0 ->
            DerivTheme.colors.danger

        else ->
            DerivTheme.colors.warning
    }

    val statusText = when {

        connectedCount == totalCount ->
            "Monitoreo activo"

        connectedCount == 0 ->
            "Sin conexión"

        else ->
            "Conexión parcial"
    }

    Card(

        modifier = modifier.fillMaxWidth(),

        colors = CardDefaults.cardColors(

            containerColor =
                MaterialTheme.colorScheme.surface
        )

    ) {

        Row(

            modifier = Modifier.padding(
                AppDimensions.CardPadding
            ),

            verticalAlignment =
                Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.spacedBy(
                    AppDimensions.SpaceMedium
                )

        ) {

            Icon(

                imageVector = if (connectedCount > 0) {
                    Icons.Default.Wifi
                } else {
                    Icons.Default.WifiOff
                },

                contentDescription = null,

                tint = statusColor,

                modifier = Modifier.size(
                    AppDimensions.IconLarge
                )
            )

            Column(

                modifier = Modifier.weight(1f),

                verticalArrangement =
                    Arrangement.spacedBy(
                        AppDimensions.SpaceXSmall
                    )

            ) {

                Text(

                    text = statusText,

                    style =
                        MaterialTheme.typography.titleMedium,

                    color = statusColor
                )

                Text(

                    text = "$connectedCount/$totalCount instrumentos conectados",

                    style =
                        MaterialTheme.typography.bodySmall,

                    color = DerivTheme.colors.secondaryText
                )
            }
        }
    }
}
