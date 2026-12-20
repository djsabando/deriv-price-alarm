
package com.derivpricealarm.app


class PriceAlarmController(

    private val storage: AlarmStorage,

    private val onAlarmTriggered: (PriceAlarm, Double) -> Unit

) {

    private companion object {
        const val AUTO_TP_OFFSET = 10.0
    }
    private val alarms =
        storage.loadAlarms().toMutableList()

    val canSaveAlarms: Boolean
        get() = storage.isWritable

    fun addAlarm(alarm: PriceAlarm): Boolean {

        if (!canSaveAlarms) return false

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

        if (!canSaveAlarms) return false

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

            alarmType = alarmType,

            isActive = true,

            isTriggered = false
        )

        alarms[index] = updatedAlarm

        saveAlarms()

        return true
    }

    fun removeAlarm(id: String): Boolean {

        if (!canSaveAlarms) return false

        val removed = alarms.removeAll {
            it.id == id
        }

        if (removed) {
            saveAlarms()
        }

        return removed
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
    ): Boolean {

        if (!canSaveAlarms) return false

        val alarm = alarms.find {
            it.id == id
        } ?: return false

        alarm.isActive = isActive

        if (isActive) {
            alarm.isTriggered = false
        }

        saveAlarms()

        return true
    }

    private fun createAutomaticTp(
        entryAlarm: PriceAlarm
    ): PriceAlarm? {

        if (entryAlarm.alarmType != AlarmType.IN) {
            return null
        }

        val market =
            MarketSymbol.fromSymbol(entryAlarm.symbol)
                ?: return null

        val targetPrice = when (market) {

            MarketSymbol.BOOM_1000,
            MarketSymbol.BOOM_900 ->
                entryAlarm.targetPrice + AUTO_TP_OFFSET

            MarketSymbol.CRASH_900,
            MarketSymbol.CRASH_600 ->
                entryAlarm.targetPrice - AUTO_TP_OFFSET
        }

        if (!targetPrice.isFinite() || targetPrice <= 0) {
            return null
        }

        return PriceAlarm(
            symbol = entryAlarm.symbol,
            targetPrice = targetPrice,
            alarmType = AlarmType.TP,
            isActive = true,
            isTriggered = false
        )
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

        val automaticTpAlarms =
            mutableListOf<PriceAlarm>()

        triggeredAlarms.forEach { alarm ->

            alarm.isTriggered = true

            alarm.isActive = false

            createAutomaticTp(alarm)?.let { tpAlarm ->

                automaticTpAlarms.add(tpAlarm)
            }
        }

        alarms.addAll(0, automaticTpAlarms)

        // Preserve in-memory trigger and TP behavior even when writes are blocked.
        // PriceAlarmStorage protects the original data and logs the refused write.
        saveAlarms()

        triggeredAlarms.forEach { alarm ->

            onAlarmTriggered(alarm.copy(), price)
        }
    }

    private fun saveAlarms() {

        storage.saveAlarms(alarms)
    }
}
