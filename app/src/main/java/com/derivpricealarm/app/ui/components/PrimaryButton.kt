
package com.derivpricealarm.app.ui.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.derivpricealarm.app.ui.theme.AppDimensions

@Composable
fun PrimaryButton(

    text: String,

    onClick: () -> Unit,

    modifier: Modifier = Modifier,

    enabled: Boolean = true,

    icon: ImageVector? = null

) {

    Button(

        onClick = onClick,

        enabled = enabled,

        modifier = modifier
            .fillMaxWidth()
            .heightIn(
                min = AppDimensions.ButtonHeight
            ),

        shape = MaterialTheme.shapes.small

    ) {

        if (icon != null) {

            Icon(

                imageVector = icon,

                contentDescription = null,

                modifier = Modifier.size(
                    AppDimensions.IconMedium
                )
            )

            Spacer(
                modifier = Modifier.width(
                    AppDimensions.SpaceSmall
                )
            )
        }

        Text(

            text = text,

            style = MaterialTheme.typography.labelLarge
        )
    }
}
