package com.megabyte11.hypersuck.data.repository

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import com.megabyte11.hypersuck.core.debug.DebugLogger
import com.megabyte11.hypersuck.core.shizuku.ShizukuShellClient
import com.megabyte11.hypersuck.domain.model.CompiledAppInfo
import com.megabyte11.hypersuck.domain.model.GameEntry

class GamingStorageRepository(
    private val context: Context,
    private val shell: ShizukuShellClient
) {
    companion object {
        private val TURBO_SCHED_BLOAT = setOf(
            "com.alibaba.aliexpresshd",
            "com.pinterest",
            "cn.wps.moffice_eng",
            "com.lazada.android",
            "com.zzkko",
            "com.truecaller",
            "in.mohalla.sharechat"
        )
    }

    suspend fun loadGames(): List<GameEntry> {
        val pm = context.packageManager
        val optInRaw = shell.exec("settings get global updatable_driver_production_opt_in_apps").stdout
        val optInSet = optInRaw.split(",").map { it.trim() }.filter { it.isNotBlank() && it != "null" }.toSet()

        val turboSet = shell.exec("settings get system turbo_sched_core_app_list").stdout
            .split(",", ":").map { it.trim() }.filter { it.isNotBlank() && it != "null" }.toSet()

        val anglePkgs = shell.exec("settings get global angle_gl_driver_selection_pkgs").stdout
            .split(",").map { it.trim() }.filter { it.isNotBlank() && it != "null" }
        val angleVals = shell.exec("settings get global angle_gl_driver_selection_values").stdout
            .split(",").map { it.trim() }
        val angleEnabledSet = anglePkgs.zip(angleVals).filter { it.second == "angle" }.map { it.first }.toSet()

        val candidateApps = pm.getInstalledApplications(PackageManager.GET_META_DATA)
            .filter { app ->
                val isUser = (app.flags and ApplicationInfo.FLAG_SYSTEM) == 0
                val isGameCat = app.category == ApplicationInfo.CATEGORY_GAME
                val isKnown = app.packageName in AppContainmentRepository.KNOWN_GAME_PACKAGES || app.packageName in optInSet
                isUser && (isGameCat || isKnown)
            }
            .sortedBy { pm.getApplicationLabel(it).toString().lowercase() }

        val sb = StringBuilder()
        candidateApps.forEach { app ->
            val p = app.packageName
            sb.appendLine("echo \"MODE|$p|\$(cmd game list-modes $p 2>/dev/null | grep -oE 'current mode: [a-z]+' | sed 's/current mode: //')\"")
            sb.appendLine("echo \"CFG|$p|\$(cmd game list-configs $p 2>/dev/null | grep -oE 'Scaling:[^,]+,.*Fps:[0-9]+' | head -n1)\"")
            sb.appendLine("echo \"AOT|$p|\$(dumpsys package $p 2>/dev/null | grep -m1 'arm64:' | sed 's/.*\\[status=//;s/\\].*//')\"")
        }
        val out = if (sb.isNotEmpty()) shell.exec(sb.toString()).stdout else ""
        val modeMap = mutableMapOf<String, String>()
        val cfgMap = mutableMapOf<String, String>()
        val aotMap = mutableMapOf<String, String>()
        out.lines().forEach { line ->
            val parts = line.split("|")
            if (parts.size >= 3) {
                when (parts[0]) {
                    "MODE" -> modeMap[parts[1]] = parts[2].ifBlank { "standard" }
                    "CFG" -> cfgMap[parts[1]] = parts[2]
                    "AOT" -> aotMap[parts[1]] = parts[2].trim().ifBlank { "verify" }
                }
            }
        }

        return candidateApps.map { app ->
            val p = app.packageName
            val rawCfg = cfgMap[p].orEmpty()
            val downscaleLabel = when {
                rawCfg.contains("Scaling:0.80") -> "0.80 (~976p)"
                rawCfg.contains("Scaling:0.85") -> "0.85 (~1080p)"
                rawCfg.contains("Scaling:0.90") -> "0.90 (~1100p)"
                rawCfg.contains("Fps:60") -> "Nativo · 60 FPS"
                rawCfg.contains("Fps:90") -> "Nativo · 90 FPS"
                else -> "Nativo (100 %)"
            }
            GameEntry(
                packageName = p,
                label = pm.getApplicationLabel(app).toString(),
                mtkDriverEnabled = p in optInSet,
                angleEnabled = p in angleEnabledSet,
                gameMode = modeMap[p] ?: "standard",
                downscaleInfo = downscaleLabel,
                aotStatus = aotMap[p] ?: "verify",
                inTurboSched = p in turboSet
            )
        }
    }

    suspend fun toggleMtkGameDriver(packageName: String, enable: Boolean): Boolean {
        val drvPkg = shell.exec("getprop ro.gfx.driver.0").stdout.trim().ifBlank { "ro.gfx.driver.0" }
        val current = shell.exec("settings get global updatable_driver_production_opt_in_apps").stdout
            .split(",").map { it.trim() }.filter { it.isNotBlank() && it != "null" }.toMutableSet()
        if (enable) current.add(packageName) else current.remove(packageName)
        val joined = current.joinToString(",")
        val ok = shell.exec("settings put global updatable_driver_production_opt_in_apps '$joined'").isSuccess
        if (enable) {
            syncPerfProcGameList(listOf(packageName))
            syncTurboSchedCoreAppList(listOf(packageName))
        }
        DebugLogger.ok("Gaming", "$drvPkg $packageName -> enable=$enable (ok=$ok)")
        return ok
    }

    suspend fun enableMtkGameDriverForAll(packages: List<String>): Boolean {
        val joined = packages.distinct().joinToString(",")
        val ok = shell.exec("settings put global updatable_driver_production_opt_in_apps '$joined'").isSuccess
        syncPerfProcGameList(packages)
        syncTurboSchedCoreAppList(packages)
        return ok
    }

    /**
     * Injects installed games/emulators into HyperOS native perf_proc_game_List
     * (preserving existing stock entries) so perf_shielder_Proc protects them during gameplay.
     */
    private suspend fun syncPerfProcGameList(packages: List<String>) {
        if (packages.isEmpty()) return
        val existing = shell.exec("settings get system perf_proc_game_List").stdout
            .split(",").map { it.trim() }.filter { it.isNotBlank() && it != "null" }.toMutableList()
        packages.forEach { pkg ->
            if (pkg !in existing) existing.add(pkg)
        }
        val joined = existing.joinToString(",")
        shell.exec("settings put system perf_proc_game_List '$joined'")
        DebugLogger.ok("Gaming", "perf_proc_game_List sincronizado (${existing.size} juegos protegidos)")
    }

    /**
     * Cleans commercial bloatware from system.turbo_sched_core_app_list and injects user's games
     * so TurboSched v2 assigns prime/big cores cleanly (configure-once, zero Game Launcher).
     */
    private suspend fun syncTurboSchedCoreAppList(packages: List<String>) {
        if (packages.isEmpty()) return
        val raw = shell.exec("settings get system turbo_sched_core_app_list").stdout.trim()
        val sep = if (raw.contains(":")) ":" else ","
        val cleaned = raw.split(",", ":")
            .map { it.trim() }
            .filter { it.isNotBlank() && it != "null" && it !in TURBO_SCHED_BLOAT }
            .toMutableList()
        packages.forEach { pkg ->
            if (pkg !in cleaned) cleaned.add(pkg)
        }
        val joined = cleaned.joinToString(sep)
        shell.exec("settings put system turbo_sched_core_app_list '$joined'")
        DebugLogger.ok("Gaming", "turbo_sched_core_app_list limpio e inyectado (${cleaned.size} paquetes)")
    }

    suspend fun toggleFixedPerformanceMode(enable: Boolean): Boolean {
        val res = shell.exec("cmd power set-fixed-performance-mode-enabled $enable")
        DebugLogger.info("Gaming", "FixedPerformanceMode -> $enable (exit=${res.exitCode})")
        return res.isSuccess
    }

    suspend fun openHiddenPowerModeMenu(): Boolean {
        val res = shell.exec("am start -n com.android.settings/com.android.settings.fuelgauge.PowerModeSettings")
        DebugLogger.info("Gaming", "PowerModeSettings launch exit=${res.exitCode}")
        return res.isSuccess
    }

    suspend fun toggleAngleForPackage(packageName: String, enable: Boolean): Boolean {
        val pkgs = shell.exec("settings get global angle_gl_driver_selection_pkgs").stdout
            .split(",").map { it.trim() }.filter { it.isNotBlank() && it != "null" }.toMutableList()
        val vals = shell.exec("settings get global angle_gl_driver_selection_values").stdout
            .split(",").map { it.trim() }.filter { it.isNotBlank() && it != "null" }.toMutableList()

        val map = linkedMapOf<String, String>()
        pkgs.forEachIndexed { idx, pkg ->
            map[pkg] = vals.getOrElse(idx) { "default" }
        }
        if (enable) {
            map[packageName] = "angle"
        } else {
            map.remove(packageName)
        }
        val newPkgs = map.keys.joinToString(",")
        val newVals = map.values.joinToString(",")
        val res = shell.exec(
            """
            settings put global angle_gl_driver_selection_pkgs '$newPkgs'
            settings put global angle_gl_driver_selection_values '$newVals'
            """.trimIndent()
        )
        return res.isSuccess
    }

    suspend fun applyCmdGameProfile(packageName: String, downscale: String, fps: Int): Pair<Boolean, String> {
        val dsArg = if (downscale == "disable") "--downscale disable" else "--downscale $downscale"
        val res = shell.exec("cmd game set --mode 4 $dsArg --fps $fps $packageName")
        if (!res.isSuccess && res.exitCode == 255) {
            return false to "Esta app no declara categoría de juego en Android; cmd game solo aplica a juegos oficiales."
        }
        return res.isSuccess to res.combinedOutput.ifBlank {
            if (downscale == "disable") "Restaurado a Nativo 100 %." else "Perfil aplicado ($downscale · $fps FPS)."
        }
    }

    suspend fun runFstrimAndArtCleanup(): String {
        val cleanup = shell.exec("pm art cleanup")
        val trim = shell.exec("sm idle-maint run")
        val freedLine = cleanup.combinedOutput.ifBlank { "ART verificado" }
        val trimLine = if (trim.isSuccess) "fstrim flash completado" else "fstrim: ${trim.stderr}"
        DebugLogger.ok("Storage", "$freedLine | $trimLine")
        return "$freedLine · $trimLine"
    }

    suspend fun disableMemoryExtension(): Boolean {
        return shell.exec("settings put global isExternalRamOn 0").isSuccess
    }

    suspend fun removeGhostUser999(): Pair<Boolean, String> {
        val res = shell.exec("pm remove-user 999")
        return res.isSuccess to res.combinedOutput.ifBlank { "Usuario fantasma 999 eliminado." }
    }

    suspend fun loadCompiledAppsStatus(): List<CompiledAppInfo> {
        val pm = context.packageManager
        val userApps = pm.getInstalledApplications(PackageManager.GET_META_DATA)
            .filter { (it.flags and ApplicationInfo.FLAG_SYSTEM) == 0 }
            .sortedBy { pm.getApplicationLabel(it).toString().lowercase() }
            .take(40)

        val sb = StringBuilder()
        userApps.forEach { app ->
            val p = app.packageName
            sb.appendLine("echo \"$p|\$(dumpsys package $p | grep -m1 'arm64:' | sed 's/.*\\[status=//;s/\\].*//')\"")
        }
        val out = shell.exec(sb.toString()).stdout
        val map = out.lines().filter { it.contains("|") }.associate {
            it.substringBefore("|") to it.substringAfter("|").trim().ifBlank { "native" }
        }
        return userApps.map { app ->
            CompiledAppInfo(
                packageName = app.packageName,
                label = pm.getApplicationLabel(app).toString(),
                status = map[app.packageName] ?: "verify"
            )
        }
    }

    suspend fun compilePackage(packageName: String, mode: String): Pair<Boolean, String> {
        val res = shell.exec("cmd package compile -m $mode -f $packageName")
        return res.isSuccess to res.combinedOutput.ifBlank { "Compilado ($mode)." }
    }
}
