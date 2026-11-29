
package com.derivpricealarm.app

import org.junit.Assert.*
import org.junit.Test

class PriceAlarmTest {

    @Test
    fun descendingAlarmTriggersBelowTarget() {

        val alarm = PriceAlarm(
            symbol = "BOOM1000",
            targetPrice = 100.0,
            alarmType = AlarmType.IN
        )

        assertTrue(alarm.shouldTrigger(99.0))
    }

    @Test
    fun descendingAlarmTriggersAtTarget() {

        val alarm = PriceAlarm(
            symbol = "BOOM1000",
            targetPrice = 100.0,
            alarmType = AlarmType.IN
        )

        assertTrue(alarm.shouldTrigger(100.0))
    }

    @Test
    fun descendingAlarmDoesNotTriggerAboveTarget() {

        val alarm = PriceAlarm(
            symbol = "BOOM1000",
            targetPrice = 100.0,
            alarmType = AlarmType.IN
        )

        assertFalse(alarm.shouldTrigger(101.0))
    }

    @Test
    fun ascendingAlarmTriggersAboveTarget() {

        val alarm = PriceAlarm(
            symbol = "CRASH900",
            targetPrice = 100.0,
            alarmType = AlarmType.IN
        )

        assertTrue(alarm.shouldTrigger(101.0))
    }

    @Test
    fun ascendingAlarmTriggersAtTarget() {

        val alarm = PriceAlarm(
            symbol = "CRASH900",
            targetPrice = 100.0,
            alarmType = AlarmType.IN
        )

        assertTrue(alarm.shouldTrigger(100.0))
    }

    @Test
    fun ascendingAlarmDoesNotTriggerBelowTarget() {

        val alarm = PriceAlarm(
            symbol = "CRASH900",
            targetPrice = 100.0,
            alarmType = AlarmType.IN
        )

        assertFalse(alarm.shouldTrigger(99.0))
    }

    @Test
    fun inactiveAlarmDoesNotTrigger() {

        val alarm = PriceAlarm(
            symbol = "BOOM1000",
            targetPrice = 100.0,
            alarmType = AlarmType.IN,
            isActive = false
        )

        assertFalse(alarm.shouldTrigger(99.0))
    }

    @Test
    fun previouslyTriggeredAlarmDoesNotTrigger() {

        val alarm = PriceAlarm(
            symbol = "BOOM1000",
            targetPrice = 100.0,
            alarmType = AlarmType.IN,
            isTriggered = true
        )

        assertFalse(alarm.shouldTrigger(99.0))
    }

    @Test
    fun invalidReceivedPricesDoNotTrigger() {

        val alarm = PriceAlarm(
            symbol = "BOOM1000",
            targetPrice = 100.0,
            alarmType = AlarmType.IN
        )

        val invalidPrices = listOf(
            0.0,
            -1.0,
            Double.NaN,
            Double.POSITIVE_INFINITY,
            Double.NEGATIVE_INFINITY
        )

        invalidPrices.forEach { price ->

            assertFalse(alarm.shouldTrigger(price))
        }
    }

    @Test(expected = IllegalArgumentException::class)
    fun zeroTargetPriceIsRejected() {

        PriceAlarm(
            symbol = "BOOM1000",
            targetPrice = 0.0,
            alarmType = AlarmType.IN
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun negativeTargetPriceIsRejected() {

        PriceAlarm(
            symbol = "BOOM1000",
            targetPrice = -100.0,
            alarmType = AlarmType.IN
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun nanTargetPriceIsRejected() {

        PriceAlarm(
            symbol = "BOOM1000",
            targetPrice = Double.NaN,
            alarmType = AlarmType.IN
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun infiniteTargetPriceIsRejected() {

        PriceAlarm(
            symbol = "BOOM1000",
            targetPrice = Double.POSITIVE_INFINITY,
            alarmType = AlarmType.IN
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun unsupportedSymbolIsRejected() {

        PriceAlarm(
            symbol = "UNKNOWN",
            targetPrice = 100.0,
            alarmType = AlarmType.IN
        )
    }

    @Test
    fun changingAlarmTypeRecalculatesDirection() {

        val originalAlarm = PriceAlarm(
            symbol = "BOOM1000",
            targetPrice = 100.0,
            alarmType = AlarmType.IN
        )

        val updatedAlarm = originalAlarm.copy(
            alarmType = AlarmType.TP
        )

        assertFalse(originalAlarm.isAscending)

        assertTrue(updatedAlarm.isAscending)

        assertEquals(
            originalAlarm.id,
            updatedAlarm.id
        )
    }

    @Test
    fun changingInstrumentRecalculatesDirection() {

        val originalAlarm = PriceAlarm(
            symbol = "BOOM1000",
            targetPrice = 100.0,
            alarmType = AlarmType.IN
        )

        val updatedAlarm = originalAlarm.copy(
            symbol = "CRASH900"
        )

        assertFalse(originalAlarm.isAscending)

        assertTrue(updatedAlarm.isAscending)

        assertEquals(
            originalAlarm.id,
            updatedAlarm.id
        )
    }
}
