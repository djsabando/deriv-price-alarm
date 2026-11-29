
package com.derivpricealarm.app

class PriceAlarmController(

    private val storage: PriceAlarmStorage,

    private val onAlarmTriggered: (PriceAlarm, Double) -> Unit

) {

    private val alarms =
        storage.loadAlarms().toMutableList()

    fun addAlarm(alarm: PriceAlarm) {

        alarms.add(alarm)

        saveAlarms()
    }

    fun removeAlarm(id: String) {

        alarms.removeAll { it.id == id }

        saveAlarms()
    }

    fun getAllAlarms(): List<PriceAlarm> {

        return alarms.map { it.copy() }
    }

    fun getAlarmsBySymbol(
        symbol: String
    ): List<PriceAlarm> {

        return alarms
            .filter { it.symbol == symbol }
            .map { it.copy() }
    }

    fun setAlarmActive(
        id: String,
        isActive: Boolean
    ) {

        val alarm = alarms.find {
            it.id == id
        } ?: return

        alarm.isActive = isActive

        if (isActive) {

            alarm.isTriggered = false
        }

        saveAlarms()
    }

    fun processPrice(
        symbol: String,
        price: Double
    ) {

        if (!price.isFinite() || price <= 0) {
            return
        }

        val triggeredAlarms = alarms.filter {

            it.symbol == symbol &&
                    it.shouldTrigger(price)
        }

        if (triggeredAlarms.isEmpty()) {
            return
        }

        triggeredAlarms.forEach { alarm ->

            alarm.isTriggered = true

            alarm.isActive = false
        }

        saveAlarms()

        triggeredAlarms.forEach { alarm ->

            onAlarmTriggered(alarm.copy(), price)
        }
    }

    private fun saveAlarms() {

        storage.saveAlarms(alarms)
    }
}
