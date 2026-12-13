package com.megabyte11.hypersuck

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.megabyte11.hypersuck.ui.components.*
import com.megabyte11.hypersuck.ui.screens.*
import com.megabyte11.hypersuck.ui.theme.HyperSuckTheme
import com.megabyte11.hypersuck.ui.theme.ObsidianColors
import com.megabyte11.hypersuck.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels {
        MainViewModel.Factory(application as HyperSuckApp)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        (application as HyperSuckApp).shizukuClient.registerListeners()

        setContent {
            HyperSuckTheme {
                val state by viewModel.state.collectAsStateWithLifecycle()
                val snackbarHostState = remember { SnackbarHostState() }
                var currentTab by remember { mutableStateOf(AppTab.DASHBOARD) }
                val lifecycleOwner = LocalLifecycleOwner.current

                LaunchedEffect(lifecycleOwner) {
                    lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                        viewModel.runForegroundLiveAuditLoop()
                    }
                }

                LaunchedEffect(Unit) {
                    viewModel.snackbar.collect { msg ->
                        snackbarHostState.showSnackbar(msg)
                    }
                }

                ObsidianBackground {
                    Scaffold(
                        containerColor = Color.Transparent,
                        snackbarHost = {
                            SnackbarHost(hostState = snackbarHostState) { data ->
                                Snackbar(
                                    snackbarData = data,
                                    containerColor = ObsidianColors.SurfaceGlassStrong,
                                    contentColor = ObsidianColors.TextPrimary,
                                    shape = RoundedCornerShape(14.dp)
                                )
                            }
                        },
                        bottomBar = {
                            ObsidianBottomNavBar(
                                currentTab = currentTab,
                                onSelect = { currentTab = it }
                            )
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(top = innerPadding.calculateTopPadding())
                        ) {
                            when (currentTab) {
                                AppTab.DASHBOARD -> DashboardScreen(
                                    state = state,
                                    onConnectShizuku = viewModel::requestShizukuConnect,
                                    onDisconnectShizuku = viewModel::disconnectShizuku,
                                    onRefresh = viewModel::refreshDashboardAndTweaks,
                                    onPreviewProfile = viewModel::openProfilePreview,
                                    onApplyProfile = viewModel::applyQuickProfile,
                                    onDismissProfilePreview = viewModel::closeProfilePreview,
                                    onRestoreBackup = viewModel::restoreOriginalBackup,
                                    onRestoreFullSystemAndApps = viewModel::restoreFullSystemAndApps,
                                    onRunBackgroundAudit = viewModel::runBackgroundAudit,
                                    onDismissUpdate = viewModel::dismissUpdateBanner,
                                    onToggleLiveAudit = viewModel::toggleLiveAutoAudit,
                                    onOpenDebugConsole = viewModel::openDebugConsole,
                                    onShowInfo = viewModel::showInfo
                                )

                                AppTab.DEBLOAT -> DebloatScreen(
                                    state = state,
                                    onLoad = viewModel::loadDebloat,
                                    onRemove = { entry, allowProtected ->
                                        viewModel.removeOrNeutralizeDebloat(entry, allowProtected)
                                    },
                                    onRestore = viewModel::restoreDebloat,
                                    onShowInfo = viewModel::showInfo
                                )

                                AppTab.TWEAKS -> TweaksScreen(
                                    state = state,
                                    onToggleTweak = viewModel::toggleTweak,
                                    onSetPrivateDns = viewModel::setPrivateDns,
                                    onSetScreenTimeout = viewModel::setScreenTimeout,
                                    onSetRefreshRate = viewModel::setRefreshRatePreset,
                                    onShowInfo = viewModel::showInfo
                                )

                                AppTab.CONTAINMENT -> ContainmentScreen(
                                    state = state,
                                    onLoadApps = viewModel::loadContainmentApps,
                                    onSetLevel = viewModel::setAppContainment,
                                    onToggleProtection = viewModel::toggleAppProtection,
                                    onApplyAllRecommended = viewModel::applyAllRecommendedContainment,
                                    onCleanLockedApps = viewModel::cleanLockedAppsKeepBatteryGuru,
                                    onDisconnectShizuku = viewModel::disconnectShizuku,
                                    onShowInfo = viewModel::showInfo
                                )

                                AppTab.GAMING -> GamingLabScreen(
                                    state = state,
                                    onLoad = viewModel::loadGamingLab,
                                    onEnableMtkAll = viewModel::enableMtkDriverAllGames,
                                    onOpenPowerModeMenu = viewModel::openHiddenPowerModeMenu,
                                    onToggleMtk = viewModel::toggleMtkDriver,
                                    onToggleAngle = viewModel::toggleAngle,
                                    onSetCmdGame = viewModel::setCmdGameProfile,
                                    onCompileGameSpeed = viewModel::compileGameSpeed,
                                    onToggleFixedPerf = viewModel::toggleFixedPerformanceMode,
                                    onShowInfo = viewModel::showInfo
                                )

                                AppTab.MAINTENANCE -> MaintenanceScreen(
                                    state = state,
                                    onRunFstrimArt = viewModel::runFstrimAndArtCleanup,
                                    onDisableMemExt = viewModel::disableMemoryExtension,
                                    onRemoveGhost999 = viewModel::removeGhostUser999,
                                    onLoadCompiledApps = viewModel::loadCompiledApps,
                                    onCompileApp = viewModel::compileApp,
                                    onShowInfo = viewModel::showInfo
                                )
                            }

                            // Non-intrusive Obsidian Busy Overlay with Optimizing Mascot!
                            if (state.isBusy) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(ObsidianColors.BgDeep.copy(alpha = 0.65f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .padding(horizontal = 28.dp)
                                            .clip(RoundedCornerShape(18.dp))
                                            .background(ObsidianColors.SurfaceGlassStrong)
                                            .padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        MascotSlot(
                                            drawableRes = R.drawable.mascot_working,
                                            slotLabel = "Optimizando",
                                            size = 72.dp,
                                            accent = ObsidianColors.CyanNeon
                                        )
                                        Spacer(Modifier.width(14.dp))
                                        Column {
                                            LinearProgressIndicator(
                                                color = ObsidianColors.CyanNeon,
                                                trackColor = ObsidianColors.BorderSubtle,
                                                modifier = Modifier.width(170.dp)
                                            )
                                            Spacer(Modifier.height(6.dp))
                                            Text(
                                                text = state.busyMessage.ifBlank { "Procesando..." },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = ObsidianColors.TextPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    state.activeInfoSheet?.let { info ->
                        ObsidianInfoSheet(info = info, onDismiss = viewModel::dismissInfo)
                    }

                    if (state.showDebugConsole) {
                        DebugConsoleSheet(
                            diagnosticsLine = viewModel.getShizukuDiagnostics(),
                            onRunSelfTest = viewModel::runDebugSelfTest,
                            onForceDirectEngine = viewModel::forceDirectEngineConnect,
                            onDismiss = viewModel::closeDebugConsole
                        )
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isFinishing) {
            // Guarantees ZERO background Shizuku UserService processes when HyperSuck exits
            (application as HyperSuckApp).shizukuClient.unregisterAndDisconnect()
        }
    }
}
