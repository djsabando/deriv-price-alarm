
package com.derivpricealarm.app.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.derivpricealarm.app.AlarmType
import com.derivpricealarm.app.ui.theme.AppDimensions
import com.derivpricealarm.app.ui.theme.DerivTheme

@Composable
fun AlarmTypeBadge(
    alarmType: AlarmType,
    modifier: Modifier = Modifier
) {

    val background = when (alarmType) {

        AlarmType.IN ->
            DerivTheme.colors.inBackground

        AlarmType.TP ->
            DerivTheme.colors.tpBackground
    }

    val contentColor = when (alarmType) {

        AlarmType.IN ->
            DerivTheme.colors.inContent

        AlarmType.TP ->
            DerivTheme.colors.tpContent
    }

    Surface(

        modifier = modifier,

        color = background,

        contentColor = contentColor,

        shape = MaterialTheme.shapes.extraSmall

    ) {

        Text(

            text = alarmType.name,

            style = MaterialTheme.typography.labelSmall,

            modifier = Modifier.padding(

                horizontal = AppDimensions.SpaceSmall,

                vertical = AppDimensions.SpaceXSmall
            )
        )
    }
}
