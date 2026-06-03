package com.example.manager_verificao.utils

import android.content.Context

fun isPackageInstalled(
    context: Context,
    packageName: String
): Boolean {

    return try {

        context.packageManager
            .getPackageInfo(packageName, 0)

        true

    } catch (e: Exception) {

        false
    }
}

fun getPackageVersion(
    context: Context,
    packageName: String
): String? {

    return try {

        context.packageManager
            .getPackageInfo(packageName, 0)
            .versionName

    } catch (e: Exception) {

        null
    }
}