package com.example.manager_verificao.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.manager_verificao.MainActivity
import com.example.manager_verificao.manager.LogManager

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(
        context: Context,
        intent: Intent
    ) {

        if (
            intent.action ==
            Intent.ACTION_BOOT_COMPLETED
        ) {

            LogManager.success("BOOT_COMPLETED recebido")

            val launchIntent = Intent(
                context,
                MainActivity::class.java
            )

            launchIntent.addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
            )

            context.startActivity(launchIntent)
        }
    }
}