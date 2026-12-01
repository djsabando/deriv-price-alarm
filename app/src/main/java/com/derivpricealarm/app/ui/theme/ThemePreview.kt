package com.derivpricealarm.app.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

@Composable
private fun ThemePreviewContent() {

    Column(

        modifier = Modifier
            .fillMaxSize()
            .background(
                MaterialTheme.colorScheme.background
            )
            .padding(AppDimensions.ScreenPadding),

        verticalArrangement = Arrangement.spacedBy(
            AppDimensions.SpaceLarge
        )

    ) {

        Text(
            text = "Deriv Price Alarm",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground
        )

        Text(
            text = "Market monitoring",
            style = MaterialTheme.typography.bodyMedium,
            color = DerivTheme.colors.secondaryText
        )

        Card(

            modifier = Modifier.fillMaxWidth(),

            colors = CardDefaults.cardColors(
                containerColor =
                    MaterialTheme.colorScheme.surface
            )

        ) {

            Column(

                modifier = Modifier.padding(
                    AppDimensions.CardPadding
                ),

                verticalArrangement =
                    Arrangement.spacedBy(
                        AppDimensions.SpaceSmall
                    )

            ) {

                Text(
                    text = "Boom 1000",
                    style = MaterialTheme.typography.titleMedium,
                    color = DerivTheme.colors.boom
                )

                Text(
                    text = "12,458.321",
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "2 alarmas activas",
                    style = MaterialTheme.typography.bodySmall,
                    color = DerivTheme.colors.success
                )

                Row(

                    horizontalArrangement =
                        Arrangement.spacedBy(
                            AppDimensions.SpaceSmall
                        )

                ) {

                    Surface(

                        color = DerivTheme.colors.inBackground,

                        shape = MaterialTheme.shapes.extraSmall

                    ) {

                        Text(
                            text = "IN",
                            color = DerivTheme.colors.inContent,
                            modifier = Modifier.padding(
                                AppDimensions.SpaceSmall
                            )
                        )
                    }

                    Surface(

                        color = DerivTheme.colors.tpBackground,

                        shape = MaterialTheme.shapes.extraSmall

                    ) {

                        Text(
                            text = "TP",
                            color = DerivTheme.colors.tpContent,
                            modifier = Modifier.padding(
                                AppDimensions.SpaceSmall
                            )
                        )
                    }
                }
            }
        }

        Button(

            onClick = {},

            modifier = Modifier
                .fillMaxWidth()
                .height(AppDimensions.ButtonHeight),

            shape = MaterialTheme.shapes.small

        ) {

            Text("Nueva alarma")
        }
    }
}

@Preview(
    name = "Dark Theme",
    showBackground = true,
    widthDp = 360,
    heightDp = 440
)
@Composable
private fun DarkThemePreview() {

    DerivPriceAlarmTheme(
        darkTheme = true
    ) {

        ThemePreviewContent()
    }
}

@Preview(
    name = "Light Theme",
    showBackground = true,
    widthDp = 360,
    heightDp = 440
)
@Composable
private fun LightThemePreview() {

    DerivPriceAlarmTheme(
        darkTheme = false
    ) {

        ThemePreviewContent()
    }
}
