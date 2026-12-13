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
    companion object {
        private val ADSERVICES_FLAGS = listOf(
            "global_kill_switch" to "true",
            "adservice_enabled" to "false",
            "adservice_system_service_enabled" to "false",
            "adid_kill_switch" to "true",
            "cobalt_logging_enabled" to "false",
            "cobalt_operational_logging_enabled" to "false",
            "background_jobs_logging_kill_switch" to "true",
            "adservice_error_logging_enabled" to "false"
        )
    }

    /**
     * Fast 1-pass bulk reader (~180 ms for all 40+ verified controls).
     */
    suspend fun readAllTweakStates(): Map<String, Boolean> {
        val containPkgs = VerifiedTweaksCatalog.allTweaks
            .filter { it.backend == TweakBackend.APPOPS_CONTAIN }
            .map { it.key }
            .distinct()

        val containChecks = containPkgs.joinToString("\n") { pkg ->
            "echo \"$pkg=\$(cmd appops get $pkg RUN_ANY_IN_BACKGROUND 2>/dev/null | grep -oE 'allow|ignore|deny' | head -n1)\""
        }

        val script = """
            echo "<<<GLOBAL>>>"
            settings list global
            echo "<<<SECURE>>>"
            settings list secure
            echo "<<<SYSTEM>>>"
            settings list system
            echo "<<<DC>>>"
            device_config list activity_manager
            echo "<<<DCO>>>"
            cmd device_config list_local_overrides 2>/dev/null
            echo "<<<DOZE>>>"
            cmd deviceidle whitelist 2>/dev/null | grep '^user,'
            echo "<<<PROPS>>>"
            echo "persist.traced.enable=${'$'}(getprop persist.traced.enable)"
            echo "persist.log.tag=${'$'}(getprop persist.log.tag)"
            echo "<<<APPOPS>>>"
            $containChecks
        """.trimIndent()

        val res = shell.exec(script)
        val globalMap = mutableMapOf<String, String>()
        val secureMap = mutableMapOf<String, String>()
        val systemMap = mutableMapOf<String, String>()
        val dcMap = mutableMapOf<String, String>()
        val dcoMap = mutableMapOf<String, String>()
        val propMap = mutableMapOf<String, String>()
        val appOpsMap = mutableMapOf<String, String>()
        val dozeLines = mutableListOf<String>()

        var section = ""
        res.stdout.lines().forEach { line ->
            when (line.trim()) {
                "<<<GLOBAL>>>" -> section = "G"
                "<<<SECURE>>>" -> section = "S"
                "<<<SYSTEM>>>" -> section = "Y"
                "<<<DC>>>" -> section = "D"
                "<<<DCO>>>" -> section = "O"
                "<<<DOZE>>>" -> section = "Z"
                "<<<PROPS>>>" -> section = "P"
                "<<<APPOPS>>>" -> section = "A"
                else -> {
                    if (section == "Z") {
                        dozeLines.add(line)
                    } else {
                        val i = line.indexOf('=')
                        if (i > 0) {
                            val k = line.substring(0, i).trim()
                            val v = line.substring(i + 1).trim().let { if (it == "null") "" else it }
                            when (section) {
                                "G" -> globalMap[k] = v
                                "S" -> secureMap[k] = v
                                "Y" -> systemMap[k] = v
                                "D" -> dcMap[k] = v
                                "O" -> dcoMap[k] = v
                                "P" -> propMap[k] = v
                                "A" -> appOpsMap[k] = v
                            }
                        }
                    }
                }
            }
        }
        val dozeBlob = dozeLines.joinToString("\n")

        val map = mutableMapOf<String, Boolean>()
        VerifiedTweaksCatalog.allTweaks.forEach { t ->
            val current = when (t.backend) {
                TweakBackend.SETTINGS_GLOBAL -> globalMap[t.key].orEmpty()
                TweakBackend.SETTINGS_SECURE -> secureMap[t.key].orEmpty()
                TweakBackend.SETTINGS_SYSTEM -> systemMap[t.key].orEmpty()
                TweakBackend.DEVICE_CONFIG -> dcMap[t.key].orEmpty()
                TweakBackend.DEVICE_CONFIG_OVERRIDE -> dcoMap["${t.namespace}/${t.key}"]
                    ?: dcMap[t.key].orEmpty()
                TweakBackend.SYSPROP -> propMap[t.key].orEmpty()
                TweakBackend.DOZE_REMOVE -> if (dozeBlob.contains(",${t.key},")) "whitelisted" else "removed"
                TweakBackend.APPOPS_CONTAIN -> {
                    val mode = appOpsMap[t.key].orEmpty()
                    if (mode == "ignore" || mode == "deny") "contained" else "allowed"
                }
            }
            map[t.id] = current == t.optimizedValue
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
                TweakBackend.DEVICE_CONFIG, TweakBackend.DEVICE_CONFIG_OVERRIDE ->
                    "cmd device_config get ${t.namespace} ${t.key}"
                TweakBackend.SYSPROP -> "getprop ${t.key}"
                TweakBackend.DOZE_REMOVE, TweakBackend.APPOPS_CONTAIN -> null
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
                TweakBackend.DEVICE_CONFIG, TweakBackend.DEVICE_CONFIG_OVERRIDE ->
                    dcMap["${t.namespace}:${t.key}"] = v
                TweakBackend.SYSPROP -> propMap[t.key] = v
                TweakBackend.DOZE_REMOVE, TweakBackend.APPOPS_CONTAIN -> Unit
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
        val cmd = buildFullCommandWithCompanions(tweak, target, enableOptimized)
        val res = shell.exec(cmd)
        val after = readSingleRaw(tweak)
        val verified = if (tweak.backend == TweakBackend.DEVICE_CONFIG_OVERRIDE && !enableOptimized) {
            after != tweak.optimizedValue
        } else {
            after == target
        }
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
            TweakBackend.DEVICE_CONFIG -> "cmd device_config get ${t.namespace} ${t.key}"
            TweakBackend.DEVICE_CONFIG_OVERRIDE ->
                "cmd device_config list_local_overrides 2>/dev/null | grep '^${t.namespace}/${t.key}=' | head -n1 | cut -d'=' -f2"
            TweakBackend.SYSPROP -> "getprop ${t.key}"
            TweakBackend.DOZE_REMOVE ->
                "cmd deviceidle whitelist 2>/dev/null | grep -q '^user,${t.key},' && echo whitelisted || echo removed"
            TweakBackend.APPOPS_CONTAIN ->
                "cmd appops get ${t.key} RUN_ANY_IN_BACKGROUND 2>/dev/null | grep -qE 'ignore|deny' && echo contained || echo allowed"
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
            sb.appendLine(buildFullCommandWithCompanions(t, target, enableOptimized))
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
            sb.appendLine("cmd device_config clear_override $ns $key 2>/dev/null")
            if (!value.isNullOrBlank() && value != "null") {
                sb.appendLine("cmd device_config put $ns $key '$value'")
                count++
            }
        }
        // Clear AdServices overrides cleanly on full restore
        ADSERVICES_FLAGS.forEach { (flag, _) ->
            sb.appendLine("cmd device_config clear_override adservices $flag 2>/dev/null")
        }
        // Restore contained system daemons to default allow
        listOf(
            "com.xiaomi.xmsf",
            "com.miui.powerinsight",
            "com.google.android.as",
            "com.google.android.as.oss"
        ).forEach { pkg ->
            sb.appendLine("cmd appops set $pkg RUN_ANY_IN_BACKGROUND allow 2>/dev/null")
            sb.appendLine("cmd appops set $pkg WAKE_LOCK allow 2>/dev/null")
            sb.appendLine("cmd appops set $pkg SCHEDULE_EXACT_ALARM default 2>/dev/null")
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

    private fun buildFullCommandWithCompanions(tweak: TweakItem, value: String, enableOptimized: Boolean): String {
        val sb = StringBuilder()
        sb.appendLine(buildWriteCommand(tweak, value, enableOptimized))

        when (tweak.id) {
            "adservices_kill_switch" -> {
                ADSERVICES_FLAGS.forEach { (flag, optVal) ->
                    if (flag != tweak.key) {
                        if (enableOptimized) {
                            sb.appendLine("cmd device_config override adservices $flag '$optVal'")
                        } else {
                            sb.appendLine("cmd device_config clear_override adservices $flag")
                        }
                    }
                }
            }
            "phantom_procs_off" -> {
                val legacy = if (enableOptimized) "false" else "true"
                sb.appendLine("settings put global settings_enable_monitor_phantom_procs $legacy")
            }
            "assist_screen_scan_off" -> {
                val v = if (enableOptimized) "0" else "1"
                sb.appendLine("settings put secure assist_structure_enabled $v")
            }
            "touch_timeouts_fast" -> {
                val v = if (enableOptimized) "250" else "300"
                sb.appendLine("settings put secure multi_press_timeout $v")
            }
            "security_reports" -> {
                val v = if (enableOptimized) "0" else "1"
                sb.appendLine("settings put system send_security_reports $v")
                sb.appendLine("settings put secure upload_log_pref $v")
                sb.appendLine("settings put secure upload_debug_log_pref $v")
            }
            "disable_bubbles" -> {
                val v = if (enableOptimized) "0" else "1"
                sb.appendLine("settings put secure miui_bubbles_notification_switch $v")
            }
            "adaptive_refresh" -> {
                if (enableOptimized) sb.appendLine("settings put system is_smart_fps 1")
            }
            "sys_app_auto_update" -> {
                val v = if (enableOptimized) "0" else "1"
                sb.appendLine("settings put secure auto_download $v")
                sb.appendLine("settings put secure auto_update $v")
            }
            "smart_illuminate" -> {
                val v = if (enableOptimized) "0" else "1"
                sb.appendLine("settings put global ambient_tilt_to_wake $v")
                sb.appendLine("settings put global ambient_touch_to_wake $v")
            }
            "screensaver_off" -> {
                val v = if (enableOptimized) "0" else "1"
                sb.appendLine("settings put secure screensaver_activate_on_dock $v")
            }
            "contain_xmsf" -> {
                val sign = if (enableOptimized) "-" else "+"
                sb.appendLine("cmd deviceidle whitelist ${sign}com.xiaomi.xmsf 2>/dev/null")
                if (enableOptimized) {
                    sb.appendLine("am set-standby-bucket --user 0 com.xiaomi.xmsf 40 2>/dev/null")
                }
            }
            "contain_android_as" -> {
                val bgMode = if (enableOptimized) "ignore" else "allow"
                val alMode = if (enableOptimized) "ignore" else "default"
                sb.appendLine("cmd appops set com.google.android.as.oss RUN_ANY_IN_BACKGROUND $bgMode 2>/dev/null")
                sb.appendLine("cmd appops set com.google.android.as.oss WAKE_LOCK $bgMode 2>/dev/null")
                sb.appendLine("cmd appops set com.google.android.as.oss SCHEDULE_EXACT_ALARM $alMode 2>/dev/null")
            }
        }
        return sb.toString().trim()
    }

    private fun buildWriteCommand(tweak: TweakItem, value: String, enableOptimized: Boolean): String {
        val escaped = value.replace("'", "'\\''")
        return when (tweak.backend) {
            TweakBackend.SETTINGS_GLOBAL -> "settings put global ${tweak.key} '$escaped'"
            TweakBackend.SETTINGS_SECURE -> "settings put secure ${tweak.key} '$escaped'"
            TweakBackend.SETTINGS_SYSTEM -> "settings put system ${tweak.key} '$escaped'"
            TweakBackend.DEVICE_CONFIG -> "cmd device_config put ${tweak.namespace} ${tweak.key} '$escaped'"
            TweakBackend.DEVICE_CONFIG_OVERRIDE -> {
                if (enableOptimized) {
                    "cmd device_config override ${tweak.namespace} ${tweak.key} '$escaped'"
                } else {
                    "cmd device_config clear_override ${tweak.namespace} ${tweak.key}"
                }
            }
            TweakBackend.SYSPROP -> "setprop ${tweak.key} '$escaped'"
            TweakBackend.DOZE_REMOVE -> {
                val sign = if (enableOptimized) "-" else "+"
                "cmd deviceidle whitelist ${sign}${tweak.key}"
            }
            TweakBackend.APPOPS_CONTAIN -> {
                val bgMode = if (enableOptimized) "ignore" else "allow"
                val alMode = if (enableOptimized) "ignore" else "default"
                """
                cmd appops set ${tweak.key} RUN_ANY_IN_BACKGROUND $bgMode
                cmd appops set ${tweak.key} WAKE_LOCK $bgMode
                cmd appops set ${tweak.key} SCHEDULE_EXACT_ALARM $alMode
                """.trimIndent()
            }
        }
    }
}
