package com.example.manager_verificao.manager

import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import com.example.manager_verificao.model.LogType
import com.example.manager_verificao.model.LogEntry
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object LogManager {

    val logs = mutableStateListOf<LogEntry>()

    private const val MAX_LOGS = 200

    private fun now(): String {
        return SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
    }

    private fun addLog(entry: LogEntry) {
        logs.add(0, entry)
        if (logs.size > MAX_LOGS) logs.removeLastOrNull()
    }

    fun success(message: String) {
        Log.d("MANAGER", message)
        addLog(LogEntry(type = LogType.SUCCESS, message = message, timestamp = now()))
    }

    fun error(message: String) {
        Log.e("MANAGER", message)
        addLog(LogEntry(type = LogType.ERROR, message = message, timestamp = now()))
    }

    fun info(message: String) {
        Log.i("MANAGER", message)
        addLog(LogEntry(type = LogType.INFO, message = message, timestamp = now()))
    }

    fun warning(message: String) {
        Log.w("MANAGER", message)
        addLog(LogEntry(type = LogType.WARNING, message = message, timestamp = now()))
    }

    fun exportLogs(): String {
        return logs.joinToString("\n") { log ->
            "[${log.timestamp}] ${log.type.name}: ${log.message}"
        }
    }

    fun saveLogsToFile(context: android.content.Context) {
        try {
            val file = java.io.File(context.getExternalFilesDir(null), "manager_debug.txt")
            file.writeText(exportLogs())
            Log.d("MANAGER", "Log salvo em ${file.absolutePath}")
        } catch (e: Exception) {
            Log.e("MANAGER", "Erro ao salvar log", e)
        }
    }
}