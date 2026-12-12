package com.megabyte11.hypersuck.core.debug

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.megabyte11.hypersuck.BuildConfig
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
    private const val MAX_ENTRIES = 500
    private val timeFmt = SimpleDateFormat("HH:mm:ss.SSS", Locale.US)

    private var logFile: File? = null
    private val _entries = MutableStateFlow<List<DebugLogEntry>>(emptyList())
    val entries: StateFlow<List<DebugLogEntry>> = _entries.asStateFlow()

    fun init(context: Context) {
        logFile = File(context.filesDir, "hypersuck_debug.log")
        log(LogLevel.INFO, "App", "HyperSuck v${BuildConfig.VERSION_NAME} DebugLogger iniciado")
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
        val persisted = runCatching {
            logFile?.takeIf { it.exists() && it.length() > 0 }?.readText()
        }.getOrNull()
        if (!persisted.isNullOrBlank()) return persisted.trimEnd()
        val current = _entries.value
        if (current.isEmpty()) return "Sin registros todavía."
        return current.joinToString("\n") { it.formatLine() }
    }

    /**
     * Exports a complete diagnostic .txt log straight to Downloads/ via MediaStore
     * (zero storage permissions required on Android 10–17).
     */
    fun exportToDownloads(context: Context, diagnosticsLine: String): Result<String> = runCatching {
        val dateStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val humanDate = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
        val fileName = "HyperSuck_log_$dateStamp.txt"

        val report = buildString {
            appendLine("=== HyperSuck · Registro de Diagnóstico ===")
            appendLine("Fecha:       $humanDate")
            appendLine("App:         v${BuildConfig.VERSION_NAME} (code ${BuildConfig.VERSION_CODE})")
            appendLine("Dispositivo: ${Build.MANUFACTURER} ${Build.MODEL} (${Build.DEVICE})")
            appendLine("Android:     ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})")
            appendLine("Shizuku:     $diagnosticsLine")
            appendLine("============================================")
            appendLine()
            appendLine(exportAllText())
        }

        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, fileName)
            put(MediaStore.Downloads.MIME_TYPE, "text/plain")
            put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
        }
        val resolver = context.contentResolver
        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            ?: error("No se pudo crear el archivo en Descargas")
        resolver.openOutputStream(uri)?.use { out ->
            out.write(report.toByteArray(Charsets.UTF_8))
        } ?: error("No se pudo abrir el flujo de salida")

        ok("Debug", "Log exportado en Descargas/$fileName")
        "Descargas/$fileName"
    }
}
