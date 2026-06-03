package com.example.manager_verificao.model

data class ServiceInfo(
    val name: String,
    val packageName: String,
    val latestVersion: String,
    val apkName: String,
    val serviceClassName: String
)