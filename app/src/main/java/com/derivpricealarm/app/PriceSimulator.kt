
package com.derivpricealarm.app

import kotlin.random.Random

class PriceSimulator(
    private val onPriceUpdate: (Double) -> Unit
) {

    private var currentPrice = 1000.0

    fun nextPrice(isAscending: Boolean) {

        val change = Random.nextDouble(0.5, 2.0)

        currentPrice += if (isAscending) change else -change

        onPriceUpdate(currentPrice)
    }

    fun reset() {
        currentPrice = 1000.0
    }
}
