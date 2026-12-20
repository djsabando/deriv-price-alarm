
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
    fun editingReactivatesTriggeredAlarm() {

        val alarm = createAlarm(
            isActive = false,
            isTriggered = true
        )

        controller.addAlarm(alarm)

        val result = controller.updateAlarm(
            id = alarm.id,
            symbol = alarm.symbol,
            targetPrice = 120.0,
            alarmType = AlarmType.TP
        )

        val updated =
            controller.getAllAlarms().single()

        assertTrue(result)
        assertTrue(updated.isActive)
        assertFalse(updated.isTriggered)
        assertEquals(alarm.id, updated.id)
    }

    @Test
    fun editingReactivatesInactiveAlarm() {

        val alarm = createAlarm(
            isActive = false,
            isTriggered = false
        )

        controller.addAlarm(alarm)

        assertTrue(
            controller.updateAlarm(
                id = alarm.id,
                symbol = alarm.symbol,
                targetPrice = 120.0,
                alarmType = AlarmType.IN
            )
        )

        val updated =
            controller.getAllAlarms().single()

        assertTrue(updated.isActive)
        assertFalse(updated.isTriggered)
    }

    @Test
    fun editingKeepsActiveAlarmActive() {

        val alarm = createAlarm()

        controller.addAlarm(alarm)

        assertTrue(
            controller.updateAlarm(
                id = alarm.id,
                symbol = alarm.symbol,
                targetPrice = 120.0,
                alarmType = AlarmType.IN
            )
        )

        val updated =
            controller.getAllAlarms().single()

        assertTrue(updated.isActive)
        assertFalse(updated.isTriggered)
    }

    @Test
    fun editedAlarmCanTriggerAgain() {

        val alarm = createAlarm()

        controller.addAlarm(alarm)

        controller.processPrice(
            "BOOM1000",
            100.0
        )

        assertEquals(1, triggeredAlarms.size)

        assertTrue(
            controller.updateAlarm(
                id = alarm.id,
                symbol = alarm.symbol,
                targetPrice = 90.0,
                alarmType = AlarmType.IN
            )
        )

        controller.processPrice(
            "BOOM1000",
            90.0
        )

        assertEquals(2, triggeredAlarms.size)

        val updated =
            controller.getAllAlarms().single {
                it.id == alarm.id
            }

        assertFalse(updated.isActive)
        assertTrue(updated.isTriggered)
    }

    @Test
    fun editedAlarmActivationIsPersisted() {

        val alarm = createAlarm(
            isActive = false,
            isTriggered = true
        )

        controller.addAlarm(alarm)

        assertTrue(
            controller.updateAlarm(
                id = alarm.id,
                symbol = alarm.symbol,
                targetPrice = 120.0,
                alarmType = AlarmType.TP
            )
        )

        val restoredController =
            PriceAlarmController(storage) { _, _ -> }

        val restored =
            restoredController.getAllAlarms().single()

        assertEquals(alarm.id, restored.id)
        assertTrue(restored.isActive)
        assertFalse(restored.isTriggered)
        assertEquals(120.0, restored.targetPrice, 0.0)
        assertEquals(AlarmType.TP, restored.alarmType)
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

        val alarms = controller.getAllAlarms()

        assertEquals(2, alarms.size)

        val result = alarms.single {
            it.id == alarm.id
        }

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
            alarms,
            storage.loadAlarms()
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
            4,
            controller.getAllAlarms()
                .count { it.isActive }
        )

        assertEquals(
            6,
            controller.getAllAlarms().size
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

    // AUTOMATIC TAKE PROFIT

    private fun assertAutomaticTp(
        symbol: String,
        entryTarget: Double,
        detectedPrice: Double,
        expectedTp: Double
    ) {

        val entry = createAlarm(
            symbol = symbol,
            targetPrice = entryTarget,
            alarmType = AlarmType.IN
        )

        assertTrue(controller.addAlarm(entry))

        controller.processPrice(
            symbol,
            detectedPrice
        )

        val alarms = controller.getAllAlarms()

        assertEquals(2, alarms.size)

        val original = alarms.single {
            it.id == entry.id
        }

        val tp = alarms.single {
            it.alarmType == AlarmType.TP
        }

        assertTrue(original.isTriggered)
        assertFalse(original.isActive)

        assertNotEquals(entry.id, tp.id)
        assertEquals(symbol, tp.symbol)
        assertEquals(expectedTp, tp.targetPrice, 0.0)

        assertTrue(tp.isActive)
        assertFalse(tp.isTriggered)

        assertEquals(
            symbol.startsWith("BOOM"),
            tp.isAscending
        )

        assertEquals(1, triggeredAlarms.size)
        assertEquals(entry.id, triggeredAlarms.single().first.id)

        assertEquals(2, storage.saveCount)
        assertEquals(alarms, storage.loadAlarms())

        assertEquals(tp.id, alarms.first().id)
    }

    @Test
    fun generatesAutomaticTpForBoom1000() {

        assertAutomaticTp(
            symbol = "BOOM1000",
            entryTarget = 16000.0,
            detectedPrice = 15998.0,
            expectedTp = 16010.0
        )
    }

    @Test
    fun generatesAutomaticTpForBoom900() {

        assertAutomaticTp(
            symbol = "BOOM900",
            entryTarget = 9700.0,
            detectedPrice = 9697.0,
            expectedTp = 9710.0
        )
    }

    @Test
    fun generatesAutomaticTpForCrash900() {

        assertAutomaticTp(
            symbol = "CRASH900",
            entryTarget = 15800.0,
            detectedPrice = 15803.0,
            expectedTp = 15790.0
        )
    }

    @Test
    fun generatesAutomaticTpForCrash600() {

        assertAutomaticTp(
            symbol = "CRASH600",
            entryTarget = 21800.0,
            detectedPrice = 21804.0,
            expectedTp = 21790.0
        )
    }

    @Test
    fun repeatedTicksDoNotGenerateDuplicateTp() {

        controller.addAlarm(createAlarm())

        controller.processPrice("BOOM1000", 99.0)
        controller.processPrice("BOOM1000", 98.0)
        controller.processPrice("BOOM1000", 97.0)

        val alarms = controller.getAllAlarms()

        assertEquals(2, alarms.size)

        assertEquals(
            1,
            alarms.count {
                it.alarmType == AlarmType.TP
            }
        )

        assertEquals(1, triggeredAlarms.size)
        assertEquals(2, storage.saveCount)
    }

    @Test
    fun automaticTpDoesNotGenerateAnotherAlarm() {

        controller.addAlarm(createAlarm())

        controller.processPrice("BOOM1000", 99.0)

        val tp = controller.getAllAlarms().single {
            it.alarmType == AlarmType.TP
        }

        controller.processPrice(
            tp.symbol,
            tp.targetPrice
        )

        val alarms = controller.getAllAlarms()

        assertEquals(2, alarms.size)

        assertTrue(
            alarms.all {
                it.isTriggered && !it.isActive
            }
        )

        assertEquals(2, triggeredAlarms.size)

        assertEquals(
            tp.id,
            triggeredAlarms.last().first.id
        )

        assertEquals(3, storage.saveCount)
    }

    @Test
    fun simultaneousEntriesGenerateIndependentTpAlarms() {

        val first = createAlarm()
        val second = createAlarm()

        controller.addAlarm(first)
        controller.addAlarm(second)

        controller.processPrice("BOOM1000", 99.0)

        val alarms = controller.getAllAlarms()

        val tpAlarms = alarms.filter {
            it.alarmType == AlarmType.TP
        }

        assertEquals(4, alarms.size)
        assertEquals(2, tpAlarms.size)

        assertEquals(
            2,
            tpAlarms.map { it.id }.toSet().size
        )

        assertTrue(
            tpAlarms.all {
                it.isActive &&
                        !it.isTriggered &&
                        it.targetPrice == 110.0
            }
        )

        assertEquals(2, triggeredAlarms.size)
        assertEquals(3, storage.saveCount)
    }

    @Test
    fun automaticTpSurvivesControllerRecreation() {

        val entry = createAlarm()

        controller.addAlarm(entry)

        controller.processPrice("BOOM1000", 99.0)

        val originalAlarms =
            controller.getAllAlarms()

        val restoredController =
            PriceAlarmController(storage) { _, _ -> }

        assertEquals(
            originalAlarms,
            restoredController.getAllAlarms()
        )

        restoredController.processPrice(
            "BOOM1000",
            98.0
        )

        assertEquals(
            originalAlarms,
            restoredController.getAllAlarms()
        )

        assertEquals(2, storage.saveCount)
    }

    @Test
    fun reactivatedEntryGeneratesNewIndependentTp() {

        val entry = createAlarm()

        controller.addAlarm(entry)

        controller.processPrice("BOOM1000", 99.0)

        controller.setAlarmActive(
            entry.id,
            true
        )

        controller.processPrice("BOOM1000", 98.0)

        val alarms = controller.getAllAlarms()

        val tpAlarms = alarms.filter {
            it.alarmType == AlarmType.TP
        }

        assertEquals(3, alarms.size)
        assertEquals(2, tpAlarms.size)

        assertEquals(
            2,
            tpAlarms.map { it.id }.toSet().size
        )

        assertTrue(
            tpAlarms.all {
                it.isActive && !it.isTriggered
            }
        )

        assertEquals(2, triggeredAlarms.size)
        assertEquals(4, storage.saveCount)
    }

    @Test
    fun automaticTpCanBeEditedDisabledAndRemoved() {

        val entry = createAlarm()

        controller.addAlarm(entry)

        controller.processPrice("BOOM1000", 99.0)

        val tp = controller.getAllAlarms().single {
            it.alarmType == AlarmType.TP
        }

        assertTrue(
            controller.updateAlarm(
                id = tp.id,
                symbol = tp.symbol,
                targetPrice = 115.0,
                alarmType = AlarmType.TP
            )
        )

        val edited = controller.getAllAlarms().single {
            it.id == tp.id
        }

        assertEquals(115.0, edited.targetPrice, 0.0)

        controller.setAlarmActive(tp.id, false)

        controller.processPrice("BOOM1000", 120.0)

        assertEquals(1, triggeredAlarms.size)

        controller.removeAlarm(tp.id)

        val remaining =
            controller.getAllAlarms().single()

        assertEquals(entry.id, remaining.id)
        assertTrue(remaining.isTriggered)
        assertFalse(remaining.isActive)
    }

    @Test
    fun invalidAutomaticTpDoesNotPreventEntryTrigger() {

        val entry = createAlarm(
            symbol = "CRASH600",
            targetPrice = 5.0
        )

        controller.addAlarm(entry)

        controller.processPrice("CRASH600", 6.0)

        val remaining =
            controller.getAllAlarms().single()

        assertEquals(entry.id, remaining.id)
        assertTrue(remaining.isTriggered)
        assertFalse(remaining.isActive)

        assertEquals(1, triggeredAlarms.size)
        assertEquals(2, storage.saveCount)
    }

    @Test
    fun entryMustTriggerBeforeAutomaticTpIsCreated() {

        controller.addAlarm(createAlarm())

        controller.processPrice("BOOM1000", 105.0)

        assertEquals(
            1,
            controller.getAllAlarms().size
        )

        assertTrue(triggeredAlarms.isEmpty())

        controller.processPrice("BOOM1000", 100.0)

        assertEquals(
            2,
            controller.getAllAlarms().size
        )

        assertEquals(1, triggeredAlarms.size)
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

    // BLOCKED ALARM STORAGE

    @Test
    fun blockedStorageRejectsNewAlarmWithoutChangingMemory() {

        storage.isWritable = false

        assertFalse(controller.canSaveAlarms)
        assertFalse(controller.addAlarm(createAlarm()))
        assertTrue(controller.getAllAlarms().isEmpty())
        assertEquals(0, storage.saveCount)
    }

    @Test
    fun blockedStorageRejectsAlarmEditAndPreservesOriginalState() {

        val alarm = createAlarm(isActive = false, isTriggered = true)
        assertTrue(controller.addAlarm(alarm))
        storage.isWritable = false

        assertFalse(
            controller.updateAlarm(
                alarm.id,
                "CRASH900",
                200.0,
                AlarmType.TP
            )
        )

        assertEquals(listOf(alarm), controller.getAllAlarms())
        assertEquals(listOf(alarm), storage.loadAlarms())
        assertEquals(1, storage.saveCount)
    }

    @Test
    fun blockedStorageRejectsDeletionAndPreservesAlarm() {

        val alarm = createAlarm()
        assertTrue(controller.addAlarm(alarm))
        storage.isWritable = false

        assertFalse(controller.removeAlarm(alarm.id))
        assertEquals(listOf(alarm), controller.getAllAlarms())
        assertEquals(listOf(alarm), storage.loadAlarms())
        assertEquals(1, storage.saveCount)
    }

    @Test
    fun blockedStorageRejectsActivationAndDeactivation() {

        val active = createAlarm()
        val inactive = createAlarm(isActive = false, isTriggered = true)
        assertTrue(controller.addAlarm(active))
        assertTrue(controller.addAlarm(inactive))
        storage.isWritable = false

        assertFalse(controller.setAlarmActive(active.id, false))
        assertFalse(controller.setAlarmActive(inactive.id, true))
        assertEquals(listOf(inactive, active), controller.getAllAlarms())
        assertEquals(listOf(inactive, active), storage.loadAlarms())
        assertEquals(2, storage.saveCount)
    }

    @Test
    fun blockedStorageDoesNotPreventTriggerOrAutomaticTpInMemory() {

        val entry = createAlarm(targetPrice = 100.0)
        val blockedStorage = FakeAlarmStorage(listOf(entry)).apply {
            isWritable = false
        }
        val blockedController = PriceAlarmController(
            storage = blockedStorage,
            onAlarmTriggered = { alarm, price ->
                triggeredAlarms.add(alarm to price)
            }
        )

        blockedController.processPrice(entry.symbol, 99.0)

        val alarms = blockedController.getAllAlarms()
        assertEquals(2, alarms.size)
        val tp = alarms.first()
        assertEquals(AlarmType.TP, tp.alarmType)
        assertEquals(110.0, tp.targetPrice, 0.0)
        assertTrue(tp.isActive)
        assertFalse(tp.isTriggered)
        assertTrue(alarms.last().isTriggered)
        assertFalse(alarms.last().isActive)
        assertEquals(1, triggeredAlarms.size)
        assertEquals(entry.id, triggeredAlarms.first().first.id)

        // The original stored list is unchanged; the generated TP is in memory only.
        assertEquals(listOf(entry), blockedStorage.loadAlarms())
        assertEquals(0, blockedStorage.saveCount)

        // Repeated quotation must not generate another TP.
        blockedController.processPrice(entry.symbol, 98.0)
        assertEquals(2, blockedController.getAllAlarms().size)
        assertEquals(1, triggeredAlarms.size)

        // The generated TP must also remain evaluable while the store is blocked.
        blockedController.processPrice(entry.symbol, 110.0)
        assertEquals(tp.id, triggeredAlarms.last().first.id)
        assertEquals(2, triggeredAlarms.size)
        assertEquals(2, blockedController.getAllAlarms().size)
        assertEquals(0, blockedStorage.saveCount)
    }
}
