package com.derivpricealarm.app.ui.viewmodel


import android.app.Application
import android.content.Context
import android.media.RingtoneManager
import android.net.Uri
import android.os.PowerManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.derivpricealarm.app.AlarmType
import com.derivpricealarm.app.MarketSymbol
import com.derivpricealarm.app.PriceAlarm
import com.derivpricealarm.app.PriceMonitoringService
import com.derivpricealarm.app.settings.AlarmSoundPreference
import com.derivpricealarm.app.settings.SettingsRepository
import com.derivpricealarm.app.ui.state.AppUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AppViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(AppUiState())

    val uiState: StateFlow<AppUiState> =
        _uiState.asStateFlow()

    private var monitoringService: PriceMonitoringService? = null

    private val settingsRepository =
        SettingsRepository(application)

    init {
        observeSettings()
        refreshBatteryOptimizationStatus()
    }

    private fun observeSettings() {

        viewModelScope.launch {

            settingsRepository.settings.collect { settings ->

                _uiState.update { currentState ->

                    currentState.copy(
                        settings = settings
                    )
                }
            }
        }
    }

    fun attachService(service: PriceMonitoringService) {

        detachService()

        monitoringService = service

        service.onPriceReceived = { symbol, price ->
            updatePrice(symbol, price)
        }

        service.onConnectionStatusChanged = {
            refreshServiceState()
        }

        service.onAlarmsChanged = {
            refreshServiceState()
        }

        service.onAlarmSoundChanged = {
            refreshServiceState()
        }

        refreshServiceState()
    }

    private fun updatePrice(symbol: String, price: Double) {

        if (!price.isFinite() || price <= 0) return

        val service = monitoringService ?: return

        _uiState.update { currentState ->

            currentState.copy(
                prices = currentState.prices + (symbol to price),
                connectedCount = service.getHealthyInstrumentCount()
            )
        }
    }


    private fun refreshServiceState() {

        val service = monitoringService ?: return

        _uiState.update { currentState ->

            currentState.copy(
                prices = service.getCurrentPrices().toMap(),
                alarms = service.getAllAlarms(),
                connectedCount = service.getHealthyInstrumentCount(),
                connectionStatus = service.getConnectionStatus(),
                isAlarmSoundPlaying = service.isSoundPlaying(),
                triggeredAlarms = service.getTriggeredAlarms(),
                isServiceBound = true,
                isLoading = false,
                isAlarmSessionActive = service.isSessionActive(),
                hasAlarmAudioFailed = service.hasAudioFailed(),
                canSaveAlarms = service.canSaveAlarms()
            )
        }
    }



    fun detachService() {

        monitoringService?.apply {
            onPriceReceived = null
            onConnectionStatusChanged = null
            onAlarmsChanged = null
            onAlarmSoundChanged = null
        }

        monitoringService = null

        _uiState.update { currentState ->

            currentState.copy(
                prices = emptyMap(),
                connectedCount = 0,
                connectionStatus = "Servicio desconectado",
                isAlarmSoundPlaying = false,
                triggeredAlarms = emptyList(),
                isServiceBound = false,
                isLoading = true,
                isAlarmSessionActive = false,
                hasAlarmAudioFailed = false,
                canSaveAlarms = true
            )
        }
    }


    fun addAlarm(
        market: MarketSymbol,
        alarmType: AlarmType,
        targetPrice: Double
    ): Boolean {

        val service = monitoringService ?: return false

        if (!targetPrice.isFinite() || targetPrice <= 0) {
            return false
        }

        val alarm = PriceAlarm(
            symbol = market.symbol,
            targetPrice = targetPrice,
            alarmType = alarmType
        )

        return service.addAlarm(alarm)
    }

    fun updateAlarm(
        id: String,
        market: MarketSymbol,
        alarmType: AlarmType,
        targetPrice: Double
    ): Boolean {

        val service = monitoringService ?: return false

        if (!targetPrice.isFinite() || targetPrice <= 0) {
            return false
        }

        return service.updateAlarm(
            id = id,
            symbol = market.symbol,
            targetPrice = targetPrice,
            alarmType = alarmType
        )
    }

    fun removeAlarm(id: String): Boolean {

        return monitoringService?.removeAlarm(id) ?: false
    }

    fun setAlarmActive(
        id: String,
        isActive: Boolean
    ): Boolean {

        return monitoringService?.setAlarmActive(
            id = id,
            isActive = isActive
        ) ?: false
    }

    fun setDarkMode(enabled: Boolean) {

        viewModelScope.launch {

            settingsRepository.setDarkModeEnabled(enabled)
        }
    }

    fun setAlarmSound(
        alarmType: AlarmType,
        preference: AlarmSoundPreference
    ) {

        viewModelScope.launch {

            settingsRepository.setAlarmSound(
                alarmType,
                preference
            )
        }
    }

    fun setConnectionWarning(enabled: Boolean) {

        viewModelScope.launch {

            settingsRepository.setConnectionWarningEnabled(
                enabled
            )
        }
    }

    fun getAlarmSound(
        alarmType: AlarmType
    ): AlarmSoundPreference {

        val settings = _uiState.value.settings

        return when (alarmType) {

            AlarmType.IN -> settings.inAlarmSound

            AlarmType.TP -> settings.tpAlarmSound
        }
    }

    fun getSoundName(
        preference: AlarmSoundPreference
    ): String {

        return when (preference) {

            AlarmSoundPreference.Bundled ->
                "Alarma del sistema"

            AlarmSoundPreference.SystemDefault ->
                "Alarma del sistema"

            is AlarmSoundPreference.Custom -> {

                runCatching {

                    val ringtone = RingtoneManager.getRingtone(
                        getApplication<Application>(),
                        Uri.parse(preference.uri)
                    )

                    ringtone?.getTitle(
                        getApplication<Application>()
                    )

                }.getOrNull() ?: "Sonido personalizado"
            }
        }
    }

    fun refreshBatteryOptimizationStatus() {

        val context = getApplication<Application>()

        val powerManager = context.getSystemService(
            Context.POWER_SERVICE
        ) as PowerManager

        val isIgnored =
            powerManager.isIgnoringBatteryOptimizations(
                context.packageName
            )

        _uiState.update { currentState ->

            currentState.copy(
                batteryOptimizationIgnored = isIgnored
            )
        }
    }

    fun stopAlarmSound() {
        monitoringService?.stopAlarmSound()
    }

    override fun onCleared() {
        detachService()
        super.onCleared()
    }
}