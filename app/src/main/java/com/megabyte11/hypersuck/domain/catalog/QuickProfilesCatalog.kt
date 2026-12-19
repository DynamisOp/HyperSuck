package com.megabyte11.hypersuck.domain.catalog

import com.megabyte11.hypersuck.domain.model.MythEntry
import com.megabyte11.hypersuck.domain.model.QuickProfile

object QuickProfilesCatalog {

    val profiles: List<QuickProfile> = listOf(
        QuickProfile(
            id = "post_reboot",
            name = "Re-apply Post-Reboot",
            tagline = "Restores in 2 s what HyperOS 4 resets at boot",
            badge = "POST-BOOT",
            whatItDoesList = listOf(
                "Disables enable_ble_broadcast, fastconnect_service_cloud, and miao_xiang again (which com.xiaomi.bluetooth rewrites at boot).",
                "Disables wifi_wakeup_enabled, odi_captions_volume_ui_enabled, misettings_support_repost, Content Capture + AI Autofill (AiAi), and reinforces disable_voicetrigger.",
                "Disables volatile system profilers (cmd looper_stats disable, binder_calls_stats --disable) and shrinks logcat buffers to 64 KiB (logcat -G 64K).",
                "Removes com.xiaomi.discover, com.milink.service, and com.xiaomi.aicr from Doze + purges bloatware from sys-whitelist (Facebook/Microsoft/Ambient/PowerInsight).",
                "Force-stops contained daemons and bloatware to leave 0 zombie processes."
            ),
            whatItDoesNotTouch = "Does not touch your games, resolution, DPI, Circle to Search, visual blur, screen recorder, or protected apps (WhatsApp, Telegram, banking apps, BatteryGuru).",
            tweakIds = VerifiedTweaksCatalog.postRebootResetIds,
            runPostRebootCleanup = true
        ),
        QuickProfile(
            id = "daily_max_battery",
            name = "Master Battery + Smoothness Plan",
            tagline = "${VerifiedTweaksCatalog.masterProfileIds.size} verified keys + containment + TRIM",
            badge = "FULL",
            whatItDoesList = listOf(
                "First saves an automatic JSON Backup of your original values if one does not exist yet.",
                "Applies ${VerifiedTweaksCatalog.masterProfileIds.size} verified tweaks: BLE/Offline Find, 12 sticky AdServices/Privacy Sandbox overrides, jank/latency/lock profilers OFF, looper/binder stats OFF, logd 64 KiB, timezone/Autofill telemetry, 30 min GPS, 250 ms touch timeout, and Android 17 auto-restriction.",
                "Contains PowerInsight (#2 wakeups) and hidden daemons using Xiaomi Auto-Start 10008 + netpolicy, and compiles the Bluetooth stack with speed-profile.",
                "Contains draining apps with appops + 10008 + kernel netpolicy firewall without force-stopping Asleep apps (lets the native freezer and greezer handle them).",
                "Runs fstrim and pm art cleanup to keep flash storage latency in the optimal range."
            ),
            whatItDoesNotTouch = "Does NOT disable visual blur, does NOT block Circle to Search, does NOT turn off Assistant or Live Caption, and does NOT touch xmsf, Joyose/PowerKeeper/GMS, or the native Screen Recorder.",
            tweakIds = VerifiedTweaksCatalog.masterProfileIds,
            runPostRebootCleanup = true,
            runStrictContainment = true,
            runStorageTrim = true
        ),
        QuickProfile(
            id = "clean_telemetry_only",
            name = "Privacy Only & Zero Scans",
            tagline = "Cuts passive BLE, AdServices, and Xiaomi telemetry without touching apps",
            badge = "LIGHT",
            whatItDoesList = listOf(
                "Turns off all 18 BLE/Offline Find/XiaoAi/TV/Glasses/AirPods/Sony scans.",
                "Applies the 8 sticky Android 17 AdServices / Privacy Sandbox / Cobalt kill switches.",
                "Cuts send_action_app_error (Global + Secure), security reports, quality_service, smart_replies, and misettings_repost.",
                "Disables Content Capture, resident Live Captions, News Feed, and Perfetto, and trims logcat to errors (E)."
            ),
            whatItDoesNotTouch = "Does not restrict user apps, modify display/blur, Circle to Search, or games.",
            tweakIds = VerifiedTweaksCatalog.allTweaks
                .filter { it.includeInMasterProfile && it.category.name in listOf("BLE_ECOSYSTEM", "TELEMETRY_AI") }
                .map { it.id }
        )
    )
}

object MythsCatalog {

