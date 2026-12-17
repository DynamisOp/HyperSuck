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
                _snackbar.tryEmit("Test falló: ${res.stderr.take(80)}")
            }
        }
    }

    fun disconnectShizuku() {
        app.shizukuClient.unbindUserService()
        _snackbar.tryEmit("Shizuku desconectado de HyperSuck (0 procesos activos en segundo plano).")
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

    fun refreshDashboardAndTweaks() = runBusy("Leyendo telemetría real del dispositivo...") {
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

    fun loadDebloat() = runBusy("Auditando paquetes de sistema...") {
        val list = app.debloatRepository.loadCatalogStatus()
        _state.update { it.copy(debloatList = list) }
    }

    fun loadContainmentApps() = runBusy("Inspeccionando apps y buckets en segundo plano...") {
        val list = app.containmentRepository.loadUserAppsContainment()
        _state.update { it.copy(containmentApps = list) }
    }

    fun loadGamingLab() = runBusy("Consultando driver gráfico y Joyose en vivo...") {
        val games = app.gamingStorageRepository.loadGames()
        val joyose = app.telemetryRepository.readJoyoseLiveInfo()
        val telemetry = app.telemetryRepository.readTelemetry()
        _state.update { it.copy(gamesList = games, joyoseInfo = joyose, telemetry = telemetry) }
    }

    fun runBackgroundAudit() = runBusy("Auditando wakeups, syncs y jobs...") {
        val report = app.telemetryRepository.readBackgroundAuditReport()
        _state.update { it.copy(backgroundAudit = report) }
    }

    fun loadCompiledApps() = runBusy("Consultando compilación ART (arm64)...") {
        val apps = app.gamingStorageRepository.loadCompiledAppsStatus()
        _state.update { it.copy(compiledApps = apps) }
    }

    fun toggleTweak(item: TweakItem, enableOptimized: Boolean) = runBusy("Aplicando ${item.title}...", celebrate = true) {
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
            if (verified) "Verificado: ${item.title}" else "Aplicado (verifica si HyperOS lo protege en tu build)."
        )
    }

    fun applyQuickProfile(profile: QuickProfile) = runBusy("Ejecutando ${profile.name}...", celebrate = true) {
        _state.update { it.copy(activeProfilePreview = null) }
        val tel = _state.value.telemetry
        app.optimizationRepository.ensureOriginalSnapshot(tel.deviceModel, tel.osVersion)

        val (ok, total) = app.optimizationRepository.applyTweakBatch(profile.tweakIds, true)
        var extraMsg = ""

        if (profile.runStrictContainment) {
            val apps = app.containmentRepository.loadUserAppsContainment()
            val count = app.containmentRepository.applyRecommendedBatch(apps)
            extraMsg += " · $count apps/demonios congelados"
        } else if (profile.runPostRebootCleanup) {
            val count = app.containmentRepository.coldStopSystemDaemonsOnly()
            extraMsg += " · $count demonios en stay_stopped"
        }

        if (profile.runStorageTrim) {
            app.gamingStorageRepository.runFstrimAndArtCleanup()
            extraMsg += " · TRIM + ART limpio"
        }

        refreshDashboardInternal()
        _snackbar.tryEmit("${profile.name}: $ok/$total claves verificadas$extraMsg")
    }

    fun setPrivateDns(mode: String, host: String) = runBusy("Configurando DNS Privado...", celebrate = true) {
        app.optimizationRepository.setPrivateDns(mode, host)
        refreshDashboardInternal()
        _snackbar.tryEmit(if (mode == "hostname") "DNS Privado activo: $host" else "DNS Privado cambiado a $mode")
    }

    fun setScreenTimeout(timeoutMs: Int) = runBusy("Actualizando tiempo de pantalla...", celebrate = true) {
        app.optimizationRepository.setScreenTimeout(timeoutMs)
        refreshDashboardInternal()
        _snackbar.tryEmit("Tiempo de espera ajustado a ${timeoutMs / 60000} min.")
    }

    fun setRefreshRatePreset(preset: String) = runBusy("Ajustando tasa de refresco...", celebrate = true) {
        val tel = _state.value.telemetry
        app.optimizationRepository.ensureOriginalSnapshot(tel.deviceModel, tel.osVersion)
        app.optimizationRepository.setRefreshRatePreset(preset)
        refreshDashboardInternal()
        val label = when (preset) {
            "90hz" -> "90 Hz Nativo"
            "60hz" -> "60 Hz Ahorro"
            else -> "Adaptativo (60–120 Hz)"
        }
        _snackbar.tryEmit("Tasa de refresco cambiada a $label.")
    }

    fun toggleGamingRestrictBackground(enable: Boolean) = runBusy(
        if (enable) "Activando Silencio de Red en Fondo..." else "Restaurando red en segundo plano...",
        celebrate = true
    ) {
        val tel = _state.value.telemetry
        app.optimizationRepository.ensureOriginalSnapshot(tel.deviceModel, tel.osVersion)
        val ok = app.optimizationRepository.setRestrictBackground(enable)
        refreshDashboardInternal()
        _snackbar.tryEmit(
            if (ok && enable) "Silencio de red activo (persiste sin Shizuku)."
            else if (ok) "Red en segundo plano restaurada."
            else "No se pudo cambiar netpolicy restrict-background."
        )
    }

    fun restoreOriginalBackup() = runBusy("Restaurando Backup original...", celebrate = true) {
        val result = app.optimizationRepository.restoreFromBackup()
        refreshDashboardInternal()
        result.onSuccess { count ->
            _snackbar.tryEmit("Restaurados $count ajustes originales desde tu Backup JSON.")
        }.onFailure { err ->
            _snackbar.tryEmit(err.message ?: "No se pudo restaurar el backup.")
        }
    }

    fun restoreFullSystemAndApps() = runBusy("Restaurando sistema + todas las apps...", celebrate = true) {
        val resSettings = app.optimizationRepository.restoreFromBackup()
        val currentApps = _state.value.containmentApps.ifEmpty {
            app.containmentRepository.loadUserAppsContainment()
        }
        val restoredAppsCount = app.containmentRepository.restoreAllUserApps(currentApps)
        val refreshedApps = app.containmentRepository.loadUserAppsContainment()
        _state.update { it.copy(containmentApps = refreshedApps) }
        refreshDashboardInternal()
        val settingsCount = resSettings.getOrDefault(0)
        _snackbar.tryEmit("Restauración completa: $settingsCount ajustes + $restoredAppsCount apps devueltas a Libre.")
    }

    fun removeOrNeutralizeDebloat(entry: DebloatEntry, allowProtectedOverride: Boolean = false) =
        runBusy("Procesando ${entry.name}...", celebrate = true) {
            val res = app.debloatRepository.removeOrNeutralize(entry, allowProtectedOverride)
            val updated = app.debloatRepository.loadCatalogStatus()
            _state.update { it.copy(debloatList = updated) }
            silentRefreshTelemetryOnly()
            _snackbar.tryEmit(res.message)
        }

    fun restoreDebloat(entry: DebloatEntry) = runBusy("Restaurando ${entry.name}...", celebrate = true) {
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
            if (nowProtected) "${item.label} añadida a Protegidas"
            else "${item.label} quitada de Protegidas: ya puedes optimizarla o hibernarla"
        )
    }

    fun setAppContainment(item: AppContainmentItem, level: ContainmentLevel) =
        runBusy("Aplicando ${level.label} a ${item.label}...", celebrate = true) {
            if (item.isGame && level == ContainmentLevel.HIBERNATED) {
                _snackbar.tryEmit("Los juegos no se hibernan para evitar borrar cachés y shaders.")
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

    fun applyAllRecommendedContainment() = runBusy("Aplicando contención estricta + stay_stopped...", celebrate = true) {
        val current = _state.value.containmentApps.ifEmpty {
            app.containmentRepository.loadUserAppsContainment()
        }
        val count = app.containmentRepository.applyRecommendedBatch(current)
        val updated = app.containmentRepository.loadUserAppsContainment()
        _state.update { it.copy(containmentApps = updated) }
        refreshDashboardInternal()
        _snackbar.tryEmit("$count apps y demonios congelados. Ya puedes desconectar Shizuku.")
    }

    fun cleanLockedAppsKeepBatteryGuru() = runBusy("Limpiando candados de RAM (locked_apps)...", celebrate = true) {
        app.containmentRepository.cleanLockedAppsKeepingOnly(listOf("com.paget96.batteryguru"))
        refreshDashboardInternal()
        _snackbar.tryEmit("Candados de RAM limpiados (conservando solo BatteryGuru).")
    }

    fun toggleMtkDriver(game: GameEntry, enable: Boolean) = runBusy("Actualizando MediaTek Game Driver...", celebrate = true) {
        app.gamingStorageRepository.toggleMtkGameDriver(game.packageName, enable)
        val updated = app.gamingStorageRepository.loadGames()
        _state.update { it.copy(gamesList = updated) }
        _snackbar.tryEmit("${game.label}: Driver MediaTek ${if (enable) "activado" else "desactivado"}.")
    }

    fun enableMtkDriverAllGames() = runBusy("Sincronizando perf_proc y limpiando TurboSched...", celebrate = true) {
        val games = _state.value.gamesList.ifEmpty { app.gamingStorageRepository.loadGames() }
        app.gamingStorageRepository.enableMtkGameDriverForAll(games.map { it.packageName })
        val updated = app.gamingStorageRepository.loadGames()
        _state.update { it.copy(gamesList = updated) }
        _snackbar.tryEmit("Protección en RAM y limpieza TurboSched sincronizadas en ${updated.size} títulos.")
    }

    fun toggleFixedPerformanceMode(enable: Boolean) = runBusy(
        if (enable) "Activando Modo Rendimiento Fijo..." else "Desactivando Modo Rendimiento Fijo...",
        celebrate = true
    ) {
        val ok = app.gamingStorageRepository.toggleFixedPerformanceMode(enable)
        if (ok) {
            _state.update { it.copy(fixedPerformanceMode = enable) }
        }
        _snackbar.tryEmit(
            if (ok && enable) "Rendimiento Fijo activo (recomendado solo con cooler)."
            else if (ok) "Rendimiento Fijo desactivado."
            else "No se pudo cambiar Fixed Performance Mode en este build."
        )
    }

    fun compileGameSpeed(game: GameEntry) = runBusy("Compilando ${game.label} (AOT speed)...", celebrate = true) {
        val (ok, msg) = app.gamingStorageRepository.compilePackage(game.packageName, "speed")
        val updated = app.gamingStorageRepository.loadGames()
        _state.update { it.copy(gamesList = updated) }
        _snackbar.tryEmit(if (ok) "${game.label}: compilado en modo Speed." else "${game.label}: $msg")
    }

    fun openHiddenPowerModeMenu() = runBusy("Abriendo Menú Oculto de Energía...") {
        val ok = app.gamingStorageRepository.openHiddenPowerModeMenu()
        if (!ok) {
            _snackbar.tryEmit("Tu versión de HyperOS no expone PowerModeSettings.")
        }
    }

    fun toggleAngle(game: GameEntry, enable: Boolean) = runBusy("Actualizando Google ANGLE...", celebrate = true) {
        app.gamingStorageRepository.toggleAngleForPackage(game.packageName, enable)
        val updated = app.gamingStorageRepository.loadGames()
        _state.update { it.copy(gamesList = updated) }
        _snackbar.tryEmit("${game.label}: ANGLE ${if (enable) "activado" else "restaurado"}.")
    }

    fun setCmdGameProfile(game: GameEntry, downscale: String, fps: Int) =
        runBusy("Aplicando perfil cmd game a ${game.label}...", celebrate = true) {
            val (_, msg) = app.gamingStorageRepository.applyCmdGameProfile(game.packageName, downscale, fps)
            val updated = app.gamingStorageRepository.loadGames()
            _state.update { it.copy(gamesList = updated) }
            _snackbar.tryEmit("${game.label}: $msg")
        }

    fun runFstrimAndArtCleanup() = runBusy("Ejecutando pm art cleanup + fstrim...", celebrate = true) {
        val summary = app.gamingStorageRepository.runFstrimAndArtCleanup()
        refreshDashboardInternal()
        _snackbar.tryEmit(summary)
    }

    fun disableMemoryExtension() = runBusy("Desactivando Extensión de Memoria UFS...", celebrate = true) {
        app.gamingStorageRepository.disableMemoryExtension()
        refreshDashboardInternal()
        _snackbar.tryEmit("Extensión de Memoria desactivada (isExternalRamOn=0).")
    }

    fun removeGhostUser999() = runBusy("Eliminando usuario fantasma 999...", celebrate = true) {
        val (_, msg) = app.gamingStorageRepository.removeGhostUser999()
        refreshDashboardInternal()
        _snackbar.tryEmit(msg)
    }

    fun compileApp(pkg: String, label: String, mode: String) =
        runBusy("Compilando $label ($mode)...", celebrate = true) {
            val (_, msg) = app.gamingStorageRepository.compilePackage(pkg, mode)
            val updated = app.gamingStorageRepository.loadCompiledAppsStatus()
            _state.update { it.copy(compiledApps = updated) }
            _snackbar.tryEmit("$label: $msg")
        }

    fun compileAllApps(mode: String) =
        runBusy("Preparando aceleración ART ($mode)...", celebrate = true) {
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
                _snackbar.tryEmit("Todas las apps (${allApps.size}) ya están optimizadas en $mode o superior.")
                return@runBusy
            }
            var okCount = 0
            targets.forEachIndexed { idx, appInfo ->
                _state.update {
                    it.copy(busyMessage = "Compilando ${idx + 1}/${targets.size} · ${appInfo.label} ($mode)...")
                }
                val (ok, _) = app.gamingStorageRepository.compilePackage(appInfo.packageName, mode)
                if (ok) okCount++
            }
            _state.update { it.copy(busyMessage = "Actualizando estados ART...") }
            val updated = app.gamingStorageRepository.loadCompiledAppsStatus()
            _state.update { it.copy(compiledApps = updated) }
            val skipped = allApps.size - targets.size
            _snackbar.tryEmit("Aceleradas $okCount/${targets.size} apps en $mode ($skipped omitidas ya optimizadas).")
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
            _snackbar.tryEmit("Conecta Shizuku primero para ejecutar esta acción.")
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
