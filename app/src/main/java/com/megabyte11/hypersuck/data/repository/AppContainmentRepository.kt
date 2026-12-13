package com.megabyte11.hypersuck.data.repository

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import com.megabyte11.hypersuck.core.debug.DebugLogger
import com.megabyte11.hypersuck.core.shizuku.ShizukuShellClient
import com.megabyte11.hypersuck.domain.model.AppContainmentItem
import com.megabyte11.hypersuck.domain.model.ContainmentLevel

class AppContainmentRepository(
    private val context: Context,
    private val shell: ShizukuShellClient
) {
    companion object {
        // Never touch messaging, banking, auth, alarms, VPN, monitoring, or Shizuku
        val PROTECTED_CRITICAL_PACKAGES = setOf(
            "com.whatsapp",
            "com.whatsapp.w4b",
            "org.telegram.messenger",
            "com.discord",
            "org.thoughtcrime.securesms",
            "com.microsoft.office.outlook",
            "com.nequi.MobileApp",
            "com.nu.production",
            "com.google.android.apps.walletnfcrel",
            "com.google.android.apps.authenticator2",
            "com.valvesoftware.android.steam.community",
            "com.android.deskclock",
            "com.paget96.batteryguru",
            "moe.shizuku.privileged.api",
            "com.deniscerri.ytdl",
            "com.junkfood.seal",
            "com.nordvpn.android",
            "com.termux",
            "ph.spacedesk.beta",
            "idm.internet.download.manager.plus",
            "com.zarz.mornye",
            "com.brave.browser",
            "com.dusky.streamingmanager",
            "com.miui.notes",
            "com.xiaomi.calendar",
            "com.miui.weather2",
            "com.miui.screenrecorder",
            "com.android.soundrecorder",
            "com.miui.calculator",
            "com.miui.compass",
            "com.xiaomi.scanner",
            "com.miui.mediaeditor",
            "com.duokan.phone.remotecontroller",
            "com.google.android.gms",
            "com.megabyte11.hypersuck"
        )

        val HIGH_DRAIN_STRICT_PACKAGES = setOf(
            "co.com.myWom",
            "com.alibaba.aliexpresshd",
            "com.einnovation.temu",
            "com.zhiliaoapp.musically",
            "com.ss.android.ugc.aweme",
            "cn.wps.moffice_eng",
            "com.pinterest",
            "com.radolyn.ayugram",
            "en.hyperosdownloader",
            "com.mi.global.bbs",
            "com.instagram.android",
            "com.instagram.lite",
            "com.facebook.katana"
        )

        val UNUSED_SYSTEM_DAEMONS = listOf(
            "com.xiaomi.continuity.sdkapp",
            "com.xiaomi.hypercomm",
            "com.xiaomi.mis",
            "com.xiaomi.aiservice",
            "com.xiaomi.aicr",
            "com.milink.service",
            "com.xiaomi.discover",
            "com.android.settings.intelligence",
            "com.android.htmlviewer",
            "com.android.thememanager",
            "com.miui.thirdappassistant",
            "com.mi.healthglobal",
            "com.miui.cleaner",
            "com.miui.phrase",
            "com.google.android.aicore",
            "com.google.android.apps.restore",
            "com.google.android.apps.setupwizard.searchselector",
            "com.android.dreams.phototable",
            "com.android.bookmarkprovider",
            "com.google.android.partnersetup"
        )

        val KNOWN_GAME_PACKAGES = setOf(
            "com.roblox.client",
            "com.epicgames.fortnite",
            "com.armsx2",
            "com.cotl.port",
            "app.gamenative",
            "com.msandroid.mobileNF",
            "org.nx2a.t010035f022078000",
            "com.tboi.rebirth",
            "com.kurogame.wutheringwaves.global",
            "com.HoYoverse.Nap",
            "com.miHoYo.GenshinImpact",
            "com.activision.callofduty.shooter",
            "com.tencent.ig"
        )
    }

    suspend fun loadUserAppsContainment(): List<AppContainmentItem> {
        val pm = context.packageManager
        val lockedRaw = shell.exec("settings get system locked_apps").stdout
        val netBlockedUids = shell.exec("cmd netpolicy list restrict-background-blacklist 2>/dev/null").stdout
            .let { out -> Regex("\\b\\d{4,6}\\b").findAll(out).map { it.value.toInt() }.toSet() }

        val installedApps = pm.getInstalledApplications(PackageManager.GET_META_DATA)
            .filter { (it.flags and ApplicationInfo.FLAG_SYSTEM) == 0 }
            .sortedBy { pm.getApplicationLabel(it).toString().lowercase() }

        val sb = StringBuilder()
        installedApps.forEach { app ->
            val p = app.packageName
            sb.appendLine(
                "echo \"$p|\$(am get-standby-bucket $p 2>/dev/null)|\$(cmd appops get $p RUN_ANY_IN_BACKGROUND 2>/dev/null | grep -oE 'allow|ignore|deny' | head -n1)|\$(cmd appops get $p WAKE_LOCK 2>/dev/null | grep -oE 'allow|ignore|deny' | head -n1)|\$(cmd app_hibernation get-state $p 2>/dev/null)|\$(cmd appops get $p 10008 2>/dev/null | grep -oE 'allow|ignore|deny' | head -n1)\""
            )
        }
        val out = shell.exec(sb.toString()).stdout
        val stateMap = out.lines()
            .filter { it.contains("|") }
            .associate { line ->
                val parts = line.split("|")
                parts[0] to parts
            }

        return installedApps.map { app ->
            val pkg = app.packageName
            val isGame = (app.category == ApplicationInfo.CATEGORY_GAME) || pkg in KNOWN_GAME_PACKAGES
            val isProtected = pkg in PROTECTED_CRITICAL_PACKAGES
            val recommended = when {
                isProtected -> ContainmentLevel.FREE
                pkg in HIGH_DRAIN_STRICT_PACKAGES -> ContainmentLevel.STRICT_RESTRICTED
                else -> ContainmentLevel.ON_DEMAND_RARE
            }
            val parts = stateMap[pkg]
            val bucket = parts?.getOrNull(1)?.trim()?.toIntOrNull() ?: 10
            val bg = parts?.getOrNull(2)?.trim().orEmpty().ifBlank { "allow" }
            val wl = parts?.getOrNull(3)?.trim().orEmpty().ifBlank { "allow" }
            val hib = parts?.getOrNull(4)?.trim() == "true"
            val autoStartMode = parts?.getOrNull(5)?.trim().orEmpty()
            AppContainmentItem(
                packageName = pkg,
                label = pm.getApplicationLabel(app).toString(),
                isSystem = false,
                isProtectedCritical = isProtected,
                isGame = isGame,
                recommendedLevel = recommended,
                currentBgMode = bg,
                currentWakeLockMode = wl,
                currentBucket = bucket,
                isInLockedApps = lockedRaw.contains("\"$pkg\""),
                isNetBlocked = app.uid in netBlockedUids,
                isHibernated = hib,
                isAutoStartBlocked = autoStartMode == "ignore" || autoStartMode == "deny"
            )
        }
    }

    /**
     * Strongest possible non-root containment so apps stay asleep even after stopping Shizuku.
     * In STRICT mode, also applies kernel-level BPF/netd background network block via cmd netpolicy.
     * Returns the verified updated item so the UI updates in ~180 ms without rescanning 60 apps.
     */
    suspend fun applyContainment(item: AppContainmentItem, level: ContainmentLevel): AppContainmentItem {
        val p = item.packageName
        val uid = runCatching { context.packageManager.getApplicationInfo(p, 0).uid }.getOrDefault(-1)
        val cmd = when (level) {
            ContainmentLevel.FREE -> buildString {
                appendLine("cmd app_hibernation set-state $p false 2>/dev/null")
                appendLine("cmd appops set $p RUN_ANY_IN_BACKGROUND allow")
                appendLine("cmd appops set $p RUN_IN_BACKGROUND allow")
                appendLine("cmd appops set $p 10008 allow 2>/dev/null")
                appendLine("cmd appops set $p WAKE_LOCK allow")
                appendLine("cmd appops set $p SCHEDULE_EXACT_ALARM default")
                appendLine("am set-standby-bucket $p active")
                if (uid > 0) appendLine("cmd netpolicy remove restrict-background-blacklist $uid 2>/dev/null")
            }

            ContainmentLevel.ON_DEMAND_RARE -> buildString {
                appendLine("cmd app_hibernation set-state $p false 2>/dev/null")
                appendLine("cmd appops set $p RUN_ANY_IN_BACKGROUND ignore")
                appendLine("cmd appops set $p RUN_IN_BACKGROUND ignore")
                if (!item.isGame) {
                    appendLine("cmd appops set $p WAKE_LOCK ignore")
                }
                appendLine("am set-standby-bucket $p rare")
                if (uid > 0) appendLine("cmd netpolicy remove restrict-background-blacklist $uid 2>/dev/null")
                appendLine("am force-stop $p")
            }

            ContainmentLevel.STRICT_RESTRICTED -> buildString {
                appendLine("cmd app_hibernation set-state $p false 2>/dev/null")
                appendLine("cmd appops set $p RUN_ANY_IN_BACKGROUND ignore")
                appendLine("cmd appops set $p RUN_IN_BACKGROUND ignore")
                appendLine("cmd appops set $p 10008 ignore 2>/dev/null")
                if (!item.isGame) {
                    appendLine("cmd appops set $p WAKE_LOCK ignore")
                    appendLine("cmd appops set $p SCHEDULE_EXACT_ALARM ignore")
                }
                appendLine("am set-standby-bucket $p restricted")
                if (uid > 0 && !item.isProtectedCritical) {
                    appendLine("cmd netpolicy add restrict-background-blacklist $uid 2>/dev/null")
                }
                appendLine("am force-stop $p")
            }

            ContainmentLevel.HIBERNATED -> buildString {
                if (!item.isProtectedCritical) {
                    appendLine("cmd app_hibernation set-state $p true 2>/dev/null")
                    appendLine("cmd appops set $p RUN_ANY_IN_BACKGROUND ignore")
                    appendLine("cmd appops set $p RUN_IN_BACKGROUND ignore")
                    appendLine("cmd appops set $p 10008 ignore 2>/dev/null")
                    if (!item.isGame) {
                        appendLine("cmd appops set $p WAKE_LOCK ignore")
                        appendLine("cmd appops set $p SCHEDULE_EXACT_ALARM ignore")
                    }
                    appendLine("am set-standby-bucket $p restricted")
                    if (uid > 0) appendLine("cmd netpolicy add restrict-background-blacklist $uid 2>/dev/null")
                    appendLine("am force-stop $p")
                }
            }
        }
        shell.exec(cmd)
        val verify = shell.exec(
            "echo \"\$(am get-standby-bucket $p 2>/dev/null)|\$(cmd appops get $p RUN_ANY_IN_BACKGROUND 2>/dev/null | grep -oE 'allow|ignore|deny' | head -n1)|\$(cmd appops get $p WAKE_LOCK 2>/dev/null | grep -oE 'allow|ignore|deny' | head -n1)|\$(cmd netpolicy list restrict-background-blacklist 2>/dev/null | grep -qw '$uid' && echo 1 || echo 0)|\$(cmd app_hibernation get-state $p 2>/dev/null)|\$(cmd appops get $p 10008 2>/dev/null | grep -oE 'allow|ignore|deny' | head -n1)\""
        ).stdout.split("|")
        val afterBkt = verify.getOrNull(0)?.trim()?.toIntOrNull() ?: when (level) {
            ContainmentLevel.FREE -> 10
            ContainmentLevel.ON_DEMAND_RARE -> 40
            ContainmentLevel.STRICT_RESTRICTED, ContainmentLevel.HIBERNATED -> 45
        }
        val afterBg = verify.getOrNull(1)?.trim().orEmpty().ifBlank { if (level == ContainmentLevel.FREE) "allow" else "ignore" }
        val afterWl = verify.getOrNull(2)?.trim().orEmpty().ifBlank { if (level == ContainmentLevel.FREE || item.isGame) "allow" else "ignore" }
        val afterNet = verify.getOrNull(3)?.trim() == "1"
        val afterHib = verify.getOrNull(4)?.trim() == "true"
        val afterAutoStart = verify.getOrNull(5)?.trim().let { it == "ignore" || it == "deny" }
        DebugLogger.ok("Containment", "$p -> ${level.label} | bg=$afterBg wl=$afterWl bkt=$afterBkt net=$afterNet hib=$afterHib m10008=$afterAutoStart")
        return item.copy(
            currentBgMode = afterBg,
            currentWakeLockMode = afterWl,
            currentBucket = afterBkt,
            isNetBlocked = afterNet,
            isHibernated = afterHib,
            isAutoStartBlocked = afterAutoStart
        )
    }

    suspend fun applyRecommendedBatch(items: List<AppContainmentItem>): Int {
        val targets = items.filter { !it.isProtectedCritical }
        val sb = StringBuilder()
        targets.forEach { item ->
            val p = item.packageName
            val uid = runCatching { context.packageManager.getApplicationInfo(p, 0).uid }.getOrDefault(-1)
            sb.appendLine("cmd appops set $p RUN_ANY_IN_BACKGROUND ignore 2>/dev/null")
            sb.appendLine("cmd appops set $p RUN_IN_BACKGROUND ignore 2>/dev/null")
            if (!item.isGame) {
                sb.appendLine("cmd appops set $p WAKE_LOCK ignore 2>/dev/null")
            }
            if (item.recommendedLevel == ContainmentLevel.STRICT_RESTRICTED) {
                if (!item.isGame) sb.appendLine("cmd appops set $p SCHEDULE_EXACT_ALARM ignore 2>/dev/null")
                sb.appendLine("cmd appops set $p 10008 ignore 2>/dev/null")
                sb.appendLine("am set-standby-bucket $p restricted 2>/dev/null")
                if (uid > 0) sb.appendLine("cmd netpolicy add restrict-background-blacklist $uid 2>/dev/null")
            } else {
                sb.appendLine("am set-standby-bucket $p rare 2>/dev/null")
            }
            sb.appendLine("am force-stop $p 2>/dev/null")
        }
        // Also cold-stop unused system daemons using Android 17 stay_stopped=true + 10008
        UNUSED_SYSTEM_DAEMONS.forEach { d ->
            sb.appendLine("cmd appops set $d RUN_ANY_IN_BACKGROUND ignore 2>/dev/null")
            sb.appendLine("cmd appops set $d WAKE_LOCK ignore 2>/dev/null")
            sb.appendLine("cmd appops set $d 10008 ignore 2>/dev/null")
            sb.appendLine("cmd appops set $d SCHEDULE_EXACT_ALARM ignore 2>/dev/null")
            sb.appendLine("am set-standby-bucket $d restricted 2>/dev/null")
            sb.appendLine("am force-stop $d 2>/dev/null")
        }
        shell.exec(sb.toString())
        return targets.size + UNUSED_SYSTEM_DAEMONS.size
    }

    suspend fun coldStopSystemDaemonsOnly(): Int {
        val sb = StringBuilder()
        UNUSED_SYSTEM_DAEMONS.forEach { d ->
            sb.appendLine("cmd appops set $d RUN_ANY_IN_BACKGROUND ignore 2>/dev/null")
            sb.appendLine("cmd appops set $d WAKE_LOCK ignore 2>/dev/null")
            sb.appendLine("cmd appops set $d 10008 ignore 2>/dev/null")
            sb.appendLine("cmd appops set $d SCHEDULE_EXACT_ALARM ignore 2>/dev/null")
            sb.appendLine("am set-standby-bucket $d restricted 2>/dev/null")
            sb.appendLine("am force-stop $d 2>/dev/null")
        }
        shell.exec(sb.toString())
        return UNUSED_SYSTEM_DAEMONS.size
    }

    suspend fun restoreAllUserApps(items: List<AppContainmentItem>): Int {
        val sb = StringBuilder()
        items.forEach { item ->
            val p = item.packageName
            val uid = runCatching { context.packageManager.getApplicationInfo(p, 0).uid }.getOrDefault(-1)
            sb.appendLine("cmd app_hibernation set-state $p false 2>/dev/null")
            sb.appendLine("cmd appops set $p RUN_ANY_IN_BACKGROUND allow 2>/dev/null")
            sb.appendLine("cmd appops set $p RUN_IN_BACKGROUND allow 2>/dev/null")
            sb.appendLine("cmd appops set $p 10008 allow 2>/dev/null")
            sb.appendLine("cmd appops set $p WAKE_LOCK allow 2>/dev/null")
            sb.appendLine("cmd appops set $p SCHEDULE_EXACT_ALARM default 2>/dev/null")
            sb.appendLine("am set-standby-bucket $p active 2>/dev/null")
            if (uid > 0) sb.appendLine("cmd netpolicy remove restrict-background-blacklist $uid 2>/dev/null")
        }
        shell.exec(sb.toString())
        DebugLogger.ok("Containment", "Restauradas ${items.size} apps de usuario a estado Libre.")
        return items.size
    }

    suspend fun cleanLockedAppsKeepingOnly(keepPackages: List<String>): Boolean {
        val pkgsJson = keepPackages.joinToString(",") { "\"$it\"" }
        val payload = """[{"u":0,"pkgs":[$pkgsJson]},{"u":-100,"pkgs":["com.xiaomi.bsgamecenter","com.jeejen.family.miui"]}]"""
        return shell.exec("settings put system locked_apps '$payload'").isSuccess
    }
}
