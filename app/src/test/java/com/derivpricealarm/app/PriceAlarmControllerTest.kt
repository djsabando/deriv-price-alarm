
package com.derivpricealarm.app

import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class PriceAlarmControllerTest {

    private lateinit var storage: FakeAlarmStorage

    private lateinit var controller: PriceAlarmController

    private val triggeredAlarms =
        mutableListOf<Pair<PriceAlarm, Double>>()

    @Before
    fun setUp() {

        storage = FakeAlarmStorage()

        triggeredAlarms.clear()

        controller = PriceAlarmController(
            storage = storage,
            onAlarmTriggered = { alarm, price ->
                triggeredAlarms.add(alarm to price)
            }
        )
    }

    private fun createAlarm(
        symbol: String = "BOOM1000",
        targetPrice: Double = 100.0,
        alarmType: AlarmType = AlarmType.IN,
        isActive: Boolean = true,
        isTriggered: Boolean = false
    ): PriceAlarm {

        return PriceAlarm(
            symbol = symbol,
            targetPrice = targetPrice,
            alarmType = alarmType,
            isActive = isActive,
            isTriggered = isTriggered
        )
    }

    // INITIAL LOADING

    @Test
    fun loadsExistingAlarms() {

        val alarm = createAlarm()

        val existingStorage =
            FakeAlarmStorage(listOf(alarm))

        val newController = PriceAlarmController(
            storage = existingStorage,
            onAlarmTriggered = { _, _ -> }
        )

        assertEquals(
            listOf(alarm),
            newController.getAllAlarms()
        )
    }

    // ALARM CREATION

    @Test
    fun addsNewAlarm() {

        val alarm = createAlarm()

        assertTrue(controller.addAlarm(alarm))

        assertEquals(
            listOf(alarm),
            controller.getAllAlarms()
        )
    }

    @Test
    fun rejectsDuplicateAlarmId() {

        val alarm = createAlarm()

        assertTrue(controller.addAlarm(alarm))

        assertFalse(controller.addAlarm(alarm))

        assertEquals(
            1,
            controller.getAllAlarms().size
        )

        assertEquals(1, storage.saveCount)
    }

    @Test
    fun savesNewAlarm() {

        val alarm = createAlarm()

        controller.addAlarm(alarm)

        assertEquals(1, storage.saveCount)

        assertEquals(
            listOf(alarm),
            storage.loadAlarms()
        )
    }

    // ALARM EDITING

    @Test
    fun updatesAlarmWithoutChangingId() {

        val alarm = createAlarm()

        controller.addAlarm(alarm)

        val updated = controller.updateAlarm(
            id = alarm.id,
            symbol = "CRASH900",
            targetPrice = 150.0,
            alarmType = AlarmType.TP
        )

        assertTrue(updated)

        val result =
            controller.getAllAlarms().single()

        assertEquals(alarm.id, result.id)

        assertEquals("CRASH900", result.symbol)

        assertEquals(
            150.0,
            result.targetPrice,
            0.0
        )

        assertEquals(
            AlarmType.TP,
            result.alarmType
        )

        assertEquals(
            result,
            storage.loadAlarms().single()
        )

        assertEquals(2, storage.saveCount)
    }

    @Test
    fun editingRecalculatesDirection() {

        val alarm = createAlarm()

        controller.addAlarm(alarm)

        assertFalse(alarm.isAscending)

        controller.updateAlarm(
            id = alarm.id,
            symbol = alarm.symbol,
            targetPrice = alarm.targetPrice,
            alarmType = AlarmType.TP
        )

        val updated =
            controller.getAllAlarms().single()

        assertTrue(updated.isAscending)
    }

    @Test
    fun editingPreservesAlarmState() {

        val alarm = createAlarm(
            isActive = false,
            isTriggered = true
        )

        controller.addAlarm(alarm)

        controller.updateAlarm(
            id = alarm.id,
            symbol = alarm.symbol,
            targetPrice = 120.0,
            alarmType = AlarmType.TP
        )

        val updated =
            controller.getAllAlarms().single()

        assertFalse(updated.isActive)

        assertTrue(updated.isTriggered)
    }

    @Test
    fun rejectsEditingUnknownAlarm() {

        val updated = controller.updateAlarm(
            id = "unknown-id",
            symbol = "BOOM1000",
            targetPrice = 100.0,
            alarmType = AlarmType.IN
        )

        assertFalse(updated)

        assertEquals(0, storage.saveCount)
    }

    @Test
    fun rejectsInvalidAlarmUpdates() {

        val alarm = createAlarm()

        controller.addAlarm(alarm)

        val invalidPrices = listOf(
            0.0,
            -100.0,
            Double.NaN,
            Double.POSITIVE_INFINITY,
            Double.NEGATIVE_INFINITY
        )

        invalidPrices.forEach { price ->

            assertFalse(
                controller.updateAlarm(
                    id = alarm.id,
                    symbol = alarm.symbol,
                    targetPrice = price,
                    alarmType = alarm.alarmType
                )
            )
        }

        assertFalse(
            controller.updateAlarm(
                id = alarm.id,
                symbol = "UNKNOWN",
                targetPrice = 100.0,
                alarmType = AlarmType.IN
            )
        )

        assertEquals(
            alarm,
            controller.getAllAlarms().single()
        )

        assertEquals(1, storage.saveCount)
    }

    // ALARM REMOVAL

    @Test
    fun removesExistingAlarm() {

        val alarm = createAlarm()

        controller.addAlarm(alarm)

        controller.removeAlarm(alarm.id)

        assertTrue(
            controller.getAllAlarms().isEmpty()
        )

        assertTrue(
            storage.loadAlarms().isEmpty()
        )

        assertEquals(2, storage.saveCount)
    }

    @Test
    fun removingUnknownAlarmDoesNotSave() {

        controller.removeAlarm("unknown-id")

        assertEquals(0, storage.saveCount)
    }

    // ALARM ACTIVATION

    @Test
    fun deactivatesAlarm() {

        val alarm = createAlarm()

        controller.addAlarm(alarm)

        controller.setAlarmActive(
            alarm.id,
            false
        )

        val result =
            controller.getAllAlarms().single()

        assertFalse(result.isActive)

        assertFalse(result.isTriggered)

        assertEquals(
            result,
            storage.loadAlarms().single()
        )
    }

    @Test
    fun reactivatesInactiveAlarm() {

        val alarm = createAlarm(
            isActive = false
        )

        controller.addAlarm(alarm)

        controller.setAlarmActive(
            alarm.id,
            true
        )

        val result =
            controller.getAllAlarms().single()

        assertTrue(result.isActive)

        assertFalse(result.isTriggered)
    }

    @Test
    fun reactivatingTriggeredAlarmResetsState() {

        val alarm = createAlarm(
            isActive = false,
            isTriggered = true
        )

        controller.addAlarm(alarm)

        controller.setAlarmActive(
            alarm.id,
            true
        )

        val result =
            controller.getAllAlarms().single()

        assertTrue(result.isActive)

        assertFalse(result.isTriggered)

        controller.processPrice(
            alarm.symbol,
            99.0
        )

        assertEquals(1, triggeredAlarms.size)
    }

    // PRICE PROCESSING

    @Test
    fun triggersAlarmWhenConditionIsMet() {

        val alarm = createAlarm()

        controller.addAlarm(alarm)

        controller.processPrice(
            "BOOM1000",
            99.0
        )

        assertEquals(1, triggeredAlarms.size)

        val result =
            controller.getAllAlarms().single()

        assertTrue(result.isTriggered)

        assertFalse(result.isActive)

        assertEquals(
            alarm.id,
            triggeredAlarms.single().first.id
        )

        assertEquals(
            99.0,
            triggeredAlarms.single().second,
            0.0
        )

        assertEquals(
            result,
            storage.loadAlarms().single()
        )
    }

    @Test
    fun doesNotTriggerWhenConditionIsNotMet() {

        controller.addAlarm(createAlarm())

        controller.processPrice(
            "BOOM1000",
            101.0
        )

        assertTrue(triggeredAlarms.isEmpty())

        assertTrue(
            controller.getAllAlarms().single().isActive
        )

        assertEquals(1, storage.saveCount)
    }

    @Test
    fun doesNotTriggerInactiveAlarm() {

        controller.addAlarm(
            createAlarm(isActive = false)
        )

        controller.processPrice(
            "BOOM1000",
            99.0
        )

        assertTrue(triggeredAlarms.isEmpty())
    }

    @Test
    fun doesNotTriggerAlarmTwice() {

        controller.addAlarm(createAlarm())

        controller.processPrice("BOOM1000", 99.0)

        controller.processPrice("BOOM1000", 98.0)

        controller.processPrice("BOOM1000", 97.0)

        assertEquals(1, triggeredAlarms.size)

        assertEquals(2, storage.saveCount)
    }

    @Test
    fun triggersMultipleMatchingAlarms() {

        val first = createAlarm(
            targetPrice = 100.0
        )

        val second = createAlarm(
            targetPrice = 95.0
        )

        val third = createAlarm(
            targetPrice = 80.0
        )

        val otherMarket = createAlarm(
            symbol = "CRASH900",
            targetPrice = 90.0
        )

        controller.addAlarm(first)

        controller.addAlarm(second)

        controller.addAlarm(third)

        controller.addAlarm(otherMarket)

        controller.processPrice(
            "BOOM1000",
            90.0
        )

        assertEquals(2, triggeredAlarms.size)

        val triggeredIds = triggeredAlarms
            .map { it.first.id }
            .toSet()

        assertEquals(
            setOf(first.id, second.id),
            triggeredIds
        )

        assertEquals(
            2,
            controller.getAllAlarms()
                .count { it.isActive }
        )

        assertEquals(5, storage.saveCount)
    }

    @Test
    fun ignoresInvalidReceivedPrices() {

        controller.addAlarm(createAlarm())

        val invalidPrices = listOf(
            0.0,
            -1.0,
            Double.NaN,
            Double.POSITIVE_INFINITY,
            Double.NEGATIVE_INFINITY
        )

        invalidPrices.forEach { price ->

            controller.processPrice(
                "BOOM1000",
                price
            )
        }

        assertTrue(triggeredAlarms.isEmpty())

        assertEquals(1, storage.saveCount)
    }

    // FILTERING AND DATA PROTECTION

    @Test
    fun filtersAlarmsBySymbol() {

        val first = createAlarm()

        val second = createAlarm(
            symbol = "CRASH900"
        )

        controller.addAlarm(first)

        controller.addAlarm(second)

        assertEquals(
            listOf(first),
            controller.getAlarmsBySymbol("BOOM1000")
        )

        assertEquals(
            listOf(second),
            controller.getAlarmsBySymbol("CRASH900")
        )

        assertTrue(
            controller.getAlarmsBySymbol("BOOM900")
                .isEmpty()
        )
    }

    @Test
    fun externalChangesDoNotModifyInternalAlarms() {

        val alarm = createAlarm()

        controller.addAlarm(alarm)

        alarm.isActive = false

        val retrieved =
            controller.getAllAlarms().single()

        retrieved.isActive = false

        val filtered =
            controller.getAlarmsBySymbol("BOOM1000")
                .single()

        filtered.isActive = false

        assertTrue(
            controller.getAllAlarms().single().isActive
        )

        assertTrue(
            storage.loadAlarms().single().isActive
        )
    }

    @Test
    fun newAlarmsAreInsertedFirst() {
        val storage = FakeAlarmStorage()
        val controller = PriceAlarmController(storage) { _, _ -> }

        val firstAlarm = PriceAlarm(
            symbol = "BOOM1000",
            targetPrice = 12450.0,
            alarmType = AlarmType.IN
        )

        val secondAlarm = PriceAlarm(
            symbol = "CRASH900",
            targetPrice = 9400.0,
            alarmType = AlarmType.IN
        )

        controller.addAlarm(firstAlarm)
        controller.addAlarm(secondAlarm)

        val alarms = controller.getAllAlarms()

        assertEquals(
            listOf(secondAlarm.id, firstAlarm.id),
            alarms.map { it.id }
        )
    }

    @Test
    fun editingAlarmPreservesItsPosition() {
        val storage = FakeAlarmStorage()
        val controller = PriceAlarmController(storage) { _, _ -> }

        val firstAlarm = PriceAlarm(
            symbol = "BOOM1000",
            targetPrice = 12450.0,
            alarmType = AlarmType.IN
        )

        val secondAlarm = PriceAlarm(
            symbol = "CRASH900",
            targetPrice = 9400.0,
            alarmType = AlarmType.IN
        )

        controller.addAlarm(firstAlarm)
        controller.addAlarm(secondAlarm)

        val originalOrder = controller
            .getAllAlarms()
            .map { it.id }

        controller.updateAlarm(
            id = firstAlarm.id,
            symbol = firstAlarm.symbol,
            targetPrice = 12400.0,
            alarmType = firstAlarm.alarmType
        )

        assertEquals(
            originalOrder,
            controller.getAllAlarms().map { it.id }
        )
    }

    @Test
    fun changingAlarmStatePreservesItsPosition() {
        val storage = FakeAlarmStorage()
        val controller = PriceAlarmController(storage) { _, _ -> }

        val firstAlarm = PriceAlarm(
            symbol = "BOOM1000",
            targetPrice = 12450.0,
            alarmType = AlarmType.IN
        )

        val secondAlarm = PriceAlarm(
            symbol = "CRASH900",
            targetPrice = 9400.0,
            alarmType = AlarmType.IN
        )

        controller.addAlarm(firstAlarm)
        controller.addAlarm(secondAlarm)

        val originalOrder = controller
            .getAllAlarms()
            .map { it.id }

        controller.setAlarmActive(firstAlarm.id, false)

        assertEquals(
            originalOrder,
            controller.getAllAlarms().map { it.id }
        )

        controller.setAlarmActive(firstAlarm.id, true)

        assertEquals(
            originalOrder,
            controller.getAllAlarms().map { it.id }
        )
    }
}
