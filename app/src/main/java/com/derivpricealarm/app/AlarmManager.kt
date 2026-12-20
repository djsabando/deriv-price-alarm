
package com.derivpricealarm.app

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.util.Log
import com.derivpricealarm.app.settings.AlarmSoundPreference

class AlarmManager(private val context: Context) {

    companion object {
        private const val TAG = "ALARM_AUDIO"
    }

    private var mediaPlayer: MediaPlayer? = null
    private fun buildSoundSources(
        preference: AlarmSoundPreference
    ): List<Uri> {

        val bundledSound = Uri.parse(
            "android.resource://${context.packageName}/${R.raw.alarm_sound}"
        )

        val systemAlarm = RingtoneManager.getDefaultUri(
            RingtoneManager.TYPE_ALARM
        )

        val systemRingtone = RingtoneManager.getDefaultUri(
            RingtoneManager.TYPE_RINGTONE
        )

        val sources = when (preference) {

            AlarmSoundPreference.Bundled -> listOf(
                systemAlarm,
                bundledSound,
                systemRingtone
            )

            AlarmSoundPreference.SystemDefault -> listOf(
                systemAlarm,
                bundledSound,
                systemRingtone
            )

            is AlarmSoundPreference.Custom -> listOf(
                Uri.parse(preference.uri),
                bundledSound,
                systemAlarm,
                systemRingtone
            )
        }

        return sources.filterNotNull().distinct()
    }

    fun startAlarm(
        preference: AlarmSoundPreference =
            AlarmSoundPreference.SystemDefault,
        onResult: (Boolean) -> Unit = {}
    ) {

        if (mediaPlayer != null) return

        checkAlarmVolume()

        val soundSources = buildSoundSources(preference)

        Log.d(
            TAG,
            when (preference) {
                AlarmSoundPreference.Bundled -> "Preferencia de sonido: Bundled"
                AlarmSoundPreference.SystemDefault -> "Preferencia de sonido: SystemDefault"
                is AlarmSoundPreference.Custom -> "Preferencia de sonido: Custom"
            }
        )

        playSound(soundSources, 0, onResult)
    }

    private fun playSound(
        soundSources: List<Uri>,
        sourceIndex: Int,
        onResult: (Boolean) -> Unit
    ) {

        if (sourceIndex >= soundSources.size) {

            Log.e(TAG, "Todos los sonidos han fallado")

            onResult(false)

            return
        }

        try {

            val player = MediaPlayer()

            mediaPlayer = player

            player.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(
                        AudioAttributes.CONTENT_TYPE_SONIFICATION
                    )
                    .build()
            )

            player.setDataSource(
                context,
                soundSources[sourceIndex]
            )

            player.isLooping = true

            player.setVolume(1.0f, 1.0f)

            player.setOnPreparedListener { preparedPlayer ->

                if (mediaPlayer === preparedPlayer) {

                    try {

                        preparedPlayer.start()

                        Log.d(
                            TAG,
                            "Reproducción iniciada. Fuente: $sourceIndex"
                        )

                        onResult(true)

                    } catch (e: Exception) {

                        Log.e(TAG, "Error al iniciar sonido", e)

                        handlePlaybackError(
                            soundSources,
                            sourceIndex,
                            onResult
                        )
                    }
                }
            }

            player.setOnErrorListener { failedPlayer, what, extra ->

                if (mediaPlayer === failedPlayer) {

                    Log.e(
                        TAG,
                        "Error de reproducción: $what | $extra"
                    )

                    handlePlaybackError(
                        soundSources,
                        sourceIndex,
                        onResult
                    )
                }

                true
            }

            player.prepareAsync()

        } catch (e: Exception) {

            Log.e(TAG, "Error al preparar sonido", e)

            handlePlaybackError(
                soundSources,
                sourceIndex,
                onResult
            )
        }
    }

    private fun handlePlaybackError(
        soundSources: List<Uri>,
        sourceIndex: Int,
        onResult: (Boolean) -> Unit
    ) {

        stopAlarm()

        Log.w(
            TAG,
            "Intentando siguiente fuente de audio"
        )

        playSound(
            soundSources,
            sourceIndex + 1,
            onResult
        )
    }

    private fun checkAlarmVolume() {

        val audioManager = context.getSystemService(
            Context.AUDIO_SERVICE
        ) as AudioManager

        val currentVolume = audioManager.getStreamVolume(
            AudioManager.STREAM_ALARM
        )

        val maxVolume = audioManager.getStreamMaxVolume(
            AudioManager.STREAM_ALARM
        )

        Log.d(
            TAG,
            "Volumen de alarma: $currentVolume / $maxVolume"
        )

        if (currentVolume == 0) {

            Log.w(TAG, "El volumen de alarma está silenciado")
        }
    }

    fun stopAlarm() {

        val player = mediaPlayer

        mediaPlayer = null

        player?.release()

        Log.d(TAG, "Recursos de audio liberados")
    }
}
