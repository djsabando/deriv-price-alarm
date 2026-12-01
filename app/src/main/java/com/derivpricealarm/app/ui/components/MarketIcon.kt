
package com.derivpricealarm.app.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import com.derivpricealarm.app.MarketSymbol
import com.derivpricealarm.app.ui.theme.AppDimensions
import com.derivpricealarm.app.ui.theme.DerivTheme

@Composable
fun MarketIcon(
    market: MarketSymbol,
    modifier: Modifier = Modifier,
    size: Dp = AppDimensions.IconMedium
) {

    val isBoom = when (market) {

        MarketSymbol.BOOM_1000,
        MarketSymbol.BOOM_900 -> true

        MarketSymbol.CRASH_900,
        MarketSymbol.CRASH_600 -> false
    }

    Icon(

        imageVector = if (isBoom) {
            Icons.Default.TrendingUp
        } else {
            Icons.Default.TrendingDown
        },

        contentDescription = market.displayName,

        tint = if (isBoom) {
            DerivTheme.colors.boom
        } else {
            DerivTheme.colors.crash
        },

        modifier = modifier.size(size)
    )
}
