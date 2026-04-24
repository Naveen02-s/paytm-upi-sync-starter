package com.example.paytmupisync.data.remote

import com.example.paytmupisync.data.model.SummaryResponse
import com.example.paytmupisync.data.model.TransactionDto
import com.google.gson.Gson
import io.socket.client.IO
import io.socket.client.Socket
import org.json.JSONObject

class SocketManager {
    private val gson = Gson()
    private var socket: Socket? = null

    fun connect(
        token: String,
        onTransaction: (TransactionDto) -> Unit,
        onSummary: (SummaryResponse) -> Unit,
    ) {
        if (socket?.connected() == true) return

        val options = IO.Options.builder()
            .setAuth(mapOf("token" to token))
            .build()

        socket = IO.socket(AppConfig.SOCKET_URL, options).apply {
            on("transaction:new") { args ->
                val payload = args.firstOrNull() as? JSONObject ?: return@on
                onTransaction(gson.fromJson(payload.toString(), TransactionDto::class.java))
            }
            on("summary:update") { args ->
                val payload = args.firstOrNull() as? JSONObject ?: return@on
                onSummary(gson.fromJson(payload.toString(), SummaryResponse::class.java))
            }
            connect()
        }
    }

    fun disconnect() {
        socket?.disconnect()
        socket?.off()
        socket = null
    }
}

