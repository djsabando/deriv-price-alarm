
package com.derivpricealarm.app

import android.app.Service
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.os.IBinder
import android.os.Build
import android.util.Log
import android.os.Binder
import org.json.JSONObject
import android.os.PowerManager
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.media.AudioManager
import android.media.ToneGenerator

import com.derivpricealarm.app.settings.AppSettings
import com.derivpricealarm.app.settings.SettingsRepository

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect


class PriceMonitoringService : Service() {

    private lateinit var derivClient: WebSocketClient
    private lateinit var alarmController: PriceAlarmController
    private lateinit var alarmManager: AlarmManager
    private var isAlarmSoundPlaying = false
    private val soundingAlarms = mutableListOf<String>()
    var onAlarmSoundChanged: (() -> Unit)? = null
    var onAlarmsChanged: (() -> Unit)? = null
    var onPriceReceived: ((String, Double) -> Unit)? = null
    var onConnectionStatusChanged: ((String) -> Unit)? = null
    private var monitoringStarted = false
    private val binder = LocalBinder()
    private val currentPrices = mutableMapOf<String, Double>()
    private var connectionStatus = "Conectando a Deriv..."
    private var wakeLock: PowerManager.WakeLock? = null

    private val wakeLockTimeout = 60 * 60 * 1000L

    private val wakeLockRenewInterval = 30 * 60 * 1000L

    private val wakeLockHandler =
        Handler(Looper.getMainLooper())
    private var lastMonitoringNotificationText: String? = null

    // ADVERTENCIA DE CONECTIVIDAD
    private val connectionWarningTimeout = 120_000L
    private val connectionWarningInterval = 120_000L
    private var unhealthySince: Long? = null
    private var lastConnectionWarningAt: Long? = null
    private var connectionWarningTone: ToneGenerator? = null
    private val connectionWarningHandler =
        Handler(Looper.getMainLooper())

    // WATCHDOG
    private val watchdogHandler = Handler(Looper.getMainLooper())
    private val watchdogInterval = 5_000L
    private val tickTimeout = 30_000L
    private val lastTickTimes = mutableMapOf<String, Long>()
    private var connectedAt = 0L

    private lateinit var settingsRepository: SettingsRepository

    private var currentSettings = AppSettings()

    private val settingsScope = CoroutineScope(
        SupervisorJob() + Dispatchers.Main.immediate
    )


    private val watchdogTask = object : Runnable {

        override fun run() {

            if (!monitoringStarted) return

            if (connectionStatus == "Conectado a Deriv") {

                val now = SystemClock.elapsedRealtime()

                val staleSymbols = MarketSymbol.entries.filter { market ->

                    val lastTick =
                        lastTickTimes[market.symbol] ?: connectedAt

                    now - lastTick >= tickTimeout
                }

                if (staleSymbols.isNotEmpty()) {

                    val symbols = staleSymbols.joinToString(", ") {
                        it.displayName
                    }

                    Log.w(
                        "PRICE_WATCHDOG",
                        "Instrumentos sin cotizaciones: $symbols"
                    )

                    derivClient.forceReconnect(
                        "Cotizaciones congeladas: $symbols"
                    )
                }
            }

            refreshMonitoringNotification()

            checkConnectionHealth()

            watchdogHandler.postDelayed(
                this,
                watchdogInterval
            )
        }
    }

    inner class LocalBinder : Binder() {

        fun getService(): PriceMonitoringService {

            return this@PriceMonitoringService
        }
    }


    fun getAllAlarms(): List<PriceAlarm> {

        return alarmController.getAllAlarms()
    }

    fun getAlarmsBySymbol(
        symbol: String
    ): List<PriceAlarm> {

        return alarmController.getAlarmsBySymbol(symbol)
    }


    fun addAlarm(alarm: PriceAlarm): Boolean {

        val added = alarmController.addAlarm(alarm)

        if (added) {

            onAlarmsChanged?.invoke()
        }

        return added
    }


