
package com.derivpricealarm.app

import java.util.UUID

data class PriceAlarm(

    val symbol: String,

    val targetPrice: Double,

    val alarmType: AlarmType,

    val id: String = UUID.randomUUID().toString(),

    var isActive: Boolean = true,

    var isTriggered: Boolean = false

) {

    init {

        require(MarketSymbol.fromSymbol(symbol) != null) {
            "Unsupported market symbol: $symbol"
        }

        require(targetPrice.isFinite() && targetPrice > 0) {
            "Target price must be finite and positive"
        }
    }

    val isAscending: Boolean
        get() = requireNotNull(
            MarketSymbol.fromSymbol(symbol)
        ).isAscending(alarmType)

    fun shouldTrigger(price: Double): Boolean {

        if (!price.isFinite() || price <= 0) {
            return false
        }

        if (!isActive || isTriggered) {
            return false
        }

        return if (isAscending) {

            price >= targetPrice

        } else {

            price <= targetPrice
        }
    }
}
