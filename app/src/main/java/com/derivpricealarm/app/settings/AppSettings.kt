package com.derivpricealarm.app.settings

data class AppSettings(

    val darkModeEnabled: Boolean = true,

    val inAlarmSound: AlarmSoundPreference =
        AlarmSoundPreference.SystemDefault,

    val tpAlarmSound: AlarmSoundPreference =
        AlarmSoundPreference.SystemDefault,

    val connectionWarningEnabled: Boolean = true

)