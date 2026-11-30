
package com.derivpricealarm.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// MATERIAL COLOR SCHEMES

private val DarkColorScheme = darkColorScheme(

    primary = PrimaryBlue,
    onPrimary = White,

    secondary = DarkSuccess,
    onSecondary = DarkBackground,

    background = DarkBackground,
    onBackground = DarkTextPrimary,

    surface = DarkSurface,
    onSurface = DarkTextPrimary,

    surfaceVariant = DarkSurface,
    onSurfaceVariant = DarkTextSecondary,

    outline = DarkBorder,
    outlineVariant = DarkBorder,

    error = DarkDanger,
    onError = DarkBackground
)

private val LightColorScheme = lightColorScheme(

    primary = PrimaryBlue,
    onPrimary = White,

    secondary = LightSuccess,
    onSecondary = White,

    background = LightBackground,
    onBackground = LightTextPrimary,

    surface = LightSurface,
    onSurface = LightTextPrimary,

    surfaceVariant = LightBackground,
    onSurfaceVariant = LightTextSecondary,

    outline = LightBorder,
    outlineVariant = LightBorder,

    error = LightDanger,
    onError = White
)

// CUSTOM APPLICATION COLORS

@Immutable
data class AppColors(

    val boom: Color,
    val crash: Color,

    val success: Color,
    val danger: Color,
    val warning: Color,

    val border: Color,
    val secondaryText: Color,

    val inBackground: Color,
    val inContent: Color,

    val tpBackground: Color,
    val tpContent: Color
)

private val DarkAppColors = AppColors(

    boom = DarkSuccess,
    crash = DarkDanger,

    success = DarkSuccess,
    danger = DarkDanger,
    warning = DarkWarning,

    border = DarkBorder,
    secondaryText = DarkTextSecondary,

    inBackground = DarkInBackground,
    inContent = DarkInContent,

    tpBackground = DarkTpBackground,
    tpContent = DarkTpContent
)

private val LightAppColors = AppColors(

    boom = LightSuccess,
    crash = LightDanger,

    success = LightSuccess,
    danger = LightDanger,
    warning = LightWarning,

    border = LightBorder,
    secondaryText = LightTextSecondary,

    inBackground = LightInBackground,
    inContent = LightInContent,

    tpBackground = LightTpBackground,
    tpContent = LightTpContent
)

private val LocalAppColors =
    staticCompositionLocalOf { DarkAppColors }

// THEME ACCESSOR

object DerivTheme {

    val colors: AppColors

        @Composable
        get() = LocalAppColors.current

    val dimensions: AppDimensions
        get() = AppDimensions
}

// ROOT APPLICATION THEME

@Composable
fun DerivPriceAlarmTheme(

    darkTheme: Boolean = true,

    content: @Composable () -> Unit

) {

    val colorScheme = if (darkTheme) {

        DarkColorScheme

    } else {

        LightColorScheme
    }

    val appColors = if (darkTheme) {

        DarkAppColors

    } else {

        LightAppColors
    }

    CompositionLocalProvider(

        LocalAppColors provides appColors

    ) {

        MaterialTheme(

            colorScheme = colorScheme,

            typography = AppTypography,

            shapes = AppShapes,

            content = content
        )
    }
}
