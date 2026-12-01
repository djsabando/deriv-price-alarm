
package com.derivpricealarm.app.settings

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.derivpricealarm.app.AlarmType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.io.IOException

class SettingsRepository(
    private val dataStore: DataStore<Preferences>
) {

    constructor(context: Context) : this(
        context.applicationContext.settingsDataStore
    )

    private object Keys {

        val DARK_MODE =
            booleanPreferencesKey("dark_mode")

        val IN_ALARM_SOUND =
            stringPreferencesKey("in_alarm_sound")

        val TP_ALARM_SOUND =
            stringPreferencesKey("tp_alarm_sound")

        val CONNECTION_WARNING =
            booleanPreferencesKey("connection_warning")
    }

    private val defaults = AppSettings()

    // OBSERVE SETTINGS

    val settings: Flow<AppSettings> =
        dataStore.data

            .catch { exception ->

                if (exception is IOException) {

                    Log.e(
                        "APP_SETTINGS",
                        "Error reading preferences",
                        exception
                    )

                    emit(emptyPreferences())

                } else {

                    throw exception
                }
            }

            .map { preferences ->

                AppSettings(

                    darkModeEnabled =
                        preferences[Keys.DARK_MODE]
                            ?: defaults.darkModeEnabled,

                    inAlarmSound = decodeSound(
                        preferences[Keys.IN_ALARM_SOUND],
                        defaults.inAlarmSound
                    ),

                    tpAlarmSound = decodeSound(
                        preferences[Keys.TP_ALARM_SOUND],
                        defaults.tpAlarmSound
                    ),

                    connectionWarningEnabled =
                        preferences[Keys.CONNECTION_WARNING]
                            ?: defaults.connectionWarningEnabled
                )
            }

            .distinctUntilChanged()

    // APPEARANCE

    suspend fun setDarkModeEnabled(
        enabled: Boolean
    ) {

        dataStore.edit { preferences ->

            preferences[Keys.DARK_MODE] = enabled
        }
    }

    // ALARM SOUNDS

    suspend fun setAlarmSound(
        alarmType: AlarmType,
        sound: AlarmSoundPreference
    ) {

        val key = when (alarmType) {

            AlarmType.IN -> Keys.IN_ALARM_SOUND

            AlarmType.TP -> Keys.TP_ALARM_SOUND
        }

        dataStore.edit { preferences ->

            preferences[key] = encodeSound(sound)
        }
    }

    // CONNECTION WARNING

    suspend fun setConnectionWarningEnabled(
        enabled: Boolean
    ) {

        dataStore.edit { preferences ->

            preferences[Keys.CONNECTION_WARNING] =
                enabled
        }
    }

    // RESET SETTINGS

    suspend fun resetSettings() {

        dataStore.edit { preferences ->

            preferences.clear()
        }
    }

    // SOUND SERIALIZATION

    private fun encodeSound(
        sound: AlarmSoundPreference
    ): String {

        return when (sound) {

            AlarmSoundPreference.Bundled ->
                "system_default"

            AlarmSoundPreference.SystemDefault ->
                "system_default"

            is AlarmSoundPreference.Custom -> {

                require(sound.uri.isNotBlank()) {
                    "Sound URI cannot be empty"
                }

                "custom:${sound.uri}"
            }
        }
    }

    private fun decodeSound(
        value: String?,
        fallback: AlarmSoundPreference
    ): AlarmSoundPreference {

        return when {

            value == "bundled" ->
                AlarmSoundPreference.SystemDefault

            value == "system_default" ->
                AlarmSoundPreference.SystemDefault

            value?.startsWith("custom:") == true -> {

                val uri = value.removePrefix("custom:")

                if (uri.isNotBlank()) {

                    AlarmSoundPreference.Custom(uri)

                } else {

                    fallback
                }
            }

            else -> fallback
        }
    }
}
