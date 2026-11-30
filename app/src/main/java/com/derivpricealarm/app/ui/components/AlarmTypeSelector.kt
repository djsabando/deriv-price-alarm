
package com.derivpricealarm.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.derivpricealarm.app.AlarmType
import com.derivpricealarm.app.ui.theme.AppDimensions
import com.derivpricealarm.app.ui.theme.DerivTheme

@Composable
fun AlarmTypeSelector(
    selectedType: AlarmType,
    onTypeSelected: (AlarmType) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(
            AppDimensions.SpaceSmall
        )
    ) {
        AlarmType.entries.forEach { type ->

            val selected = type == selectedType
            val isEntry = type == AlarmType.IN

            val accentColor = if (isEntry) {
                DerivTheme.colors.inContent
            } else {
                DerivTheme.colors.tpContent
            }

            val selectedBackground = if (isEntry) {
                DerivTheme.colors.inBackground
            } else {
                DerivTheme.colors.tpBackground
            }

            val typeIcon = if (isEntry) {
                Icons.Default.Login
            } else {
                Icons.Default.TrackChanges
            }

            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(
                    containerColor = if (selected) {
                        selectedBackground
                    } else {
                        MaterialTheme.colorScheme.surface
                    }
                ),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (selected) {
                        accentColor
                    } else {
                        MaterialTheme.colorScheme.outlineVariant
                    }
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = selected,
                            onClick = {
                                onTypeSelected(type)
                            },
                            role = Role.RadioButton
                        )
                        .padding(AppDimensions.SpaceMedium),
                    horizontalAlignment =
                        Alignment.CenterHorizontally,
                    verticalArrangement =
                        Arrangement.spacedBy(
                            AppDimensions.SpaceSmall
                        )
                ) {
                    Icon(
                        imageVector = typeIcon,
                        contentDescription = null,
                        tint = if (selected) {
                            accentColor
                        } else {
                            DerivTheme.colors.secondaryText
                        },
                        modifier = Modifier.size(
                            AppDimensions.IconMedium
                        )
                    )

                    Text(
                        text = type.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = type.displayName,
                        style = MaterialTheme.typography.bodySmall,
                        color = DerivTheme.colors.secondaryText
                    )
                }
            }
        }
    }
}
