
package com.derivpricealarm.app

import android.os.Handler
import android.os.Looper
import android.util.Log
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import java.util.concurrent.TimeUnit

class WebSocketClient(
    private val onStatus: (String) -> Unit,
    private val onMessageReceived: (String) -> Unit
) {

    private val client = OkHttpClient.Builder()
        .pingInterval(30, TimeUnit.SECONDS)
        .build()

    private var socket: WebSocket? = null

    private val handler = Handler(Looper.getMainLooper())

    private val heartbeatInterval = 30_000L

    private val symbols = MarketSymbol.entries.map {
        it.symbol
    }

    private val reconnectDelay = 5_000L

    private var shouldReconnect = false

    // HEARTBEAT

    private val heartbeatTask = object : Runnable {

        override fun run() {

            val activeSocket = socket ?: return

            val sent = activeSocket.send("""{"ping":1}""")

            if (sent) {
                Log.d("DERIV_API", "Heartbeat: ping enviado")

                handler.postDelayed(this, heartbeatInterval)
            } else {
                activeSocket.cancel()
                handleDisconnection(activeSocket)
            }
        }
    }

    private fun startHeartbeat() {
        handler.removeCallbacks(heartbeatTask)
        handler.postDelayed(heartbeatTask, heartbeatInterval)
    }

    private fun stopHeartbeat() {
        handler.removeCallbacks(heartbeatTask)
    }

    // RECONEXIÓN AUTOMÁTICA

    private val reconnectTask = Runnable {

        if (shouldReconnect && socket == null) {

            Log.d("DERIV_API", "Intentando reconectar...")

            onStatus("Reconectando...")

            openConnection()
        }
    }

    private fun scheduleReconnect() {

        if (!shouldReconnect) return

        handler.removeCallbacks(reconnectTask)

        onStatus("Sin conexión. Reintentando en 5 segundos...")

        handler.postDelayed(reconnectTask, reconnectDelay)
    }

    private fun handleDisconnection(webSocket: WebSocket) {

        if (socket !== webSocket) return

        stopHeartbeat()

        socket = null

        scheduleReconnect()
    }

    fun forceReconnect(reason: String) {

        handler.post {

            if (!shouldReconnect) return@post

            val activeSocket = socket ?: return@post

            Log.w(
                "DERIV_API",
                "Reconexión forzada: $reason"
            )

            activeSocket.cancel()

            handleDisconnection(activeSocket)
        }
    }

    // CONEXIÓN WEBSOCKET


    fun connect() {

        Log.d("DERIV_API", "Método connect() invocado")

        handler.post {

            shouldReconnect = true

            handler.removeCallbacks(reconnectTask)

            if (socket == null) {

                Log.d(
                    "DERIV_API",
                    "Abriendo conexión WebSocket..."
                )

                openConnection()
            }
        }
    }



    private fun subscribeToSymbols(
        webSocket: WebSocket
    ): Boolean {

        for (symbol in symbols) {

            val request = """
            {
                "ticks": "$symbol",
                "subscribe": 1
            }
        """.trimIndent()

            val sent = webSocket.send(request)

            if (!sent) return false

            Log.d(
                "DERIV_API",
                "Suscripción solicitada: $symbol"
            )
        }

        return true
    }

    private fun openConnection() {

        if (socket != null || !shouldReconnect) return

        val request = Request.Builder()
            .url(
                "wss://api.derivws.com/trading/v1/options/ws/public"
            )
            .build()

        socket = client.newWebSocket(
            request,
            object : WebSocketListener() {

                override fun onOpen(
                    webSocket: WebSocket,
                    response: Response
                ) {

                    handler.post {

                        if (socket !== webSocket) return@post

                        onStatus("Conectado a Deriv")

                        val sent = subscribeToSymbols(webSocket)

                        if (sent) {
                            startHeartbeat()
                        } else {
                            webSocket.cancel()
                            handleDisconnection(webSocket)
                        }
                    }
                }

                override fun onMessage(
                    webSocket: WebSocket,
                    text: String
                ) {

                    handler.post {

                        if (socket !== webSocket) return@post

                        if (text.contains("\"pong\"")) {

                            Log.d(
                                "DERIV_API",
                                "Heartbeat: pong recibido"
                            )
                        }

                        onMessageReceived(text)
                    }
                }

                override fun onFailure(
                    webSocket: WebSocket,
                    t: Throwable,
                    response: Response?
                ) {

                    handler.post {

                        if (socket !== webSocket) return@post

                        Log.e(
                            "DERIV_API",
                            "Fallo en WebSocket",
                            t
                        )

                        handleDisconnection(webSocket)
                    }
                }

                override fun onClosing(
                    webSocket: WebSocket,
                    code: Int,
                    reason: String
                ) {
                    webSocket.close(1000, null)

                    handler.post {
                        handleDisconnection(webSocket)
                    }
                }

                override fun onClosed(
                    webSocket: WebSocket,
                    code: Int,
                    reason: String
                ) {

                    handler.post {

                        Log.d(
                            "DERIV_API",
                            "Conexión cerrada: $code"
                        )

                        handleDisconnection(webSocket)
                    }
                }
            }
        )
    }

    // DESCONEXIÓN MANUAL

    fun disconnect() {

        handler.post {

            shouldReconnect = false

            stopHeartbeat()

            handler.removeCallbacks(reconnectTask)

            val oldSocket = socket
            socket = null

            oldSocket?.close(1000, "Cierre normal")
        }
    }
}
