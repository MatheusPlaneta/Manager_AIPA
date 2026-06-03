package com.example.manager_verificao.manager

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.example.manager_verificao.model.ServiceInfo
import com.example.manager_verificao.model.AipaStartupConfig
import com.google.gson.Gson
import java.io.File
import java.io.FileOutputStream

class ServiceController(
    private val context: Context
) {

    fun installPackage(apkName: String) {

        try {

            LogManager.info("Instalando APK: $apkName")

            val inputStream =
                context.assets.open(apkName)

            val apkFile =
                File(context.cacheDir, apkName)

            FileOutputStream(apkFile).use {

                inputStream.copyTo(it)
            }

            inputStream.close()

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.provider",
                apkFile
            )

            val intent = Intent(Intent.ACTION_VIEW).apply {

                setDataAndType(
                    uri,
                    "application/vnd.android.package-archive"
                )

                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            context.startActivity(intent)

            LogManager.success("Instalador aberto para $apkName")

        } catch (e: Exception) {

            LogManager.error("Erro ao instalar APK")
        }
    }

    fun exportLogs() {

        try {

            val logsText = LogManager.exportLogs()
            val logFile = File(context.cacheDir, "manager_logs.txt")

            logFile.writeText(logsText)

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.provider",
                logFile
            )

            val intent = Intent(Intent.ACTION_SEND).apply {

                type = "text/plain"

                putExtra(Intent.EXTRA_STREAM, uri)

                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            context.startActivity(
                Intent.createChooser(intent, "Exportar logs")
            )

            LogManager.success("Logs exportados")

        } catch (e: Exception) {

            LogManager.error("Erro ao exportar logs")


        }
    }

    fun uninstallPackage(
        packageName: String
    ) {

        LogManager.warning("Desintalando pacote: $packageName")

        val intent = Intent(
            Intent.ACTION_DELETE,
            Uri.parse("package:$packageName")
        )

        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        context.startActivity(intent)
    }

    fun requestUsagePermission() {

        LogManager.info("Solicitando permissão de uso")

        val intent = Intent(
            Settings.ACTION_USAGE_ACCESS_SETTINGS
        )

        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        context.startActivity(intent)
    }

    fun startManagedService(
        serviceInfo: ServiceInfo
    ) {

        try {

            LogManager.info("Iniciando serviço: ${serviceInfo.name}")

            val intent = Intent().apply {

                component = ComponentName(
                    serviceInfo.packageName,
                    serviceInfo.serviceClassName
                )
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

                context.startForegroundService(intent)

                LogManager.info("MANAGER")

            } else {

                context.startService(intent)

                LogManager.success("${serviceInfo.name} iniciado")
            }

        } catch (e: Exception) {

            LogManager.error("Erro ao iniciar ${serviceInfo.name}")
        }
    }

    fun startAipaService() {

        try {
            LogManager.info("Iniciando serviço AIPA")

            val cfg = AipaStartupConfig()

            val params = mutableListOf<String>()
            params.add("--netreader")
            params.add("127.0.0.1:5049")

            cfg.startupParams = params.toTypedArray()

            val serviceIntent = Intent().apply {
                component = ComponentName(
                    "br.inf.planeta.aipa",
                    "br.inf.planeta.aipa.AipaService"
                )
                putExtra("AIPA_INIT", Gson().toJson(cfg))
            }

            if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(serviceIntent)
            } else {
                context.startService(serviceIntent)
            }

            LogManager.success("AIPA iniciado com netreader 127.0.0.1:5049")

        } catch (e: Exception) {
            LogManager.error("Erro ao iniciar serviço AIPA")
        }
    }
}