
package com.derivpricealarm.app

import android.os.Bundle
import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.os.IBinder
import android.text.InputType
import android.widget.*
import android.graphics.Color
import android.graphics.Typeface
import android.view.ViewGroup
import android.view.View
import android.content.Intent
import android.os.Build
import android.Manifest
import android.content.pm.PackageManager
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale
import android.os.PowerManager
import android.provider.Settings
import android.app.AlertDialog

class MainActivity : AppCompatActivity() {

    private val priceViews = mutableMapOf<String, TextView>()
    private lateinit var connectionStatusText: TextView
    private lateinit var marketSpinner: Spinner
    private lateinit var targetPriceInput: EditText
    private lateinit var directionGroup: RadioGroup
    private lateinit var ascendingRadio: RadioButton
    private lateinit var descendingRadio: RadioButton
    private lateinit var alarmsCountText: TextView
    private lateinit var alarmsListContainer: LinearLayout
    private lateinit var alarmSoundContainer: LinearLayout
    private lateinit var triggeredAlarmText: TextView
    private var monitoringService: PriceMonitoringService? = null
    private var bindingRequested = false



    private fun refreshAlarmSoundInterface() {

        val service = monitoringService

        if (service == null) {

            alarmSoundContainer.visibility = View.GONE

            triggeredAlarmText.text = ""

            return
        }

        if (service.isSoundPlaying()) {

            triggeredAlarmText.text =
                service.getSoundingAlarms()
                    .joinToString("\n\n")

            alarmSoundContainer.visibility =
                View.VISIBLE

        } else {

            triggeredAlarmText.text = ""

            alarmSoundContainer.visibility =
                View.GONE
        }
    }

    private val serviceConnection =
        object : ServiceConnection {

            override fun onServiceConnected(
                name: ComponentName?,
                service: IBinder?
            ) {

                val binder =
                    service as PriceMonitoringService.LocalBinder

                val connectedService = binder.getService()

                monitoringService = connectedService

                // Recibir cotizaciones

                connectedService.onPriceReceived =
                    { symbol, price ->

                        handleServicePrice(symbol, price)
                    }

                // Recibir estado de conexión

                connectedService.onConnectionStatusChanged =
                    { status ->

                        handleServiceStatus(status)
                    }

                // Recibir cambios en las alarmas

                connectedService.onAlarmsChanged = {

                    refreshAlarmsInterface()
                }

                // Recibir alarmas disparadas

                connectedService.onAlarmSoundChanged = {

                    refreshAlarmSoundInterface()
                }

                // Recuperar estado de conexión

                handleServiceStatus(
                    connectedService.getConnectionStatus()
                )

                // Recuperar precios actuales

                connectedService.getCurrentPrices()
                    .forEach { (symbol, price) ->

                        updateMarketPrice(symbol, price)
                    }

                // Recuperar alarmas almacenadas

                refreshAlarmsInterface()
                refreshAlarmSoundInterface()

                android.util.Log.d(
                    "PRICE_SERVICE",
                    "MainActivity vinculada al servicio"
                )
            }

            override fun onServiceDisconnected(
                name: ComponentName?
            ) {

                monitoringService = null

                handleServiceStatus("Servicio desconectado")

                refreshAlarmsInterface()
                refreshAlarmSoundInterface()
            }
        }

    private fun startMonitoringService() {

        android.util.Log.d(
            "PRICE_SERVICE",
            "MainActivity: solicitando inicio del servicio"
        )

        val serviceIntent = Intent(
            this,
            PriceMonitoringService::class.java
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            startForegroundService(serviceIntent)

            android.util.Log.d(
                "PRICE_SERVICE",
                "startForegroundService ejecutado"
            )

        } else {

            startService(serviceIntent)

            android.util.Log.d(
                "PRICE_SERVICE",
                "startService ejecutado"
            )
        }
    }


    private fun isBatteryOptimizationDisabled(): Boolean {

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {

            return true
        }

        val powerManager =
            getSystemService(PowerManager::class.java)

        return powerManager.isIgnoringBatteryOptimizations(
            packageName
        )
    }


