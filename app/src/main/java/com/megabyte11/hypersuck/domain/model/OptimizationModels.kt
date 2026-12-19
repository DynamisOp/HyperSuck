package com.megabyte11.hypersuck.domain.model

enum class TweakCategory(val title: String, val subtitle: String) {
    BLE_ECOSYSTEM("BLE & Xiaomi Ecosystem", "Passive scans, Offline Find, XiaoAi, and accessories"),
    NETWORK_DNS("Network, Radio & Private DNS", "Mobile data, dual 5G, Wi-Fi wakeup, and AdGuard blocking"),
    TELEMETRY_AI("Telemetry, Logs & Invasive AI", "Error reporting, screen scraping, and Perfetto"),
    DISPLAY_UX("Display, Animations & UI", "Adaptive 60–120 Hz refresh rate, launcher speed, and bubbles"),
    ANDROID_ENGINE("Android 17 Engine & Doze", "Aggressive auto-restriction, Phantom Processes, and Doze")
}

enum class TweakBackend {
    SETTINGS_GLOBAL,
    SETTINGS_SECURE,
    SETTINGS_SYSTEM,
    DEVICE_CONFIG,
    DEVICE_CONFIG_OVERRIDE,
    SYSPROP,
    DOZE_REMOVE,
    APPOPS_CONTAIN,
    SHELL_ACTION
}

data class TweakItem(
    val id: String,
    val title: String,
    val shortDesc: String,
    val detailedInfo: String,
    val impactNote: String,
    val revertNote: String,
    val category: TweakCategory,
    val backend: TweakBackend,
    val namespace: String = "",
    val key: String,
    val optimizedValue: String,
    val defaultValue: String,
    val resetsOnReboot: Boolean = false,
    val warningNote: String = "",
    val includeInMasterProfile: Boolean = true
)

enum class DebloatTier(val label: String, val bannerNote: String) {
    SAFE(
        label = "Green · Safe",
        bannerNote = "Telemetry, ads, and preinstalled stubs. 100% safe to remove: zero impact on stability or OTA updates."
    ),
    CAUTION_ECOSYSTEM(
        label = "Yellow · Ecosystem Only",
        bannerNote = "IMPORTANT: Remove these ONLY if you do NOT use other Xiaomi devices (tablet, PC, watch, Mi Share, Cast) or Gallery AI tools. If you use the Xiaomi ecosystem, leave them enabled."
    ),
    PROTECTED_LOCKED(
        label = "Red · Do Not Touch",
        bannerNote = "Protected by the anti-bootloop lock. They manage thermals, fast charging, 120 Hz, security, and HyperOS boot."
    )
}

data class DebloatEntry(
    val packageName: String,
    val name: String,
    val tier: DebloatTier,
    val whatItDoes: String,
    val ecosystemWarning: String,
    val isInstalled: Boolean = false,
    val isSuspended: Boolean = false,
    val isAppOpsNeutralized: Boolean = false
)

enum class ContainmentLevel(val label: String) {
    FREE("Free"),
    ON_DEMAND_RARE("On demand (Rare)"),
    STRICT_RESTRICTED("Frozen (Strict)"),
    HIBERNATED("Hibernated")
}

data class AppContainmentItem(
    val packageName: String,
    val label: String,
    val isSystem: Boolean,
    val isProtectedCritical: Boolean,
    val isGame: Boolean,
    val recommendedLevel: ContainmentLevel,
    val currentBgMode: String = "allow",
    val currentWakeLockMode: String = "allow",
    val currentBucket: Int = 10,
    val isInLockedApps: Boolean = false,
    val isNetBlocked: Boolean = false,
    val isHibernated: Boolean = false,
    val isAutoStartBlocked: Boolean = false
)

data class GameEntry(
    val packageName: String,
    val label: String,
    val mtkDriverEnabled: Boolean = false,
    val angleEnabled: Boolean = false,
    val gameMode: String = "standard",
    val downscaleInfo: String = "Native (100%)",
    val aotStatus: String = "verify",
    val inTurboSched: Boolean = false
)

data class QuickProfile(
    val id: String,
    val name: String,
    val tagline: String,
    val badge: String,
    val whatItDoesList: List<String>,
    val whatItDoesNotTouch: String,
    val tweakIds: List<String>,
    val runPostRebootCleanup: Boolean = false,
    val runStrictContainment: Boolean = false,
    val runStorageTrim: Boolean = false
)

data class MythEntry(
    val claim: String,
    val verdict: String,
    val explanation: String
)

data class InfoDialogContent(
    val title: String,
    val whatItDoes: String,
    val whatItAffects: String,
    val howToRevert: String
)
