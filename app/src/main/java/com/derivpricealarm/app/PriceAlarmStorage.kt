
package com.derivpricealarm.app

import android.content.Context
import android.util.Log
import org.json.JSONArray
import org.json.JSONObject


class PriceAlarmStorage(
    context: Context,
    preferencesName: String = "price_alarm_storage"
) : AlarmStorage {

    private val preferences =
        context.applicationContext.getSharedPreferences(
            preferencesName,
            Context.MODE_PRIVATE
        )


    companion object {

        private const val KEY_ALARMS = "alarms"

        private const val KEY_BACKUP = "alarms_backup"

        private const val TAG = "PRICE_STORAGE"
    }

    override var isWritable = true
        private set

    override fun saveAlarms(alarms: List<PriceAlarm>) {

        if (!isWritable) {

            Log.e(TAG, "Storage write blocked")

            return
        }

        val jsonArray = JSONArray()

        alarms.forEach { alarm ->

            val jsonObject = JSONObject().apply {

                put("id", alarm.id)

                put("symbol", alarm.symbol)

                put("targetPrice", alarm.targetPrice)

                put("alarmType", alarm.alarmType.name)

                put("isActive", alarm.isActive)

                put("isTriggered", alarm.isTriggered)
            }

            jsonArray.put(jsonObject)
        }

        preferences.edit()
            .putString(KEY_ALARMS, jsonArray.toString())
            .apply()
    }

    override fun loadAlarms(): List<PriceAlarm> {

        val jsonString = preferences.getString(
            KEY_ALARMS,
            null
        ) ?: return emptyList()

        return try {

            val jsonArray = JSONArray(jsonString)

            val alarms = mutableListOf<PriceAlarm>()

            var migrationRequired = false

            var invalidRecordsFound = false

            for (i in 0 until jsonArray.length()) {

                try {

                    val jsonObject =
                        jsonArray.getJSONObject(i)

                    val symbol =
                        jsonObject.getString("symbol")

                    val market = requireNotNull(
                        MarketSymbol.fromSymbol(symbol)
                    ) {
                        "Unsupported market symbol: $symbol"
                    }

                    val alarmType = if (
                        jsonObject.has("alarmType")
                    ) {

                        AlarmType.valueOf(
                            jsonObject.getString("alarmType")
                        )

                    } else {

                        migrationRequired = true

                        market.getAlarmType(
                            jsonObject.getBoolean("isAscending")
                        )
                    }

                    val alarm = PriceAlarm(

                        id = jsonObject.getString("id"),

                        symbol = symbol,

                        targetPrice =
                            jsonObject.getDouble("targetPrice"),

                        alarmType = alarmType,

                        isActive =
                            jsonObject.getBoolean("isActive"),

                        isTriggered =
                            jsonObject.getBoolean("isTriggered")
                    )

                    require(
                        alarms.none { it.id == alarm.id }
                    ) {
                        "Duplicate alarm ID: ${alarm.id}"
                    }

                    alarms.add(alarm)

                } catch (e: Exception) {

                    invalidRecordsFound = true

                    Log.e(
                        TAG,
                        "Invalid alarm record at index $i",
                        e
                    )
                }
            }

            if (migrationRequired || invalidRecordsFound) {

                if (backupOriginalData(jsonString)) {

                    saveAlarms(alarms)

                    Log.i(
                        TAG,
                        "Alarm migration/recovery completed. " +
                                "Recovered alarms: ${alarms.size}"
                    )

                } else {

                    isWritable = false

                    Log.e(
                        TAG,
                        "Migration cancelled: backup failed"
                    )
                }
            }

            alarms

        } catch (e: Exception) {

            backupOriginalData(jsonString)

            isWritable = false

            Log.e(
                TAG,
                "Error loading alarms. Original data preserved.",
                e
            )

            emptyList()
        }
    }

    private fun backupOriginalData(
        jsonString: String
    ): Boolean {

        return try {

            if (preferences.contains(KEY_BACKUP)) {
                return true
            }

            val saved = preferences.edit()
                .putString(KEY_BACKUP, jsonString)
                .commit()

            if (saved) {

                Log.i(
                    TAG,
                    "Original alarm data backed up"
                )
            }

            saved

        } catch (e: Exception) {

            Log.e(
                TAG,
                "Error creating alarm backup",
                e
            )

            false
        }
    }
}
