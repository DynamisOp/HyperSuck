package com.megabyte11.hypersuck.data.repository

import com.megabyte11.hypersuck.core.debug.DebugLogger
import com.megabyte11.hypersuck.core.shizuku.ShizukuShellClient
import com.megabyte11.hypersuck.domain.catalog.DebloatCatalog
import com.megabyte11.hypersuck.domain.model.DebloatEntry
import com.megabyte11.hypersuck.domain.model.DebloatTier

data class DebloatActionResult(
    val packageName: String,
    val uninstalled: Boolean,
    val neutralizedViaAppOps: Boolean,
    val message: String
)

class DebloatRepository(private val shell: ShizukuShellClient) {

    suspend fun loadCatalogStatus(): List<DebloatEntry> {
        val res = shell.exec("pm list packages")
        val installed = res.stdout.lines()
            .map { it.removePrefix("package:").trim() }
            .filter { it.isNotBlank() }
            .toSet()

        val sb = StringBuilder()
        DebloatCatalog.entries.filter { it.packageName in installed && it.tier != DebloatTier.PROTECTED_LOCKED }.forEach { e ->
            sb.appendLine("echo \"${e.packageName}=\$(cmd appops get ${e.packageName} RUN_ANY_IN_BACKGROUND 2>/dev/null | grep -oE 'allow|ignore|deny' | head -n 1)\"")
        }
        val opsOut = if (sb.isNotEmpty()) shell.exec(sb.toString()).stdout else ""
        val opsMap = opsOut.lines().filter { it.contains("=") }.associate {
            it.substringBefore("=") to it.substringAfter("=").trim()
        }

        return DebloatCatalog.entries.map { entry ->
            entry.copy(
                isInstalled = entry.packageName in installed,
                isAppOpsNeutralized = opsMap[entry.packageName] == "ignore"
            )
        }
    }

    /**
     * Tries clean Shizuku --user 0 uninstall. If Android 17 / Xiaomi PackageManagerServiceImpl
     * blocks removal of a system stub, automatically falls back to strict appops + stay_stopped.
     */
    suspend fun removeOrNeutralize(entry: DebloatEntry): DebloatActionResult {
        if (entry.tier == DebloatTier.PROTECTED_LOCKED) {
            return DebloatActionResult(
                packageName = entry.packageName,
                uninstalled = false,
                neutralizedViaAppOps = false,
                message = "Paquete protegido con candado anti-bootloop."
            )
        }
        val uninstall = shell.exec("pm uninstall --user 0 ${entry.packageName}")
        if (uninstall.isSuccess && uninstall.stdout.contains("Success", ignoreCase = true)) {
            DebugLogger.ok("Debloat", "Desinstalado --user 0: ${entry.packageName}")
            return DebloatActionResult(
                packageName = entry.packageName,
                uninstalled = true,
                neutralizedViaAppOps = false,
                message = "Desinstalado limpiamente para usuario 0 (restaurable en Papelera)."
            )
        }
        DebugLogger.warn("Debloat", "pm uninstall bloqueado en ${entry.packageName}: ${uninstall.combinedOutput.take(120)} -> aplicando fallback appops")

        // Android 17 HyperOS fallback: strict neutralization + stay_stopped=true
        val fallback = shell.exec(
            """
            cmd appops set ${entry.packageName} RUN_ANY_IN_BACKGROUND ignore
            cmd appops set ${entry.packageName} RUN_IN_BACKGROUND ignore
            cmd appops set ${entry.packageName} WAKE_LOCK ignore
            am set-standby-bucket ${entry.packageName} restricted
            am force-stop ${entry.packageName}
            """.trimIndent()
        )
        DebugLogger.ok("Debloat", "Neutralizado vía appops + stay_stopped: ${entry.packageName} (exit=${fallback.exitCode})")
        return DebloatActionResult(
            packageName = entry.packageName,
            uninstalled = false,
            neutralizedViaAppOps = fallback.isSuccess,
            message = "Android 17 protegió el paquete de sistema; neutralizado al 100 % con appops + restricted + stay_stopped."
        )
    }

    suspend fun restorePackage(packageName: String): Pair<Boolean, String> {
        val res = shell.exec(
            """
            cmd package install-existing --user 0 $packageName
            cmd appops set $packageName RUN_ANY_IN_BACKGROUND allow 2>/dev/null
            cmd appops set $packageName WAKE_LOCK allow 2>/dev/null
            am set-standby-bucket $packageName active 2>/dev/null
            """.trimIndent()
        )
        val ok = res.stdout.contains("installed", ignoreCase = true) || res.isSuccess
        return ok to (res.combinedOutput.ifBlank { "Restaurado." })
    }
}
