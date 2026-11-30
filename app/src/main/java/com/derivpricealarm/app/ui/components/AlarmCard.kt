
package com.derivpricealarm.app.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.derivpricealarm.app.MarketSymbol
import com.derivpricealarm.app.PriceAlarm
import com.derivpricealarm.app.ui.theme.AppDimensions
import com.derivpricealarm.app.ui.theme.DerivTheme
import java.util.Locale

@Composable
fun AlarmCard(

    alarm: PriceAlarm,

    onActiveChange: (Boolean) -> Unit,

    onEdit: () -> Unit,

    onDelete: () -> Unit,

    modifier: Modifier = Modifier

) {

    var menuExpanded by remember(alarm.id) {
        mutableStateOf(false)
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

    Card(

        modifier = modifier.fillMaxWidth(),

        colors = CardDefaults.cardColors(

            containerColor =
                MaterialTheme.colorScheme.surface
        )

    ) {

        Row(

            modifier = Modifier.padding(
                AppDimensions.SpaceMedium
            ),

            verticalAlignment =
                Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.spacedBy(
                    AppDimensions.SpaceSmall
                )

        ) {

            Icon(

                imageVector = if (alarm.isAscending) {

                    Icons.Default.ArrowUpward

                } else {

                    Icons.Default.ArrowDownward
                },

                contentDescription = null,

                tint = stateColor
            )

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
                            AppDimensions.SpaceXSmall
                        )

                ) {

                    Text(

                        text = market.displayName,

                        style =
                            MaterialTheme.typography.titleMedium
                    )

                    AlarmTypeBadge(
                        alarmType = alarm.alarmType
                    )
                }

                Text(

                    text = "$direction $formattedPrice",

                    style =
                        MaterialTheme.typography.bodyMedium
                )

                Text(

                    text = stateText,

                    style =
                        MaterialTheme.typography.bodySmall,

                    color = stateColor
                )
            }

            Switch(

                checked = alarm.isActive,

                onCheckedChange = onActiveChange
            )

            Box {

                IconButton(

                    onClick = {
                        menuExpanded = true
                    }

                ) {

                    Icon(

                        imageVector =
                            Icons.Default.MoreVert,

                        contentDescription =
                            "Opciones de alarma"
                    )
                }

                DropdownMenu(

                    expanded = menuExpanded,

                    onDismissRequest = {
                        menuExpanded = false
                    }

                ) {

                    DropdownMenuItem(

                        text = {
                            Text("Editar")
                        },

                        onClick = {

                            menuExpanded = false

                            onEdit()
                        }
                    )

                    DropdownMenuItem(

                        text = {

                            Text(

                                text = "Eliminar",

                                color =
                                    DerivTheme.colors.danger
                            )
                        },

                        onClick = {

                            menuExpanded = false

                            onDelete()
                        }
                    )
                }
            }
        }
    }
}
