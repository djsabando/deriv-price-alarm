
package com.derivpricealarm.app.settings

data class AppSettings(

    val darkModeEnabled: Boolean = true,

    val inAlarmSound: AlarmSoundPreference =
        AlarmSoundPreference.Bundled,

    val tpAlarmSound: AlarmSoundPreference =
        AlarmSoundPreference.SystemDefault,

    val connectionWarningEnabled: Boolean = true

)
