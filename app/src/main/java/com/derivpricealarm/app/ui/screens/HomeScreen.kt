
package com.derivpricealarm.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.derivpricealarm.app.MarketSymbol
import com.derivpricealarm.app.PriceAlarm
import com.derivpricealarm.app.ui.components.AlarmCard
import com.derivpricealarm.app.ui.components.ConnectionStatusCard
import com.derivpricealarm.app.ui.components.EmptyState
import com.derivpricealarm.app.ui.components.InstrumentCard
import com.derivpricealarm.app.ui.components.SectionHeader
import com.derivpricealarm.app.ui.theme.AppDimensions
import com.derivpricealarm.app.ui.theme.DerivTheme

@Composable
fun HomeScreen(

    prices: Map<String, Double>,

    alarms: List<PriceAlarm>,

    connectedCount: Int,

    onSettingsClick: () -> Unit,

    onInstrumentClick: (MarketSymbol) -> Unit,

    onEditAlarm: (String) -> Unit,

    onDeleteAlarm: (String) -> Unit,

    onAlarmActiveChange: (String, Boolean) -> Unit,

    onViewAllAlarms: () -> Unit,

    modifier: Modifier = Modifier

) {

    val markets = MarketSymbol.entries

    val activeAlarmCounts = alarms
        .filter { it.isActive && !it.isTriggered }
        .groupingBy { it.symbol }
        .eachCount()
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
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

                Row(

                    modifier = Modifier.fillMaxWidth(),

                    verticalAlignment =
                        Alignment.CenterVertically

                ) {

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(
                            text = "Deriv Price Alarm",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )

                        Text(

                            text = "Market monitoring",

                            style = MaterialTheme
                                .typography.bodyMedium,

                            color = DerivTheme
                                .colors.secondaryText
                        )
                    }

                    IconButton(
                        onClick = onSettingsClick
                    ) {

                        Icon(

                            imageVector =
                                Icons.Default.Settings,

                            contentDescription = "Ajustes",

                            tint = DerivTheme
                                .colors.secondaryText
                        )
                    }
                }
            }

            // CONNECTION STATUS

            item {

                ConnectionStatusCard(

                    connectedCount = connectedCount,

                    totalCount = markets.size
                )
            }

            // INSTRUMENTS

            item {

                SectionHeader(
                    title = "Instrumentos"
                )
            }

            items(markets.chunked(2)) { marketRow ->

                Row(

                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.spacedBy(
                            AppDimensions.SpaceSmall
                        )

                ) {

                    marketRow.forEach { market ->

                        InstrumentCard(

                            market = market,

                            price = prices[market.symbol],

                            activeAlarmCount =
                                activeAlarmCounts[
                                    market.symbol
                                ] ?: 0,

                            onClick = {
                                onInstrumentClick(market)
                            },

                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (marketRow.size == 1) {

                        Spacer(
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // ALARMS HEADER

            item {

                SectionHeader(

                    title = "Mis alarmas",

                    actionText = "Ver todas",

                    onAction = onViewAllAlarms
                )
            }

            // ALARMS LIST

            if (alarms.isEmpty()) {

                item {

                    EmptyState(

                        title = "No tienes alarmas",

                        description =
                            "Ve a la sección Alarmas para " +
                                    "crear tu primera alarma."
                    )
                }

            } else {

                items(

                    items = alarms,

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

                            onDeleteAlarm(alarm.id)
                        }
                    )
                }
            }
        }
    }
}
