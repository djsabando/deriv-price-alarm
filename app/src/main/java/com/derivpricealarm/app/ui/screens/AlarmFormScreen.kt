
package com.derivpricealarm.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAlert
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.derivpricealarm.app.AlarmType
import com.derivpricealarm.app.MarketSymbol
import com.derivpricealarm.app.PriceAlarm
import com.derivpricealarm.app.ui.components.AlarmDirectionCard
import com.derivpricealarm.app.ui.components.AlarmTypeSelector
import com.derivpricealarm.app.ui.components.MarketSelector
import com.derivpricealarm.app.ui.components.PrimaryButton
import com.derivpricealarm.app.ui.theme.AppDimensions
import com.derivpricealarm.app.ui.theme.DerivTheme

@Composable
fun AlarmFormScreen(
    prices: Map<String, Double>,
    onSave: (MarketSymbol, AlarmType, Double) -> Unit,
    modifier: Modifier = Modifier,
    initialMarket: MarketSymbol? = null,
    existingAlarm: PriceAlarm? = null,
    onDelete: (() -> Unit)? = null
) {
    val isEditing = existingAlarm != null

    // INITIAL VALUES

    val defaultMarket = existingAlarm?.let {
        MarketSymbol.fromSymbol(it.symbol)
    } ?: initialMarket ?: MarketSymbol.BOOM_1000

    var selectedSymbol by rememberSaveable(
        existingAlarm?.id,
        initialMarket?.symbol
    ) {
        mutableStateOf(defaultMarket.symbol)
    }

    var selectedType by rememberSaveable(
        existingAlarm?.id,
        initialMarket?.symbol
    ) {
        mutableStateOf(
            existingAlarm?.alarmType ?: AlarmType.IN
        )
    }

    var targetPriceInput by rememberSaveable(
        existingAlarm?.id,
        initialMarket?.symbol
    ) {
        mutableStateOf(
            existingAlarm?.targetPrice?.toString() ?: ""
        )
    }

    val market = requireNotNull(
        MarketSymbol.fromSymbol(selectedSymbol)
    )

    // PRICE VALIDATION

    val normalizedPrice = targetPriceInput
        .trim()
        .replace(',', '.')

    val targetPrice = normalizedPrice.toDoubleOrNull()

    val isValidPrice =
        targetPrice != null &&
                targetPrice.isFinite() &&
                targetPrice > 0

    // AUTOMATIC DIRECTION

    val isAscending = market.isAscending(selectedType)

    // IMMEDIATE TRIGGER VALIDATION

    val currentPrice = prices[market.symbol]?.takeIf {
        it.isFinite() && it > 0
    }

    val conditionReached =
        isValidPrice &&
                currentPrice != null &&
                targetPrice != null &&
                if (isAscending) {
                    currentPrice >= targetPrice
                } else {
                    currentPrice <= targetPrice
                }

    var showConfirmation by remember {
        mutableStateOf(false)
    }

    var showDeleteConfirmation by remember {
        mutableStateOf(false)
    }

    // SCREEN

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                MaterialTheme.colorScheme.background
            )
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .weight(1f, fill = false)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(AppDimensions.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(
                AppDimensions.SpaceMedium
            )
        ) {

            // HEADER

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isEditing) {
                        "Editar alarma"
                    } else {
                        "Nueva alarma"
                    },
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(
                    modifier = Modifier.weight(1f)
                )

                Icon(
                    imageVector = if (isEditing) {
                        Icons.Default.Edit
                    } else {
                        Icons.Default.AddAlert
                    },
                    contentDescription = null,
                    tint = DerivTheme.colors.secondaryText,
                    modifier = Modifier.size(
                        AppDimensions.IconMedium
                    )
                )
            }

            // INSTRUMENT SELECTOR

            Column(
                verticalArrangement = Arrangement.spacedBy(
                    AppDimensions.SpaceSmall
                )
            ) {
                Text(
                    text = "Instrumento",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )

                MarketSelector(
                    selectedMarket = market,
                    onMarketSelected = {
                        selectedSymbol = it.symbol
                    }
                )
            }

            // ALARM TYPE

            Column(
                verticalArrangement = Arrangement.spacedBy(
                    AppDimensions.SpaceSmall
                )
            ) {
                Text(
                    text = "Tipo de alarma",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )

                AlarmTypeSelector(
                    selectedType = selectedType,
                    onTypeSelected = {
                        selectedType = it
                    }
                )
            }

            // TARGET PRICE

            Column(
                verticalArrangement = Arrangement.spacedBy(
                    AppDimensions.SpaceSmall
                )
            ) {
                Text(
                    text = "Precio objetivo",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )

                OutlinedTextField(
                    value = targetPriceInput,
                    onValueChange = {
                        targetPriceInput = it
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text("0.000")
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    ),
                    isError =
                        targetPriceInput.isNotBlank() &&
                                !isValidPrice
                )

                if (
                    targetPriceInput.isNotBlank() &&
                    !isValidPrice
                ) {
                    Text(
                        text = "Introduce un precio válido.",
                        style = MaterialTheme.typography.bodySmall,
                        color = DerivTheme.colors.danger
                    )
                }
            }

            // AUTOMATIC DIRECTION

            AlarmDirectionCard(
                isAscending = isAscending,
                targetPrice = if (isValidPrice) {
                    normalizedPrice
                } else {
                    ""
                }
            )

            // IMMEDIATE TRIGGER WARNING

            if (conditionReached) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(
                        AppDimensions.SpaceSmall
                    ),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = DerivTheme.colors.warning,
                        modifier = Modifier.size(
                            AppDimensions.IconMedium
                        )
                    )

                    Text(
                        text = "El precio actual ya cumple la condición. " +
                                "La alarma podría dispararse inmediatamente.",
                        style = MaterialTheme.typography.bodySmall,
                        color = DerivTheme.colors.warning
                    )
                }
            }
        }


        // FORM ACTIONS

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = AppDimensions.ScreenPadding,
                    vertical = AppDimensions.SpaceMedium
                ),
            horizontalArrangement = Arrangement.spacedBy(
                AppDimensions.SpaceSmall
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {

            if (isEditing && onDelete != null) {

                OutlinedButton(
                    onClick = {
                        showDeleteConfirmation = true
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(
                            min = AppDimensions.ButtonHeight
                        ),

                    shape = MaterialTheme.shapes.small,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = DerivTheme.colors.danger
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        DerivTheme.colors.danger
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = null,
                        modifier = Modifier.size(
                            AppDimensions.IconSmall
                        )
                    )

                    Text(
                        text = "Eliminar",

                        style = MaterialTheme.typography.labelLarge,

                        modifier = Modifier.padding(
                            start = AppDimensions.SpaceXSmall
                        )
                    )
                }
            }

            PrimaryButton(
                text = if (isEditing) {
                    "Guardar"
                } else {
                    "Crear alarma"
                },
                enabled = isValidPrice,
                onClick = {
                    if (isValidPrice && targetPrice != null) {
                        if (conditionReached) {
                            showConfirmation = true
                        } else {
                            onSave(
                                market,
                                selectedType,
                                targetPrice
                            )
                        }
                    }
                },
                modifier = Modifier.weight(1f)
            )
        }
    }

    // DELETE CONFIRMATION

    if (showDeleteConfirmation) {

        AlertDialog(
            onDismissRequest = {
                showDeleteConfirmation = false
            },
            title = {
                Text("Eliminar alarma")
            },
            text = {
                Text(
                    "¿Estás seguro de que deseas eliminar " +
                            "esta alarma? Esta acción no se puede deshacer."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirmation = false
                        onDelete?.invoke()
                    }
                ) {
                    Text(
                        text = "Eliminar",
                        color = DerivTheme.colors.danger
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirmation = false
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }


    // IMMEDIATE TRIGGER CONFIRMATION

    if (showConfirmation) {
        AlertDialog(
            onDismissRequest = {
                showConfirmation = false
            },
            title = {
                Text("Confirmar alarma")
            },
            text = {
                Text(
                    "El precio cumplía la condición al intentar guardar. " +
                            "La alarma podría dispararse al recibir una " +
                            "cotización. ¿Deseas continuar?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showConfirmation = false

                        if (isValidPrice && targetPrice != null) {
                            onSave(
                                market,
                                selectedType,
                                targetPrice
                            )
                        }
                    }
                ) {
                    Text("Continuar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showConfirmation = false
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}
