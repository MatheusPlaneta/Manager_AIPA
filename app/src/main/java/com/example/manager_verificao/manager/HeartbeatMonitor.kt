package com.example.manager_verificao.manager

import androidx.compose.runtime.mutableStateMapOf
import com.example.manager_verificao.model.HeartbeatState

class HeartbeatMonitor {

    val heartbeatState = mutableStateMapOf<String, Long>()

    fun updateHeartbeat(service: String) {

        heartbeatState[service] = System.currentTimeMillis()

        LogManager.success("Heartbeat atualizado para $service")
    }

    fun getHeartbeatState(
        service: String
    ): HeartbeatState {

        val lastHeartbeat = heartbeatState[service] ?: 0L
        val diff = System.currentTimeMillis() - lastHeartbeat

        return when {

            diff < 15000 -> {
                HeartbeatState.ONLINE
            }

            diff < 30000 -> {
                HeartbeatState.WARNING
            }

            else -> {
                HeartbeatState.OFFLINE
            }
        }
    }
}