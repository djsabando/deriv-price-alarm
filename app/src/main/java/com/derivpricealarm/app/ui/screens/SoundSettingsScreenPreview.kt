
package com.derivpricealarm.app.ui.screens

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import com.derivpricealarm.app.AlarmType
import com.derivpricealarm.app.settings.AlarmSoundPreference
import com.derivpricealarm.app.ui.theme.DerivPriceAlarmTheme

@Composable
private fun SoundSettingsPreviewContent(
    alarmType: AlarmType,
    initialPreference: AlarmSoundPreference,
    darkTheme: Boolean = true
) {
    var preference by remember {
        mutableStateOf(initialPreference)
    }

    var savedMessage by remember {
        mutableStateOf<String?>(null)
    }

    var pickerCallback by remember {
        mutableStateOf<((String?) -> Unit)?>(null)
    }

    DerivPriceAlarmTheme(
        darkTheme = darkTheme
    ) {
        SoundSettingsScreen(
            alarmType = alarmType,
            currentPreference = preference,
            customSoundName = "Alarma personalizada",

            onSelectCustomSound = { _, callback ->
                pickerCallback = callback
            },

            onSave = { selectedPreference ->

                preference = selectedPreference

                val soundName = when (selectedPreference) {
                    AlarmSoundPreference.Bundled ->
                        "Sonido de la aplicación"

                    AlarmSoundPreference.SystemDefault ->
                        "Alarma del sistema"

                    is AlarmSoundPreference.Custom ->
                        "Sonido personalizado"
                }

                savedMessage =
                    "Alarma ${alarmType.name}\n" +
                            "Sonido: $soundName"
            }
        )

        // SIMULATED SOUND PICKER

        pickerCallback?.let { callback ->
            AlertDialog(
                onDismissRequest = {
                    callback(null)
                    pickerCallback = null
                },
                title = {
                    Text("Seleccionar sonido")
                },
                text = {
                    Text(
                        "Simulación del selector de sonidos " +
                                "de Android."
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            callback(
                                "content://preview/alarm/1"
                            )
                            pickerCallback = null
                        }
                    ) {
                        Text("Seleccionar")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            callback(null)
                            pickerCallback = null
                        }
                    ) {
                        Text("Cancelar")
                    }
                }
            )
        }

        // SIMULATED SAVE CONFIRMATION

        savedMessage?.let { message ->
            AlertDialog(
                onDismissRequest = {
                    savedMessage = null
                },
                title = {
                    Text("Guardado simulado")
                },
                text = {
                    Text(message)
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            savedMessage = null
                        }
                    ) {
                        Text("Aceptar")
                    }
                }
            )
        }
    }
}

// IN - DARK

@Preview(
    name = "Sound IN - Dark",
    showBackground = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun SoundInDarkPreview() {
    SoundSettingsPreviewContent(
        alarmType = AlarmType.IN,
        initialPreference =
            AlarmSoundPreference.Bundled
    )
}

// TP - DARK

@Preview(
    name = "Sound TP - Dark",
    showBackground = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun SoundTpDarkPreview() {
    SoundSettingsPreviewContent(
        alarmType = AlarmType.TP,
        initialPreference =
            AlarmSoundPreference.SystemDefault
    )
}

// IN - LIGHT

@Preview(
    name = "Sound IN - Light",
    showBackground = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun SoundInLightPreview() {
    SoundSettingsPreviewContent(
        alarmType = AlarmType.IN,
        initialPreference =
            AlarmSoundPreference.Bundled,
        darkTheme = false
    )
}

// CUSTOM SOUND

@Preview(
    name = "Sound - Custom Selected",
    showBackground = true,
    widthDp = 393,
    heightDp = 852
)
@Composable
private fun CustomSoundPreview() {
    SoundSettingsPreviewContent(
        alarmType = AlarmType.TP,
        initialPreference =
            AlarmSoundPreference.Custom(
                uri = "content://preview/alarm/1"
            )
    )
}
