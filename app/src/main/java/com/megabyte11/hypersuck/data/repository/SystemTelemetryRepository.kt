package com.megabyte11.hypersuck.data.repository

import com.megabyte11.hypersuck.core.shizuku.ShizukuShellClient
import com.megabyte11.hypersuck.domain.model.BackgroundAuditReport
import com.megabyte11.hypersuck.domain.model.DeviceTelemetry
import com.megabyte11.hypersuck.domain.model.JoyoseLiveInfo
import com.megabyte11.hypersuck.domain.model.WakeupEntry

class SystemTelemetryRepository(private val shell: ShizukuShellClient) {

    suspend fun readTelemetry(): DeviceTelemetry {
        val script = """
            echo "MODEL=${'$'}(getprop ro.product.marketname)"
            echo "MODEL_FALLBACK=${'$'}(getprop ro.product.model)"
            echo "OS=${'$'}(getprop ro.mi.os.version.incremental)"
            echo "ANDROID=${'$'}(getprop ro.build.version.release)"
            echo "KERNEL=${'$'}(uname -r)"
            echo "BAT_LVL=${'$'}(dumpsys battery | grep -m1 'level:' | awk '{print ${'$'}2}')"
            echo "BAT_TEMP=${'$'}(dumpsys battery | grep -m1 'temperature:' | awk '{print ${'$'}2}')"
            echo "CPU_TEMP=${'$'}(dumpsys thermalservice | grep -m1 'mName=CPU' | sed 's/.*mValue=//;s/,.*//')"
            echo "MEM_TOTAL=${'$'}(grep -m1 'MemTotal:' /proc/meminfo | awk '{print ${'$'}2}')"
            echo "MEM_AVAIL=${'$'}(grep -m1 'MemAvailable:' /proc/meminfo | awk '{print ${'$'}2}')"
            echo "SWAP_TOTAL=${'$'}(grep -m1 'SwapTotal:' /proc/meminfo | awk '{print ${'$'}2}')"
            echo "SWAP_FREE=${'$'}(grep -m1 'SwapFree:' /proc/meminfo | awk '{print ${'$'}2}')"
            echo "SERVICES=${'$'}(dumpsys activity services | grep -c 'ServiceRecord{')"
            echo "UFS_LAT=${'$'}(dumpsys diskstats | grep -m1 'Latency:' | sed 's/.*Latency: //;s/ms.*//')"
            echo "DATA_FREE=${'$'}(dumpsys diskstats | grep -m1 'Data-Free:' | sed 's/.*= //;s/%.*//')"
            echo "SOH=${'$'}(settings get secure pc_sec_user0_ui_soh)"
            echo "EXT_RAM=${'$'}(settings get global isExternalRamOn)"
            echo "AUTOSYNC=${'$'}(dumpsys content | grep -m1 'Auto sync:' | sed 's/.*u0=//;s/ .*//')"
            echo "USER999=${'$'}(pm list users | grep -c 'UserInfo{999:')"
            echo "DNS_MODE=${'$'}(settings get global private_dns_mode)"
            echo "DNS_HOST=${'$'}(settings get global private_dns_specifier)"
            echo "TIMEOUT=${'$'}(settings get system screen_off_timeout)"
            echo "ANIM=${'$'}(settings get system miui_home_animation_rate)"
            echo "LOCKED=${'$'}(settings get system locked_apps)"
            echo "HEADROOM=${'$'}(cmd thermalservice headroom 30 2>/dev/null | sed 's/.*: //')"
            echo "SOC=${'$'}(getprop ro.soc.model)"
            echo "SOC_FB=${'$'}(getprop ro.board.platform)"
            echo "GPU=${'$'}(dumpsys SurfaceFlinger 2>/dev/null | grep -m1 'GLES:' | sed 's/.*GLES: *[^,]*, *//;s/,.*//')"
            echo "STORAGE=${'$'}(getprop ro.boot.boot_devices | grep -qiE 'ufs' && echo UFS || { getprop ro.boot.bootdevice | grep -qi emmc && echo eMMC || echo UFS; })"
            echo "REFRESH_MODE=${'$'}(settings get secure refresh_rate_mode)"
            echo "USER_REFRESH=${'$'}(_mr=${'$'}(settings get secure miui_refresh_rate); if [ -n \"${'$'}_mr\" ] && [ \"${'$'}_mr\" != \"null\" ]; then echo \"${'$'}_mr\"; else settings get system user_refresh_rate; fi)"
            echo "RESTRICT_BG=${'$'}(cmd netpolicy get restrict-background 2>/dev/null | grep -qi 'enabled' && echo 1 || echo 0)"
        """.trimIndent()

        val result = shell.exec(script)
        if (!result.isSuccess && result.stdout.isBlank()) return DeviceTelemetry()

        val map = result.stdout.lines()
            .filter { it.contains("=") }
            .associate {
                val idx = it.indexOf('=')
                it.substring(0, idx).trim() to it.substring(idx + 1).trim()
            }

        val marketName = map["MODEL"].orEmpty().ifBlank { map["MODEL_FALLBACK"].orEmpty().ifBlank { "Android" } }
        val rawBatTemp = map["BAT_TEMP"]?.toFloatOrNull() ?: 0f
        val batTempC = if (rawBatTemp > 100f) rawBatTemp / 10f else rawBatTemp
        val cpuTempC = map["CPU_TEMP"]?.toFloatOrNull() ?: 0f

        return DeviceTelemetry(
            deviceModel = marketName,
            osVersion = map["OS"].orEmpty().ifBlank { "HyperOS" },
            androidVersion = map["ANDROID"].orEmpty(),
            kernelVersion = map["KERNEL"].orEmpty().substringBefore("-android").ifBlank { map["KERNEL"].orEmpty() },
            batteryLevel = map["BAT_LVL"]?.toIntOrNull() ?: 0,
            batteryTempC = batTempC,
            cpuTempC = cpuTempC,
            memTotalMb = (map["MEM_TOTAL"]?.toLongOrNull() ?: 0L).div(1024).toInt(),
            memAvailableMb = (map["MEM_AVAIL"]?.toLongOrNull() ?: 0L).div(1024).toInt(),
            swapTotalMb = (map["SWAP_TOTAL"]?.toLongOrNull() ?: 0L).div(1024).toInt(),
            swapFreeMb = (map["SWAP_FREE"]?.toLongOrNull() ?: 0L).div(1024).toInt(),
            runningServicesCount = map["SERVICES"]?.toIntOrNull() ?: 0,
            ufsLatencyMs = map["UFS_LAT"]?.trim()?.toIntOrNull() ?: -1,
            dataFreePercent = map["DATA_FREE"]?.trim()?.toIntOrNull() ?: -1,
            batteryHealthPercent = map["SOH"]?.toIntOrNull() ?: -1,
            isMemoryExtensionOn = map["EXT_RAM"] == "1",
            autoSyncEnabled = map["AUTOSYNC"] == "true",
            hasGhostUser999 = (map["USER999"]?.toIntOrNull() ?: 0) > 0,
            privateDnsMode = map["DNS_MODE"].orEmpty().ifBlank { "off" },
            privateDnsHost = map["DNS_HOST"].orEmpty().let { if (it == "null") "" else it },
            screenTimeoutMs = map["TIMEOUT"]?.toIntOrNull() ?: 120000,
            animationRate = map["ANIM"]?.toIntOrNull() ?: 1,
            lockedAppsRaw = map["LOCKED"].orEmpty(),
            thermalHeadroom30s = map["HEADROOM"]?.trim()?.toFloatOrNull() ?: -1f,
            socName = map["SOC"].orEmpty().ifBlank { map["SOC_FB"].orEmpty() },
            gpuName = map["GPU"].orEmpty(),
            storageType = map["STORAGE"].orEmpty().ifBlank { "UFS" },
            refreshRateMode = map["REFRESH_MODE"]?.toIntOrNull() ?: 0,
            userRefreshRate = map["USER_REFRESH"]?.toIntOrNull() ?: 120,
            restrictBackgroundEnabled = map["RESTRICT_BG"] == "1"
        )
    }

