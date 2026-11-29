
package com.derivpricealarm.app

import java.util.UUID

data class PriceAlarm(

    val symbol: String,

    val targetPrice: Double,

    val isAscending: Boolean,

    val id: String = UUID.randomUUID().toString(),

    var isActive: Boolean = true,

    var isTriggered: Boolean = false

) {

    fun shouldTrigger(price: Double): Boolean {

        if (!isActive || isTriggered) return false

        return if (isAscending) {
            price >= targetPrice
        } else {
            price <= targetPrice
        }
    }
}
