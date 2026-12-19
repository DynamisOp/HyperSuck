package com.megabyte11.hypersuck.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.megabyte11.hypersuck.HyperSuckApp
import com.megabyte11.hypersuck.core.debug.DebugLogger
import com.megabyte11.hypersuck.core.shizuku.ShizukuEngineMode
import com.megabyte11.hypersuck.core.shizuku.ShizukuStatus
import com.megabyte11.hypersuck.core.update.UpdateChecker
import com.megabyte11.hypersuck.domain.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class MainUiState(
    val shizukuStatus: ShizukuStatus = ShizukuStatus.NOT_RUNNING,
    val shizukuEngineMode: ShizukuEngineMode = ShizukuEngineMode.NONE,
    val isBusy: Boolean = false,
    val busyMessage: String = "",
    val telemetry: DeviceTelemetry = DeviceTelemetry(),
    val telemetryHistory: List<TelemetrySample> = emptyList(),
    val joyoseInfo: JoyoseLiveInfo = JoyoseLiveInfo(),
    val tweakStates: Map<String, Boolean> = emptyMap(),
    val debloatList: List<DebloatEntry> = emptyList(),
    val containmentApps: List<AppContainmentItem> = emptyList(),
    val gamesList: List<GameEntry> = emptyList(),
    val compiledApps: List<CompiledAppInfo> = emptyList(),
    val hasBackup: Boolean = false,
    val backupDate: String? = null,
    val activeInfoSheet: InfoDialogContent? = null,
    val activeProfilePreview: QuickProfile? = null,
    val showDebugConsole: Boolean = false,
    val liveAutoAuditEnabled: Boolean = true,
    val isSilentAuditing: Boolean = false,
    val showCelebrationMascot: Boolean = false,
    val availableUpdate: AppUpdateInfo? = null,
    val backgroundAudit: BackgroundAuditReport = BackgroundAuditReport(),
    val fixedPerformanceMode: Boolean = false
)

class MainViewModel(private val app: HyperSuckApp) : ViewModel() {

    private val _state = MutableStateFlow(
        MainUiState(
            hasBackup = app.optimizationRepository.hasBackup(),
            backupDate = app.optimizationRepository.backupDate()
        )
    )
    val state: StateFlow<MainUiState> = _state.asStateFlow()

    private val _snackbar = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbar: SharedFlow<String> = _snackbar.asSharedFlow()

    private var celebrationJob: Job? = null

    init {
        viewModelScope.launch {
            app.shizukuClient.status.collect { status ->
                if (status != ShizukuStatus.CONNECTED) {
                    celebrationJob?.cancel()
                    _state.update { it.copy(shizukuStatus = status, showCelebrationMascot = false) }
                } else {
                    _state.update { it.copy(shizukuStatus = status) }
                    refreshDashboardAndTweaks()
                }
            }
        }
        viewModelScope.launch {
            app.shizukuClient.engineMode.collect { mode ->
                _state.update { it.copy(shizukuEngineMode = mode) }
            }
        }
        viewModelScope.launch(Dispatchers.IO) {
            val upd = UpdateChecker.checkLatestRelease()
            if (upd != null) {
                _state.update { it.copy(availableUpdate = upd) }
            }
        }
    }

    fun dismissUpdateBanner() = _state.update { it.copy(availableUpdate = null) }

    fun requestShizukuConnect() = app.shizukuClient.requestPermissionOrConnect()

    fun forceDirectEngineConnect() = app.shizukuClient.connectBestEngine(preferDirect = true)

    fun openDebugConsole() = _state.update { it.copy(showDebugConsole = true) }

    fun closeDebugConsole() = _state.update { it.copy(showDebugConsole = false) }

    fun toggleLiveAutoAudit() {
        _state.update { it.copy(liveAutoAuditEnabled = !it.liveAutoAuditEnabled) }
    }

    /**
     * Gentle silent background-of-foreground telemetry poll (every 8s) with ZERO modal spinner
     * and ZERO execution when app is minimized (driven by foreground LaunchedEffect).
     */
    suspend fun runForegroundLiveAuditLoop() {
        while (true) {
            delay(8_000L)
            val st = _state.value
            if (st.shizukuStatus == ShizukuStatus.CONNECTED && st.liveAutoAuditEnabled && !st.isBusy && !st.isSilentAuditing) {
                silentRefreshTelemetryOnly()
            }
        }
    }

