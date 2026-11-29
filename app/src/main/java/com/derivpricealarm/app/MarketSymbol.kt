
package com.derivpricealarm.app

enum class MarketSymbol(
    val symbol: String,
    val displayName: String
) {

    BOOM_1000("BOOM1000", "Boom 1000"),

    BOOM_900("BOOM900", "Boom 900"),

    CRASH_900("CRASH900", "Crash 900"),

    CRASH_600("CRASH600", "Crash 600");

    fun isAscending(alarmType: AlarmType): Boolean {

        return when (this) {

            BOOM_1000, BOOM_900 ->
                alarmType == AlarmType.TP

            CRASH_900, CRASH_600 ->
                alarmType == AlarmType.IN
        }
    }

    fun getAlarmType(isAscending: Boolean): AlarmType {

        return if (isAscending == isAscending(AlarmType.IN)) {

            AlarmType.IN

        } else {

            AlarmType.TP
        }
    }

    companion object {

        fun fromSymbol(symbol: String): MarketSymbol? {

            return entries.find {
                it.symbol == symbol
            }
        }
    }
}
