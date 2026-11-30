
package com.derivpricealarm.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes

val AppShapes = Shapes(

    extraSmall = RoundedCornerShape(
        AppDimensions.RadiusSmall
    ),

    small = RoundedCornerShape(
        AppDimensions.RadiusMedium
    ),

    medium = RoundedCornerShape(
        AppDimensions.RadiusLarge
    ),

    large = RoundedCornerShape(
        AppDimensions.RadiusXLarge
    ),

    extraLarge = RoundedCornerShape(
        AppDimensions.RadiusXLarge
    )
)
