
package com.derivpricealarm.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.DeleteOutline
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
        modifier = modifier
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

                IconButton(
                    onClick = {
                        menuExpanded = !menuExpanded
                    }
                ) {

                    Icon(
                        imageVector = Icons.Default.MoreVert,

                        contentDescription =
                            if (menuExpanded) {
                                "Ocultar opciones"
                            } else {
                                "Mostrar opciones"
                            },

                        tint = if (menuExpanded) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            DerivTheme.colors.secondaryText
                        }
                    )
                }
            }

            // EXPANDABLE ACTIONS

            AnimatedVisibility(
                visible = menuExpanded
            ) {

                Column {

                    Spacer(
                        modifier = Modifier.height(
                            AppDimensions.SpaceSmall
                        )
                    )

                    HorizontalDivider(
                        color = MaterialTheme
                            .colorScheme.outlineVariant
                    )

                    Spacer(
                        modifier = Modifier.height(
                            AppDimensions.SpaceSmall
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),

                        horizontalArrangement =
                            Arrangement.SpaceEvenly,

                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        // EDIT ACTION

                        TextButton(
                            onClick = {
                                menuExpanded = false
                                onEdit()
                            },

                            modifier = Modifier.weight(1f)
                        ) {

                            Icon(
                                imageVector =
                                    Icons.Default.Edit,

                                contentDescription = null,

                                modifier = Modifier.size(
                                    AppDimensions.IconSmall
                                )
                            )

                            Spacer(
                                modifier = Modifier.width(
                                    AppDimensions.SpaceSmall
                                )
                            )

                            Text("Editar")
                        }

                        // DELETE ACTION

                        TextButton(
                            onClick = {
                                menuExpanded = false
                                onDelete()
                            },

                            modifier = Modifier.weight(1f),

                            colors = ButtonDefaults
                                .textButtonColors(
                                    contentColor =
                                        DerivTheme.colors.danger
                                )
                        ) {

                            Icon(
                                imageVector =
                                    Icons.Default.DeleteOutline,

                                contentDescription = null,

                                modifier = Modifier.size(
                                    AppDimensions.IconSmall
                                )
                            )

                            Spacer(
                                modifier = Modifier.width(
                                    AppDimensions.SpaceSmall
                                )
                            )

                            Text("Eliminar")
                        }
                    }
                }
            }
        }
    }
}