    fun updateAlarm(
        id: String,
        symbol: String,
        targetPrice: Double,
        alarmType: AlarmType
    ): Boolean {

        val updated = alarmController.updateAlarm(

            id = id,

            symbol = symbol,

            targetPrice = targetPrice,

            alarmType = alarmType
        )

        if (updated) {

            onAlarmsChanged?.invoke()
        }

        return updated
    }



    fun removeAlarm(id: String) {

        alarmController.removeAlarm(id)

        onAlarmsChanged?.invoke()
    }

    fun setAlarmActive(
        id: String,
        isActive: Boolean
    ) {

        alarmController.setAlarmActive(
            id,
            isActive
        )

        onAlarmsChanged?.invoke()
    }


    private val releaseWarningToneTask = Runnable {

        connectionWarningTone?.release()

        connectionWarningTone = null
    }

    private fun stopConnectionWarning() {

        connectionWarningHandler.removeCallbacks(
            releaseWarningToneTask
        )

        connectionWarningTone?.release()

        connectionWarningTone = null
    }

    private fun playConnectionWarning() {

        if (isAlarmSoundPlaying) return

        stopConnectionWarning()

        try {

            val tone = ToneGenerator(
                AudioManager.STREAM_ALARM,
                100
            )

            connectionWarningTone = tone

            val started = tone.startTone(
                ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD,
                3000
            )

            if (!started) {

                Log.w(
                    "CONNECTION_WARNING",
                    "No se pudo reproducir la advertencia"
                )

                stopConnectionWarning()

                return
            }

            connectionWarningHandler.postDelayed(
                releaseWarningToneTask,
                3500L
            )

            Log.w(
                "CONNECTION_WARNING",
                "Advertencia sonora de conectividad"
            )

        } catch (e: Exception) {

            Log.e(
                "CONNECTION_WARNING",
                "Error reproduciendo advertencia",
                e
            )

            stopConnectionWarning()
        }
    }


    private fun checkConnectionHealth() {


        if (!currentSettings.connectionWarningEnabled) {

            return
        }

        if (!monitoringStarted) return

        val now = SystemClock.elapsedRealtime()

        val healthyCount = getHealthyInstrumentCount()

        val totalCount = MarketSymbol.entries.size

        if (healthyCount == totalCount) {

            if (unhealthySince != null) {

                Log.d(
                    "CONNECTION_WARNING",
                    "Monitoreo completamente restablecido"
                )
            }

            unhealthySince = null

            lastConnectionWarningAt = null

            stopConnectionWarning()

            return
        }

        val since = unhealthySince ?: now.also {

            unhealthySince = it

            Log.w(
                "CONNECTION_WARNING",
                "Monitoreo incompleto: $healthyCount/$totalCount"
            )
        }

        val unhealthyDuration = now - since

        if (unhealthyDuration < connectionWarningTimeout) {
            return
        }

        if (isAlarmSoundPlaying) return

        val lastWarning = lastConnectionWarningAt

        if (lastWarning != null &&
            now - lastWarning < connectionWarningInterval
        ) {
            return
        }

        lastConnectionWarningAt = now

        Log.w(
            "CONNECTION_WARNING",
            "Monitoreo incompleto durante " +
                    "${unhealthyDuration / 1000} segundos"
        )

        playConnectionWarning()
    }


    private fun startWatchdog() {

        watchdogHandler.removeCallbacks(watchdogTask)

        watchdogHandler.postDelayed(
            watchdogTask,
            watchdogInterval
        )

        Log.d("PRICE_WATCHDOG", "Watchdog iniciado")
    }

    private fun stopWatchdog() {

        watchdogHandler.removeCallbacks(watchdogTask)

        lastTickTimes.clear()

        connectedAt = 0L

        Log.d("PRICE_WATCHDOG", "Watchdog detenido")
    }


    private val wakeLockRenewTask = object : Runnable {

        override fun run() {

            if (!monitoringStarted) return

            acquireWakeLock()

            wakeLockHandler.postDelayed(
                this,
                wakeLockRenewInterval
            )
        }
    }