    private suspend fun silentRefreshTelemetryOnly() {
        _state.update { it.copy(isSilentAuditing = true) }
        try {
            val prev = _state.value.telemetry
            val telemetry = if (prev.memTotalMb > 0) {
                app.telemetryRepository.readTelemetryLite(prev)
            } else {
                app.telemetryRepository.readTelemetry()
            }
            val sample = TelemetrySample(
                timestampMs = System.currentTimeMillis(),
                batteryTempC = telemetry.batteryTempC,
                ramAvailableMb = telemetry.memAvailableMb,
                runningServices = telemetry.runningServicesCount
            )
            _state.update { cur ->
                cur.copy(
                    telemetry = telemetry,
                    telemetryHistory = (cur.telemetryHistory + sample).takeLast(18)
                )
            }
        } catch (_: Throwable) {
            // Silent poll never interrupts UI
        } finally {
            _state.update { it.copy(isSilentAuditing = false) }
        }
    }

    fun getShizukuDiagnostics(): String = app.shizukuClient.diagnosticsSummary()

    fun runDebugSelfTest() {
        viewModelScope.launch {
            DebugLogger.info("SelfTest", app.shizukuClient.diagnosticsSummary())
            val res = app.shizukuClient.exec("id && getprop ro.product.model && getprop ro.mi.os.version.incremental")
            if (res.isSuccess) {
                DebugLogger.ok("SelfTest", res.stdout.replace("\n", " | "))
                _snackbar.tryEmit("Test OK: ${res.stdout.lines().firstOrNull().orEmpty()}")
            } else {
                DebugLogger.error("SelfTest", "exit=${res.exitCode} err=${res.stderr}")
                _snackbar.tryEmit("Test failed: ${res.stderr.take(80)}")
            }
        }
    }

    fun disconnectShizuku() {
        app.shizukuClient.unbindUserService()
        _snackbar.tryEmit("Shizuku disconnected from HyperSuck (0 active background processes).")
    }

    fun showInfo(info: InfoDialogContent) {
        _state.update { it.copy(activeInfoSheet = info) }
    }

    fun dismissInfo() {
        _state.update { it.copy(activeInfoSheet = null) }
    }

    fun openProfilePreview(profile: QuickProfile) {
        _state.update { it.copy(activeProfilePreview = profile) }
    }

    fun closeProfilePreview() {
        _state.update { it.copy(activeProfilePreview = null) }
    }

    fun refreshDashboardAndTweaks() = runBusy("Reading real device telemetry...") {
        val telemetry = app.telemetryRepository.readTelemetry()
        val tweaks = app.optimizationRepository.readAllTweakStates()
        val sample = TelemetrySample(
            timestampMs = System.currentTimeMillis(),
            batteryTempC = telemetry.batteryTempC,
            ramAvailableMb = telemetry.memAvailableMb,
            runningServices = telemetry.runningServicesCount
        )
        _state.update { cur ->
            val updatedHist = (cur.telemetryHistory + sample).takeLast(14)
            cur.copy(
                telemetry = telemetry,
                telemetryHistory = updatedHist,
                tweakStates = tweaks,
                hasBackup = app.optimizationRepository.hasBackup(),
                backupDate = app.optimizationRepository.backupDate()
            )
        }
    }

    fun loadDebloat() = runBusy("Auditing system packages...") {
        val list = app.debloatRepository.loadCatalogStatus()
        _state.update { it.copy(debloatList = list) }
    }

    fun loadContainmentApps() = runBusy("Inspecting apps and background buckets...") {
        val list = app.containmentRepository.loadUserAppsContainment()
        _state.update { it.copy(containmentApps = list) }
    }

    fun loadGamingLab() = runBusy("Querying graphics driver and live Joyose...") {
        val games = app.gamingStorageRepository.loadGames()
        val joyose = app.telemetryRepository.readJoyoseLiveInfo()
        val telemetry = app.telemetryRepository.readTelemetry()
        _state.update { it.copy(gamesList = games, joyoseInfo = joyose, telemetry = telemetry) }
    }

