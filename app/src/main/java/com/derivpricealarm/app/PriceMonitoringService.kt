
package com.derivpricealarm.app

import android.app.KeyguardManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Binder
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.os.SystemClock
import android.util.Log
import com.derivpricealarm.app.settings.AppSettings
import com.derivpricealarm.app.settings.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.json.JSONObject


class PriceMonitoringService : Service() {

    private lateinit var derivClient: WebSocketClient
    private lateinit var alarmController: PriceAlarmController
    private lateinit var alarmManager: AlarmManager
    private var isAlarmSoundPlaying = false

    private var hasAlarmAudioFailed = false

    private val soundingAlarms = mutableListOf<TriggeredAlarm>()

    private val isAlarmSessionActive: Boolean
        get() = soundingAlarms.isNotEmpty()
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

    private var settingsLoaded = false

    private var monitoringRequested = false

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


    fun canSaveAlarms(): Boolean {

        return alarmController.canSaveAlarms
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



    fun removeAlarm(id: String): Boolean {

        val removed = alarmController.removeAlarm(id)

        if (removed) {
            onAlarmsChanged?.invoke()
        }

        return removed
    }

    fun setAlarmActive(
        id: String,
        isActive: Boolean
    ): Boolean {

        val updated = alarmController.setAlarmActive(
            id,
            isActive
        )

        if (updated) {
            onAlarmsChanged?.invoke()
        }

        return updated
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

        if (isAlarmSessionActive) return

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

        if (isAlarmSessionActive) return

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
                    if (BuildConfig.DEBUG) {
                        "Alarma activada: ${alarm.symbol} | " +
                                "Objetivo: ${alarm.targetPrice} | " +
                                "Detectado: $price | ID: ${alarm.id}"
                    } else {
                        "Alarma activada"
                    }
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

        private const val ALARM_CHANNEL_ID = "price_alarm_channel"

        private const val ALARM_NOTIFICATION_ID = 1002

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

    private fun startMonitoringIfReady() {

        if (!settingsLoaded ||
            !monitoringRequested ||
            monitoringStarted
        ) return

        monitoringStarted = true

        derivClient.connect()

        startWatchdog()

        startWakeLockRenewal()

        Log.d(TAG, "Monitoreo iniciado con preferencias cargadas")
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

        monitoringRequested = true

        startMonitoringIfReady()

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

        hasAlarmAudioFailed = false

        soundingAlarms.clear()

        monitoringStarted = false

        stopWakeLockRenewal()

        releaseWakeLock()

        stopWatchdog()

        stopConnectionWarning()

        unhealthySince = null

        lastConnectionWarningAt = null

        settingsScope.cancel()

        getSystemService(
            NotificationManager::class.java
        ).cancel(ALARM_NOTIFICATION_ID)

        super.onDestroy()
    }




    private fun createNotificationChannel() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val monitoringChannel = NotificationChannel(
                CHANNEL_ID,
                "Monitoreo de precios",
                NotificationManager.IMPORTANCE_LOW
            ).apply {

                description =
                    "Servicio de monitoreo de precios de Deriv"

                setSound(null, null)

                enableVibration(false)

                setShowBadge(false)
            }

            val alarmChannel = NotificationChannel(
                ALARM_CHANNEL_ID,
                "Alarmas de precios",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {

                description =
                    "Alarmas activadas al alcanzar un precio objetivo"

                setSound(null, null)

                enableVibration(false)

                setShowBadge(false)

                lockscreenVisibility =
                    Notification.VISIBILITY_PUBLIC
            }

            val notificationManager =
                getSystemService(
                    NotificationManager::class.java
                )

            notificationManager.createNotificationChannels(
                listOf(
                    monitoringChannel,
                    alarmChannel
                )
            )
        }
    }


    fun getHealthyInstrumentCount(): Int {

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


    private fun createOpenAppPendingIntent(): PendingIntent {

        val openAppIntent = Intent(
            this,
            MainActivity::class.java
        ).apply {

            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
        }

        return PendingIntent.getActivity(
            this,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )
    }


    private fun createAlarmActivityPendingIntent(): PendingIntent {

        val intent = Intent(
            this,
            AlarmActivity::class.java
        ).apply {

            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
        }

        return PendingIntent.getActivity(
            this,
            2,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )
    }


    private fun canUseFullScreenIntent(): Boolean {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {

            val notificationManager =
                getSystemService(
                    NotificationManager::class.java
                )

            return notificationManager.canUseFullScreenIntent()
        }

        return true
    }


    private fun shouldLaunchFullScreenAlarm(): Boolean {

        val keyguardManager =
            getSystemService(KeyguardManager::class.java)

        val powerManager =
            getSystemService(PowerManager::class.java)

        return !AlarmScreenCoordinator.isAlarmActivityVisible &&
                (
                        !AlarmScreenCoordinator.isMainActivityResumed ||
                                keyguardManager.isKeyguardLocked ||
                                !powerManager.isInteractive
                        )
    }



    private fun createNotification(): Notification {

        val notificationTitle =
            if (connectionStatus.startsWith("Sin conexión")) {

                "Deriv Price Alarm — Sin conexión"

            } else {

                "Deriv Price Alarm"
            }

        return Notification.Builder(this, CHANNEL_ID)

            .setSmallIcon(
                android.R.drawable.ic_lock_idle_alarm
            )

            .setContentTitle(notificationTitle)

            .setContentText(
                getMonitoringNotificationText()
            )

            .setContentIntent(
                createOpenAppPendingIntent()
            )

            .setCategory(
                Notification.CATEGORY_SERVICE
            )

            .setOngoing(true)

            .setOnlyAlertOnce(true)

            .setShowWhen(false)

            .build()
    }


    private fun createAlarmNotification(
        launchFullScreen: Boolean = false
    ): Notification {

        val alarmCount = soundingAlarms.size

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

        val notificationTitle = if (alarmCount == 1) {

            "¡Alarma activada!"

        } else {

            "¡$alarmCount alarmas activadas!"
        }

        val notificationText = when {

            hasAlarmAudioFailed ->
                "Error de audio · Alarmas disparadas: $alarmCount"

            alarmCount == 1 -> {

                val alarm = soundingAlarms.first()

                "${alarm.market.displayName} · ${alarm.alarmType.name}"
            }

            else ->
                "Alarmas disparadas: $alarmCount"
        }

        val inboxStyle = Notification.InboxStyle()

        soundingAlarms.take(5).forEach { alarm ->

            val direction =
                if (alarm.isAscending) "≥" else "≤"

            inboxStyle.addLine(

                "${alarm.market.displayName} · " +
                        "${alarm.alarmType.name} · " +
                        "$direction ${formatPrice(alarm.targetPrice)}"
            )
        }

        if (alarmCount > 5) {

            inboxStyle.setSummaryText(
                "+${alarmCount - 5} alarmas adicionales"
            )
        }

        val builder = Notification.Builder(this, ALARM_CHANNEL_ID)

            .setSmallIcon(
                android.R.drawable.ic_lock_idle_alarm
            )

            .setContentTitle(notificationTitle)

            .setContentText(notificationText)

            .setContentIntent(
                createAlarmActivityPendingIntent()
            )

            .setCategory(
                Notification.CATEGORY_ALARM
            )

            .setVisibility(
                Notification.VISIBILITY_PUBLIC
            )

            .setStyle(inboxStyle)

            .setOngoing(true)

            .setOnlyAlertOnce(true)

            .setAutoCancel(false)

            .addAction(
                Notification.Action.Builder(
                    android.R.drawable.ic_media_pause,
                    "DETENER ALARMA",
                    stopAlarmPendingIntent
                ).build()
            )


        if (launchFullScreen) {

            if (canUseFullScreenIntent()) {

                builder.setFullScreenIntent(
                    createAlarmActivityPendingIntent(),
                    true
                )

                Log.d(
                    "ALARM_FULLSCREEN",
                    "FullScreenIntent configurado"
                )

            } else {

                Log.w(
                    "ALARM_FULLSCREEN",
                    "Permiso de pantalla completa no disponible"
                )
            }
        }

        return builder.build()

    }




    private fun refreshMonitoringNotification() {

        if (!monitoringStarted) return

        val newText = getMonitoringNotificationText()

        if (newText == lastMonitoringNotificationText) {
            return
        }

        val notificationManager =
            getSystemService(
                NotificationManager::class.java
            )

        notificationManager.notify(
            NOTIFICATION_ID,
            createNotification()
        )

        lastMonitoringNotificationText = newText

        Log.d(
            "PRICE_NOTIFICATION",
            newText
        )
    }




    private fun updateServiceNotification(
        launchFullScreen: Boolean = false
    ) {

        val notificationManager =
            getSystemService(
                NotificationManager::class.java
            )

        if (isAlarmSessionActive) {

            notificationManager.notify(
                ALARM_NOTIFICATION_ID,
                createAlarmNotification(launchFullScreen)
            )

            Log.d(
                "ALARM_NOTIFICATION",
                "Notificación actualizada. " +
                        "Alarmas: ${soundingAlarms.size}"
            )

        } else {

            notificationManager.cancel(
                ALARM_NOTIFICATION_ID
            )

            Log.d(
                "ALARM_NOTIFICATION",
                "Notificación de alarma eliminada"
            )
        }

        refreshMonitoringNotification()
    }





    private fun startAlarmSound(
        alarm: PriceAlarm,
        detectedPrice: Double
    ) {

        val market = MarketSymbol.fromSymbol(alarm.symbol)

        if (market == null) {

            Log.e(
                "ALARM_SOUND",
                "Instrumento desconocido: ${alarm.symbol}"
            )

            return
        }

        val isNewSession = !isAlarmSessionActive

        val triggeredAlarm = TriggeredAlarm(
            alarmId = alarm.id,
            market = market,
            alarmType = alarm.alarmType,
            targetPrice = alarm.targetPrice,
            detectedPrice = detectedPrice,
            triggeredAt = System.currentTimeMillis()
        )

        soundingAlarms.add(triggeredAlarm)

        stopConnectionWarning()

        if (isNewSession) {

            isAlarmSoundPlaying = false
            hasAlarmAudioFailed = false

            Log.d("ALARM_SESSION", "Nueva sesión iniciada")

            updateServiceNotification(
                launchFullScreen = shouldLaunchFullScreenAlarm()
            )

            val soundPreference = when (alarm.alarmType) {

                AlarmType.IN -> currentSettings.inAlarmSound

                AlarmType.TP -> currentSettings.tpAlarmSound
            }

            alarmManager.startAlarm(soundPreference) { success ->

                if (isAlarmSessionActive) {

                    isAlarmSoundPlaying = success

                    hasAlarmAudioFailed = !success

                    if (success) {

                        Log.d(
                            "ALARM_SESSION",
                            "Reproducción iniciada"
                        )

                    } else {

                        Log.e(
                            "ALARM_SESSION",
                            "Fallo total de audio. Sesión conservada"
                        )
                    }

                    updateServiceNotification()

                    onAlarmSoundChanged?.invoke()
                }
            }
        }

        if (!isNewSession) {
            updateServiceNotification()
        }

        onAlarmSoundChanged?.invoke()

        Log.d(
            "ALARM_SESSION",
            if (BuildConfig.DEBUG) {
                "Alarma registrada: ${alarm.symbol} | " +
                        "Tipo: ${alarm.alarmType.name} | " +
                        "Objetivo: ${alarm.targetPrice} | " +
                        "Detectado: $detectedPrice | " +
                        "Total: ${soundingAlarms.size}"
            } else {
                "Alarma registrada. Total: ${soundingAlarms.size}"
            }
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

        soundingAlarms.clear()

        isAlarmSoundPlaying = false

        hasAlarmAudioFailed = false

        alarmManager.stopAlarm()

        updateServiceNotification()

        onAlarmSoundChanged?.invoke()

        Log.d(
            "ALARM_SESSION",
            "Sesión de alarma finalizada"
        )
    }


    fun isSoundPlaying(): Boolean {

        return isAlarmSoundPlaying
    }

    fun isSessionActive(): Boolean {

        return isAlarmSessionActive
    }

    fun hasAudioFailed(): Boolean {

        return hasAlarmAudioFailed
    }

    fun getTriggeredAlarms(): List<TriggeredAlarm> {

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

                        if (BuildConfig.DEBUG) {
                            Log.d(
                                "SERVICE_TICKS",
                                "$symbol | Precio: $price"
                            )
                        }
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
                    "Settings updated"
                )

                settingsLoaded = true

                startMonitoringIfReady()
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