    private fun startWakeLockRenewal() {

        wakeLockHandler.removeCallbacks(
            wakeLockRenewTask
        )

        wakeLockHandler.postDelayed(
            wakeLockRenewTask,
            wakeLockRenewInterval
        )

        Log.d(
            "POWER_MANAGER",
            "Renovación automática iniciada"
        )
    }

    private fun stopWakeLockRenewal() {

        wakeLockHandler.removeCallbacks(
            wakeLockRenewTask
        )

        Log.d(
            "POWER_MANAGER",
            "Renovación automática detenida"
        )
    }


    private fun acquireWakeLock() {

        try {

            val lock = wakeLock ?: run {

                val powerManager =
                    getSystemService(PowerManager::class.java)

                powerManager.newWakeLock(

                    PowerManager.PARTIAL_WAKE_LOCK,

                    "DerivPriceAlarm::MonitoringWakeLock"

                ).apply {

                    setReferenceCounted(false)

                    wakeLock = this
                }
            }

            val wasHeld = lock.isHeld

            lock.acquire(wakeLockTimeout)

            Log.d(
                "POWER_MANAGER",
                if (wasHeld) {

                    "WakeLock renovado"

                } else {

                    "WakeLock adquirido"
                }
            )

        } catch (e: Exception) {

            Log.e(
                "POWER_MANAGER",
                "Error adquiriendo WakeLock",
                e
            )
        }
    }



    private fun releaseWakeLock() {

        wakeLock?.let { lock ->

            if (lock.isHeld) {

                lock.release()

                Log.d(
                    "POWER_MANAGER",
                    "WakeLock liberado"
                )
            }
        }

        wakeLock = null
    }


    private fun initializeAlarmController() {

        alarmController = PriceAlarmController(

            storage = PriceAlarmStorage(this),

            onAlarmTriggered = { alarm, price ->

                Log.d(
                    "PRICE_ALARM",
                    "Alarma activada: ${alarm.symbol} | " +
                            "Objetivo: ${alarm.targetPrice} | " +
                            "Detectado: $price | ID: ${alarm.id}"
                )

                startAlarmSound(alarm, price)

                onAlarmsChanged?.invoke()
            }
        )
    }



    companion object {

        private const val ACTION_STOP_ALARM =
            "com.derivpricealarm.app.STOP_ALARM"
        private const val CHANNEL_ID =
            "price_monitoring_channel"

        private const val NOTIFICATION_ID = 1001

        private const val TAG = "PRICE_SERVICE"
    }



    override fun onCreate() {

        super.onCreate()

        settingsRepository = SettingsRepository(this)

        Log.d(TAG, "Servicio creado")

        createNotificationChannel()

        alarmManager = AlarmManager(this)

        initializeAlarmController()

        initializeWebSocket()

        observeSettings()
    }




    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        Log.d(TAG, "Servicio iniciado")

        startForeground(
            NOTIFICATION_ID,
            createNotification()
        )

        acquireWakeLock()

        if (intent?.action == ACTION_STOP_ALARM) {

            stopAlarmSound()
        }

        if (!monitoringStarted) {

            monitoringStarted = true

            derivClient.connect()

            startWatchdog()

            startWakeLockRenewal()
        }

