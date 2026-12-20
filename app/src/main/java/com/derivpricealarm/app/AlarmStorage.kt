
package com.derivpricealarm.app

interface AlarmStorage {

    // False when the existing data must be protected from writes.
    val isWritable: Boolean

    fun saveAlarms(alarms: List<PriceAlarm>)

    fun loadAlarms(): List<PriceAlarm>
}
