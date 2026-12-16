
package com.derivpricealarm.app.ui.components

import androidx.compose.animation.animateContentSize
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
import com.derivpricealarm.app.PriceAlarm
import com.derivpricealarm.app.ui.theme.AppDimensions
import com.derivpricealarm.app.ui.theme.DerivTheme
import java.util.Locale
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.draw.clip

@Composable
fun AlarmCard(
    alarm: PriceAlarm,
    onActiveChange: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {

    val dismissState = rememberSwipeToDismissBoxState(
        positionalThreshold = { totalDistance ->
            totalDistance * 0.5f
        }
    )

    LaunchedEffect(dismissState.currentValue) {

        when (dismissState.currentValue) {

            SwipeToDismissBoxValue.StartToEnd,
            SwipeToDismissBoxValue.EndToStart -> {
                onDelete()
                dismissState.reset()
            }

            SwipeToDismissBoxValue.Settled -> Unit
        }
    }
    val market = requireNotNull(
        MarketSymbol.fromSymbol(alarm.symbol)
    )

    val direction = if (alarm.isAscending) {
        "≥"
    } else {
        "≤"
    }

    val formattedPrice = String.format(
        Locale.US,
        "%.3f",
        alarm.targetPrice
    )

    val stateText = when {
        alarm.isTriggered -> "Disparada"
        alarm.isActive -> "Activa"
        else -> "Desactivada"
    }

    val stateColor = when {
        alarm.isTriggered ->
            DerivTheme.colors.danger

        alarm.isActive ->
            DerivTheme.colors.success

        else ->
            DerivTheme.colors.secondaryText
    }

    SwipeToDismissBox(

        state = dismissState,

        modifier = modifier.fillMaxWidth(),

        enableDismissFromStartToEnd = true,

        enableDismissFromEndToStart = true,

        backgroundContent = {

            val direction = dismissState.dismissDirection

            val alignment = when (direction) {

                SwipeToDismissBoxValue.StartToEnd ->
                    Alignment.CenterStart

                SwipeToDismissBoxValue.EndToStart ->
                    Alignment.CenterEnd

                SwipeToDismissBoxValue.Settled ->
                    Alignment.Center
            }

            Box(

                modifier = Modifier
                    .fillMaxSize()
                    .clip(MaterialTheme.shapes.medium)
                    .background(DerivTheme.colors.danger)
                    .padding(AppDimensions.SpaceXLarge),

                contentAlignment = alignment

            ) {

                if (direction != SwipeToDismissBoxValue.Settled) {

                    Icon(
                        imageVector = Icons.Default.Delete,

                        contentDescription = "Eliminar alarma",

                        tint = MaterialTheme.colorScheme.onError
                    )
                }
            }
        }

    ) {

        Card(
            onClick = onEdit,
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(),

            colors = CardDefaults.cardColors(
                containerColor =
                    MaterialTheme.colorScheme.surface
            )
        ) {

            Column(
                modifier = Modifier.padding(
                    AppDimensions.SpaceMedium
                )
            ) {

                // MAIN ALARM CONTENT

                Row(
                    modifier = Modifier.fillMaxWidth(),

                    verticalAlignment =
                        Alignment.CenterVertically,

                    horizontalArrangement =
                        Arrangement.spacedBy(
                            AppDimensions.SpaceSmall
                        )
                ) {

                    Column(
                        modifier = Modifier.weight(1f),

                        verticalArrangement =
                            Arrangement.spacedBy(
                                AppDimensions.SpaceXSmall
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

                            Text(
                                text = market.displayName,

                                style = MaterialTheme
                                    .typography.titleMedium
                            )

                            AlarmTypeBadge(
                                alarmType = alarm.alarmType
                            )
                        }

                        Text(
                            text = "$direction $formattedPrice",

                            style = MaterialTheme
                                .typography.bodyMedium,

                            color =
                                DerivTheme.colors.secondaryText
                        )

                        Text(
                            text = stateText,

                            style = MaterialTheme
                                .typography.bodySmall,

                            color = stateColor
                        )
                    }

                    DerivSwitch(
                        checked = alarm.isActive,
                        onCheckedChange = onActiveChange
                    )
                }
            }
        }
    }
}
