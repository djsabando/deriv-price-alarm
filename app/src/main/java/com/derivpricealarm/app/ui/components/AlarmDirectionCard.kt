
package com.derivpricealarm.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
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
fun AlarmDirectionCard(
    isAscending: Boolean,
    targetPrice: String,
    modifier: Modifier = Modifier
) {
    val directionColor = if (isAscending) {
        DerivTheme.colors.success
    } else {
        DerivTheme.colors.danger
    }

    val directionText = if (isAscending) {
        "Ascendente"
    } else {
        "Descendente"
    }

    val directionIcon = if (isAscending) {
        Icons.Default.TrendingUp
    } else {
        Icons.Default.TrendingDown
    }

    val comparison = if (isAscending) {
        "mayor"
    } else {
        "menor"
    }

    val description = if (targetPrice.isBlank()) {
        "La alarma se disparará cuando el precio sea " +
                "$comparison o igual al precio objetivo."
    } else {
        "La alarma se disparará cuando el precio sea " +
                "$comparison o igual a $targetPrice."
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(
                AppDimensions.SpaceMedium
            ),
            verticalArrangement = Arrangement.spacedBy(
                AppDimensions.SpaceSmall
            )
        ) {
            Text(
                text = "Dirección automática",
                style = MaterialTheme.typography.bodySmall
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(
                    AppDimensions.SpaceSmall
                )
            ) {
                Icon(
                    imageVector = directionIcon,
                    contentDescription = null,
                    tint = directionColor,
                    modifier = Modifier.size(
                        AppDimensions.IconMedium
                    )
                )

                Text(
                    text = directionText,
                    style = MaterialTheme.typography.titleMedium,
                    color = directionColor
                )
            }

            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = DerivTheme.colors.secondaryText
            )
        }
    }
}
