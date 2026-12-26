package com.euronav.telemetry

import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import java.util.concurrent.TimeUnit

class TelemetrySocketClient(
    private val onFrame: (String) -> Unit,
    private val onStatusChanged: (String) -> Unit,
    private val onError: (String) -> Unit
) {
    private val client = OkHttpClient.Builder()
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .connectTimeout(8, TimeUnit.SECONDS)
        .pingInterval(15, TimeUnit.SECONDS)
        .build()

    private var socket: WebSocket? = null

    fun connect(url: String) {
        disconnect()
        onStatusChanged("connecting")
        try {
            val request = Request.Builder().url(url).build()
            socket = client.newWebSocket(request, object : WebSocketListener() {
                override fun onOpen(webSocket: WebSocket, response: Response) {
                    onStatusChanged("connected")
                }

                override fun onMessage(webSocket: WebSocket, text: String) {
                    onFrame(text)
                }

                override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                    onStatusChanged("disconnected")
                    onError("LAN connection failed: ${t.localizedMessage ?: "Unreachable host"}")
                }

                override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                    onStatusChanged("disconnected")
                }
            })
        } catch (ex: Exception) {
            onStatusChanged("disconnected")
            onError("Invalid WebSocket URL: ${ex.localizedMessage ?: url}")
        }
    }

    fun disconnect() {
        socket?.close(1000, "Client disconnected")
        socket = null
    }
}