    fun runBackgroundAudit() = runBusy("Auditing wakeups, syncs, and jobs...") {
        val report = app.telemetryRepository.readBackgroundAuditReport()
        _state.update { it.copy(backgroundAudit = report) }
    }

    fun loadCompiledApps() = runBusy("Checking ART compilation (arm64)...") {
        val apps = app.gamingStorageRepository.loadCompiledAppsStatus()
        _state.update { it.copy(compiledApps = apps) }
    }

    fun toggleTweak(item: TweakItem, enableOptimized: Boolean) = runBusy("Applying ${item.title}...", celebrate = true) {
        val tel = _state.value.telemetry
        app.optimizationRepository.ensureOriginalSnapshot(tel.deviceModel, tel.osVersion)
        app.optimizationRepository.applyTweak(item, enableOptimized)
        val states = app.optimizationRepository.readAllTweakStates()
        _state.update {
            it.copy(
                tweakStates = states,
                hasBackup = app.optimizationRepository.hasBackup(),
                backupDate = app.optimizationRepository.backupDate()
            )
        }
        silentRefreshTelemetryOnly()
        val verified = states[item.id] == enableOptimized
        _snackbar.tryEmit(
            if (verified) "Verified: ${item.title}" else "Applied (check whether HyperOS protects it on your build)."
        )
    }

    fun applyQuickProfile(profile: QuickProfile) = runBusy("Running ${profile.name}...", celebrate = true) {
        _state.update { it.copy(activeProfilePreview = null) }
        val tel = _state.value.telemetry
        app.optimizationRepository.ensureOriginalSnapshot(tel.deviceModel, tel.osVersion)

        val (ok, total) = app.optimizationRepository.applyTweakBatch(profile.tweakIds, true)
        var extraMsg = ""

        if (profile.runStrictContainment) {
            val apps = app.containmentRepository.loadUserAppsContainment()
            val count = app.containmentRepository.applyRecommendedBatch(apps)
            extraMsg += " · $count apps/daemons frozen"
        } else if (profile.runPostRebootCleanup) {
            val count = app.containmentRepository.coldStopSystemDaemonsOnly()
            extraMsg += " · $count daemons in stay_stopped"
        }

        if (profile.runStorageTrim) {
            app.gamingStorageRepository.runFstrimAndArtCleanup()
            extraMsg += " · TRIM + ART cleaned"
        }

        refreshDashboardInternal()
        _snackbar.tryEmit("${profile.name}: $ok/$total verified keys$extraMsg")
    }

    fun setPrivateDns(mode: String, host: String) = runBusy("Configuring Private DNS...", celebrate = true) {
        app.optimizationRepository.setPrivateDns(mode, host)
        refreshDashboardInternal()
        _snackbar.tryEmit(if (mode == "hostname") "Private DNS active: $host" else "Private DNS switched to $mode")
    }

    fun setScreenTimeout(timeoutMs: Int) = runBusy("Updating screen timeout...", celebrate = true) {
        app.optimizationRepository.setScreenTimeout(timeoutMs)
        refreshDashboardInternal()
        _snackbar.tryEmit("Screen timeout set to ${timeoutMs / 60000} min.")
    }

    fun setRefreshRatePreset(preset: String) = runBusy("Adjusting refresh rate...", celebrate = true) {
        val tel = _state.value.telemetry
        app.optimizationRepository.ensureOriginalSnapshot(tel.deviceModel, tel.osVersion)
        app.optimizationRepository.setRefreshRatePreset(preset)
        refreshDashboardInternal()
        val label = when (preset) {
            "90hz" -> "90 Hz Native"
            "60hz" -> "60 Hz Saver"
            else -> "Adaptive (60–120 Hz)"
        }
        _snackbar.tryEmit("Refresh rate changed to $label.")
    }

    fun toggleGamingRestrictBackground(enable: Boolean) = runBusy(
        if (enable) "Enabling Background Network Mute..." else "Restoring background network...",
        celebrate = true
    ) {
        val tel = _state.value.telemetry
        app.optimizationRepository.ensureOriginalSnapshot(tel.deviceModel, tel.osVersion)
        val ok = app.optimizationRepository.setRestrictBackground(enable)
        refreshDashboardInternal()
        _snackbar.tryEmit(
            if (ok && enable) "Network mute active (persists without Shizuku)."
            else if (ok) "Background network restored."
            else "Could not change netpolicy restrict-background."
        )
    }

