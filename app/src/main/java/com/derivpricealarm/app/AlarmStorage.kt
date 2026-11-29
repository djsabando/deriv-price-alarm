
package com.derivpricealarm.app

interface AlarmStorage {

    fun saveAlarms(alarms: List<PriceAlarm>)

    fun loadAlarms(): List<PriceAlarm>
}