    /**
     * Ultra-light ~90ms read for the 8s silent foreground poll (skips heavy diskstats/pm/content dumps).
     */
    suspend fun readTelemetryLite(previous: DeviceTelemetry): DeviceTelemetry {
        val script = """
            echo "BAT_LVL=${'$'}(dumpsys battery | grep -m1 'level:' | awk '{print ${'$'}2}')"
            echo "BAT_TEMP=${'$'}(dumpsys battery | grep -m1 'temperature:' | awk '{print ${'$'}2}')"
            echo "CPU_TEMP=${'$'}(dumpsys thermalservice | grep -m1 'mName=CPU' | sed 's/.*mValue=//;s/,.*//')"
            echo "MEM_AVAIL=${'$'}(grep -m1 'MemAvailable:' /proc/meminfo | awk '{print ${'$'}2}')"
            echo "SWAP_FREE=${'$'}(grep -m1 'SwapFree:' /proc/meminfo | awk '{print ${'$'}2}')"
            echo "SERVICES=${'$'}(dumpsys activity services | grep -c 'ServiceRecord{')"
            echo "HEADROOM=${'$'}(cmd thermalservice headroom 30 2>/dev/null | sed 's/.*: //')"
        """.trimIndent()
        val result = shell.exec(script)
        if (!result.isSuccess && result.stdout.isBlank()) return previous
        val map = result.stdout.lines().filter { it.contains("=") }.associate {
            val idx = it.indexOf('=')
            it.substring(0, idx).trim() to it.substring(idx + 1).trim()
        }
        val rawBatTemp = map["BAT_TEMP"]?.toFloatOrNull() ?: (previous.batteryTempC * 10f)
        val batTempC = if (rawBatTemp > 100f) rawBatTemp / 10f else rawBatTemp
        return previous.copy(
            batteryLevel = map["BAT_LVL"]?.toIntOrNull() ?: previous.batteryLevel,
            batteryTempC = batTempC,
            cpuTempC = map["CPU_TEMP"]?.toFloatOrNull() ?: previous.cpuTempC,
            memAvailableMb = (map["MEM_AVAIL"]?.toLongOrNull()?.div(1024)?.toInt()) ?: previous.memAvailableMb,
            swapFreeMb = (map["SWAP_FREE"]?.toLongOrNull()?.div(1024)?.toInt()) ?: previous.swapFreeMb,
            runningServicesCount = map["SERVICES"]?.toIntOrNull() ?: previous.runningServicesCount,
            thermalHeadroom30s = map["HEADROOM"]?.trim()?.toFloatOrNull() ?: previous.thermalHeadroom30s
        )
    }