        return START_STICKY
    }





    override fun onBind(intent: Intent?): IBinder {

        return binder
    }


    override fun onDestroy() {

        Log.d(TAG, "Servicio destruido")

        onPriceReceived = null

        onConnectionStatusChanged = null

        onAlarmsChanged = null

        onAlarmSoundChanged = null

        if (::derivClient.isInitialized) {

            derivClient.disconnect()
        }

        if (::alarmManager.isInitialized) {

            alarmManager.stopAlarm()
        }

        isAlarmSoundPlaying = false

        soundingAlarms.clear()

        monitoringStarted = false

        stopWakeLockRenewal()

        releaseWakeLock()

        stopWatchdog()

        stopConnectionWarning()

        unhealthySince = null

        lastConnectionWarningAt = null

        settingsScope.cancel()

        super.onDestroy()
    }



    private fun createNotificationChannel() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val channel = NotificationChannel(

                CHANNEL_ID,

                "Monitoreo de precios",

                NotificationManager.IMPORTANCE_LOW
            )

            channel.description =
                "Servicio de monitoreo de precios de Deriv"

            val notificationManager =
                getSystemService(
                    NotificationManager::class.java
                )

            notificationManager
                .createNotificationChannel(channel)
        }
    }

    private fun getHealthyInstrumentCount(): Int {

        if (connectionStatus != "Conectado a Deriv") {
            return 0
        }

        val now = SystemClock.elapsedRealtime()

        return MarketSymbol.entries.count { market ->

            val lastTick = lastTickTimes[market.symbol]

            lastTick != null &&
                    now - lastTick < tickTimeout
        }
    }

    private fun getMonitoringNotificationText(): String {

        if (connectionStatus == "Conectado a Deriv") {

            val healthyCount = getHealthyInstrumentCount()

            val totalCount = MarketSymbol.entries.size

            return if (healthyCount == totalCount) {

                "Monitoreo activo · $healthyCount de $totalCount instrumentos"

            } else {

                "Recibiendo cotizaciones: $healthyCount de $totalCount instrumentos"
            }
        }

        return when {

            connectionStatus.startsWith("Sin conexión") ->
                "Sin cotizaciones. Intentando reconectar..."

            connectionStatus.startsWith("Reconectando") ->
                "Reconectando con Deriv..."

            else ->
                "Conectando con Deriv..."
        }
    }

    private fun createNotification(): Notification {

        val openAppIntent = Intent(
            this,
            MainActivity::class.java
        )

        val pendingIntent = PendingIntent.getActivity(

            this,

            0,

            openAppIntent,

            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        val stopAlarmIntent = Intent(
            this,
            PriceMonitoringService::class.java
        ).apply {

            action = ACTION_STOP_ALARM
        }

        val stopAlarmPendingIntent =
            PendingIntent.getService(

                this,

                1,

                stopAlarmIntent,

                PendingIntent.FLAG_UPDATE_CURRENT or
                        PendingIntent.FLAG_IMMUTABLE
            )

        val builder =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

                Notification.Builder(this, CHANNEL_ID)

            } else {

                Notification.Builder(this)
            }

        builder
            .setSmallIcon(
                android.R.drawable.ic_lock_idle_alarm
            )
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(true)

        if (isAlarmSoundPlaying) {

            builder
                .setContentTitle("¡ALARMA ACTIVADA!")
                .setContentText(
                    "Alarmas disparadas: ${soundingAlarms.size}"
                )
                .addAction(
                    Notification.Action.Builder(
                        android.R.drawable.ic_media_pause,
                        "DETENER SONIDO",
                        stopAlarmPendingIntent
                    ).build()
                )

        } else {

            val notificationTitle =
                if (connectionStatus.startsWith("Sin conexión")) {

                    "Deriv Price Alarm — Sin conexión"

                } else {

                    "Deriv Price Alarm"
                }

            builder
                .setContentTitle(notificationTitle)
                .setContentText(
                    getMonitoringNotificationText()
                )
        }

        return builder.build()
    }

    private fun refreshMonitoringNotification() {

        if (!monitoringStarted) return

        if (isAlarmSoundPlaying) return

        val newText = getMonitoringNotificationText()

        if (newText == lastMonitoringNotificationText) {
            return
        }

        lastMonitoringNotificationText = newText

        updateServiceNotification()

        Log.d(
            "PRICE_NOTIFICATION",
            newText
        )
    }

    private fun updateServiceNotification() {

        val notificationManager =
            getSystemService(
                NotificationManager::class.java
            )

        notificationManager.notify(
            NOTIFICATION_ID,
            createNotification()
        )

        lastMonitoringNotificationText =
            if (isAlarmSoundPlaying) {

                null

            } else {

                getMonitoringNotificationText()
            }
    }

    private fun startAlarmSound(
        alarm: PriceAlarm,
        detectedPrice: Double
    ) {

        val marketName =
            MarketSymbol.fromSymbol(alarm.symbol)
                ?.displayName ?: alarm.symbol

        val direction =
            if (alarm.isAscending) "≥" else "≤"


        val alarmDescription =
            "$marketName · ${alarm.alarmType.name}\n" +
                    "Objetivo: $direction " +
                    "${formatPrice(alarm.targetPrice)}\n" +
                    "Detectado: ${formatPrice(detectedPrice)}"


        soundingAlarms.add(alarmDescription)

        stopConnectionWarning()

        if (!isAlarmSoundPlaying) {

            isAlarmSoundPlaying = true

            alarmManager.startAlarm { success ->

                if (!success) {

                    isAlarmSoundPlaying = false

                    Log.e(
                        "ALARM_SOUND",
                        "No se pudo iniciar el sonido"
                    )

                    updateServiceNotification()

                    onAlarmSoundChanged?.invoke()
                }
            }
        }

        updateServiceNotification()

        onAlarmSoundChanged?.invoke()

        Log.d(
            "ALARM_SOUND",
            "Alarma sonora activada: ${alarm.symbol}"
        )
    }

    private fun formatPrice(price: Double): String {

        return String.format(
            java.util.Locale.US,
            "%.3f",
            price
        )
    }


    fun stopAlarmSound() {

        alarmManager.stopAlarm()

        isAlarmSoundPlaying = false

        soundingAlarms.clear()

        updateServiceNotification()

        onAlarmSoundChanged?.invoke()

        Log.d(
            "ALARM_SOUND",
            "Sonido de alarma detenido"
        )
    }

    fun isSoundPlaying(): Boolean {

        return isAlarmSoundPlaying
    }

    fun getSoundingAlarms(): List<String> {

        return soundingAlarms.toList()
    }

    private fun initializeWebSocket() {

        derivClient = WebSocketClient(


            onStatus = { status ->

                connectionStatus = status

                lastTickTimes.clear()

                if (status == "Conectado a Deriv") {

                    connectedAt = SystemClock.elapsedRealtime()

                    Log.d(
                        "PRICE_WATCHDOG",
                        "Supervisión de cotizaciones reiniciada"
                    )

                } else {

                    connectedAt = 0L

                    currentPrices.clear()
                }

                onConnectionStatusChanged?.invoke(status)

                refreshMonitoringNotification()

                Log.d(TAG, status)
            },


            onMessageReceived = { message ->

                try {

                    val json = JSONObject(message)

                    val tick = json.optJSONObject("tick")

                    if (tick != null) {

                        val symbol = tick.getString("symbol")

                        val price = tick.getDouble("quote")

                        if (MarketSymbol.fromSymbol(symbol) != null &&
                            price.isFinite() &&
                            price > 0
                        ) {

                            lastTickTimes[symbol] =
                                SystemClock.elapsedRealtime()

                            currentPrices[symbol] = price

                            refreshMonitoringNotification()
                        }

                        alarmController.processPrice(symbol, price)

                        onPriceReceived?.invoke(
                            symbol,
                            price
                        )

                        Log.d(
                            "SERVICE_TICKS",
                            "$symbol | Precio: $price"
                        )
                    }

                    val error = json.optJSONObject("error")

                    if (error != null) {

                        Log.e(
                            TAG,
                            error.optString("message")
                        )
                    }

                } catch (e: Exception) {

                    Log.e(
                        TAG,
                        "Error procesando mensaje",
                        e
                    )
                }
            }
        )
    }


    private fun observeSettings() {

        settingsScope.launch {

            settingsRepository.settings.collect { settings ->

                currentSettings = settings

                if (!settings.connectionWarningEnabled) {

                    stopConnectionWarning()

                    unhealthySince = null

                    lastConnectionWarningAt = null
                }

                Log.d(
                    "APP_SETTINGS",
                    "Settings updated: $settings"
                )
            }
        }
    }



    fun getCurrentPrices(): Map<String, Double> {

        return currentPrices.toMap()
    }

    fun getConnectionStatus(): String {

        return connectionStatus
    }

}