    private fun openBatteryOptimizationSettings() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {

            try {

                val intent = Intent(
                    Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS
                )

                startActivity(intent)

            } catch (e: Exception) {

                Toast.makeText(
                    this,
                    "No se pudieron abrir los ajustes de batería",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }


    private fun checkBatteryOptimization() {

        if (isBatteryOptimizationDisabled()) return

        AlertDialog.Builder(this)

            .setTitle("Optimización de batería")

            .setMessage(
                "Para mejorar el monitoreo de precios " +
                        "con la pantalla apagada, se recomienda " +
                        "desactivar la optimización de batería " +
                        "para Deriv Price Alarm."
            )

            .setPositiveButton("Configurar") { _, _ ->

                openBatteryOptimizationSettings()
            }

            .setNegativeButton("Más tarde", null)

            .show()
    }


    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        buildMarketInterface()

        refreshAlarmsInterface()

        requestNotificationPermission()

        startMonitoringService()

        bindMonitoringService()

        checkBatteryOptimization()
    }




    private fun bindMonitoringService() {

        if (bindingRequested) {
            return
        }

        val intent = Intent(
            this,
            PriceMonitoringService::class.java
        )

        bindingRequested = bindService(

            intent,

            serviceConnection,

            Context.BIND_AUTO_CREATE
        )
    }


    private fun handleServicePrice(
        symbol: String,
        price: Double
    ) {
        runOnUiThread {

            updateMarketPrice(symbol, price)
        }
    }


    private fun handleServiceStatus(status: String) {

        runOnUiThread {

            connectionStatusText.text = status

            connectionStatusText.setTextColor(

                if (status == "Conectado a Deriv") {

                    Color.rgb(22, 163, 74)

                } else {

                    Color.rgb(220, 38, 38)
                }
            )

            if (status != "Conectado a Deriv") {

                priceViews.values.forEach { view ->

                    view.text = "Sin conexión"
                }
            }
        }
    }


    private fun requestNotificationPermission() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

            if (
                checkSelfPermission(
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {

                requestPermissions(

                    arrayOf(
                        Manifest.permission.POST_NOTIFICATIONS
                    ),

                    100
                )
            }
        }
    }

    private fun formatPrice(price: Double): String {
        return String.format(Locale.US, "%.3f", price)
    }


    private fun buildMarketInterface() {

        priceViews.clear()

        val scrollView = ScrollView(this)

        val container = LinearLayout(this).apply {

            orientation = LinearLayout.VERTICAL

            setPadding(24, 32, 24, 32)

            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        // Título de la aplicación

        val titleText = TextView(this).apply {

            text = "Deriv Price Alarm"

            textSize = 26f

            setTypeface(null, Typeface.BOLD)
        }

        container.addView(titleText)

        // Estado de la conexión

        connectionStatusText = TextView(this).apply {

            text = "Conectando a Deriv..."

            textSize = 14f

            setPadding(0, 12, 0, 32)
        }

        container.addView(connectionStatusText)

        buildAlarmSoundPanel(container)

        // Generar los componentes de cada índice

        MarketSymbol.entries.forEach { market ->

            val nameText = TextView(this).apply {

                text = market.displayName

                textSize = 16f

                setPadding(0, 16, 0, 4)
            }

            val marketPriceText = TextView(this).apply {

                text = "Esperando precio..."

                textSize = 28f

                setTypeface(null, Typeface.BOLD)

                setPadding(0, 0, 0, 24)
            }

            container.addView(nameText)

            container.addView(marketPriceText)

            priceViews[market.symbol] = marketPriceText
        }

        buildAlarmForm(container)

        scrollView.addView(container)

        setContentView(scrollView)
    }


    private fun buildAlarmForm(container: LinearLayout) {

        val formTitle = TextView(this).apply {
            text = "Nueva alarma"
            textSize = 22f
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 32, 0, 16)
        }

        container.addView(formTitle)

        // Selector de instrumento

        marketSpinner = Spinner(this)

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            MarketSymbol.entries.map { it.displayName }
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        marketSpinner.adapter = adapter

        container.addView(marketSpinner)

        // Precio objetivo

        targetPriceInput = EditText(this).apply {

            hint = "Precio objetivo"

            inputType = InputType.TYPE_CLASS_NUMBER or
                    InputType.TYPE_NUMBER_FLAG_DECIMAL
        }

        container.addView(targetPriceInput)

        // Dirección de la alarma

        directionGroup = RadioGroup(this).apply {
            orientation = RadioGroup.VERTICAL
        }

        ascendingRadio = RadioButton(this).apply {
            id = View.generateViewId()
            text = "Ascendente (mayor o igual)"
        }

        descendingRadio = RadioButton(this).apply {
            id = View.generateViewId()
            text = "Descendente (menor o igual)"
        }

        directionGroup.addView(ascendingRadio)
        directionGroup.addView(descendingRadio)

        directionGroup.check(descendingRadio.id)

        container.addView(directionGroup)

        // Botón para agregar alarmas

        val addAlarmButton = Button(this).apply {

            text = "Agregar alarma"

            setOnClickListener {
                addAlarmFromForm()
            }
        }

        container.addView(addAlarmButton)

        // Contador de alarmas

        alarmsCountText = TextView(this).apply {

            text = "Alarmas configuradas: 0"

            textSize = 16f

            setPadding(0, 24, 0, 16)
        }

        container.addView(alarmsCountText)

        alarmsListContainer = LinearLayout(this).apply {

            orientation = LinearLayout.VERTICAL

            setPadding(0, 8, 0, 16)
        }

        container.addView(alarmsListContainer)
    }


    private fun buildAlarmSoundPanel(container: LinearLayout) {

        alarmSoundContainer = LinearLayout(this).apply {

            orientation = LinearLayout.VERTICAL

            setPadding(24, 24, 24, 24)

            setBackgroundColor(
                Color.rgb(254, 226, 226)
            )

            visibility = View.GONE
        }

        val alarmTitle = TextView(this).apply {

            text = "¡ALARMA ACTIVADA!"

            textSize = 22f

            setTypeface(null, Typeface.BOLD)

            setTextColor(Color.RED)
        }

        alarmSoundContainer.addView(alarmTitle)

        triggeredAlarmText = TextView(this).apply {

            textSize = 16f

            setTextColor(Color.BLACK)

            setPadding(0, 16, 0, 16)
        }

        alarmSoundContainer.addView(triggeredAlarmText)

        val stopSoundButton = Button(this).apply {

            text = "DETENER SONIDO"

            setOnClickListener {

                monitoringService?.stopAlarmSound()
            }
        }

        alarmSoundContainer.addView(stopSoundButton)

        container.addView(alarmSoundContainer)
    }


    private fun addAlarmFromForm() {

        val service = monitoringService

        if (service == null) {

            Toast.makeText(
                this,
                "Servicio no disponible",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        val market = MarketSymbol.entries[
            marketSpinner.selectedItemPosition
        ]

        val targetPrice = targetPriceInput.text
            .toString()
            .trim()
            .replace(',', '.')
            .toDoubleOrNull()

        // Validar el precio

        if (targetPrice == null ||
            !targetPrice.isFinite() ||
            targetPrice <= 0
        ) {

            Toast.makeText(
                this,
                "Introduce un precio válido",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        // Obtener la dirección seleccionada

        val isAscending =
            directionGroup.checkedRadioButtonId ==
                    ascendingRadio.id

        // Determinar el tipo de alarma

        val alarmType = market.getAlarmType(isAscending)

        // Crear la alarma

        val alarm = PriceAlarm(

            symbol = market.symbol,

            targetPrice = targetPrice,

            alarmType = alarmType
        )

        // Registrar la alarma mediante el servicio

        val added = service.addAlarm(alarm)

        if (!added) {

            Toast.makeText(
                this,
                "No se pudo agregar la alarma",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        targetPriceInput.text.clear()

        Toast.makeText(
            this,
            "Alarma ${alarmType.name} creada para ${market.displayName}",
            Toast.LENGTH_SHORT
        ).show()

        android.util.Log.d(
            "PRICE_ALARM",
            "Nueva alarma: ${alarm.symbol} | " +
                    "Tipo: ${alarm.alarmType.name} | " +
                    "Objetivo: ${alarm.targetPrice} | " +
                    "Ascendente: ${alarm.isAscending} | " +
                    "ID: ${alarm.id}"
        )
    }




    private fun updateAlarmsCount() {

        val service = monitoringService

        if (service == null) {

            alarmsCountText.text =
                "Servicio no disponible"

            return
        }

        val alarms = service.getAllAlarms()

        val activeAlarms = alarms.count {

            it.isActive && !it.isTriggered
        }

        alarmsCountText.text =
            "Alarmas configuradas: ${alarms.size}\n" +
                    "Alarmas activas: $activeAlarms"
    }



    private fun createAlarmView(alarm: PriceAlarm): LinearLayout {

        val alarmLayout = LinearLayout(this).apply {

            orientation = LinearLayout.VERTICAL

            setPadding(16, 16, 16, 16)
        }

        // Nombre del instrumento

        val marketName = MarketSymbol
            .fromSymbol(alarm.symbol)
            ?.displayName ?: alarm.symbol


        val nameText = TextView(this).apply {

            text = "$marketName · ${alarm.alarmType.name}"

            textSize = 18f

            setTypeface(null, Typeface.BOLD)
        }


        alarmLayout.addView(nameText)

        // Precio objetivo

        val direction = if (alarm.isAscending) "≥" else "≤"

        val targetText = TextView(this).apply {

            text = "Objetivo: $direction " +
                    formatPrice(alarm.targetPrice)

            textSize = 20f
        }

        alarmLayout.addView(targetText)

        // Estado de la alarma

        val stateText = TextView(this).apply {

            text = when {

                alarm.isTriggered -> "Disparada"

                alarm.isActive -> "Activa"

                else -> "Desactivada"
            }

            setTextColor(
                when {

                    alarm.isTriggered ->
                        Color.rgb(217, 119, 6)

                    alarm.isActive ->
                        Color.rgb(22, 163, 74)

                    else ->
                        Color.GRAY
                }
            )

            textSize = 14f
        }

        alarmLayout.addView(stateText)

        // Contenedor de botones

        val buttonsLayout = LinearLayout(this).apply {

            orientation = LinearLayout.HORIZONTAL
        }

        // Botón activar o desactivar

        val toggleButton = Button(this).apply {

            text = if (alarm.isActive) {
                "Desactivar"
            } else {
                "Reactivar"
            }

            setOnClickListener {

                monitoringService?.setAlarmActive(
                    alarm.id,
                    !alarm.isActive
                )
            }
        }

        buttonsLayout.addView(toggleButton)

        // Botón eliminar

        val deleteButton = Button(this).apply {

            text = "Eliminar"

            setOnClickListener {

                monitoringService?.removeAlarm(alarm.id)
            }
        }

        buttonsLayout.addView(deleteButton)

        alarmLayout.addView(buttonsLayout)

        return alarmLayout
    }



    private fun refreshAlarmsInterface() {

        updateAlarmsCount()

        alarmsListContainer.removeAllViews()

        val service = monitoringService

        if (service == null) {

            val unavailableText = TextView(this).apply {

                text = "Esperando conexión con el servicio..."

                textSize = 14f

                setTextColor(Color.GRAY)
            }

            alarmsListContainer.addView(unavailableText)

            return
        }

        val alarms = service.getAllAlarms()

        if (alarms.isEmpty()) {

            val emptyText = TextView(this).apply {

                text = "No hay alarmas configuradas"

                textSize = 14f

                setTextColor(Color.GRAY)
            }

            alarmsListContainer.addView(emptyText)

            return
        }

        alarms.forEach { alarm ->

            val alarmView = createAlarmView(alarm)

            alarmsListContainer.addView(alarmView)
        }
    }



    private fun updateMarketPrice(
        symbol: String,
        price: Double
    ) {
        priceViews[symbol]?.text = formatPrice(price)
    }


    override fun onDestroy() {

        if (bindingRequested) {

            monitoringService?.onPriceReceived = null

            monitoringService?.onConnectionStatusChanged = null

            monitoringService?.onAlarmsChanged = null

            monitoringService?.onAlarmSoundChanged = null

            unbindService(serviceConnection)

            bindingRequested = false
        }

        monitoringService = null

        super.onDestroy()
    }

}