    val myths: List<MythEntry> = listOf(
        MythEntry(
            claim = "device_idle_constants (XDA aggressive Doze with idle_to=300000)",
            verdict = "WORSENS BATTERY",
            explanation = "HyperOS 4 already enters Deep Doze after 15 s (inactive_to=15s) and sleeps for 1 hour; forcing idle_to=300000 wakes the phone 12× more often during idle."
        ),
        MythEntry(
            claim = "Uninstalling com.xiaomi.xmsf, Joyose, or PowerKeeper gives more FPS and battery",
            verdict = "DANGEROUS / BOOTLOOP",
            explanation = "Uninstalling xmsf can cause a bootloop on rodin (it is only safe to contain via appops). Removing Joyose/PowerKeeper breaks Game Turbo, 60–120 Hz, and 44 °C thermal control."
        ),
        MythEntry(
            claim = "settings put global cpu_boost / gpu_boost / touch_sampling_rate / speed_mode 1",
            verdict = "PURE PLACEBO",
            explanation = "Made-up keys from viral scripts with no reader anywhere in Linux kernel 6.6 or HyperOS 4 TurboSched v2."
        ),
        MythEntry(
            claim = "setprop debug.hwui.renderer skiavk improves graphics on POCO X7 Pro",
            verdict = "REDUNDANT / VOLATILE",
            explanation = "ro.hwui.use_vulkan=true is already enabled by default for HWUI on Dimensity 8400-Ultra, and debug.* properties reset on reboot."
        ),
        MythEntry(
            claim = "cmd power set-fixed-performance-mode-enabled true for daily use",
            verdict = "BENCHMARK ONLY",
            explanation = "It does not bypass the 44 °C/85 °C thermal cutoffs; it only heats the SoC faster and spikes drain unless you use an active cooler."
        ),
        MythEntry(
            claim = "Restricting PowerKeeper because it 'wakes the CPU too much'",
            verdict = "MYTH ON HYPEROS 4",
            explanation = "In a live audit on HyperOS 4.0.2.0, PowerKeeper logged 0 wakeups across 214 alarms (it does not wake a sleeping phone). Blocking it can destabilize refresh rate and thermals."
        ),
        MythEntry(
            claim = "cmd tare saves battery on HyperOS 4",
            verdict = "MISSING ON HYPEROS",
            explanation = "Tested live on POCO X7 Pro: the TARE service is disabled because Xiaomi uses PowerKeeper + Millet."
        ),
        MythEntry(
            claim = "device_config set_sync_disabled_for_tests persistent",
            verdict = "RISKY (USE OVERRIDE)",
            explanation = "Freezes all global Phenotype updates. On Android 17 the right approach is 'device_config override' (sticky only for the flags you change)."
        ),
        MythEntry(
            claim = "Removing Facebook Services / PowerInsight with 'deviceidle whitelist -'",
            verdict = "USE SYS-WHITELIST",
            explanation = "Packages in sysconfig 'system,' ignore 'deviceidle whitelist -' without root. On Android 17 HyperSuck uses 'cmd deviceidle sys-whitelist -<pkg>' (verified live) alongside appops/netpolicy."
        ),
        MythEntry(
            claim = "setprop persist.sys.enable_miui_coredump / perfdebug / computility without root",
            verdict = "SELINUX BLOCKED",
            explanation = "Without root (uid=2000) SELinux rejects these properties; modifying them requires root or exploiting insecure OEM services."
        ),
        MythEntry(
            claim = "debug.sf.hw=1 / windowsmgr.max_events_per_sec=300",
            verdict = "OBSOLETE PLACEBO",
            explanation = "Android 4 properties completely ignored on Android 17."
        ),
        MythEntry(
            claim = "Putting Google Play Services (GMS) in restricted bucket or appops ignore",
            verdict = "BREAKS APPS",
            explanation = "Delays WhatsApp/Telegram push notifications and breaks banking, Google Wallet, and Play Integrity checks."
        ),
        MythEntry(
            claim = "Turning off 'MIUI/HyperOS Optimization' in Developer options",
            verdict = "BREAKS PERMISSIONS",
            explanation = "Breaks permissions, floating windows, the share sheet, and memory management."
        ),
        MythEntry(
            claim = "cmd package compile --compile-layouts",
            verdict = "REMOVED ANDROID 17",
            explanation = "Flag removed in Android 17 (returns Unknown option: --compile-layouts)."
        ),
        MythEntry(
            claim = "cmd wifi force-low-latency-mode enabled",
            verdict = "BLOCKED WITHOUT ROOT",
            explanation = "Android rejects UID 2000 (Shizuku/ADB) with SecurityException when forcing low-latency Wi-Fi mode."
        ),
        MythEntry(
            claim = "device_config override game_overlay / runtime_native / appsearch / aicore",
            verdict = "ALLOWLIST BLOCKED",
            explanation = "Android 17 blocks flags outside the allowlist with SecurityException ('must add flag to the allowlist')."
        ),
        MythEntry(
            claim = "device_config override activity_manager use_compaction true",
            verdict = "IGNORED HYPEROS 4",
            explanation = "Even though device_config accepts it, dumpsys activity keeps use_compaction=false under HyperOS memory management."
        ),
        MythEntry(
            claim = "settings put system deviceLevelList v:1,c:1,g:1",
            verdict = "GRAY CONTROL CENTER",
            explanation = "It does not enable dark mode or clean transparency: it falls back to HyperOS low-end rendering and turns Control Center solid gray."
        ),
        MythEntry(
            claim = "settings put global wifi_suspend_optimizations_enabled 1",
            verdict = "ANDROID 17 PLACEBO",
            explanation = "Legacy key deprecated since Android 10 and absent in the modern HyperOS 4 Wi-Fi stack (only creates an orphaned row with no effect)."
        ),
        MythEntry(
            claim = "Updatable Game Driver (UGD) when SUPPORT_UGD=false / 8 KB stub",
            verdict = "NATIVE IN /VENDOR",
            explanation = "On POCO X7 Pro (OS4.0.2.0), SUPPORT_UGD=false and the GpuGameDriver APK is an empty 8.6 KB stub: Mali-G720 already uses the native /vendor driver directly."
        )
    )
}