    suspend fun readJoyoseLiveInfo(): JoyoseLiveInfo {
        val script = """
            echo "J_VER=${'$'}(dumpsys package com.xiaomi.joyose | grep -m1 'versionName=' | sed 's/.*versionName=//')"
            J_DUMP=${'$'}(dumpsys activity service com.xiaomi.joyose 2>/dev/null)
            echo "CLOUD=${'$'}(echo "${'$'}J_DUMP" | grep -m1 'the Cloud Version is' | sed 's/.*is //')"
            echo "THRESH=${'$'}(echo "${'$'}J_DUMP" | grep -m1 'mRecommendPerfThresh:' | sed 's/.*: //')"
            echo "RT=${'$'}(echo "${'$'}J_DUMP" | grep -m1 'rt enable:' | sed 's/.*: //')"
            echo "GTR=${'$'}(echo "${'$'}J_DUMP" | grep -m1 'gtr:' | sed 's/.*: //')"
            HFPS=${'$'}(echo "${'$'}J_DUMP" | grep -m1 'highFPSList:')
            echo "HFPS_CNT=${'$'}(echo "${'$'}HFPS" | tr ',' '\n' | grep -c ':')"
            echo "FPSGO=${'$'}(getprop init.svc.fpsgo)"
            echo "MAGT=${'$'}(getprop ro.vendor.magt.mtk_magt_version)"
            echo "TURBO=${'$'}(getprop persist.sys.turbosched.enable_v2)"
            UGD_SUP=${'$'}(settings get global SUPPORT_UGD)
            GFX_DRV=${'$'}(getprop ro.gfx.driver.0)
            INSTALLED_DRV=${'$'}(pm list packages -a 2>/dev/null | grep -m1 -i 'gamedriver' | sed 's/package://')
            DRV_APK=${'$'}(if [ -n "${'$'}INSTALLED_DRV" ]; then dumpsys package "${'$'}INSTALLED_DRV" 2>/dev/null | grep -m1 'codePath=' | sed 's/.*codePath=//'; fi)
            DRV_BYTES=0
            if [ -n "${'$'}DRV_APK" ]; then
              REAL_APK=${'$'}(find "${'$'}DRV_APK" -maxdepth 1 -name '*.apk' 2>/dev/null | head -n1)
              if [ -n "${'$'}REAL_APK" ]; then DRV_BYTES=${'$'}(wc -c < "${'$'}REAL_APK" 2>/dev/null || echo 0); fi
            fi
            if [ "${'$'}UGD_SUP" = "true" ] && [ "${'$'}DRV_BYTES" -gt 65536 ]; then
              echo "GFX_DRV=${'$'}{INSTALLED_DRV:-${'$'}GFX_DRV}"
              echo "MTK_DRV=1"
            else
              echo "GFX_DRV=Nativo (/vendor)"
              echo "MTK_DRV=0"
            fi
            echo "ANGLE=${'$'}(pm list packages com.android.angle | grep -c angle)"
        """.trimIndent()

        val result = shell.exec(script)
        if (!result.isSuccess && result.stdout.isBlank()) return JoyoseLiveInfo()

        val map = result.stdout.lines()
            .filter { it.contains("=") }
            .associate {
                val idx = it.indexOf('=')
                it.substring(0, idx).trim() to it.substring(idx + 1).trim()
            }

        val threshRaw = map["THRESH"].orEmpty().substringBefore("#").ifBlank { "44" }
        return JoyoseLiveInfo(
            installedVersion = map["J_VER"].orEmpty().ifBlank { "No detectado" },
            cloudVersion = map["CLOUD"].orEmpty().ifBlank { "Sin respuesta" },
            thermalThresholdRaw = "${threshRaw}°C",
            rtEnabled = map["RT"] == "true",
            gtrEnabled = map["GTR"] == "true",
            fpsgoRunning = map["FPSGO"] == "running",
            magtVersion = map["MAGT"].orEmpty().let { if (it.isBlank()) "N/A" else "v$it" },
            turboSchedV2 = map["TURBO"] == "true",
            mtkGameDriverInstalled = (map["MTK_DRV"]?.toIntOrNull() ?: 0) > 0,
            angleInstalled = (map["ANGLE"]?.toIntOrNull() ?: 0) > 0,
            highFpsGamesCount = map["HFPS_CNT"]?.toIntOrNull() ?: 0,
            gfxDriverPackage = map["GFX_DRV"].orEmpty()
        )
    }

