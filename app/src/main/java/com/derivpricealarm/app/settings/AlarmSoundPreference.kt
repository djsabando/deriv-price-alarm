
package com.derivpricealarm.app.settings

sealed interface AlarmSoundPreference {

    data object Bundled : AlarmSoundPreference

    data object SystemDefault : AlarmSoundPreference

    data class Custom(
        val uri: String
    ) : AlarmSoundPreference
}
