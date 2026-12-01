package com.derivpricealarm.app.ui.viewmodel


import com.derivpricealarm.app.PriceMonitoringService
import com.derivpricealarm.app.ui.state.AppUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import com.derivpricealarm.app.AlarmType
import com.derivpricealarm.app.MarketSymbol
import com.derivpricealarm.app.PriceAlarm
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.derivpricealarm.app.settings.SettingsRepository
import com.derivpricealarm.app.settings.AlarmSoundPreference
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect
import android.content.Context
import android.os.PowerManager
import android.media.RingtoneManager
import android.net.Uri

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
                soundingAlarms = service.getSoundingAlarms().toList(),
                isServiceBound = true,
                isLoading = false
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
                isServiceBound = false,
                isLoading = true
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

    fun removeAlarm(id: String) {

        monitoringService?.removeAlarm(id)
    }

    fun setAlarmActive(
        id: String,
        isActive: Boolean
    ) {

        monitoringService?.setAlarmActive(
            id = id,
            isActive = isActive
        )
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
                "Sonido de la aplicación"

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