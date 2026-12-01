
package com.derivpricealarm.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.derivpricealarm.app.MarketSymbol
import com.derivpricealarm.app.PriceAlarm
import com.derivpricealarm.app.ui.components.AlarmCard
import com.derivpricealarm.app.ui.components.AlarmSummaryCard
import com.derivpricealarm.app.ui.components.EmptyState
import com.derivpricealarm.app.ui.components.FilterDropdown
import com.derivpricealarm.app.ui.components.PrimaryButton
import com.derivpricealarm.app.ui.components.SectionHeader
import com.derivpricealarm.app.ui.theme.AppDimensions
import com.derivpricealarm.app.ui.theme.DerivTheme

@Composable
fun AlarmsScreen(
    alarms: List<PriceAlarm>,
    onCreateAlarm: () -> Unit,
    onEditAlarm: (String) -> Unit,
    onDeleteAlarm: (String) -> Unit,
    onAlarmActiveChange: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier,
    initialMarket: MarketSymbol? = null
) {

    var selectedMarket by rememberSaveable(
        initialMarket?.symbol
    ) {
        mutableStateOf(
            initialMarket?.displayName ?: "Todos"
        )
    }

    var selectedStatus by rememberSaveable(
        initialMarket?.symbol
    ) {
        mutableStateOf("Todos")
    }

    var alarmToDeleteId by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    val marketOptions = listOf("Todos") +
            MarketSymbol.entries.map {
                it.displayName
            }

    val statusOptions = listOf(
        "Todos",
        "Activas",
        "Desactivadas",
        "Disparadas"
    )

    // SUMMARY COUNTERS

    val totalCount = alarms.size

    val activeCount = alarms.count {
        it.isActive && !it.isTriggered
    }

    val triggeredCount = alarms.count {
        it.isTriggered
    }

    // FILTER ALARMS

    val filteredAlarms = alarms.filter { alarm ->

        val marketMatches =
            selectedMarket == "Todos" ||
                    MarketSymbol.fromSymbol(
                        alarm.symbol
                    )?.displayName == selectedMarket

        val statusMatches = when (selectedStatus) {

            "Activas" ->
                alarm.isActive &&
                        !alarm.isTriggered

            "Desactivadas" ->
                !alarm.isActive &&
                        !alarm.isTriggered

            "Disparadas" ->
                alarm.isTriggered

            else -> true
        }

        marketMatches && statusMatches
    }

    val alarmToDelete = alarms.find {
        it.id == alarmToDeleteId
    }

    Column(

        modifier = modifier
            .fillMaxSize()
            .background(
                MaterialTheme.colorScheme.background
            )

    ) {

        LazyColumn(

            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),

            contentPadding = PaddingValues(
                AppDimensions.ScreenPadding
            ),

            verticalArrangement =
                Arrangement.spacedBy(
                    AppDimensions.SpaceMedium
                )

        ) {

            // HEADER

            item {

                Column {

                    Text(
                        text = "Mis alarmas",

                        style = MaterialTheme
                            .typography.headlineLarge,

                        color = MaterialTheme
                            .colorScheme.onBackground
                    )

                    Text(
                        text =
                            "Gestiona tus alertas de precio",

                        style = MaterialTheme
                            .typography.bodyMedium,

                        color =
                            DerivTheme.colors.secondaryText
                    )
                }
            }

            // SUMMARY

            item {

                Row(

                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.spacedBy(
                            AppDimensions.SpaceSmall
                        )

                ) {

                    AlarmSummaryCard(
                        title = "Total",
                        count = totalCount,
                        modifier = Modifier.weight(1f)
                    )

                    AlarmSummaryCard(
                        title = "Activas",
                        count = activeCount,

                        countColor =
                            DerivTheme.colors.success,

                        modifier = Modifier.weight(1f)
                    )

                    AlarmSummaryCard(
                        title = "Disparadas",
                        count = triggeredCount,

                        countColor =
                            DerivTheme.colors.danger,

                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // FILTER HEADER

            item {

                SectionHeader(

                    title = "Filtros",

                    actionText = "Limpiar",

                    onAction = {

                        selectedMarket = "Todos"

                        selectedStatus = "Todos"
                    }
                )
            }

            // FILTER SELECTORS

            item {

                Row(

                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.spacedBy(
                            AppDimensions.SpaceSmall
                        )

                ) {

                    FilterDropdown(

                        label = "Instrumento",

                        selectedOption = selectedMarket,

                        options = marketOptions,

                        onOptionSelected = {

                            selectedMarket = it
                        },

                        modifier = Modifier.weight(1f)
                    )

                    FilterDropdown(

                        label = "Estado",

                        selectedOption = selectedStatus,

                        options = statusOptions,

                        onOptionSelected = {

                            selectedStatus = it
                        },

                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // RESULT COUNT

            item {

                Text(

                    text =
                        "${filteredAlarms.size} de " +
                                "$totalCount alarmas",

                    style = MaterialTheme
                        .typography.bodySmall,

                    color =
                        DerivTheme.colors.secondaryText
                )
            }

            // ALARM LIST

            if (filteredAlarms.isEmpty()) {

                item {

                    EmptyState(

                        title = if (alarms.isEmpty()) {

                            "No tienes alarmas"

                        } else {

                            "No se encontraron alarmas"
                        },

                        description =
                            if (alarms.isEmpty()) {

                                "Crea tu primera alarma " +
                                        "para comenzar."

                            } else {

                                "Prueba cambiando los " +
                                        "filtros seleccionados."
                            }
                    )
                }

            } else {

                items(

                    items = filteredAlarms,

                    key = { alarm -> alarm.id }

                ) { alarm ->

                    AlarmCard(

                        alarm = alarm,

                        onActiveChange = { enabled ->

                            onAlarmActiveChange(
                                alarm.id,
                                enabled
                            )
                        },

                        onEdit = {

                            onEditAlarm(alarm.id)
                        },

                        onDelete = {

                            alarmToDeleteId = alarm.id
                        }
                    )
                }
            }
        }

        // FIXED CREATE BUTTON

        Surface(

            color =
                MaterialTheme.colorScheme.background

        ) {

            PrimaryButton(

                text = "Nueva alarma",

                icon = Icons.Default.Add,

                onClick = onCreateAlarm,

                modifier = Modifier.padding(

                    horizontal =
                        AppDimensions.ScreenPadding,

                    vertical =
                        AppDimensions.SpaceMedium
                )
            )
        }
    }

    // DELETE CONFIRMATION

    if (alarmToDelete != null) {

        AlertDialog(

            onDismissRequest = {
                alarmToDeleteId = null
            },

            title = {
                Text("Eliminar alarma")
            },

            text = {

                val market = MarketSymbol.fromSymbol(
                    alarmToDelete.symbol
                )

                Text(
                    "¿Deseas eliminar la alarma " +
                            "${alarmToDelete.alarmType.name} de " +
                            "${market?.displayName ?: alarmToDelete.symbol}?"
                )
            },

            confirmButton = {

                TextButton(

                    onClick = {

                        val id = alarmToDelete.id

                        alarmToDeleteId = null

                        onDeleteAlarm(id)
                    }

                ) {

                    Text(
                        text = "Eliminar",

                        color =
                            DerivTheme.colors.danger
                    )
                }
            },

            dismissButton = {

                TextButton(

                    onClick = {
                        alarmToDeleteId = null
                    }

                ) {

                    Text("Cancelar")
                }
            }
        )
    }
}
