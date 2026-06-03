package com.example.manager_verificao.model

import android.nfc.Tag
import java.sql.Timestamp

data class AppLog(

        val tag: String,
        val message: String,
        val level: String,
        val timestamp: Long = System.currentTimeMillis()
    )