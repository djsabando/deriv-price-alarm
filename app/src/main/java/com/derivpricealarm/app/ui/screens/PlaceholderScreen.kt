
package com.derivpricealarm.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.derivpricealarm.app.ui.components.PrimaryButton
import com.derivpricealarm.app.ui.theme.AppDimensions

data class NavigationAction(

    val label: String,

    val onClick: () -> Unit

)

@Composable
fun PlaceholderScreen(

    title: String,

    description: String,

    actions: List<NavigationAction> = emptyList(),

    modifier: Modifier = Modifier

) {

    Column(

        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(AppDimensions.ScreenPadding),

        verticalArrangement =
            Arrangement.spacedBy(
                AppDimensions.SpaceLarge
            )

    ) {

        Text(

            text = title,

            style =
                MaterialTheme.typography.headlineLarge
        )

        Text(

            text = description,

            style =
                MaterialTheme.typography.bodyMedium,

            color =
                MaterialTheme.colorScheme.onSurfaceVariant
        )

        actions.forEach { action ->

            PrimaryButton(

                text = action.label,

                onClick = action.onClick
            )
        }
    }
}
