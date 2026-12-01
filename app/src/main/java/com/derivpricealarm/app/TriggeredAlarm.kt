
package com.derivpricealarm.app

data class TriggeredAlarm(

    val alarmId: String,

    val market: MarketSymbol,

    val alarmType: AlarmType,

    val targetPrice: Double,

    val detectedPrice: Double,

    val triggeredAt: Long = System.currentTimeMillis()

) {

    val isAscending: Boolean
        get() = market.isAscending(alarmType)

}
