
package com.derivpricealarm.app

import org.junit.Assert.*
import org.junit.Test

class MarketSymbolTest {

    @Test
    fun boom1000DirectionIsCorrect() {

        assertFalse(
            MarketSymbol.BOOM_1000.isAscending(AlarmType.IN)
        )

        assertTrue(
            MarketSymbol.BOOM_1000.isAscending(AlarmType.TP)
        )
    }

    @Test
    fun boom900DirectionIsCorrect() {

        assertFalse(
            MarketSymbol.BOOM_900.isAscending(AlarmType.IN)
        )

        assertTrue(
            MarketSymbol.BOOM_900.isAscending(AlarmType.TP)
        )
    }

    @Test
    fun crash900DirectionIsCorrect() {

        assertTrue(
            MarketSymbol.CRASH_900.isAscending(AlarmType.IN)
        )

        assertFalse(
            MarketSymbol.CRASH_900.isAscending(AlarmType.TP)
        )
    }

    @Test
    fun crash600DirectionIsCorrect() {

        assertTrue(
            MarketSymbol.CRASH_600.isAscending(AlarmType.IN)
        )

        assertFalse(
            MarketSymbol.CRASH_600.isAscending(AlarmType.TP)
        )
    }

    @Test
    fun alarmTypeConversionIsCorrect() {

        MarketSymbol.entries.forEach { market ->

            AlarmType.entries.forEach { alarmType ->

                val direction =
                    market.isAscending(alarmType)

                val recoveredType =
                    market.getAlarmType(direction)

                assertEquals(
                    alarmType,
                    recoveredType
                )
            }
        }
    }

    @Test
    fun supportedSymbolsAreRecognized() {

        assertEquals(
            MarketSymbol.BOOM_1000,
            MarketSymbol.fromSymbol("BOOM1000")
        )

        assertEquals(
            MarketSymbol.BOOM_900,
            MarketSymbol.fromSymbol("BOOM900")
        )

        assertEquals(
            MarketSymbol.CRASH_900,
            MarketSymbol.fromSymbol("CRASH900")
        )

        assertEquals(
            MarketSymbol.CRASH_600,
            MarketSymbol.fromSymbol("CRASH600")
        )
    }

    @Test
    fun unknownSymbolReturnsNull() {

        assertNull(
            MarketSymbol.fromSymbol("UNKNOWN")
        )
    }
}
