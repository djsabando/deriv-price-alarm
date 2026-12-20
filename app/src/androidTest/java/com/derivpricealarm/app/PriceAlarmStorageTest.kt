
package com.derivpricealarm.app

import android.content.Context
import android.content.SharedPreferences
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.json.JSONArray
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class PriceAlarmStorageTest {

    private lateinit var context: Context

    private lateinit var preferences: SharedPreferences

    private lateinit var preferencesName: String

    private lateinit var storage: PriceAlarmStorage

    @Before
    fun setUp() {

        context = InstrumentationRegistry
            .getInstrumentation()
            .targetContext

        preferencesName =
            "price_alarm_test_${UUID.randomUUID()}"

        preferences = context.getSharedPreferences(
            preferencesName,
            Context.MODE_PRIVATE
        )

        storage = PriceAlarmStorage(
            context,
            preferencesName
        )
    }

    @After
    fun tearDown() {

        context.deleteSharedPreferences(
            preferencesName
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

    private fun createLegacyAlarm(
        symbol: String,
        isAscending: Boolean,
        targetPrice: Double = 100.0,
        id: String = UUID.randomUUID().toString(),
        isActive: Boolean = true,
        isTriggered: Boolean = false
    ): JSONObject {

        return JSONObject().apply {

            put("id", id)

            put("symbol", symbol)

            put("targetPrice", targetPrice)

            put("isAscending", isAscending)

            put("isActive", isActive)

            put("isTriggered", isTriggered)
        }
    }

    private fun writeRawData(json: String) {

        assertTrue(
            preferences.edit()
                .putString("alarms", json)
                .commit()
        )
    }

    private fun readRawData(): String {

        return requireNotNull(
            preferences.getString("alarms", null)
        )
    }

    // PERSISTENCE

    @Test
    fun emptyStorageReturnsEmptyList() {

        assertTrue(
            storage.loadAlarms().isEmpty()
        )
    }

    @Test
    fun savesAndLoadsSingleAlarm() {

        val alarm = createAlarm()

        storage.saveAlarms(listOf(alarm))

        assertEquals(
            listOf(alarm),
            storage.loadAlarms()
        )
    }

    @Test
    fun savesAndLoadsMultipleAlarms() {

        val alarms = listOf(

            createAlarm(
                symbol = "BOOM1000",
                alarmType = AlarmType.IN
            ),

            createAlarm(
                symbol = "BOOM900",
                alarmType = AlarmType.TP
            ),

            createAlarm(
                symbol = "CRASH900",
                alarmType = AlarmType.IN
            ),

            createAlarm(
                symbol = "CRASH600",
                alarmType = AlarmType.TP
            )
        )

        storage.saveAlarms(alarms)

        assertEquals(
            alarms,
            storage.loadAlarms()
        )
    }

    @Test
    fun preservesAlarmStates() {

        val alarms = listOf(

            createAlarm(),

            createAlarm(
                isActive = false
            ),

            createAlarm(
                isActive = false,
                isTriggered = true
            )
        )

        storage.saveAlarms(alarms)

        assertEquals(
            alarms,
            storage.loadAlarms()
        )
    }

    @Test
    fun dataSurvivesStorageRecreation() {

        val alarm = createAlarm()

        storage.saveAlarms(listOf(alarm))

        val recreatedStorage = PriceAlarmStorage(
            context,
            preferencesName
        )

        assertEquals(
            listOf(alarm),
            recreatedStorage.loadAlarms()
        )
    }

    @Test
    fun savingEmptyListRemovesStoredAlarms() {

        storage.saveAlarms(
            listOf(createAlarm())
        )

        storage.saveAlarms(emptyList())

        assertTrue(
            storage.loadAlarms().isEmpty()
        )
    }

    @Test
    fun newFormatStoresAlarmType() {

        val alarm = createAlarm(
            alarmType = AlarmType.TP
        )

        storage.saveAlarms(listOf(alarm))

        val record = JSONArray(
            readRawData()
        ).getJSONObject(0)

        assertEquals(
            "TP",
            record.getString("alarmType")
        )

        assertFalse(
            record.has("isAscending")
        )
    }

    @Test
    fun preservesTargetPricePrecision() {

        val alarm = createAlarm(
            targetPrice = 12500.123456
        )

        storage.saveAlarms(listOf(alarm))

        assertEquals(
            alarm.targetPrice,
            storage.loadAlarms()
                .single()
                .targetPrice,
            0.0
        )
    }

    // LEGACY MIGRATION

    @Test
    fun migratesAllEightLegacyCombinations() {

        val legacyData = JSONArray()

        val expectedTypes = mapOf(

            ("BOOM1000" to false) to AlarmType.IN,
            ("BOOM1000" to true) to AlarmType.TP,

            ("BOOM900" to false) to AlarmType.IN,
            ("BOOM900" to true) to AlarmType.TP,

            ("CRASH900" to true) to AlarmType.IN,
            ("CRASH900" to false) to AlarmType.TP,

            ("CRASH600" to true) to AlarmType.IN,
            ("CRASH600" to false) to AlarmType.TP
        )

        expectedTypes.forEach { (key, _) ->

            legacyData.put(
                createLegacyAlarm(
                    symbol = key.first,
                    isAscending = key.second
                )
            )
        }

        writeRawData(legacyData.toString())

        val migratedAlarms = storage.loadAlarms()

        assertEquals(8, migratedAlarms.size)

        migratedAlarms.forEach { alarm ->

            assertEquals(

                expectedTypes[
                    alarm.symbol to alarm.isAscending
                ],

                alarm.alarmType
            )

            val original = (0 until legacyData.length())
                .map { legacyData.getJSONObject(it) }
                .single {
                    it.getString("id") == alarm.id
                }

            assertEquals(
                original.getBoolean("isAscending"),
                alarm.isAscending
            )
        }
    }

    @Test
    fun migrationPreservesOriginalAlarmData() {

        val legacyAlarm = createLegacyAlarm(

            symbol = "CRASH900",

            isAscending = false,

            targetPrice = 12500.123,

            id = "legacy-alarm-001",

            isActive = false,

            isTriggered = true
        )

        writeRawData(
            JSONArray()
                .put(legacyAlarm)
                .toString()
        )

        val alarm =
            storage.loadAlarms().single()

        assertEquals(
            "legacy-alarm-001",
            alarm.id
        )

        assertEquals(
            "CRASH900",
            alarm.symbol
        )

        assertEquals(
            12500.123,
            alarm.targetPrice,
            0.0
        )

        assertEquals(
            AlarmType.TP,
            alarm.alarmType
        )

        assertFalse(alarm.isAscending)

        assertFalse(alarm.isActive)

        assertTrue(alarm.isTriggered)
    }

    @Test
    fun migrationCreatesOriginalBackup() {

        val originalJson = JSONArray()
            .put(
                createLegacyAlarm(
                    symbol = "BOOM1000",
                    isAscending = false
                )
            )
            .toString()

        writeRawData(originalJson)

        storage.loadAlarms()

        assertEquals(
            originalJson,
            preferences.getString(
                "alarms_backup",
                null
            )
        )
    }

    @Test
    fun migrationRewritesDataInNewFormat() {

        val originalJson = JSONArray()
            .put(
                createLegacyAlarm(
                    symbol = "BOOM1000",
                    isAscending = false
                )
            )
            .toString()

        writeRawData(originalJson)

        storage.loadAlarms()

        val migratedRecord = JSONArray(
            readRawData()
        ).getJSONObject(0)

        assertEquals(
            "IN",
            migratedRecord.getString("alarmType")
        )

        assertFalse(
            migratedRecord.has("isAscending")
        )
    }

    @Test
    fun repeatedLoadingDoesNotChangeMigrationResult() {

        val originalJson = JSONArray()
            .put(
                createLegacyAlarm(
                    symbol = "BOOM900",
                    isAscending = true
                )
            )
            .toString()

        writeRawData(originalJson)

        val firstLoad = storage.loadAlarms()

        val migratedJson = readRawData()

        val secondLoad = storage.loadAlarms()

        assertEquals(firstLoad, secondLoad)

        assertEquals(
            migratedJson,
            readRawData()
        )

        assertEquals(
            originalJson,
            preferences.getString(
                "alarms_backup",
                null
            )
        )
    }

    // INVALID DATA RECOVERY

    @Test
    fun recoversValidRecordsWhenOneIsInvalid() {

        val validAlarm = createLegacyAlarm(
            symbol = "BOOM1000",
            isAscending = false
        )

        val invalidAlarm = createLegacyAlarm(
            symbol = "UNKNOWN",
            isAscending = true
        )

        val originalJson = JSONArray()
            .put(validAlarm)
            .put(invalidAlarm)
            .toString()

        writeRawData(originalJson)

        val recovered = storage.loadAlarms()

        assertEquals(1, recovered.size)

        assertEquals(
            validAlarm.getString("id"),
            recovered.single().id
        )

        assertEquals(
            originalJson,
            preferences.getString(
                "alarms_backup",
                null
            )
        )

        assertEquals(
            1,
            JSONArray(readRawData()).length()
        )
    }

    @Test
    fun duplicateIdsAreRecoveredWithoutDuplication() {

        val legacyAlarm = createLegacyAlarm(
            symbol = "BOOM1000",
            isAscending = false
        )

        val originalJson = JSONArray()
            .put(legacyAlarm)
            .put(legacyAlarm)
            .toString()

        writeRawData(originalJson)

        val recovered = storage.loadAlarms()

        assertEquals(1, recovered.size)

        assertEquals(
            legacyAlarm.getString("id"),
            recovered.single().id
        )

        assertEquals(
            originalJson,
            preferences.getString(
                "alarms_backup",
                null
            )
        )
    }

    @Test
    fun corruptedJsonIsNotOverwritten() {

        val corruptedJson =
            "INVALID_JSON_CONTENT"

        writeRawData(corruptedJson)

        assertTrue(
            storage.loadAlarms().isEmpty()
        )

        storage.saveAlarms(
            listOf(createAlarm())
        )

        assertEquals(
            corruptedJson,
            readRawData()
        )

        assertEquals(
            corruptedJson,
            preferences.getString(
                "alarms_backup",
                null
            )
        )
    }

    @Test
    fun existingBackupIsPreserved() {

        val originalBackup =
            "ORIGINAL_BACKUP_CONTENT"

        assertTrue(
            preferences.edit()
                .putString(
                    "alarms_backup",
                    originalBackup
                )
                .commit()
        )

        val legacyJson = JSONArray()
            .put(
                createLegacyAlarm(
                    symbol = "CRASH600",
                    isAscending = true
                )
            )
            .toString()

        writeRawData(legacyJson)

        storage.loadAlarms()

        assertEquals(
            originalBackup,
            preferences.getString(
                "alarms_backup",
                null
            )
        )
    }

    @Test
    fun corruptedStorageRejectsControllerChangesAndPreservesOriginalData() {

        val corruptedJson = "INVALID_JSON_CONTENT"
        writeRawData(corruptedJson)

        val controller = PriceAlarmController(
            storage = storage,
            onAlarmTriggered = { _, _ -> }
        )

        assertFalse(storage.isWritable)
        assertFalse(controller.canSaveAlarms)
        assertFalse(controller.addAlarm(createAlarm()))
        assertTrue(controller.getAllAlarms().isEmpty())
        assertEquals(corruptedJson, readRawData())
        assertEquals(
            corruptedJson,
            preferences.getString("alarms_backup", null)
        )
    }
}
