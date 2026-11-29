
package com.derivpricealarm.app

enum class MarketSymbol(
    val symbol: String,
    val displayName: String
) {

    BOOM_1000("BOOM1000", "Boom 1000"),

    BOOM_900("BOOM900", "Boom 900"),

    CRASH_900("CRASH900", "Crash 900"),

    CRASH_600("CRASH600", "Crash 600");

    companion object {

        fun fromSymbol(symbol: String): MarketSymbol? {
            return entries.find {
                it.symbol == symbol
            }
        }
    }
}