    fun restoreOriginalBackup() = runBusy("Restoring original backup...", celebrate = true) {
        val result = app.optimizationRepository.restoreFromBackup()
        refreshDashboardInternal()
        result.onSuccess { count ->
            _snackbar.tryEmit("Restored $count original settings from your JSON Backup.")
        }.onFailure { err ->
            _snackbar.tryEmit(err.message ?: "Could not restore backup.")
        }
    }

    fun restoreFullSystemAndApps() = runBusy("Restoring system + all apps...", celebrate = true) {
        val resSettings = app.optimizationRepository.restoreFromBackup()
        val currentApps = _state.value.containmentApps.ifEmpty {
            app.containmentRepository.loadUserAppsContainment()
        }
        val restoredAppsCount = app.containmentRepository.restoreAllUserApps(currentApps)
        val refreshedApps = app.containmentRepository.loadUserAppsContainment()
        _state.update { it.copy(containmentApps = refreshedApps) }
        refreshDashboardInternal()
        val settingsCount = resSettings.getOrDefault(0)
        _snackbar.tryEmit("Full restore complete: $settingsCount settings + $restoredAppsCount apps returned to Free.")
    }

    fun removeOrNeutralizeDebloat(entry: DebloatEntry, allowProtectedOverride: Boolean = false) =
        runBusy("Processing ${entry.name}...", celebrate = true) {
            val res = app.debloatRepository.removeOrNeutralize(entry, allowProtectedOverride)
            val updated = app.debloatRepository.loadCatalogStatus()
            _state.update { it.copy(debloatList = updated) }
            silentRefreshTelemetryOnly()
            _snackbar.tryEmit(res.message)
        }

    fun restoreDebloat(entry: DebloatEntry) = runBusy("Restoring ${entry.name}...", celebrate = true) {
        val (_, msg) = app.debloatRepository.restorePackage(entry.packageName)
        val updated = app.debloatRepository.loadCatalogStatus()
        _state.update { it.copy(debloatList = updated) }
        silentRefreshTelemetryOnly()
        _snackbar.tryEmit("${entry.name}: $msg")
    }

    fun toggleAppProtection(item: AppContainmentItem) {
        val nowProtected = app.containmentRepository.toggleUserProtection(item.packageName)
        val newRecommended = when {
            nowProtected -> ContainmentLevel.FREE
            item.packageName in com.megabyte11.hypersuck.data.repository.AppContainmentRepository.HIGH_DRAIN_STRICT_PACKAGES -> ContainmentLevel.STRICT_RESTRICTED
            else -> ContainmentLevel.ON_DEMAND_RARE
        }
        _state.update { current ->
            current.copy(
                containmentApps = current.containmentApps.map {
                    if (it.packageName == item.packageName) {
                        it.copy(isProtectedCritical = nowProtected, recommendedLevel = newRecommended)
                    } else it
                }
            )
        }
        _snackbar.tryEmit(
            if (nowProtected) "${item.label} added to Protected"
            else "${item.label} removed from Protected: you can now optimize or hibernate it"
        )
    }

    fun setAppContainment(item: AppContainmentItem, level: ContainmentLevel) =
        runBusy("Applying ${level.label} to ${item.label}...", celebrate = true) {
            if (item.isGame && level == ContainmentLevel.HIBERNATED) {
                _snackbar.tryEmit("Games are not hibernated to avoid wiping caches and shaders.")
                return@runBusy
            }
            val updatedItem = app.containmentRepository.applyContainment(item, level)
            _state.update { cur ->
                cur.copy(
                    containmentApps = cur.containmentApps.map {
                        if (it.packageName == updatedItem.packageName) updatedItem else it
                    }
                )
            }
            silentRefreshTelemetryOnly()
            _snackbar.tryEmit("${item.label} → ${level.label}")
        }

    fun applyAllRecommendedContainment() = runBusy("Applying strict containment + stay_stopped...", celebrate = true) {
        val current = _state.value.containmentApps.ifEmpty {
            app.containmentRepository.loadUserAppsContainment()
        }
        val count = app.containmentRepository.applyRecommendedBatch(current)
        val updated = app.containmentRepository.loadUserAppsContainment()
        _state.update { it.copy(containmentApps = updated) }
        refreshDashboardInternal()
        _snackbar.tryEmit("$count apps and daemons frozen. You can disconnect Shizuku now.")
    }

