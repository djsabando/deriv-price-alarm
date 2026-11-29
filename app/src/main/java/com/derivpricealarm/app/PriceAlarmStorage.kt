
package com.derivpricealarm.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class PriceAlarmStorage(context: Context) {

    private val preferences =
        context.applicationContext.getSharedPreferences(
            "price_alarm_storage",
            Context.MODE_PRIVATE
        )

    companion object {

        private const val KEY_ALARMS = "alarms"
    }

    fun saveAlarms(alarms: List<PriceAlarm>) {

        val jsonArray = JSONArray()

        alarms.forEach { alarm ->

            val jsonObject = JSONObject().apply {

                put("id", alarm.id)

                put("symbol", alarm.symbol)

                put("targetPrice", alarm.targetPrice)

                put("isAscending", alarm.isAscending)

                put("isActive", alarm.isActive)

                put("isTriggered", alarm.isTriggered)
            }

            jsonArray.put(jsonObject)
        }

        preferences.edit()
            .putString(KEY_ALARMS, jsonArray.toString())
            .apply()
    }

    fun loadAlarms(): List<PriceAlarm> {

        val jsonString = preferences.getString(
            KEY_ALARMS,
            null
        ) ?: return emptyList()

        return try {

            val jsonArray = JSONArray(jsonString)

            val alarms = mutableListOf<PriceAlarm>()

            for (i in 0 until jsonArray.length()) {

                val jsonObject =
                    jsonArray.getJSONObject(i)

                val alarm = PriceAlarm(

                    id = jsonObject.getString("id"),

                    symbol = jsonObject.getString("symbol"),

                    targetPrice =
                        jsonObject.getDouble("targetPrice"),

                    isAscending =
                        jsonObject.getBoolean("isAscending"),

                    isActive =
                        jsonObject.getBoolean("isActive"),

                    isTriggered =
                        jsonObject.getBoolean("isTriggered")
                )

                alarms.add(alarm)
            }

            alarms

        } catch (e: Exception) {

            android.util.Log.e(
                "PRICE_STORAGE",
                "Error al recuperar las alarmas",
                e
            )

            emptyList()
        }
    }
}
