package com.example.manager_verificao.model

    data class LogEntry(

        val type: LogType,
        val message: String,
        val timestamp: String

    )