    fun cleanLockedAppsKeepBatteryGuru() = runBusy("Cleaning RAM locks (locked_apps)...", celebrate = true) {
        app.containmentRepository.cleanLockedAppsKeepingOnly(listOf("com.paget96.batteryguru"))
        refreshDashboardInternal()
        _snackbar.tryEmit("RAM locks cleared (keeping only BatteryGuru).")
    }

    fun toggleMtkDriver(game: GameEntry, enable: Boolean) = runBusy("Updating MediaTek Game Driver...", celebrate = true) {
        app.gamingStorageRepository.toggleMtkGameDriver(game.packageName, enable)
        val updated = app.gamingStorageRepository.loadGames()
        _state.update { it.copy(gamesList = updated) }
        _snackbar.tryEmit("${game.label}: MediaTek Driver ${if (enable) "enabled" else "disabled"}.")
    }

    fun enableMtkDriverAllGames() = runBusy("Syncing perf_proc and cleaning TurboSched...", celebrate = true) {
        val games = _state.value.gamesList.ifEmpty { app.gamingStorageRepository.loadGames() }
        app.gamingStorageRepository.enableMtkGameDriverForAll(games.map { it.packageName })
        val updated = app.gamingStorageRepository.loadGames()
        _state.update { it.copy(gamesList = updated) }
        _snackbar.tryEmit("RAM protection and TurboSched cleanup synced for ${updated.size} titles.")
    }

    fun toggleFixedPerformanceMode(enable: Boolean) = runBusy(
        if (enable) "Enabling Fixed Performance Mode..." else "Disabling Fixed Performance Mode...",
        celebrate = true
    ) {
        val ok = app.gamingStorageRepository.toggleFixedPerformanceMode(enable)
        if (ok) {
            _state.update { it.copy(fixedPerformanceMode = enable) }
        }
        _snackbar.tryEmit(
            if (ok && enable) "Fixed Performance Mode active (recommended with a cooler only)."
            else if (ok) "Fixed Performance Mode disabled."
            else "Could not toggle Fixed Performance Mode on this build."
        )
    }

    fun compileGameSpeed(game: GameEntry) = runBusy("Compiling ${game.label} (AOT speed)...", celebrate = true) {
        val (ok, msg) = app.gamingStorageRepository.compilePackage(game.packageName, "speed")
        val updated = app.gamingStorageRepository.loadGames()
        _state.update { it.copy(gamesList = updated) }
        _snackbar.tryEmit(if (ok) "${game.label}: compiled in Speed mode." else "${game.label}: $msg")
    }

    fun openHiddenPowerModeMenu() = runBusy("Opening Hidden Power Mode Menu...") {
        val ok = app.gamingStorageRepository.openHiddenPowerModeMenu()
        if (!ok) {
            _snackbar.tryEmit("Your HyperOS version does not expose PowerModeSettings.")
        }
    }

    fun toggleAngle(game: GameEntry, enable: Boolean) = runBusy("Updating Google ANGLE...", celebrate = true) {
        app.gamingStorageRepository.toggleAngleForPackage(game.packageName, enable)
        val updated = app.gamingStorageRepository.loadGames()
        _state.update { it.copy(gamesList = updated) }
        _snackbar.tryEmit("${game.label}: ANGLE ${if (enable) "enabled" else "restored"}.")
    }

    fun setCmdGameProfile(game: GameEntry, downscale: String, fps: Int) =
        runBusy("Applying cmd game profile to ${game.label}...", celebrate = true) {
            val (_, msg) = app.gamingStorageRepository.applyCmdGameProfile(game.packageName, downscale, fps)
            val updated = app.gamingStorageRepository.loadGames()
            _state.update { it.copy(gamesList = updated) }
            _snackbar.tryEmit("${game.label}: $msg")
        }

    fun runFstrimAndArtCleanup() = runBusy("Running pm art cleanup + fstrim...", celebrate = true) {
        val summary = app.gamingStorageRepository.runFstrimAndArtCleanup()
        refreshDashboardInternal()
        _snackbar.tryEmit(summary)
    }

