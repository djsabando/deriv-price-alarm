
package com.derivpricealarm.app.ui.screens

import android.media.RingtoneManager
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.derivpricealarm.app.AlarmType
import com.derivpricealarm.app.settings.AlarmSoundPreference
import com.derivpricealarm.app.ui.components.AlarmTypeBadge
import com.derivpricealarm.app.ui.components.PrimaryButton
import com.derivpricealarm.app.ui.components.SettingsDivider
import com.derivpricealarm.app.ui.components.SettingsSection
import com.derivpricealarm.app.ui.components.SoundOptionItem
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
        AlarmSoundPreference.Bundled -> "system"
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

    val context = LocalContext.current

    val displayedCustomName = remember(customUri, customSoundName) {
        val uri = customUri

        if (uri.isNullOrBlank()) {
            "Seleccionar un sonido del dispositivo"
        } else {
            runCatching {
                RingtoneManager.getRingtone(
                    context,
                    Uri.parse(uri)
                )?.getTitle(context)
            }.getOrNull() ?: "Sonido seleccionado"
        }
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
                        description = displayedCustomName,
                        selected = selectedOption == "custom",
                        onClick = {
                            onSelectCustomSound(customUri) { uri ->
                                if (!uri.isNullOrBlank()) {
                                    customUri = uri
                                    selectedOption = "custom"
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
