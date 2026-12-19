package com.megabyte11.hypersuck.domain.catalog

import com.megabyte11.hypersuck.domain.model.DebloatEntry
import com.megabyte11.hypersuck.domain.model.DebloatTier

/**
 * Curated, crash-loop-free Debloat catalog for HyperOS 2/3/4 (Global / POCO / Redmi / Xiaomi).
 * Zero placebo /overlay/ RROs. Every single entry documents explicitly what it affects or breaks.
 */
object DebloatCatalog {

    val entries: List<DebloatEntry> = listOf(
        // ==================== GREEN · 100 % SAFE (30 PACKAGES) ====================
        DebloatEntry(
            packageName = "com.miui.msa.global",
            name = "MSA (MIUI System Ads)",
            tier = DebloatTier.SAFE,
            whatItDoes = "Main ad engine inside HyperOS system apps.",
            ecosystemWarning = "Breaks nothing useful. Removes native ads and saves data/battery."
        ),
        DebloatEntry(
            packageName = "com.miui.analytics",
            name = "Xiaomi Analytics",
            tier = DebloatTier.SAFE,
            whatItDoes = "Telemetry and usage statistics collection daemon.",
            ecosystemWarning = "Breaks nothing. Improves privacy and reduces background activity."
        ),
        DebloatEntry(
            packageName = "com.miui.daemon",
            name = "MIUI Daemon",
            tier = DebloatTier.SAFE,
            whatItDoes = "Hidden system diagnostics and metrics service.",
            ecosystemWarning = "Breaks nothing on Global ROM."
        ),
        DebloatEntry(
            packageName = "com.miui.bugreport",
            name = "Xiaomi Bug Reports",
            tier = DebloatTier.SAFE,
            whatItDoes = "Collects and uploads system error logs to Xiaomi servers.",
            ecosystemWarning = "Only removes Xiaomi's crash report generator; does not affect stability."
        ),
        DebloatEntry(
            packageName = "com.miui.miservice",
            name = "Services & Feedback",
            tier = DebloatTier.SAFE,
            whatItDoes = "Support and feedback submission app for Xiaomi.",
            ecosystemWarning = "Breaks nothing in the system; only removes the 'Feedback' option in Settings."
        ),
        DebloatEntry(
            packageName = "com.miui.yellowpage",
            name = "Xiaomi Yellow Pages",
            tier = DebloatTier.SAFE,
            whatItDoes = "Commercial caller ID directory inherited from MIUI China.",
            ecosystemWarning = "Does not affect calls or Google Phone's spam ID."
        ),
        DebloatEntry(
            packageName = "com.miui.hybrid",
            name = "Quick Apps (Hybrid)",
            tier = DebloatTier.SAFE,
            whatItDoes = "Xiaomi's install-free web mini-app engine.",
            ecosystemWarning = "Does not break regular apps or the Play Store."
        ),
        DebloatEntry(
            packageName = "com.miui.hybrid.accessory",
            name = "Quick Apps Accessory",
            tier = DebloatTier.SAFE,
            whatItDoes = "Background companion component for Quick Apps.",
            ecosystemWarning = "Does not break any useful feature."
        ),
        DebloatEntry(
            packageName = "com.miui.thirdappassistant",
            name = "Third App Assistant",
            tier = DebloatTier.SAFE,
            whatItDoes = "Hidden third-party app recommendation and telemetry assistant.",
            ecosystemWarning = "Does not break any installed app."
        ),
        DebloatEntry(
            packageName = "com.miui.android.fashiongallery",
            name = "Wallpaper Carousel (Glance)",
            tier = DebloatTier.SAFE,
            whatItDoes = "Replaces the lock screen wallpaper with news and ads in the background.",
            ecosystemWarning = "Only removes the promotional carousel; your regular wallpapers remain intact."
        ),
        DebloatEntry(
            packageName = "com.miui.global.minusscreen",
            name = "App Vault",
            tier = DebloatTier.SAFE,
            whatItDoes = "-1 screen with news and promotional widgets to the left of the home screen.",
            ecosystemWarning = "Does not affect the launcher or main home screen widgets."
        ),
        DebloatEntry(
            packageName = "com.miui.videoplayer",
            name = "Mi Video",
            tier = DebloatTier.SAFE,
            whatItDoes = "Video player with ads and frequent Xiaomi notifications.",
            ecosystemWarning = "Gallery still plays videos normally (or use VLC / MX Player)."
        ),
        DebloatEntry(
            packageName = "com.miui.player",
            name = "Mi Music",
            tier = DebloatTier.SAFE,
            whatItDoes = "Preinstalled music player with ads and recommendations.",
            ecosystemWarning = "Does not affect Spotify, YouTube Music, or other players."
        ),
        DebloatEntry(
            packageName = "com.android.browser",
            name = "Mi Browser (Classic)",
            tier = DebloatTier.SAFE,
            whatItDoes = "Native Xiaomi browser with a news feed and telemetry.",
            ecosystemWarning = "Does not affect Chrome, Brave, or Firefox."
        ),
        DebloatEntry(
            packageName = "com.mi.globalbrowser",
            name = "Mi Browser Global",
            tier = DebloatTier.SAFE,
            whatItDoes = "Global Xiaomi browser with promotional notifications.",
            ecosystemWarning = "Make sure you have another browser (Chrome/Brave) before removing it."
        ),
        DebloatEntry(
            packageName = "com.xiaomi.mipicks",
            name = "GetApps (Xiaomi Store)",
            tier = DebloatTier.SAFE,
            whatItDoes = "Alternative Xiaomi app store with ad notifications.",
            ecosystemWarning = "Does not affect Google Play Store or System Apps Updater."
        ),
        DebloatEntry(
            packageName = "com.xiaomi.glgm",
            name = "Xiaomi Game Center",
            tier = DebloatTier.SAFE,
            whatItDoes = "Promotional gaming portal (NOT Game Turbo).",
            ecosystemWarning = "Removing it does NOT affect Game Turbo or WildBoost."
        ),
        DebloatEntry(
            packageName = "com.xiaomi.payment",
            name = "Mi Coin / Xiaomi Payments",
            tier = DebloatTier.SAFE,
            whatItDoes = "Virtual currency service for the China/Global theme store.",
            ecosystemWarning = "Does not affect Google Wallet, NFC, or banking payments."
        ),
        DebloatEntry(
            packageName = "com.mipay.wallet.in",
            name = "Mi Pay / Mi Credit (Stub)",
            tier = DebloatTier.SAFE,
            whatItDoes = "Preinstalled regional Xiaomi financial service.",
            ecosystemWarning = "Does not affect Google Wallet or your banking apps."
        ),
        DebloatEntry(
            packageName = "com.android.bookmarkprovider",
            name = "Bookmark Provider",
            tier = DebloatTier.SAFE,
            whatItDoes = "Legacy bookmark provider for older browsers.",
            ecosystemWarning = "Does not affect Chrome, Brave, or modern browsers."
        ),
        DebloatEntry(
            packageName = "com.android.dreams.phototable",
            name = "Photo Table Screensaver",
            tier = DebloatTier.SAFE,
            whatItDoes = "Classic photo screensaver shown while docked/charging.",
            ecosystemWarning = "Breaks nothing; does not affect Always-On Display (AOD)."
        ),
        DebloatEntry(
            packageName = "com.android.dreams.basic",
            name = "Basic Screensavers",
            tier = DebloatTier.SAFE,
            whatItDoes = "Generic color screensaver while charging.",
            ecosystemWarning = "Breaks nothing and does not affect AOD."
        ),
        DebloatEntry(
            packageName = "com.google.android.partnersetup",
            name = "Google Partner Setup",
            tier = DebloatTier.SAFE,
            whatItDoes = "Helper used only during initial setup of a new device.",
            ecosystemWarning = "Unnecessary after initial setup; does not affect Google Play."
        ),
        DebloatEntry(
            packageName = "com.google.android.feedback",
            name = "Google Feedback Agent",
            tier = DebloatTier.SAFE,
            whatItDoes = "Sends screenshots and reports when a Google app crashes.",
            ecosystemWarning = "Does not affect the operation of any Google app."
        ),
        DebloatEntry(
            packageName = "com.google.android.safetycore",
            name = "Android System SafetyCore",
            tier = DebloatTier.SAFE,
            whatItDoes = "Google's background on-device image classifier.",
            ecosystemWarning = "Only disables the local sensitive content filter in Google Messages."
        ),
        DebloatEntry(
            packageName = "com.facebook.services",
            name = "Facebook Services",
            tier = DebloatTier.SAFE,
            whatItDoes = "Hidden silent background updater service from Meta.",
            ecosystemWarning = "Does not break Facebook, Instagram, or WhatsApp."
        ),
        DebloatEntry(
            packageName = "com.facebook.system",
            name = "Facebook App Installer",
            tier = DebloatTier.SAFE,
            whatItDoes = "Preinstalled silent installer from Meta.",
            ecosystemWarning = "Does not break any Meta app."
        ),
        DebloatEntry(
            packageName = "com.facebook.appmanager",
            name = "Facebook App Manager",
            tier = DebloatTier.SAFE,
            whatItDoes = "Background manager from Meta.",
            ecosystemWarning = "Does not break any Meta app."
        ),
        DebloatEntry(
            packageName = "com.amazon.appmanager",
            name = "Amazon App Manager",
            tier = DebloatTier.SAFE,
            whatItDoes = "Preinstalled promotional stub from Amazon.",
            ecosystemWarning = "Does not break Amazon Shopping or Prime Video."
        ),
        DebloatEntry(
            packageName = "cn.wps.xiaomi.abroad.lite",
            name = "Mi Doc Viewer (WPS Lite)",
            tier = DebloatTier.SAFE,
            whatItDoes = "Preinstalled ad-supported WPS document viewer.",
            ecosystemWarning = "Only removes the built-in viewer; you can open PDFs/Docs with Google Drive or another app."
        ),
        DebloatEntry(
            packageName = "android.autoinstalls.config.Xiaomi.model",
            name = "Xiaomi Initial Auto-Installer",
            tier = DebloatTier.SAFE,
            whatItDoes = "Configures automatic downloads of promotional apps after first boot.",
            ecosystemWarning = "None in daily use after initial setup."
        ),
        DebloatEntry(
            packageName = "com.android.providers.partnerbookmarks",
            name = "Partner Bookmarks",
            tier = DebloatTier.SAFE,
            whatItDoes = "Provides sponsored carrier/partner bookmarks in browsers.",
            ecosystemWarning = "None; your personal bookmarks are untouched."
        ),
        DebloatEntry(
            packageName = "com.android.traceur",
            name = "System Tracing (Traceur)",
            tier = DebloatTier.SAFE,
            whatItDoes = "Internal Perfetto/systrace performance capture tool for developers.",
            ecosystemWarning = "None in daily use."
        ),
        DebloatEntry(
            packageName = "com.android.egg",
            name = "Android Easter Egg",
            tier = DebloatTier.SAFE,
            whatItDoes = "Hidden mini-game opened by repeatedly tapping the Android version in Settings.",
            ecosystemWarning = "None; it is just the Easter egg mini-game."
        ),
        DebloatEntry(
            packageName = "com.android.microdroid.empty_payload",
            name = "Microdroid Empty Payload",
            tier = DebloatTier.SAFE,
            whatItDoes = "Empty sample payload for the Microdroid virtual machine.",
            ecosystemWarning = "None in daily use."
        ),
        DebloatEntry(
            packageName = "com.bsp.catchlog",
            name = "BSP Log Catcher",
            tier = DebloatTier.SAFE,
            whatItDoes = "Collects low-level logs from the Board Support Package (hardware).",
            ecosystemWarning = "None; reduces diagnostic writes and wakeups."
        ),
        DebloatEntry(
            packageName = "com.debug.loggerui",
            name = "DebugLoggerUI (MediaTek)",
            tier = DebloatTier.SAFE,
            whatItDoes = "Debug UI and daemon for capturing MTK modem/kernel logs.",
            ecosystemWarning = "None; saves RAM and background CPU cycles."
        ),
        DebloatEntry(
            packageName = "com.google.android.adservices.api",
            name = "Google Privacy Sandbox / AdServices",
            tier = DebloatTier.SAFE,
            whatItDoes = "Google advertising API for ad measurement and interest topics.",
            ecosystemWarning = "None on apps or the Play Store."
        ),
        DebloatEntry(
            packageName = "com.google.android.ondevicepersonalization.services",
            name = "On-Device Personalization (Ads)",
            tier = DebloatTier.SAFE,
            whatItDoes = "Analyzes preferences locally for ad targeting.",
            ecosystemWarning = "None; improves privacy without breaking apps."
        ),
        DebloatEntry(
            packageName = "com.google.android.federatedcompute",
            name = "Google Federated Learning",
            tier = DebloatTier.SAFE,
            whatItDoes = "Distributed training of Google telemetry models while idle.",
            ecosystemWarning = "None; prevents background compute and network activity."
        ),
        DebloatEntry(
            packageName = "com.google.android.gms.location.history",
            name = "Legacy Location History",
            tier = DebloatTier.SAFE,
            whatItDoes = "Legacy module for continuous location history tracking.",
            ecosystemWarning = "GPS and Google Maps work normally; only stops legacy location history."
        ),
        DebloatEntry(
            packageName = "com.google.android.as.oss",
            name = "Private Compute Services",
            tier = DebloatTier.SAFE,
            whatItDoes = "Network bridge for downloading Android System Intelligence AI models.",
            ecosystemWarning = "Only stops updates to local Live Caption models."
        ),
        DebloatEntry(
            packageName = "com.mi.globalminusscreen",
            name = "App Vault",
            tier = DebloatTier.SAFE,
            whatItDoes = "Left launcher screen with promotional widgets, weather, and news.",
            ecosystemWarning = "Removes that side screen (-1) from the launcher; you can use Google Discover or disable it."
        ),
        DebloatEntry(
            packageName = "com.mi.appfinder",
            name = "Xiaomi Global Search (App Finder)",
            tier = DebloatTier.SAFE,
            whatItDoes = "Internal search engine with online store suggestions.",
            ecosystemWarning = "POCO Launcher's app drawer keeps its own local search."
        ),
        DebloatEntry(
            packageName = "com.miui.misightservice",
            name = "MiSight Telemetry",
            tier = DebloatTier.SAFE,
            whatItDoes = "Collects crash diagnostics and stability metrics for Xiaomi.",
            ecosystemWarning = "None in daily use."
        ),
        DebloatEntry(
            packageName = "com.miui.audiomonitor",
            name = "MIUI Audio Monitor",
            tier = DebloatTier.SAFE,
            whatItDoes = "Internal audio diagnostic and metrics collection service.",
            ecosystemWarning = "None; sound, calls, and Bluetooth remain unaffected."
        ),
        DebloatEntry(
            packageName = "com.miui.vsimcore",
            name = "Xiaomi Virtual Roaming (vSIM)",
            tier = DebloatTier.SAFE,
            whatItDoes = "Infrastructure for Xiaomi virtual data plans during international travel.",
            ecosystemWarning = "None; your physical SIM cards and eSIMs work normally."
        ),
        DebloatEntry(
            packageName = "com.xiaomi.barrage",
            name = "Floating Notifications (Barrage)",
            tier = DebloatTier.SAFE,
            whatItDoes = "Shows scrolling messages over games or videos (danmaku style).",
            ecosystemWarning = "Only removes floating danmaku bubbles; your regular notifications stay intact."
        ),
        DebloatEntry(
            packageName = "com.mediatek.atmwifimeta",
            name = "MediaTek Wi-Fi Factory Test",
            tier = DebloatTier.SAFE,
            whatItDoes = "MediaTek production-line META calibration tool.",
            ecosystemWarning = "None; system Wi-Fi remains intact."
        ),
        DebloatEntry(
            packageName = "com.mediatek.lbs.em2.ui",
            name = "MediaTek GPS Engineer Mode",
            tier = DebloatTier.SAFE,
            whatItDoes = "Lab testing interface for the GNSS receiver.",
            ecosystemWarning = "None; GPS works completely normally."
        ),
        DebloatEntry(
            packageName = "com.mediatek.location.mtkgeofence",
            name = "MediaTek GPS Geofencing",
            tier = DebloatTier.SAFE,
            whatItDoes = "Proprietary MTK geofencing service redundant with Google Location.",
            ecosystemWarning = "None on maps or ride-sharing apps."
        ),
        DebloatEntry(
            packageName = "com.mediatek.mdmconfig",
            name = "MediaTek Modem Configurator",
            tier = DebloatTier.SAFE,
            whatItDoes = "Radio parameter diagnostic tool for testing.",
            ecosystemWarning = "None; mobile data and 5G work normally."
        ),
        DebloatEntry(
            packageName = "com.mediatek.mdmlsample",
            name = "MediaTek Modem Telemetry (MDML)",
            tier = DebloatTier.SAFE,
            whatItDoes = "Radio and telephony log sampler for engineering debugging.",
            ecosystemWarning = "None on calls or mobile network."
        ),
        DebloatEntry(
            packageName = "com.mediatek.ygps",
            name = "MediaTek YGPS Utility",
            tier = DebloatTier.SAFE,
            whatItDoes = "Satellite diagnostic app used in factory testing.",
            ecosystemWarning = "None; Google Maps and Waze remain unaffected."
        ),
        DebloatEntry(
            packageName = "com.wdstechnology.android.kryten",
            name = "Carrier Provisioning (Kryten)",
            tier = DebloatTier.SAFE,
            whatItDoes = "Legacy OMA DM client for automatic APN configuration messages.",
            ecosystemWarning = "None; already configured APNs are preserved."
        ),

        // ==================== YELLOW · OPTIONAL / ECOSYSTEM (72 PACKAGES) ====================
        DebloatEntry(
            packageName = "com.xiaomi.xmsfkeeper",
            name = "XMSF Keeper",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Keeps alive and force-restarts the Xiaomi push daemon (com.xiaomi.xmsf).",
            ecosystemWarning = "Breaks: automatic recovery of MiPush / Find Device if you use Xiaomi push services (FCM/WhatsApp/Telegram remain unaffected)."
        ),
        DebloatEntry(
            packageName = "com.milink.service",
            name = "MiLink / HyperConnect Cast",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Wireless projection to TV, Mi Share, and Xiaomi continuity.",
            ecosystemWarning = "Breaks: casting screen to TV (Cast) and Mi Share with other Xiaomi devices."
        ),
        DebloatEntry(
            packageName = "com.xiaomi.continuity.sdkapp",
            name = "HyperOS Continuity SDK",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Shared clipboard and app continuity across Xiaomi devices.",
            ecosystemWarning = "Breaks: copy/paste and opening apps between your phone and a Xiaomi Pad or PC."
        ),
        DebloatEntry(
            packageName = "com.xiaomi.hypercomm",
            name = "Xiaomi HyperComm",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Shared calls and networking inside the HyperOS ecosystem.",
            ecosystemWarning = "Breaks: answering calls or automatically sharing 5G with a Xiaomi tablet/laptop."
        ),
        DebloatEntry(
            packageName = "com.xiaomi.mis",
            name = "Xiaomi Interconnectivity (MIS)",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Nearby discovery core for the Xiaomi ecosystem.",
            ecosystemWarning = "Breaks: automatic quick pairing with Xiaomi tablets, speakers, or PCs."
        ),
        DebloatEntry(
            packageName = "com.xiaomi.aicr",
            name = "AI Gallery (AICR)",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "AI engine for magic eraser, subject cutout, and expansion in Gallery.",
            ecosystemWarning = "Breaks: AI Eraser and smart editing inside Xiaomi Gallery."
        ),
        DebloatEntry(
            packageName = "com.xiaomi.aiservice",
            name = "Xiaomi AI Service",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Auxiliary HyperAI services running in the background.",
            ecosystemWarning = "Breaks: native HyperAI features (Xiaomi AI captions/summaries)."
        ),
        DebloatEntry(
            packageName = "com.mi.healthglobal",
            name = "Mi Fitness (Global Health)",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Fitness tracking app for Xiaomi watches and bands.",
            ecosystemWarning = "Breaks: pairing and data sync for Xiaomi Band / Xiaomi Watch."
        ),
        DebloatEntry(
            packageName = "com.xiaomi.discover",
            name = "System Apps Updater",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Downloads updates for POCO Launcher, Gallery, and Security.",
            ecosystemWarning = "Breaks: 'System apps updater' in Settings (better to Freeze it in Apps)."
        ),
        DebloatEntry(
            packageName = "com.miui.cleaner",
            name = "Xiaomi Cleaner",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Cache cleaner module built into the Security app.",
            ecosystemWarning = "Breaks: the 'Cleaner' button inside Security (does not affect the rest of Security)."
        ),
        DebloatEntry(
            packageName = "com.google.android.aicore",
            name = "Google AICore (Gemini Nano)",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Local engine for Google Gemini Nano models in the background.",
            ecosystemWarning = "Breaks: offline AI features in Google apps (does not affect the regular Gemini web app)."
        ),
        DebloatEntry(
            packageName = "com.xiaomi.midrop",
            name = "ShareMe (Mi Drop)",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Xiaomi's Wi-Fi Direct file transfer app.",
            ecosystemWarning = "Breaks: ShareMe only (Google Quick Share and Bluetooth remain intact)."
        ),
        DebloatEntry(
            packageName = "com.duokan.phone.remotecontroller",
            name = "Mi Remote (IR Blaster)",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Remote control for TVs and ACs using the IR blaster.",
            ecosystemWarning = "Breaks: native IR remote control (you can use another IR app)."
        ),
        DebloatEntry(
            packageName = "com.xiaomi.scanner",
            name = "Xiaomi Scanner",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Standalone app for scanning QR codes and documents.",
            ecosystemWarning = "Breaks: the Scanner app and scan shortcut (the camera still reads QR codes)."
        ),
        DebloatEntry(
            packageName = "com.miui.compass",
            name = "Xiaomi Compass",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Preinstalled compass and level app.",
            ecosystemWarning = "Breaks: only the Compass app (Google Maps and the magnetic sensor stay normal)."
        ),
        DebloatEntry(
            packageName = "com.miui.phrase",
            name = "Xiaomi Frequent Phrases",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Quick text snippets when selecting text input fields.",
            ecosystemWarning = "Breaks: only the 'Frequent phrases' option in the text selection popup menu."
        ),
        DebloatEntry(
            packageName = "com.miui.cloudbackup",
            name = "Xiaomi Cloud Backup",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Automatic backups of photos and settings to Xiaomi Cloud.",
            ecosystemWarning = "Breaks: automatic Xiaomi Cloud backups (does NOT affect Google Photos or Google Drive)."
        ),
        DebloatEntry(
            packageName = "com.google.android.apps.wellbeing",
            name = "Digital Wellbeing",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Tracks usage time for each app in the background.",
            ecosystemWarning = "Breaks: 'Digital Wellbeing and parental controls' in Settings."
        ),
        DebloatEntry(
            packageName = "com.google.android.projection.gearhead",
            name = "Android Auto",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Connects your phone to a car's infotainment display.",
            ecosystemWarning = "Breaks: projection onto car displays with Android Auto."
        ),
        DebloatEntry(
            packageName = "com.google.android.videos",
            name = "Google TV",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Movie app and Google TV remote control.",
            ecosystemWarning = "Breaks: only the Google TV app (YouTube and Chromecast remain normal)."
        ),
        DebloatEntry(
            packageName = "com.google.android.play.games",
            name = "Google Play Games",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Profile, achievements, and cloud saves for Play Games.",
            ecosystemWarning = "Breaks: automatic sign-in and cloud saves in games using Play Games."
        ),
        DebloatEntry(
            packageName = "com.google.android.marvin.talkback",
            name = "TalkBack (Accessibility)",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Google's spoken screen reader for accessibility.",
            ecosystemWarning = "Breaks: TalkBack and spoken accessibility menus."
        ),
        DebloatEntry(
            packageName = "com.android.bips",
            name = "Wi-Fi Print Service",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Discovers printers on your local Wi-Fi network.",
            ecosystemWarning = "Breaks: printing directly over Wi-Fi from Android."
        ),
        DebloatEntry(
            packageName = "com.android.wallpaper.livepicker",
            name = "Live Wallpaper Picker",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Lets you apply third-party animated 3D live wallpapers.",
            ecosystemWarning = "Breaks: setting live wallpapers; regular wallpapers remain unaffected."
        ),
        DebloatEntry(
            packageName = "com.android.DeviceAsWebcam",
            name = "Phone as USB Webcam",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Lets you use the phone's cameras as a UVC webcam when plugged into a PC.",
            ecosystemWarning = "Breaks: native USB Webcam mode when connected to a computer."
        ),
        DebloatEntry(
            packageName = "com.android.printspooler",
            name = "Android Print Spooler",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Manages print jobs sent to local or network printers from the system.",
            ecosystemWarning = "Breaks: printing directly from Android without an external app."
        ),
        DebloatEntry(
            packageName = "com.android.privatespace",
            name = "Android Private Space",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Isolated Android container for hiding apps and accounts under a separate lock.",
            ecosystemWarning = "Breaks: creating or opening the Private Space section."
        ),
        DebloatEntry(
            packageName = "com.android.stk",
            name = "SIM Toolkit Menu",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Interface for interactive menus and flash messages sent by your SIM carrier.",
            ecosystemWarning = "Breaks: access to the SIM services menu (legacy carrier tools); calls and internet remain unaffected."
        ),
        DebloatEntry(
            packageName = "com.android.systemui.accessibility.accessibilitymenu",
            name = "Floating Accessibility Menu",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Floating on-screen button with volume, screenshot, and power shortcuts.",
            ecosystemWarning = "Breaks: the floating Accessibility Menu button."
        ),
        DebloatEntry(
            packageName = "com.android.wallpaperbackup",
            name = "Cloud Wallpaper Backup",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Saves your current wallpaper to your Google backup.",
            ecosystemWarning = "Breaks: automatic wallpaper restore when switching phones."
        ),
        DebloatEntry(
            packageName = "com.android.hotwordenrollment.okgoogle",
            name = "\"Hey Google\" Hotword",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Detects the \"Ok/Hey Google\" voice command via the microphone DSP.",
            ecosystemWarning = "Breaks: waking Gemini/Assistant by voice with the screen off; button activation still works."
        ),
        DebloatEntry(
            packageName = "com.android.hotwordenrollment.xgoogle",
            name = "\"Ok Google\" Auxiliary Engine",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Companion acoustic model for Google hotword recognition.",
            ecosystemWarning = "Breaks: hands-free activation of Google Assistant/Gemini."
        ),
        DebloatEntry(
            packageName = "com.google.ambient.streaming",
            name = "Google Cross-Device Streaming",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Lets you stream phone apps to a Chromebook via Phone Hub.",
            ecosystemWarning = "Breaks: app streaming to Chromebook."
        ),
        DebloatEntry(
            packageName = "com.google.android.accessibility.switchaccess",
            name = "Switch Access Accessibility",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Device control using external switches or facial gestures.",
            ecosystemWarning = "Breaks: support for external accessibility switches."
        ),
        DebloatEntry(
            packageName = "com.google.android.apps.bard",
            name = "Google Gemini (AI Assistant)",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Official client for Google's Gemini conversational assistant.",
            ecosystemWarning = "Breaks: direct access to the built-in Gemini assistant; the web version still works."
        ),
        DebloatEntry(
            packageName = "com.google.android.apps.photos",
            name = "Google Photos",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Gallery and automatic photo/video backup to Google cloud.",
            ecosystemWarning = "Breaks: Google Photos backup and cloud albums; Xiaomi Gallery is unaffected."
        ),
        DebloatEntry(
            packageName = "com.google.android.apps.restore",
            name = "Google Migration / Restore",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Wizard for transferring data over cable or cloud from another Android/iPhone.",
            ecosystemWarning = "Breaks: guided initial migration of Google Drive backups."
        ),
        DebloatEntry(
            packageName = "com.google.android.apps.safetyhub",
            name = "Personal Safety (Safety Hub)",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Medical info on the lock screen, earthquake alerts, and safety check.",
            ecosystemWarning = "Breaks: emergency medical card, earthquake alerts, and Google SOS detection."
        ),
        DebloatEntry(
            packageName = "com.google.android.apps.setupwizard.searchselector",
            name = "Search Engine Selector",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Shows the regulatory screen to pick a default search engine during setup.",
            ecosystemWarning = "Only needed during initial setup under DMA regulations."
        ),
        DebloatEntry(
            packageName = "com.google.android.apps.subscriptions.red",
            name = "Google One",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Manages expanded storage, benefits, and backups in Google One.",
            ecosystemWarning = "Breaks: the Google One management app and backups made from it."
        ),
        DebloatEntry(
            packageName = "com.google.android.apps.tachyon",
            name = "Google Meet (Video Calls)",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Preinstalled Google Meet video calling client.",
            ecosystemWarning = "Breaks: video calls from Google Meet."
        ),
        DebloatEntry(
            packageName = "com.google.android.apps.youtube.music",
            name = "YouTube Music",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Official YouTube music streaming player.",
            ecosystemWarning = "Breaks: official YouTube Music app (can be reinstalled from Play Store)."
        ),
        DebloatEntry(
            packageName = "com.google.android.gms.policy_sidecar_aps",
            name = "Play Services Auxiliary Policies",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Auxiliary dynamic configuration module for Google Play components.",
            ecosystemWarning = "May delay silent flag updates in Google Play."
        ),
        DebloatEntry(
            packageName = "com.google.android.gms.supervision",
            name = "Family Link Parental Controls",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Parental supervision and screen-time limit engine for Google Family Link.",
            ecosystemWarning = "Breaks: Family Link parental controls on the device."
        ),
        DebloatEntry(
            packageName = "com.google.android.health.connect.backuprestore",
            name = "Health Connect Backup",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Backs up and restores Health Connect fitness/health records in the cloud.",
            ecosystemWarning = "Breaks: cloud backup of Health Connect data."
        ),
        DebloatEntry(
            packageName = "com.google.android.healthconnect.controller",
            name = "Health Connect",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Central Android bridge for sharing steps, sleep, and heart rate between fitness apps.",
            ecosystemWarning = "Breaks: syncing between Mi Fitness / Strava / Google Fit / Samsung Health."
        ),
        DebloatEntry(
            packageName = "com.google.android.printservice.recommendation",
            name = "Print Service Recommender",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Detects nearby Wi-Fi printers and suggests brand plugins.",
            ecosystemWarning = "Breaks: automatic discovery of new printers over Wi-Fi."
        ),
        DebloatEntry(
            packageName = "com.google.android.syncadapters.calendar",
            name = "Google Calendar Sync",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Syncs events from your Google account to system calendar apps.",
            ecosystemWarning = "Breaks: syncing Google events into Xiaomi's native Calendar app."
        ),
        DebloatEntry(
            packageName = "com.google.android.verifier",
            name = "Android System Key Verifier",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Verifies E2EE cryptographic keys between contacts in Google Messages.",
            ecosystemWarning = "Breaks: QR code verification of encrypted keys in Google Messages."
        ),
        DebloatEntry(
            packageName = "com.google.android.youtube",
            name = "YouTube (System)",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Preinstalled YouTube app on the system partition.",
            ecosystemWarning = "Removes official YouTube (useful if you use an alternative or browser)."
        ),
        DebloatEntry(
            packageName = "com.mi.android.globalFileexplorer",
            name = "Xiaomi File Manager",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Preinstalled file explorer with a cleaner and downloads tab.",
            ecosystemWarning = "Breaks: Xiaomi Files app (install Solid Explorer, ZArchiver, or Files by Google first)."
        ),
        DebloatEntry(
            packageName = "com.microsoft.appmanager",
            name = "Link to Windows (Companion)",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Syncs notifications, photos, calls, and clipboard with Windows 11.",
            ecosystemWarning = "Breaks: Phone Link with a Windows PC."
        ),
        DebloatEntry(
            packageName = "com.microsoft.deviceintegrationservice",
            name = "Microsoft Device Integration",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Background helper daemon for Link to Windows and PC continuity.",
            ecosystemWarning = "Breaks: continuity and screen mirroring on Windows 11."
        ),
        DebloatEntry(
            packageName = "com.microsoftsdk.crossdeviceservicebroker",
            name = "Microsoft Cross-Device Broker",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Discovery channel for nearby Microsoft devices.",
            ecosystemWarning = "Breaks: automatic detection of your nearby Windows PC."
        ),
        DebloatEntry(
            packageName = "com.miui.accessibility",
            name = "MIUI Accessibility Suite",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Xiaomi's own voice, caption, and magnifier services.",
            ecosystemWarning = "Breaks: built-in HyperOS accessibility features."
        ),
        DebloatEntry(
            packageName = "com.miui.cloudservice",
            name = "Xiaomi Cloud Core",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Core cloud storage infrastructure for Xiaomi.",
            ecosystemWarning = "Breaks: Xiaomi Cloud, Gallery/Notes/Settings backup, and i.mi.com web access."
        ),
        DebloatEntry(
            packageName = "com.miui.micloudsync",
            name = "Xiaomi Cloud Sync",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Keeps Contacts, Notes, Recordings, and Wi-Fi keys synced to your Mi account.",
            ecosystemWarning = "Breaks: automatic syncing with Xiaomi Cloud."
        ),
        DebloatEntry(
            packageName = "com.miui.extraphoto",
            name = "AI Gallery (ExtraPhoto)",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Advanced editing modules like AI Eraser, dynamic sky, and expansion.",
            ecosystemWarning = "Breaks: AI editing tools inside Xiaomi Gallery."
        ),
        DebloatEntry(
            packageName = "com.miui.mediaviewer",
            name = "MIUI Media Viewer",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Lightweight built-in viewer for previewing photos/PDFs/videos from File Manager.",
            ecosystemWarning = "Breaks: quick preview in Xiaomi Files (files will open in other apps)."
        ),
        DebloatEntry(
            packageName = "com.miui.mishare.connectivity",
            name = "Xiaomi Share (Quick Transfer)",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "High-speed Wi-Fi Direct protocol to send files to Xiaomi/OPPO/vivo phones.",
            ecosystemWarning = "Breaks: Xiaomi Share button (Google Quick Share remains unaffected)."
        ),
        DebloatEntry(
            packageName = "com.miui.qr",
            name = "Native QR Scanner",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "QR code reader integrated into Control Center and quick camera.",
            ecosystemWarning = "Breaks: the Scan QR shortcut in the quick settings panel."
        ),
        DebloatEntry(
            packageName = "com.miui.touchassistant",
            name = "Quick Ball",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Customizable floating edge button with 5 quick shortcuts.",
            ecosystemWarning = "Breaks: the Quick Ball feature in Additional Settings."
        ),
        DebloatEntry(
            packageName = "com.xiaomi.aiasst.vision",
            name = "HyperOS AI Vision",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "OCR engine for copying text from images, translating on screen, and scanning documents.",
            ecosystemWarning = "Breaks: extracting text from screenshots/photos and HyperAI visual translation."
        ),
        DebloatEntry(
            packageName = "com.xiaomi.aon",
            name = "AON Smart Sensor",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Low-power front camera sensing to keep the screen on while looking at it or detect air gestures.",
            ecosystemWarning = "Breaks: gaze-based keep screen on and auto-lock when looking away."
        ),
        DebloatEntry(
            packageName = "com.xiaomi.cameramind",
            name = "CameraMind (Camera AI)",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Neural engine for scene recognition, focus tracking, and adaptive HDR.",
            ecosystemWarning = "Breaks: automatic AI scene detection and focus tracking in Camera."
        ),
        DebloatEntry(
            packageName = "com.xiaomi.cameratools",
            name = "Xiaomi CameraTools",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Helper library for filters, watermarks, and effects in the Camera app.",
            ecosystemWarning = "Breaks: some advanced filters or custom watermarks in Camera."
        ),
        DebloatEntry(
            packageName = "com.xiaomi.mi_connect_service",
            name = "HyperOS Interconnectivity (Mi Connect)",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Core bus for connecting Xiaomi Pad, Smart Hub, shared audio, and PC clipboard.",
            ecosystemWarning = "Breaks: HyperOS Interconnectivity, Smart Hub, and Xiaomi tablet/laptop continuity."
        ),
        DebloatEntry(
            packageName = "com.xiaomi.mirror",
            name = "HyperOS Mirror (PC/Tablet Screen)",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Lets you open and control phone windows from a Xiaomi Pad or PC.",
            ecosystemWarning = "Breaks: screen projection to Xiaomi Pad / Smart Connect."
        ),
        DebloatEntry(
            packageName = "com.xiaomi.simactivate.service",
            name = "Xiaomi SIM Activation Service",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Sends a silent verification SMS to activate Find Device, Mi Message, and SMS Sync.",
            ecosystemWarning = "Breaks: SMS reactivation of Mi Cloud / Find Device after changing SIMs."
        ),
        DebloatEntry(
            packageName = "com.xiaomi.trustservice",
            name = "Xiaomi Trust Service",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Verifies trusted identity between devices linked to the same Mi account.",
            ecosystemWarning = "Breaks: trusted unlock and secure handoff with Xiaomi watches/tablets."
        ),
        DebloatEntry(
            packageName = "com.tencent.soter.soterserver",
            name = "Soter Biometric Framework",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Tencent biometric standard used by Chinese payment apps (WeChat Pay).",
            ecosystemWarning = "Breaks: fingerprint payments inside WeChat or Chinese banking apps."
        ),
        DebloatEntry(
            packageName = "org.ifaa.aidl.manager",
            name = "IFAA Biometric Manager",
            tier = DebloatTier.CAUTION_ECOSYSTEM,
            whatItDoes = "Chinese biometric authentication standard (Alipay / CN ecosystems).",
            ecosystemWarning = "Breaks: fingerprint authentication in Alipay and Chinese financial apps."
        ),

        // ==================== RED · EXPERT UNLOCK / SYSTEM CRITICAL (16 PACKAGES) ====================
        DebloatEntry(
            packageName = "com.xiaomi.joyose",
            name = "Joyose (Game Turbo & Thermals)",
            tier = DebloatTier.PROTECTED_LOCKED,
            whatItDoes = "Coordinates Game Turbo profiles, FPSGO, MAGT, and 44 °C thermal protection.",
            ecosystemWarning = "LOCKED: Removing it breaks Game Turbo and may overheat the battery."
        ),
        DebloatEntry(
            packageName = "com.miui.powerkeeper",
            name = "PowerKeeper (Power & 120 Hz)",
            tier = DebloatTier.PROTECTED_LOCKED,
            whatItDoes = "Controls adaptive 60–120 Hz refresh rate, per-app restrictions, and power management.",
            ecosystemWarning = "LOCKED: Removing it breaks dynamic 120 Hz and causes abnormal battery drain."
        ),
        DebloatEntry(
            packageName = "com.miui.powerinsight",
            name = "PowerInsight (HyperOS 4 Battery)",
            tier = DebloatTier.PROTECTED_LOCKED,
            whatItDoes = "Privileged module for the Battery menu in HyperOS 4.",
            ecosystemWarning = "LOCKED: Required for battery usage graphs and health info."
        ),
        DebloatEntry(
            packageName = "com.miui.securitycenter",
            name = "Security Center",
            tier = DebloatTier.PROTECTED_LOCKED,
            whatItDoes = "Core hub for permissions, app lock, Game Turbo, and battery.",
            ecosystemWarning = "LOCKED: Removing it guarantees a bootloop on HyperOS."
        ),
        DebloatEntry(
            packageName = "com.miui.guardprovider",
            name = "GuardProvider",
            tier = DebloatTier.PROTECTED_LOCKED,
            whatItDoes = "Package verification integrated into Security.",
            ecosystemWarning = "LOCKED: Removing it causes crashes when installing or updating apps."
        ),
        DebloatEntry(
            packageName = "com.xiaomi.finddevice",
            name = "Find Device Framework",
            tier = DebloatTier.PROTECTED_LOCKED,
            whatItDoes = "Xiaomi account security framework loaded at boot.",
            ecosystemWarning = "LOCKED: Removing it guarantees an immediate bootloop."
        ),
        DebloatEntry(
            packageName = "com.xiaomi.account",
            name = "Xiaomi Account (Mi Account)",
            tier = DebloatTier.PROTECTED_LOCKED,
            whatItDoes = "Xiaomi account authentication, security, and system settings.",
            ecosystemWarning = "LOCKED: Removing it breaks Security, Mi Account, and may prevent sign-in after an OTA."
        ),
        DebloatEntry(
            packageName = "com.mi.android.globallauncher",
            name = "POCO / HyperOS Launcher",
            tier = DebloatTier.PROTECTED_LOCKED,
            whatItDoes = "Main home screen, navigation gestures, and recent apps.",
            ecosystemWarning = "LOCKED: Removing it causes a black screen and breaks system gestures."
        ),
        DebloatEntry(
            packageName = "com.mediatek.mt6989.gamedriver",
            name = "MediaTek Game Driver (Mali-G720)",
            tier = DebloatTier.PROTECTED_LOCKED,
            whatItDoes = "Dedicated MediaTek graphics driver for games and emulators.",
            ecosystemWarning = "HIGH RISK: Removes the optimized Vulkan/GLES graphics driver and degrades FPS."
        ),
        DebloatEntry(
            packageName = "com.google.android.inputmethod.latin",
            name = "Gboard (Google Keyboard)",
            tier = DebloatTier.PROTECTED_LOCKED,
            whatItDoes = "Primary system keyboard for typing passwords and text.",
            ecosystemWarning = "CRITICAL RISK: If you have not installed ANOTHER keyboard first (SwiftKey, HeliBoard, etc.), you will be left WITHOUT an on-screen keyboard."
        ),
        DebloatEntry(
            packageName = "com.google.android.apps.messaging",
            name = "Google Messages (SMS / RCS)",
            tier = DebloatTier.PROTECTED_LOCKED,
            whatItDoes = "Default app for receiving SMS messages and banking OTP codes.",
            ecosystemWarning = "HIGH RISK: You will stop receiving banking OTP codes by SMS unless you install another SMS app."
        ),
        DebloatEntry(
            packageName = "com.xiaomi.bluetooth",
            name = "HyperOS Bluetooth Core",
            tier = DebloatTier.PROTECTED_LOCKED,
            whatItDoes = "Proprietary controller for Bluetooth codecs, low latency, and audio profiles.",
            ecosystemWarning = "HIGH RISK: May break Bluetooth headphones, controllers (GameSir), LHDC/LDAC, and watches."
        ),
        DebloatEntry(
            packageName = "com.xiaomi.touchservice",
            name = "HyperOS Touch Service",
            tier = DebloatTier.PROTECTED_LOCKED,
            whatItDoes = "Manages gaming touch sampling rates and edge palm rejection.",
            ecosystemWarning = "HIGH RISK: May degrade screen touch responsiveness and Game Turbo."
        ),
        DebloatEntry(
            packageName = "com.android.providers.downloads.ui",
            name = "Download Manager UI",
            tier = DebloatTier.PROTECTED_LOCKED,
            whatItDoes = "System provider for downloading files, APKs, and assets.",
            ecosystemWarning = "CRITICAL RISK: Breaks the Downloads app and can cause crashes in browsers and Play Store."
        ),
        DebloatEntry(
            packageName = "com.google.android.setupwizard",
            name = "Google Setup Wizard",
            tier = DebloatTier.PROTECTED_LOCKED,
            whatItDoes = "Welcome setup flow shown after a factory reset or Android upgrade.",
            ecosystemWarning = "CRITICAL RISK: May leave the phone stuck or locked after an OTA update or factory reset."
        ),
        DebloatEntry(
            packageName = "com.miui.cit",
            name = "CIT Engineering Menu (Calibration)",
            tier = DebloatTier.PROTECTED_LOCKED,
            whatItDoes = "Factory diagnostics and sensor calibration (*#*#6484#*#*).",
            ecosystemWarning = "MEDIUM/HIGH RISK: Prevents recalibrating the gyroscope, proximity, or fingerprint sensor if one malfunctions."
        )
    )
}