    suspend fun readBackgroundAuditReport(): BackgroundAuditReport {
        val script = """
            echo "<<<WAKEUPS>>>"
            dumpsys alarm 2>/dev/null | awk '/Alarm Stats:/,0' | grep -E "^  (u0a[0-9]+|1000|system):" | sed 's/^  //;s/:$//'
            echo "<<<SYNCS>>>"
            dumpsys content 2>/dev/null | grep -c '] PERIODIC'
            echo "<<<JOBS>>>"
            dumpsys jobscheduler 2>/dev/null | grep -E "JOB #[a-z0-9_]+/" | grep -oE "[a-zA-Z0-9_]+\.[a-zA-Z0-9_.]+" | grep -vE "^android\.app\.job" | sort | uniq -c | sort -rn | head -n 5
        """.trimIndent()
        val res = shell.exec(script)
        if (!res.isSuccess && res.stdout.isBlank()) return BackgroundAuditReport(auditedAtMs = System.currentTimeMillis())

        val wakeups = mutableListOf<WakeupEntry>()
        var totalSyncs = 0
        val jobs = mutableListOf<Pair<String, Int>>()
        var section = ""

        val wakeupRegex = Regex("^[^:]+:(\\S+)\\s+(\\S+)\\s+running,\\s+(\\d+)\\s+wakeups")
        val jobRegex = Regex("^\\s*(\\d+)\\s+(\\S+)")

        res.stdout.lines().forEach { line ->
            when (line.trim()) {
                "<<<WAKEUPS>>>" -> section = "W"
                "<<<SYNCS>>>" -> section = "S"
                "<<<JOBS>>>" -> section = "J"
                else -> when (section) {
                    "W" -> wakeupRegex.find(line.trim())?.let { m ->
                        val count = m.groupValues[3].toIntOrNull() ?: 0
                        if (count > 0) {
                            wakeups.add(
                                WakeupEntry(
                                    packageName = m.groupValues[1],
                                    runningTime = m.groupValues[2],
                                    wakeups = count
                                )
                            )
                        }
                    }
                    "S" -> line.trim().toIntOrNull()?.let { totalSyncs = it }
                    "J" -> jobRegex.find(line)?.let { m ->
                        val cnt = m.groupValues[1].toIntOrNull() ?: 0
                        if (cnt > 0) jobs.add(m.groupValues[2] to cnt)
                    }
                }
            }
        }

        return BackgroundAuditReport(
            topWakeups = wakeups.sortedByDescending { it.wakeups }.take(5),
            totalPeriodicSyncs = totalSyncs,
            topPendingJobs = jobs.take(5),
            auditedAtMs = System.currentTimeMillis()
        )
    }
}
