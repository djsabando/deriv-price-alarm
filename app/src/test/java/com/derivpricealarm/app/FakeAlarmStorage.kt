
package com.derivpricealarm.app

class FakeAlarmStorage(

    initialAlarms: List<PriceAlarm> = emptyList()

) : AlarmStorage {

    private var storedAlarms =
        initialAlarms.map { it.copy() }

    var saveCount = 0
        private set

    override fun saveAlarms(alarms: List<PriceAlarm>) {

        storedAlarms = alarms.map { it.copy() }

        saveCount++
    }

    override fun loadAlarms(): List<PriceAlarm> {

        return storedAlarms.map { it.copy() }
    }
}
