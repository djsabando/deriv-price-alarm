
package com.derivpricealarm.app


class PriceAlarmController(

    private val storage: AlarmStorage,

    private val onAlarmTriggered: (PriceAlarm, Double) -> Unit

) {


    private val alarms =
        storage.loadAlarms().toMutableList()

    fun addAlarm(alarm: PriceAlarm): Boolean {

        if (alarms.any { it.id == alarm.id }) {
            return false
        }

        alarms.add(0, alarm.copy())

        saveAlarms()

        return true
    }

    fun updateAlarm(
        id: String,
        symbol: String,
        targetPrice: Double,
        alarmType: AlarmType
    ): Boolean {

        if (MarketSymbol.fromSymbol(symbol) == null) {
            return false
        }

        if (!targetPrice.isFinite() || targetPrice <= 0) {
            return false
        }

        val index = alarms.indexOfFirst {
            it.id == id
        }

        if (index == -1) {
            return false
        }

        val currentAlarm = alarms[index]

        val updatedAlarm = currentAlarm.copy(

            symbol = symbol,

            targetPrice = targetPrice,

            alarmType = alarmType
        )

        alarms[index] = updatedAlarm

        saveAlarms()

        return true
    }

    fun removeAlarm(id: String) {

        val removed = alarms.removeAll {
            it.id == id
        }

        if (removed) {
            saveAlarms()
        }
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
