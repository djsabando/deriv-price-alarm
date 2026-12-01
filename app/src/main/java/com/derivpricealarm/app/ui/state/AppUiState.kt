package com.derivpricealarm.app.ui.state

import com.derivpricealarm.app.PriceAlarm
import com.derivpricealarm.app.settings.AppSettings

data class AppUiState(

    val prices: Map<String, Double> = emptyMap(),

    val alarms: List<PriceAlarm> = emptyList(),

    val connectedCount: Int = 0,

    val connectionStatus: String = "Conectando a Deriv...",

    val settings: AppSettings = AppSettings(),

    val batteryOptimizationIgnored: Boolean = false,

    val isServiceBound: Boolean = false,

    val isAlarmSoundPlaying: Boolean = false,

    val soundingAlarms: List<String> = emptyList(),

    val isLoading: Boolean = true

)