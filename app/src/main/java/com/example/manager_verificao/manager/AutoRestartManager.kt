package com.example.manager_verificao.manager

import com.example.manager_verificao.model.ServiceInfo
import com.example.manager_verificao.model.HeartbeatState

class AutoRestartManager(
    private val heartbeatMonitor: HeartbeatMonitor,
    private val serviceController: ServiceController
) {

    private val restartAttempts =
        mutableMapOf<String, Int>()

    private val lastRestartTime =
        mutableMapOf<String, Long>()

    private val MAX_ATTEMPTS = 3

    private val RESTART_COOLDOWN = 10000L

    fun monitorServices(services: List<ServiceInfo>) {
        services.forEach { service ->

            if (service.serviceClassName.isEmpty()) return@forEach

            val heartbeatState = heartbeatMonitor.getHeartbeatState(service.name)

            //if it's ONLINE, restart the accountant
            if (heartbeatState == HeartbeatState.ONLINE) {
                    restartAttempts[service.name] = 0
                    return@forEach
            }

            //if it's OFFLINE, try to restart
            if (heartbeatState == HeartbeatState.OFFLINE) {

                val attempts = restartAttempts[service.name] ?: 0
                val lastRestart = lastRestartTime[service.name] ?: 0L
                val now = System.currentTimeMillis()
                val cooldownFinished = now - lastRestart >= RESTART_COOLDOWN

                if (!cooldownFinished) {
                    LogManager.warning("${service.name} in cooldown")
                    return@forEach
                }

                if (attempts >= MAX_ATTEMPTS) {
                    LogManager.error("${service.name} restart limit exceeded")
                    return@forEach
                }

                LogManager.warning("Restarting ${service.name}")
                serviceController.startManagedService(service)
                restartAttempts[service.name] = attempts + 1
                lastRestartTime[service.name] = now
            }
        }
    }
}