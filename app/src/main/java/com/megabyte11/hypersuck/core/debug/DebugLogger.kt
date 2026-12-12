package com.megabyte11.hypersuck.core.debug

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class LogLevel { INFO, OK, WARN, ERROR, CMD }

data class DebugLogEntry(
    val timestamp: String,
    val level: LogLevel,
    val tag: String,
    val message: String
) {
    fun formatLine(): String = "[$timestamp] [${level.name}] [$tag] $message"
}

object DebugLogger {
    private const val MAX_ENTRIES = 400
    private val timeFmt = SimpleDateFormat("HH:mm:ss.SSS", Locale.US)

    private var logFile: File? = null
    private val _entries = MutableStateFlow<List<DebugLogEntry>>(emptyList())
    val entries: StateFlow<List<DebugLogEntry>> = _entries.asStateFlow()

    fun init(context: Context) {
        logFile = File(context.filesDir, "hypersuck_debug.log")
        log(LogLevel.INFO, "App", "HyperSuck DebugLogger iniciado")
    }

    @Synchronized
    fun log(level: LogLevel, tag: String, message: String) {
        val entry = DebugLogEntry(
            timestamp = timeFmt.format(Date()),
            level = level,
            tag = tag,
            message = message.take(600)
        )
        val updated = (_entries.value + entry).takeLast(MAX_ENTRIES)
        _entries.value = updated
        runCatching {
            logFile?.appendText(entry.formatLine() + "\n")
        }
    }

    fun info(tag: String, msg: String) = log(LogLevel.INFO, tag, msg)
    fun ok(tag: String, msg: String) = log(LogLevel.OK, tag, msg)
    fun warn(tag: String, msg: String) = log(LogLevel.WARN, tag, msg)
    fun error(tag: String, msg: String) = log(LogLevel.ERROR, tag, msg)
    fun cmd(tag: String, msg: String) = log(LogLevel.CMD, tag, msg)

    @Synchronized
    fun clear() {
        _entries.value = emptyList()
        runCatching { logFile?.writeText("") }
        info("Debug", "Registro limpiado manualmente")
    }

    fun exportAllText(): String {
        val current = _entries.value
        if (current.isEmpty()) return "Sin registros todavía."
        return current.joinToString("\n") { it.formatLine() }
    }
}
