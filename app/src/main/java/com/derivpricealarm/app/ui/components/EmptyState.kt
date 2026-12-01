
package com.derivpricealarm.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import com.derivpricealarm.app.ui.theme.AppDimensions
import com.derivpricealarm.app.ui.theme.DerivTheme

@Composable
fun EmptyState(

    title: String,

    description: String,

    modifier: Modifier = Modifier,

    icon: ImageVector =
        Icons.Default.NotificationsNone

) {

    Column(

        modifier = modifier
            .fillMaxWidth()
            .padding(AppDimensions.SpaceXXLarge),

        horizontalAlignment =
            Alignment.CenterHorizontally,

        verticalArrangement =
            Arrangement.spacedBy(
                AppDimensions.SpaceMedium
            )

    ) {

        Icon(

            imageVector = icon,

            contentDescription = null,

            tint = DerivTheme.colors.secondaryText,

            modifier = Modifier.size(
                AppDimensions.IconXLarge
            )
        )

        Text(

            text = title,

            style =
                MaterialTheme.typography.titleMedium,

            textAlign = TextAlign.Center
        )

        Text(

            text = description,

            style =
                MaterialTheme.typography.bodyMedium,

            color = DerivTheme.colors.secondaryText,

            textAlign = TextAlign.Center
        )
    }
}
