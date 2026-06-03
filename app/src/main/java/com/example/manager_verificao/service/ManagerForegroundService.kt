package com.example.manager_verificao.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.manager_verificao.R

class ManagerForegroundService : Service() {

    companion object {

        private const val CHANNEL_ID =
            "manager_service_channel"
    }

    override fun onCreate() {

        super.onCreate()

        createNotificationChannel()

        val notification: Notification =

            NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Manager ativo")
                .setContentText("Monitorando serviços...")
                .setSmallIcon(R.mipmap.ic_launcher)
                .setOngoing(true)
                .build()

        startForeground(1, notification)
    }

    override fun onBind(intent: Intent?): IBinder? {

        return null
    }

    private fun createNotificationChannel() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val channel = NotificationChannel(
                CHANNEL_ID,
                "Manager Service",
                NotificationManager.IMPORTANCE_LOW
            )

            val manager =
                getSystemService(NotificationManager::class.java)

            manager.createNotificationChannel(channel)
        }
    }
}