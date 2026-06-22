package com.deveshsharma.chattingapp.data.remote

import android.util.Log
import com.deveshsharma.chattingapp.domain.model.ChatMessage
import com.google.gson.Gson
import io.socket.client.IO
import io.socket.client.Socket
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SocketManager @Inject constructor() {
    private var socket: Socket? = null
    private val gson = Gson()
    
    companion object {
        private const val SOCKET_URL = "http://10.213.23.145:3000"
    }

    fun connect(token: String?) {
        if (socket?.connected() == true) return

        try {
            val opts = IO.Options().apply {
                if (token != null) {
                    extraHeaders = mapOf("Authorization" to listOf("Bearer $token"))
                }
            }
            socket = IO.socket(SOCKET_URL, opts)
            socket?.on(Socket.EVENT_CONNECT) {
                Log.d("SocketManager", "Connected")
            }
            socket?.on(Socket.EVENT_DISCONNECT) {
                Log.d("SocketManager", "Disconnected")
            }
            socket?.connect()
        } catch (e: Exception) {
            Log.e("SocketManager", "Connection error", e)
        }
    }

    fun onNewMessage(): Flow<ChatMessage> = callbackFlow {
        val listener = { args: Array<out Any> ->
            val data = args[0] as JSONObject
            try {
                val message = gson.fromJson(data.toString(), ChatMessage::class.java)
                trySend(message)
            } catch (e: Exception) {
                Log.e("SocketManager", "Error parsing socket message", e)
            }
            Unit
        }
        socket?.on("private message", listener)
        awaitClose {
            socket?.off("private message", listener)
        }
    }

    fun onUserStatusChanged(): Flow<Pair<String, String>> = callbackFlow {
        val listener = { args: Array<out Any> ->
            val data = args[0] as JSONObject
            try {
                val email = data.getString("email")
                val status = data.getString("status")
                trySend(email to status)
            } catch (e: Exception) {
                Log.e("SocketManager", "Error parsing status message", e)
            }
            Unit
        }
        socket?.on("user status", listener)
        awaitClose {
            socket?.off("user status", listener)
        }
    }

    fun sendMessage(toEmail: String, content: String) {
        val data = JSONObject().apply {
            put("to", toEmail)
            put("text", content)
        }
        Log.i("Message", data.toString())
        socket?.emit("private message", data)
    }

    fun disconnect() {
        socket?.disconnect()
        socket = null
    }

    fun getSocket(): Socket? = socket
}
