
package com.derivpricealarm.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.derivpricealarm.app.AlarmType
import com.derivpricealarm.app.settings.AlarmSoundPreference
import com.derivpricealarm.app.ui.components.*
import com.derivpricealarm.app.ui.theme.AppDimensions
import com.derivpricealarm.app.ui.theme.DerivTheme

@Composable
fun SoundSettingsScreen(
    alarmType: AlarmType,
    currentPreference: AlarmSoundPreference,
    onSave: (AlarmSoundPreference) -> Unit,
    modifier: Modifier = Modifier,
    customSoundName: String? = null,
    onSelectCustomSound: (
        String?,
        (String?) -> Unit
    ) -> Unit
) {
    // INITIAL SELECTION

    val initialOption = when (currentPreference) {
        AlarmSoundPreference.Bundled -> "bundled"
        AlarmSoundPreference.SystemDefault -> "system"
        is AlarmSoundPreference.Custom -> "custom"
    }

    var selectedOption by rememberSaveable(
        alarmType.name,
        currentPreference
    ) {
        mutableStateOf(initialOption)
    }

    var customUri by rememberSaveable(
        alarmType.name,
        currentPreference
    ) {
        mutableStateOf(
            (currentPreference as?
                    AlarmSoundPreference.Custom)?.uri
        )
    }

    // VISUAL CONFIGURATION

    val accentColor = if (alarmType == AlarmType.IN) {
        DerivTheme.colors.inContent
    } else {
        DerivTheme.colors.tpContent
    }

    val isValidSelection =
        selectedOption != "custom" ||
                !customUri.isNullOrBlank()

    val displayedCustomName = if (
        customUri ==
        (currentPreference as?
                AlarmSoundPreference.Custom)?.uri
    ) {
        customSoundName ?: "Sonido seleccionado"
    } else {
        "Sonido seleccionado"
    }

    // SCREEN

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                MaterialTheme.colorScheme.background
            )
    ) {
        Column(
            modifier = Modifier
                .weight(1f, fill = false)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(AppDimensions.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(
                AppDimensions.SpaceLarge
            )
        ) {

            // HEADER

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Sonido ${alarmType.name}",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(
                    modifier = Modifier.weight(1f)
                )

                Icon(
                    imageVector =
                        Icons.Default.NotificationsActive,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(
                        AppDimensions.IconLarge
                    )
                )
            }

            // ALARM TYPE INFORMATION

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier.padding(
                        AppDimensions.SpaceMedium
                    ),
                    verticalArrangement = Arrangement.spacedBy(
                        AppDimensions.SpaceSmall
                    )
                ) {
                    Row(
                        verticalAlignment =
                            Alignment.CenterVertically,
                        horizontalArrangement =
                            Arrangement.spacedBy(
                                AppDimensions.SpaceSmall
                            )
                    ) {
                        AlarmTypeBadge(
                            alarmType = alarmType
                        )

                        Text(
                            text = alarmType.displayName,
                            style =
                                MaterialTheme.typography.titleMedium
                        )
                    }

                    Text(
                        text = "Selecciona el sonido que se " +
                                "reproducirá cuando se dispare " +
                                "una alarma ${alarmType.name}.",
                        style =
                            MaterialTheme.typography.bodySmall,
                        color =
                            DerivTheme.colors.secondaryText
                    )
                }
            }

            // SOUND OPTIONS

            SettingsSection(
                title = "Sonidos disponibles"
            ) {
                Column(
                    modifier = Modifier.selectableGroup()
                ) {
                    SoundOptionItem(
                        title = "Sonido de la aplicación",
                        description =
                            "Sonido incluido en Deriv Price Alarm",
                        selected = selectedOption == "bundled",
                        onClick = {
                            selectedOption = "bundled"
                        }
                    )

                    SettingsDivider()

                    SoundOptionItem(
                        title = "Alarma del sistema",
                        description =
                            "Sonido predeterminado de Android",
                        selected = selectedOption == "system",
                        onClick = {
                            selectedOption = "system"
                        }
                    )

                    SettingsDivider()

                    SoundOptionItem(
                        title = "Sonido personalizado",
                        description =
                            "Seleccionar un sonido del dispositivo",
                        selected = selectedOption == "custom",
                        onClick = {
                            selectedOption = "custom"
                        }
                    )
                }

                if (selectedOption == "custom") {
                    SettingsDivider()

                    SettingsItem(
                        title = "Seleccionar sonido",
                        subtitle = if (
                            customUri.isNullOrBlank()
                        ) {
                            "Explorar sonidos del dispositivo"
                        } else {
                            displayedCustomName
                        },
                        icon = Icons.Default.MusicNote,
                        onClick = {
                            onSelectCustomSound(customUri) { uri ->
                                if (!uri.isNullOrBlank()) {
                                    customUri = uri
                                }
                            }
                        }
                    )
                }
            }

            // SYSTEM VOLUME INFORMATION

            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(
                    AppDimensions.SpaceSmall
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = DerivTheme.colors.secondaryText,
                    modifier = Modifier.size(
                        AppDimensions.IconMedium
                    )
                )

                Text(
                    text = "El sonido utilizará el volumen " +
                            "de alarmas configurado en el dispositivo.",
                    style = MaterialTheme.typography.bodySmall,
                    color = DerivTheme.colors.secondaryText
                )
            }
        }

        // SAVE BUTTON

        PrimaryButton(
            text = "Guardar sonido",
            enabled = isValidSelection,
            onClick = {
                val preference = when (selectedOption) {
                    "bundled" ->
                        AlarmSoundPreference.Bundled

                    "system" ->
                        AlarmSoundPreference.SystemDefault

                    "custom" -> {
                        customUri
                            ?.takeIf { it.isNotBlank() }
                            ?.let {
                                AlarmSoundPreference.Custom(it)
                            }
                    }

                    else -> null
                }

                preference?.let {
                    onSave(it)
                }
            },
            modifier = Modifier.padding(
                horizontal = AppDimensions.ScreenPadding,
                vertical = AppDimensions.SpaceMedium
            )
        )
    }
}
