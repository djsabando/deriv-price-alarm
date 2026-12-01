
package com.derivpricealarm.app.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.derivpricealarm.app.AlarmType
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class SettingsRepositoryTest {

    private lateinit var scope: CoroutineScope

    private lateinit var testFile: File

    private lateinit var dataStore: DataStore<Preferences>

    private lateinit var repository: SettingsRepository

    @Before
    fun setUp() {

        val context = InstrumentationRegistry
            .getInstrumentation()
            .targetContext

        testFile = File(
            context.cacheDir,
            "settings_test_${UUID.randomUUID()}.preferences_pb"
        )

        initializeRepository()
    }

    private fun initializeRepository() {

        scope = CoroutineScope(
            Dispatchers.IO + SupervisorJob()
        )

        dataStore = PreferenceDataStoreFactory.create(
            scope = scope,
            produceFile = { testFile }
        )

        repository = SettingsRepository(dataStore)
    }

    @After
    fun tearDown() {

        runBlocking {

            scope.coroutineContext[Job]
                ?.cancelAndJoin()
        }

        testFile.delete()
    }

    // DEFAULT SETTINGS

    @Test
    fun defaultSettingsAreCorrect() {

        runBlocking {

            assertEquals(
                AppSettings(),
                repository.settings.first()
            )
        }
    }

    // APPEARANCE

    @Test
    fun darkModeCanBeDisabled() {

        runBlocking {

            repository.setDarkModeEnabled(false)

            assertFalse(
                repository.settings.first()
                    .darkModeEnabled
            )
        }
    }

    @Test
    fun darkModeCanBeEnabledAgain() {

        runBlocking {

            repository.setDarkModeEnabled(false)

            repository.setDarkModeEnabled(true)

            assertTrue(
                repository.settings.first()
                    .darkModeEnabled
            )
        }
    }

    // ALARM SOUNDS

    @Test
    fun inSoundCanBeChanged() {

        runBlocking {

            val sound = AlarmSoundPreference.Custom(
                "content://test/in"
            )

            repository.setAlarmSound(
                AlarmType.IN,
                sound
            )

            assertEquals(
                sound,
                repository.settings.first().inAlarmSound
            )
        }
    }

    @Test
    fun tpSoundCanBeChanged() {

        runBlocking {

            val sound = AlarmSoundPreference.Custom(
                "content://test/tp"
            )

            repository.setAlarmSound(
                AlarmType.TP,
                sound
            )

            assertEquals(
                sound,
                repository.settings.first().tpAlarmSound
            )
        }
    }

    @Test
    fun customSoundUriIsPreserved() {

        runBlocking {

            val sound = AlarmSoundPreference.Custom(
                "content://media/internal/audio/media/123"
            )

            repository.setAlarmSound(
                AlarmType.IN,
                sound
            )

            assertEquals(
                sound,
                repository.settings.first().inAlarmSound
            )
        }
    }

    @Test
    fun inAndTpSoundsAreIndependent() {

        runBlocking {

            val inSound = AlarmSoundPreference.Custom(
                "content://test/in"
            )

            val tpSound = AlarmSoundPreference.Custom(
                "content://test/tp"
            )

            repository.setAlarmSound(
                AlarmType.IN,
                inSound
            )

            repository.setAlarmSound(
                AlarmType.TP,
                tpSound
            )

            val settings = repository.settings.first()

            assertEquals(
                inSound,
                settings.inAlarmSound
            )

            assertEquals(
                tpSound,
                settings.tpAlarmSound
            )
        }
    }

    @Test
    fun emptyCustomUriIsRejected() {

        runBlocking {

            try {

                repository.setAlarmSound(
                    AlarmType.IN,
                    AlarmSoundPreference.Custom("")
                )

                fail("Empty URI should be rejected")

            } catch (exception: IllegalArgumentException) {

                assertEquals(
                    AppSettings(),
                    repository.settings.first()
                )
            }
        }
    }

    // CONNECTION WARNING

    @Test
    fun connectionWarningCanBeDisabled() {

        runBlocking {

            repository.setConnectionWarningEnabled(false)

            assertFalse(
                repository.settings.first()
                    .connectionWarningEnabled
            )
        }
    }

    @Test
    fun connectionWarningCanBeEnabledAgain() {

        runBlocking {

            repository.setConnectionWarningEnabled(false)

            repository.setConnectionWarningEnabled(true)

            assertTrue(
                repository.settings.first()
                    .connectionWarningEnabled
            )
        }
    }

    // DATA INDEPENDENCE

    @Test
    fun changingThemePreservesOtherSettings() {

        runBlocking {

            val original = repository.settings.first()

            repository.setDarkModeEnabled(false)

            assertEquals(
                original.copy(darkModeEnabled = false),
                repository.settings.first()
            )
        }
    }

    @Test
    fun changingWarningPreservesOtherSettings() {

        runBlocking {

            val original = repository.settings.first()

            repository.setConnectionWarningEnabled(false)

            assertEquals(
                original.copy(
                    connectionWarningEnabled = false
                ),
                repository.settings.first()
            )
        }
    }

    // PERSISTENCE

    @Test
    fun settingsSurviveDataStoreRecreation() {

        runBlocking {

            repository.setDarkModeEnabled(false)

            repository.setConnectionWarningEnabled(false)

            repository.setAlarmSound(
                AlarmType.IN,
                AlarmSoundPreference.Custom(
                    "content://test/alarm"
                )
            )

            val expected = repository.settings.first()

            scope.coroutineContext[Job]
                ?.cancelAndJoin()

            initializeRepository()

            assertEquals(
                expected,
                repository.settings.first()
            )
        }
    }

    // REACTIVE SETTINGS

    @Test
    fun flowEmitsUpdatedSettings() {

        runBlocking {

            withTimeout(10_000L) {

                val initialReceived =
                    CompletableDeferred<Unit>()

                val emissions = async(
                    start = CoroutineStart.UNDISPATCHED
                ) {

                    repository.settings
                        .onEach {
                            initialReceived.complete(Unit)
                        }
                        .take(2)
                        .toList()
                }

                initialReceived.await()

                repository.setDarkModeEnabled(false)

                val results = emissions.await()

                assertEquals(2, results.size)

                assertTrue(
                    results[0].darkModeEnabled
                )

                assertFalse(
                    results[1].darkModeEnabled
                )
            }
        }
    }

    @Test
    fun legacyBundledSoundMigratesToSystemDefault() {

        runBlocking {

            dataStore.edit { preferences ->

                preferences[
                    stringPreferencesKey("in_alarm_sound")
                ] = "bundled"

                preferences[
                    stringPreferencesKey("tp_alarm_sound")
                ] = "bundled"
            }

            val settings = repository.settings.first()

            assertEquals(
                AlarmSoundPreference.SystemDefault,
                settings.inAlarmSound
            )

            assertEquals(
                AlarmSoundPreference.SystemDefault,
                settings.tpAlarmSound
            )
        }
    }

    @Test
    fun bundledSoundIsSavedAsSystemDefault() {

        runBlocking {

            repository.setAlarmSound(
                AlarmType.IN,
                AlarmSoundPreference.Bundled
            )

            assertEquals(
                "system_default",
                dataStore.data.first()[
                    stringPreferencesKey("in_alarm_sound")
                ]
            )

            assertEquals(
                AlarmSoundPreference.SystemDefault,
                repository.settings.first().inAlarmSound
            )
        }
    }

    // INVALID VALUES

    @Test
    fun unknownSoundValueUsesDefault() {

        runBlocking {

            dataStore.edit { preferences ->

                preferences[
                    stringPreferencesKey("in_alarm_sound")
                ] = "unknown_sound"
            }

            assertEquals(
                AppSettings().inAlarmSound,
                repository.settings.first().inAlarmSound
            )
        }
    }

    @Test
    fun malformedCustomSoundUsesDefault() {

        runBlocking {

            dataStore.edit { preferences ->

                preferences[
                    stringPreferencesKey("tp_alarm_sound")
                ] = "custom:"
            }

            assertEquals(
                AppSettings().tpAlarmSound,
                repository.settings.first().tpAlarmSound
            )
        }
    }

    // RESET SETTINGS

    @Test
    fun resetRestoresDefaultSettings() {

        runBlocking {

            repository.setDarkModeEnabled(false)

            repository.setConnectionWarningEnabled(false)

            repository.setAlarmSound(
                AlarmType.IN,
                AlarmSoundPreference.Custom("content://test/in")
            )

            repository.setAlarmSound(
                AlarmType.TP,
                AlarmSoundPreference.Custom("content://test/tp")
            )

            repository.resetSettings()

            assertEquals(
                AppSettings(),
                repository.settings.first()
            )
        }
    }
}