    fun disableMemoryExtension() = runBusy("Disabling UFS Memory Extension...", celebrate = true) {
        app.gamingStorageRepository.disableMemoryExtension()
        refreshDashboardInternal()
        _snackbar.tryEmit("Memory Extension disabled (isExternalRamOn=0).")
    }

    fun removeGhostUser999() = runBusy("Removing ghost user 999...", celebrate = true) {
        val (_, msg) = app.gamingStorageRepository.removeGhostUser999()
        refreshDashboardInternal()
        _snackbar.tryEmit(msg)
    }

    fun compileApp(pkg: String, label: String, mode: String) =
        runBusy("Compiling $label ($mode)...", celebrate = true) {
            val (_, msg) = app.gamingStorageRepository.compilePackage(pkg, mode)
            val updated = app.gamingStorageRepository.loadCompiledAppsStatus()
            _state.update { it.copy(compiledApps = updated) }
            _snackbar.tryEmit("$label: $msg")
        }

    fun compileAllApps(mode: String) =
        runBusy("Preparing ART acceleration ($mode)...", celebrate = true) {
            val allApps = _state.value.compiledApps.ifEmpty {
                app.gamingStorageRepository.loadCompiledAppsStatus()
            }
            val targets = if (mode == "speed-profile") {
                allApps.filter { it.status != "speed-profile" && it.status != "speed" }
            } else {
                allApps.filter { it.status != "speed" }
            }
            if (targets.isEmpty()) {
                _state.update { it.copy(compiledApps = allApps) }
                _snackbar.tryEmit("All apps (${allApps.size}) are already optimized at $mode or higher.")
                return@runBusy
            }
            var okCount = 0
            targets.forEachIndexed { idx, appInfo ->
                _state.update {
                    it.copy(busyMessage = "Compiling ${idx + 1}/${targets.size} · ${appInfo.label} ($mode)...")
                }
                val (ok, _) = app.gamingStorageRepository.compilePackage(appInfo.packageName, mode)
                if (ok) okCount++
            }
            _state.update { it.copy(busyMessage = "Updating ART statuses...") }
            val updated = app.gamingStorageRepository.loadCompiledAppsStatus()
            _state.update { it.copy(compiledApps = updated) }
            val skipped = allApps.size - targets.size
            _snackbar.tryEmit("Accelerated $okCount/${targets.size} apps with $mode ($skipped skipped, already optimized).")
        }

    private suspend fun refreshDashboardInternal() {
        val telemetry = app.telemetryRepository.readTelemetry()
        val tweaks = app.optimizationRepository.readAllTweakStates()
        val sample = TelemetrySample(
            timestampMs = System.currentTimeMillis(),
            batteryTempC = telemetry.batteryTempC,
            ramAvailableMb = telemetry.memAvailableMb,
            runningServices = telemetry.runningServicesCount
        )
        _state.update { cur ->
            cur.copy(
                telemetry = telemetry,
                telemetryHistory = (cur.telemetryHistory + sample).takeLast(14),
                tweakStates = tweaks,
                hasBackup = app.optimizationRepository.hasBackup(),
                backupDate = app.optimizationRepository.backupDate()
            )
        }
    }

    private fun triggerMascotCelebration() {
        celebrationJob?.cancel()
        _state.update { it.copy(showCelebrationMascot = true) }
        celebrationJob = viewModelScope.launch {
            delay(13_000L)
            _state.update { it.copy(showCelebrationMascot = false) }
        }
    }

    private fun runBusy(message: String, celebrate: Boolean = false, block: suspend () -> Unit) {
        if (_state.value.shizukuStatus != ShizukuStatus.CONNECTED) {
            _snackbar.tryEmit("Connect Shizuku first to run this action.")
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isBusy = true, busyMessage = message) }
            var succeeded = false
            try {
                block()
                succeeded = true
            } catch (t: Throwable) {
                _snackbar.tryEmit("Error: ${t.message}")
            } finally {
                _state.update { it.copy(isBusy = false, busyMessage = "") }
                if (succeeded && celebrate && _state.value.shizukuStatus == ShizukuStatus.CONNECTED) {
                    triggerMascotCelebration()
                }
            }
        }
    }

    class Factory(private val app: HyperSuckApp) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = MainViewModel(app) as T
    }
}
