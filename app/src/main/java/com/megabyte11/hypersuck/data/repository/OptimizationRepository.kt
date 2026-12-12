package com.megabyte11.hypersuck.data.repository

import com.megabyte11.hypersuck.core.backup.BackupSnapshot
import com.megabyte11.hypersuck.core.backup.SnapshotManager
import com.megabyte11.hypersuck.core.debug.DebugLogger
import com.megabyte11.hypersuck.core.shizuku.ShizukuShellClient
import com.megabyte11.hypersuck.domain.catalog.VerifiedTweaksCatalog
import com.megabyte11.hypersuck.domain.model.TweakBackend
import com.megabyte11.hypersuck.domain.model.TweakItem
import java.time.Instant

class OptimizationRepository(
    private val shell: ShizukuShellClient,
    private val snapshotManager: SnapshotManager
) {

    suspend fun readAllTweakStates(): Map<String, Boolean> {
        val sb = StringBuilder()
        sb.appendLine("DOZE_WL=\$(dumpsys deviceidle whitelist | grep '^user,')")
        VerifiedTweaksCatalog.allTweaks.forEach { t ->
            val readCmd = when (t.backend) {
                TweakBackend.SETTINGS_GLOBAL -> "settings get global ${t.key}"
                TweakBackend.SETTINGS_SECURE -> "settings get secure ${t.key}"
                TweakBackend.SETTINGS_SYSTEM -> "settings get system ${t.key}"
                TweakBackend.DEVICE_CONFIG -> "device_config get ${t.namespace} ${t.key}"
                TweakBackend.SYSPROP -> "getprop ${t.key}"
                TweakBackend.DOZE_REMOVE -> "echo \"\$DOZE_WL\" | grep -q '${t.key}' && echo whitelisted || echo removed"
            }
            sb.appendLine("echo \"${t.id}=\$($readCmd)\"")
        }

        val res = shell.exec(sb.toString())
        val map = mutableMapOf<String, Boolean>()
        val rawMap = res.stdout.lines()
            .filter { it.contains("=") }
            .associate {
                val i = it.indexOf('=')
                it.substring(0, i).trim() to it.substring(i + 1).trim()
            }

        VerifiedTweaksCatalog.allTweaks.forEach { t ->
            val current = rawMap[t.id].orEmpty()
            val normalized = if (current == "null") "" else current
            map[t.id] = normalized == t.optimizedValue
        }
        return map
    }

    suspend fun ensureOriginalSnapshot(deviceModel: String, osVersion: String): Boolean {
        if (snapshotManager.hasSnapshot()) return false
        val settingsMap = mutableMapOf<String, String?>()
        val dcMap = mutableMapOf<String, String?>()
        val propMap = mutableMapOf<String, String?>()

        val sb = StringBuilder()
        VerifiedTweaksCatalog.allTweaks.forEach { t ->
            val cmd = when (t.backend) {
                TweakBackend.SETTINGS_GLOBAL -> "settings get global ${t.key}"
                TweakBackend.SETTINGS_SECURE -> "settings get secure ${t.key}"
                TweakBackend.SETTINGS_SYSTEM -> "settings get system ${t.key}"
                TweakBackend.DEVICE_CONFIG -> "device_config get ${t.namespace} ${t.key}"
                TweakBackend.SYSPROP -> "getprop ${t.key}"
                TweakBackend.DOZE_REMOVE -> null
            }
            if (cmd != null) sb.appendLine("echo \"${t.id}=\$($cmd)\"")
        }
        val res = shell.exec(sb.toString())
        val raw = res.stdout.lines().filter { it.contains("=") }.associate {
            val i = it.indexOf('=')
            it.substring(0, i).trim() to it.substring(i + 1).trim()
        }

        VerifiedTweaksCatalog.allTweaks.forEach { t ->
            val v = raw[t.id]
            when (t.backend) {
                TweakBackend.SETTINGS_GLOBAL -> settingsMap["global:${t.key}"] = v
                TweakBackend.SETTINGS_SECURE -> settingsMap["secure:${t.key}"] = v
                TweakBackend.SETTINGS_SYSTEM -> settingsMap["system:${t.key}"] = v
                TweakBackend.DEVICE_CONFIG -> dcMap["${t.namespace}:${t.key}"] = v
                TweakBackend.SYSPROP -> propMap[t.key] = v
                TweakBackend.DOZE_REMOVE -> Unit
            }
        }

        val snap = BackupSnapshot(
            createdAtIso = Instant.now().toString(),
            deviceModel = deviceModel,
            osVersion = osVersion,
            settingsValues = settingsMap,
            deviceConfigValues = dcMap,
            propValues = propMap
        )
        return snapshotManager.saveIfMissing(snap)
    }

    suspend fun applyTweak(tweak: TweakItem, enableOptimized: Boolean): Boolean {
        val target = if (enableOptimized) tweak.optimizedValue else tweak.defaultValue
        val before = readSingleRaw(tweak)
        val cmd = buildWriteCommand(tweak, target, enableOptimized)
        val res = shell.exec(cmd)
        val after = readSingleRaw(tweak)
        val verified = after == target
        if (verified) {
            DebugLogger.ok("Tweak", "${tweak.id} (${tweak.key}): '$before' -> '$after' [VERIFICADO]")
        } else {
            DebugLogger.warn("Tweak", "${tweak.id} (${tweak.key}): '$before' -> '$after' (esperado='$target', exit=${res.exitCode}, err=${res.stderr.take(80)})")
        }
        return verified
    }

    private suspend fun readSingleRaw(t: TweakItem): String {
        val readCmd = when (t.backend) {
            TweakBackend.SETTINGS_GLOBAL -> "settings get global ${t.key}"
            TweakBackend.SETTINGS_SECURE -> "settings get secure ${t.key}"
            TweakBackend.SETTINGS_SYSTEM -> "settings get system ${t.key}"
            TweakBackend.DEVICE_CONFIG -> "device_config get ${t.namespace} ${t.key}"
            TweakBackend.SYSPROP -> "getprop ${t.key}"
            TweakBackend.DOZE_REMOVE -> "dumpsys deviceidle whitelist | grep -q '^user,${t.key},' && echo whitelisted || echo removed"
        }
        val raw = shell.exec(readCmd).stdout.trim()
        return if (raw == "null") "" else raw
    }

    suspend fun applyTweakBatch(tweakIds: List<String>, enableOptimized: Boolean = true): Pair<Int, Int> {
        val items = VerifiedTweaksCatalog.allTweaks.filter { it.id in tweakIds }
        if (items.isEmpty()) return 0 to 0

        val sb = StringBuilder()
        items.forEach { t ->
            val target = if (enableOptimized) t.optimizedValue else t.defaultValue
            sb.appendLine(buildWriteCommand(t, target, enableOptimized))
        }
        // Also apply companion keys when applying telemetry/display batches
        if (enableOptimized) {
            if ("security_reports" in tweakIds) {
                sb.appendLine("settings put secure upload_log_pref 0")
                sb.appendLine("settings put secure upload_debug_log_pref 0")
            }
            if ("disable_bubbles" in tweakIds) {
                sb.appendLine("settings put secure miui_bubbles_notification_switch 0")
            }
            if ("adaptive_refresh" in tweakIds) {
                sb.appendLine("settings put system is_smart_fps 1")
            }
            if ("sys_app_auto_update" in tweakIds) {
                sb.appendLine("settings put secure auto_download 0")
                sb.appendLine("settings put secure auto_update 0")
            }
            if ("smart_illuminate" in tweakIds) {
                sb.appendLine("settings put global ambient_tilt_to_wake 0")
                sb.appendLine("settings put global ambient_touch_to_wake 0")
            }
            if ("screensaver_off" in tweakIds) {
                sb.appendLine("settings put secure screensaver_activate_on_dock 0")
            }
        }
        shell.exec(sb.toString())

        val verified = readAllTweakStates()
        val matched = items.count { verified[it.id] == enableOptimized }
        val failedIds = items.filter { verified[it.id] != enableOptimized }.map { it.id }
        DebugLogger.info("Batch", "Aplicado lote ${items.size} ajustes: $matched OK | no verificados=$failedIds")
        return matched to items.size
    }

    suspend fun setPrivateDns(mode: String, hostname: String = ""): Boolean {
        val cmd = if (mode == "hostname" && hostname.isNotBlank()) {
            "settings put global private_dns_mode hostname\nsettings put global private_dns_specifier '$hostname'"
        } else {
            "settings put global private_dns_mode $mode"
        }
        return shell.exec(cmd).isSuccess
    }

    suspend fun setScreenTimeout(timeoutMs: Int): Boolean {
        return shell.exec("settings put system screen_off_timeout $timeoutMs").isSuccess
    }

    suspend fun restoreFromBackup(): Result<Int> {
        val snap = snapshotManager.loadSnapshot()
            ?: return Result.failure(IllegalStateException("No existe un Backup previo guardado todavía."))

        val sb = StringBuilder()
        var count = 0
        snap.settingsValues.forEach { (compoundKey, value) ->
            val table = compoundKey.substringBefore(":")
            val key = compoundKey.substringAfter(":")
            if (value == null || value == "null") {
                sb.appendLine("settings delete $table $key")
            } else {
                sb.appendLine("settings put $table $key '${value.replace("'", "'\\''")}'")
            }
            count++
        }
        snap.deviceConfigValues.forEach { (compoundKey, value) ->
            val ns = compoundKey.substringBefore(":")
            val key = compoundKey.substringAfter(":")
            if (!value.isNullOrBlank() && value != "null") {
                sb.appendLine("device_config put $ns $key '$value'")
                count++
            }
        }
        snap.propValues.forEach { (key, value) ->
            if (!value.isNullOrBlank()) {
                sb.appendLine("setprop $key '$value'")
                count++
            }
        }
        val res = shell.exec(sb.toString())
        return if (res.isSuccess) Result.success(count) else Result.failure(RuntimeException(res.stderr))
    }

    fun hasBackup(): Boolean = snapshotManager.hasSnapshot()

    fun backupDate(): String? = snapshotManager.loadSnapshot()?.createdAtIso

    private fun buildWriteCommand(tweak: TweakItem, value: String, enableOptimized: Boolean): String {
        val escaped = value.replace("'", "'\\''")
        return when (tweak.backend) {
            TweakBackend.SETTINGS_GLOBAL -> "settings put global ${tweak.key} '$escaped'"
            TweakBackend.SETTINGS_SECURE -> "settings put secure ${tweak.key} '$escaped'"
            TweakBackend.SETTINGS_SYSTEM -> "settings put system ${tweak.key} '$escaped'"
            TweakBackend.DEVICE_CONFIG -> "device_config put ${tweak.namespace} ${tweak.key} '$escaped'"
            TweakBackend.SYSPROP -> "setprop ${tweak.key} '$escaped'"
            TweakBackend.DOZE_REMOVE -> {
                val sign = if (enableOptimized) "-" else "+"
                "dumpsys deviceidle whitelist ${sign}${tweak.key}"
            }
        }
    }
}
