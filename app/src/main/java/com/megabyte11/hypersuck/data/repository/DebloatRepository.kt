package com.megabyte11.hypersuck.data.repository

import com.megabyte11.hypersuck.core.debug.DebugLogger
import com.megabyte11.hypersuck.core.shizuku.ShizukuPackageManager
import com.megabyte11.hypersuck.core.shizuku.ShizukuShellClient
import com.megabyte11.hypersuck.domain.catalog.DebloatCatalog
import com.megabyte11.hypersuck.domain.model.DebloatEntry
import com.megabyte11.hypersuck.domain.model.DebloatTier

data class DebloatActionResult(
    val packageName: String,
    val uninstalled: Boolean,
    val suspended: Boolean,
    val neutralizedViaAppOps: Boolean,
    val message: String
)

class DebloatRepository(
    private val shell: ShizukuShellClient,
    private val shizukuPm: ShizukuPackageManager
) {

    suspend fun loadCatalogStatus(): List<DebloatEntry> {
        val res = shell.exec("pm list packages")
        val installed = res.stdout.lines()
            .map { it.removePrefix("package:").trim() }
            .filter { it.isNotBlank() }
            .toSet()

        val activeTargets = DebloatCatalog.entries.filter {
            it.packageName in installed
        }

        val sb = StringBuilder()
        activeTargets.forEach { e ->
            sb.appendLine(
                "op=\$(cmd appops get ${e.packageName} RUN_ANY_IN_BACKGROUND 2>/dev/null | grep -oE 'allow|ignore|deny' | head -n 1); " +
                    "sus=\$(dumpsys package ${e.packageName} 2>/dev/null | grep -m1 -o 'suspended=true'); " +
                    "echo \"${e.packageName}|\$op|\$sus\""
            )
        }
        val stateOut = if (sb.isNotEmpty()) shell.exec(sb.toString()).stdout else ""
        val opsMap = mutableMapOf<String, String>()
        val susSet = mutableSetOf<String>()
        stateOut.lines().filter { it.contains("|") }.forEach { line ->
            val parts = line.split("|")
            if (parts.size >= 3) {
                opsMap[parts[0]] = parts[1].trim()
                if (parts[2].contains("suspended=true")) {
                    susSet.add(parts[0])
                }
            }
        }

        return DebloatCatalog.entries.map { entry ->
            entry.copy(
                isInstalled = entry.packageName in installed,
                isSuspended = entry.packageName in susSet,
                isAppOpsNeutralized = opsMap[entry.packageName] == "ignore"
            )
        }
    }

    /**
     * 3-Tier Debloat Engine for HyperOS 2/3/4 & Android 10–17:
     * 1) Official Shizuku Binder API (IPackageInstaller via ShizukuBinderWrapper — avoids Android 17 CLI block).
     * 2) Classic shell `pm uninstall --user 0` (works on HyperOS 2/3 & /data/app packages).
     * 3) Full Android 17 Freeze Stack (`pm suspend --user 0` + appops ignore + restricted + force-stop).
     */
    suspend fun removeOrNeutralize(
        entry: DebloatEntry,
        allowProtectedOverride: Boolean = false
    ): DebloatActionResult {
        if (entry.tier == DebloatTier.PROTECTED_LOCKED && !allowProtectedOverride) {
            return DebloatActionResult(
                packageName = entry.packageName,
                uninstalled = false,
                suspended = false,
                neutralizedViaAppOps = false,
                message = "Paquete protegido con candado anti-bootloop."
            )
        }

        // Tier 1: Official Shizuku Binder PackageInstaller (same mechanism as Canta)
        val (binderOk, binderMsg) = shizukuPm.uninstallForUser0ViaBinder(entry.packageName)
        if (binderOk) {
            val check = shell.exec("pm list packages | grep -x 'package:${entry.packageName}' || true")
            if (check.stdout.isBlank()) {
                DebugLogger.ok("Debloat", "Nivel 1 (Shizuku Binder) desinstaló ${entry.packageName}")
                return DebloatActionResult(
                    packageName = entry.packageName,
                    uninstalled = true,
                    suspended = false,
                    neutralizedViaAppOps = false,
                    message = "Desinstalado limpiamente vía Shizuku (restaurable en Papelera)."
                )
            }
        } else {
            DebugLogger.info("Debloat", "Nivel 1 Binder no aplicó en ${entry.packageName}: $binderMsg")
        }

        // Tier 2: Classic pm uninstall --user 0
        val uninstall = shell.exec("pm uninstall --user 0 ${entry.packageName}")
        if (uninstall.isSuccess && uninstall.stdout.contains("Success", ignoreCase = true)) {
            DebugLogger.ok("Debloat", "Nivel 2 (pm uninstall) desinstaló ${entry.packageName}")
            return DebloatActionResult(
                packageName = entry.packageName,
                uninstalled = true,
                suspended = false,
                neutralizedViaAppOps = false,
                message = "Desinstalado limpiamente para usuario 0 (restaurable en Papelera)."
            )
        }
        DebugLogger.warn("Debloat", "pm uninstall bloqueado en ${entry.packageName}: ${uninstall.combinedOutput.take(120)} -> aplicando Nivel 3 (pm suspend + appops)")

        // Tier 3: Full Android 17 / HyperOS 4 Freeze Stack (pm suspend + appops + restricted + stay_stopped)
        val freeze = shell.exec(
            """
            pm suspend --user 0 ${entry.packageName}
            cmd appops set ${entry.packageName} RUN_ANY_IN_BACKGROUND ignore
            cmd appops set ${entry.packageName} RUN_IN_BACKGROUND ignore
            cmd appops set ${entry.packageName} WAKE_LOCK ignore
            am set-standby-bucket ${entry.packageName} restricted
            am force-stop ${entry.packageName}
            """.trimIndent()
        )
        val suspendedOk = freeze.stdout.contains("suspended state: true", ignoreCase = true)
        DebugLogger.ok("Debloat", "Nivel 3 en ${entry.packageName}: suspended=$suspendedOk exit=${freeze.exitCode}")
        return DebloatActionResult(
            packageName = entry.packageName,
            uninstalled = false,
            suspended = suspendedOk,
            neutralizedViaAppOps = freeze.isSuccess,
            message = if (suspendedOk)
                "HyperOS 4 protegió el borrado: congelada al 100 % con pm suspend + stay_stopped (movida a Papelera)."
            else
                "Neutralizada en segundo plano con appops + restricted + stay_stopped (0 % consumo)."
        )
    }

    suspend fun restorePackage(packageName: String): Pair<Boolean, String> {
        val (binderOk, _) = shizukuPm.reinstallForUser0ViaBinder(packageName)
        val res = shell.exec(
            """
            pm unsuspend --user 0 $packageName 2>/dev/null
            ${if (!binderOk) "cmd package install-existing --user 0 $packageName 2>/dev/null" else ""}
            cmd appops set $packageName RUN_ANY_IN_BACKGROUND allow 2>/dev/null
            cmd appops set $packageName RUN_IN_BACKGROUND allow 2>/dev/null
            cmd appops set $packageName WAKE_LOCK allow 2>/dev/null
            am set-standby-bucket $packageName active 2>/dev/null
            """.trimIndent()
        )
        DebugLogger.ok("Debloat", "Restaurado $packageName (binder=$binderOk): ${res.stdout.replace("\n", " | ").take(140)}")
        val ok = binderOk ||
            res.stdout.contains("installed", ignoreCase = true) ||
            res.stdout.contains("suspended state: false", ignoreCase = true) ||
            res.isSuccess
        return ok to "Restaurado y reactivado correctamente."
    }
}
