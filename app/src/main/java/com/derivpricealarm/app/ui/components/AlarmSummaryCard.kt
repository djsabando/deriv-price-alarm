
package com.derivpricealarm.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.derivpricealarm.app.ui.theme.AppDimensions
import com.derivpricealarm.app.ui.theme.DerivTheme

@Composable
fun AlarmSummaryCard(
    title: String,
    count: Int,
    modifier: Modifier = Modifier,
    countColor: Color =
        MaterialTheme.colorScheme.onSurface
) {

    Card(
        modifier = modifier,

        colors = CardDefaults.cardColors(
            containerColor =
                MaterialTheme.colorScheme.surface
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppDimensions.SpaceMedium),

            horizontalAlignment =
                Alignment.CenterHorizontally,

            verticalArrangement =
                Arrangement.spacedBy(
                    AppDimensions.SpaceXSmall
                )
        ) {

            Text(
                text = count.toString(),

                style = MaterialTheme
                    .typography.headlineLarge,

                color = countColor
            )

            Text(
                text = title,

                style = MaterialTheme
                    .typography.bodySmall,

                color =
                    DerivTheme.colors.secondaryText
            )
        }
    }
}
