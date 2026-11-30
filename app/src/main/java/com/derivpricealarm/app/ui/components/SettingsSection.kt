
package com.derivpricealarm.app.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.derivpricealarm.app.ui.theme.AppDimensions
import com.derivpricealarm.app.ui.theme.DerivTheme

@Composable
fun SettingsSection(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(
            AppDimensions.SpaceSmall
        )
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = DerivTheme.colors.secondaryText
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                content = content
            )
        }
    }
}
