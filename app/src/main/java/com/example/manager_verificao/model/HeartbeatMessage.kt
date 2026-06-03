package com.example.manager_verificao.model

data class HeartbeatMessage(

    val service: String,

    val status: String,

    val version: String? = null,

    val timestamp: Long = System.currentTimeMillis()
)