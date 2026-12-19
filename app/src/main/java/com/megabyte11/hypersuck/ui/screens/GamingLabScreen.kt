package com.megabyte11.hypersuck.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.megabyte11.hypersuck.core.shizuku.ShizukuStatus
import com.megabyte11.hypersuck.domain.model.GameEntry
import com.megabyte11.hypersuck.domain.model.InfoDialogContent
import com.megabyte11.hypersuck.ui.components.*
import com.megabyte11.hypersuck.ui.theme.ObsidianColors
import com.megabyte11.hypersuck.ui.viewmodel.MainUiState

@Composable
fun GamingLabScreen(
    state: MainUiState,
    onLoad: () -> Unit,
    onEnableMtkAll: () -> Unit,
    onOpenPowerModeMenu: () -> Unit,
    onToggleMtk: (GameEntry, Boolean) -> Unit,
    onToggleAngle: (GameEntry, Boolean) -> Unit,
    onSetCmdGame: (GameEntry, String, Int) -> Unit,
    onCompileGameSpeed: (GameEntry) -> Unit,
    onToggleFixedPerf: (Boolean) -> Unit,
    onSetRefreshRate: (String) -> Unit,
    onToggleRestrictBackground: (Boolean) -> Unit,
    onShowInfo: (InfoDialogContent) -> Unit
) {
    val connected = state.shizukuStatus == ShizukuStatus.CONNECTED
    val joy = state.joyoseInfo
    val gpuLabel = state.telemetry.gpuName.ifBlank { "System GPU" }
    val socLabel = state.telemetry.socName.ifBlank { "SoC" }

    LaunchedEffect(connected) {
        if (connected && state.gamesList.isEmpty()) onLoad()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                icon = Icons.Rounded.SportsEsports,
                title = "Gaming Lab",
                subtitle = "$gpuLabel · $socLabel · One-time injection (no Game Launcher)",
                accent = ObsidianColors.VioletCyber,
                trailing = {
                    IconButton(onClick = onLoad, enabled = connected && !state.isBusy) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Reload", tint = ObsidianColors.VioletCyber)
                    }
                }
            )
        }

        // ==================== VISUAL 2x2 HARDWARE STACK GRID ====================
        item {
            ObsidianGlassCard(accentBorder = ObsidianColors.VioletCyber.copy(alpha = 0.55f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LeadingIconBadge(icon = Icons.Rounded.Memory, accent = ObsidianColors.VioletCyber, size = 36.dp)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Live Graphics Engine",
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = 15.5.sp,
                        modifier = Modifier.weight(1f)
                    )
                    InfoIconButton(onClick = {
                        onShowInfo(
                            InfoDialogContent(
                                title = "Joyose Engine + $socLabel",
                                whatItDoes = "Checks your graphics services in real time:\n• Joyose ${joy.installedVersion} (Cloud ${joy.cloudVersion}, ceiling ${joy.thermalThresholdRaw})\n• GPU Driver: ${joy.gfxDriverPackage.ifBlank { "Not declared (ro.gfx.driver.0)" }}\n• FPSGO: stabilizes FPS\n• MAGT ${joy.magtVersion} & TurboSched v2: smart core scheduling\n• HighFPS List: ${joy.highFpsGamesCount} games.",
                                whatItAffects = "Live visual audit only; does not alter thermal protections or act as a Game Launcher.",
                                howToRevert = "Does not modify anything."
                            )
                        )
                    })
                }
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MiniStackTile(
                        label = "FPSGO",
                        value = if (joy.fpsgoRunning) "Active" else "Inactive",
                        icon = Icons.Rounded.Speed,
                        accent = if (joy.fpsgoRunning) ObsidianColors.EmeraldCool else ObsidianColors.TextMuted,
                        modifier = Modifier.weight(1f)
                    )
                    MiniStackTile(
                        label = "TurboSched v2",
                        value = if (joy.turboSchedV2) "Active" else "Inactive",
                        icon = Icons.Rounded.DeveloperBoard,
                        accent = if (joy.turboSchedV2) ObsidianColors.CyanNeon else ObsidianColors.TextMuted,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MiniStackTile(
                        label = "GPU Driver",
                        value = if (joy.mtkGameDriverInstalled) "UGD Active" else "Native /vendor",
                        icon = Icons.Rounded.GraphicEq,
                        accent = if (joy.mtkGameDriverInstalled) ObsidianColors.VioletCyber else ObsidianColors.EmeraldCool,
                        modifier = Modifier.weight(1f)
                    )
                    MiniStackTile(
                        label = "30 s Margin",
                        value = if (state.telemetry.thermalMarginPercent >= 0) {
                            "${state.telemetry.thermalMarginPercent}% free"
                        } else joy.thermalThresholdRaw.ifBlank { "44 °C" },
                        icon = Icons.Rounded.Thermostat,
                        accent = if (state.telemetry.thermalMarginPercent in 0..35) ObsidianColors.CoralDanger else ObsidianColors.AmberWarn,
                        modifier = Modifier.weight(1f)
                    )
                }
                val batTemp = state.telemetry.batteryTempC
                val marginPct = state.telemetry.thermalMarginPercent
                if (batTemp > 0f) {
                    val tempText = String.format(java.util.Locale.US, "%.1f", batTemp)
                    val (alertAccent, alertIcon, alertMsg) = when {
                        batTemp >= 42.0f || marginPct in 0..19 -> Triple(
                            ObsidianColors.CoralDanger,
                            Icons.Rounded.WarningAmber,
                            "Near Joyose cutoff ($tempText °C / 44 °C): use Cool 45·0.85 + 90 Hz"
                        )
                        batTemp >= 39.0f || marginPct in 20..35 -> Triple(
                            ObsidianColors.AmberWarn,
                            Icons.Rounded.Thermostat,
                            "Preventive warning ($tempText °C): Eco 45·0.90 + 90 Hz recommended"
                        )
                        else -> Triple(
                            ObsidianColors.EmeraldCool,
                            Icons.Rounded.VerifiedUser,
                            "Optimal thermals ($tempText °C · well below 44 °C)"
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(9.dp))
                            .background(alertAccent.copy(alpha = 0.12f))
                            .border(1.dp, alertAccent.copy(alpha = 0.35f), RoundedCornerShape(9.dp))
                            .padding(horizontal = 9.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(alertIcon, contentDescription = null, tint = alertAccent, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = alertMsg,
                            fontSize = 11.sp,
                            color = alertAccent,
                            lineHeight = 14.sp
                        )
                    }
                }
            }
        }

        // ==================== GAMING EFFICIENCY (< 44 °C · 0% BACKGROUND) ====================
        item {
            val refreshCurrent = when {
                state.telemetry.refreshRateMode == 1 && state.telemetry.userRefreshRate in 85..95 -> "90hz"
                state.telemetry.refreshRateMode == 1 && state.telemetry.userRefreshRate in 55..65 -> "60hz"
                else -> "adaptive"
            }
            ObsidianGlassCard(accentBorder = ObsidianColors.EmeraldCool.copy(alpha = 0.45f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LeadingIconBadge(icon = Icons.Rounded.Eco, accent = ObsidianColors.EmeraldCool, size = 38.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Gaming Efficiency (< 44 °C)", style = MaterialTheme.typography.titleMedium, fontSize = 15.sp)
                        Text(
                            "Exact refresh + network mute · persists without Shizuku",
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    InfoIconButton(onClick = {
                        onShowInfo(
                            InfoDialogContent(
                                title = "Efficient Session (< 44 °C · 0% background)",
                                whatItDoes = "• Real panel refresh rate (secure.miui_refresh_rate): on this discrete non-VRR panel (30/60/90/120 Hz), 90 Hz delivers exact 2:1 cadence for 45 FPS games (fixed 22.2 ms, zero judder) and 60 Hz avoids refreshing unnecessarily at 120 Hz.\n• Background Network Mute (cmd netpolicy): enables native Data Saver during your session while keeping the active game, GMS, and WhatsApp/Telegram whitelisted.",
                                whatItAffects = "HyperSuck does NOT run in the background: everything stays applied in Android and persists even if you stop Shizuku. Backed up in your JSON Backup.",
                                howToRevert = "Tap 'Adaptive' and turn off 'Background Network Mute' when done."
                            )
                        )
                    })
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Display sync for this session",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ObsidianColors.TextSecondary
                )
                Spacer(Modifier.height(5.dp))
                ObsidianSegmentedBar(
                    options = listOf(
                        SegmentOption("90hz", "90 Hz · 45 FPS", Icons.Rounded.Speed, ObsidianColors.CyanNeon),
                        SegmentOption("60hz", "60 Hz · 60 FPS", Icons.Rounded.BatterySaver, ObsidianColors.EmeraldCool),
                        SegmentOption("adaptive", "Adaptive", Icons.Rounded.AutoAwesome, ObsidianColors.VioletCyber)
                    ),
                    selected = refreshCurrent,
                    enabled = connected && !state.isBusy,
                    compact = true,
                    onSelect = onSetRefreshRate
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Rounded.WifiOff,
                        contentDescription = null,
                        tint = if (state.telemetry.restrictBackgroundEnabled) ObsidianColors.EmeraldCool else ObsidianColors.TextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Background Network Mute", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "Native Data Saver without touching GMS or messaging",
                            style = MaterialTheme.typography.bodySmall,
                            color = ObsidianColors.TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    ObsidianGlowSwitch(
                        checked = state.telemetry.restrictBackgroundEnabled,
                        enabled = connected && !state.isBusy,
                        activeColor = ObsidianColors.EmeraldCool,
                        onCheckedChange = onToggleRestrictBackground
                    )
                }
            }
        }

        // ==================== MASTER ACTION: MEDIATEK GAME DRIVER ====================
        item {
            ObsidianGlassCard(accentBorder = ObsidianColors.CyanNeon.copy(alpha = 0.45f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LeadingIconBadge(icon = Icons.Rounded.RocketLaunch, accent = ObsidianColors.VioletCyber, size = 40.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Game RAM Protection + Clean TurboSched", style = MaterialTheme.typography.titleMedium, fontSize = 15.sp)
                        Text(
                            "Protects your games in RAM and cleans TurboSched bloatware",
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    InfoIconButton(onClick = {
                        onShowInfo(
                            InfoDialogContent(
                                title = "Game RAM Protection (Zero Game Launcher)",
                                whatItDoes = "• RAM Protection (system.perf_proc_game_List): registers your games so HyperOS won't kill them in the background.\n• TurboSched v2 Cleanup (system.turbo_sched_core_app_list): purges commercial bloatware (AliExpress, Shein, WPS) so TurboSched v2 stays focused on UI apps without colliding with FPSGO/MAGT v3.\n• GPU Driver: ${if (joy.mtkGameDriverInstalled) "enables the detected UGD package" else "your ROM uses the native Mali driver in /vendor (SUPPORT_UGD=false)"}.",
                                whatItAffects = "Configured once and saved in the system: HyperSuck does NOT intercept game launches or run in the background.",
                                howToRevert = "Turn off the toggle on any game."
                            )
                        )
                    })
                }
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = onEnableMtkAll,
                    enabled = connected && state.gamesList.isNotEmpty() && !state.isBusy,
                    modifier = Modifier.tactilePressScale(enabled = connected && state.gamesList.isNotEmpty() && !state.isBusy).fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = ObsidianColors.VioletCyber),
                    shape = RoundedCornerShape(11.dp)
                ) {
                    Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Enable for All (${state.gamesList.size})", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onOpenPowerModeMenu,
                    enabled = connected && !state.isBusy,
                    modifier = Modifier.tactilePressScale(enabled = connected && !state.isBusy).fillMaxWidth(),
                    border = BorderStroke(1.dp, ObsidianColors.CyanNeon.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ObsidianColors.CyanNeon),
                    shape = RoundedCornerShape(11.dp)
                ) {
                    Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Hidden Power Mode Menu (HyperOS)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // ==================== OPTIONAL COOLER-ONLY FIXED PERFORMANCE ====================
        item {
            ObsidianGlassCard(accentBorder = ObsidianColors.CoralDanger.copy(alpha = 0.55f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LeadingIconBadge(
                        icon = Icons.Rounded.Whatshot,
                        accent = ObsidianColors.CoralDanger,
                        size = 38.dp,
                        active = state.fixedPerformanceMode
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Fixed Performance Mode", style = MaterialTheme.typography.titleMedium, fontSize = 15.sp)
                            Spacer(Modifier.width(6.dp))
                            StatusPill("Optional", ObsidianColors.CoralDanger, Icons.Rounded.WarningAmber)
                        }
                        Text(
                            "Locks high clocks via cmd power (resets on reboot)",
                            style = MaterialTheme.typography.bodySmall,
                            color = ObsidianColors.TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    ObsidianGlowSwitch(
                        checked = state.fixedPerformanceMode,
                        enabled = connected && !state.isBusy,
                        activeColor = ObsidianColors.CoralDanger,
                        onCheckedChange = onToggleFixedPerf
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(9.dp))
                        .background(ObsidianColors.CoralDanger.copy(alpha = 0.12f))
                        .border(1.dp, ObsidianColors.CoralDanger.copy(alpha = 0.35f), RoundedCornerShape(9.dp))
                        .padding(horizontal = 9.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = ObsidianColors.CoralDanger, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "COOLER OR BENCHMARK ONLY: raises heat and drain without bypassing the 44 °C thermal ceiling.",
                        fontSize = 11.sp,
                        color = ObsidianColors.CoralDanger,
                        lineHeight = 14.sp
                    )
                }
            }
        }

        // ==================== PER-GAME CARDS WITH REAL ICONS ====================
        if (state.isBusy && state.gamesList.isEmpty()) {
            items(4) { ShimmerSkeletonCard(showBottomBar = true) }
        } else {
            items(state.gamesList, key = { it.packageName }) { game ->
                val currentProfileKey = when {
                    game.downscaleInfo.contains("Eco 45") -> "eco45"
                    game.downscaleInfo.contains("Cool 45") -> "cold45"
                    game.downscaleInfo.contains("Bal. 60") -> "bal60"
                    game.downscaleInfo.contains("60 FPS") -> "native60"
                    game.downscaleInfo.contains("90 FPS") -> "native90"
                    else -> "native"
                }

                ObsidianGlassCard(
                    modifier = Modifier.animateItem(),
                    accentBorder = if (game.mtkDriverEnabled) ObsidianColors.VioletCyber.copy(alpha = 0.45f)
                    else ObsidianColors.BorderSubtle.copy(alpha = 0.55f)
                ) {
                    // Header: Real Game Icon + Title + Resolution Status Pill
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RealAppIcon(
                            packageName = game.packageName,
                            fallbackIcon = Icons.Rounded.SportsEsports,
                            accent = ObsidianColors.VioletCyber,
                            size = 46.dp
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = game.label,
                                style = MaterialTheme.typography.titleMedium,
                                fontSize = 15.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val aotLabel = when (game.aotStatus) {
                                "speed" -> "AOT: Speed"
                                "speed-profile" -> "AOT: Profile"
                                else -> "AOT: ${game.aotStatus}"
                            }
                            Spacer(Modifier.height(4.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusPill(
                                    label = game.downscaleInfo,
                                    accent = ObsidianColors.CyanNeon,
                                    icon = Icons.Rounded.HighQuality
                                )
                                StatusPill(
                                    label = aotLabel,
                                    accent = if (game.aotStatus == "speed") ObsidianColors.EmeraldCool else ObsidianColors.AmberWarn,
                                    icon = Icons.Rounded.Bolt
                                )
                                if (game.inTurboSched) {
                                    MicroIconBadge(
                                        icon = Icons.Rounded.DeveloperBoard,
                                        accent = ObsidianColors.VioletCyber,
                                        contentDescription = "TurboSched"
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // Toggle 1: MediaTek Driver
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.Memory,
                            contentDescription = null,
                            tint = if (game.mtkDriverEnabled) ObsidianColors.VioletCyber else ObsidianColors.TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("RAM Protection + Opt-In", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                        ObsidianGlowSwitch(
                            checked = game.mtkDriverEnabled,
                            enabled = connected && !state.isBusy,
                            activeColor = ObsidianColors.VioletCyber,
                            onCheckedChange = { onToggleMtk(game, it) }
                        )
                    }

                    Spacer(Modifier.height(8.dp))

                    // Toggle 2: Google ANGLE
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.AutoFixHigh,
                            contentDescription = null,
                            tint = if (game.angleEnabled) ObsidianColors.CyanNeon else ObsidianColors.TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Google ANGLE", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                        InfoIconButton(onClick = {
                            onShowInfo(
                                InfoDialogContent(
                                    title = "Google ANGLE (OpenGL → Vulkan)",
                                    whatItDoes = "Translates older OpenGL ES games/emulators to native Vulkan.",
                                    whatItAffects = "Useful only for older titles with stutter. Leave it off for modern games.",
                                    howToRevert = "Turn off this toggle."
                                )
                            )
                        })
                        ObsidianGlowSwitch(
                            checked = game.angleEnabled,
                            enabled = connected && !state.isBusy,
                            activeColor = ObsidianColors.CyanNeon,
                            onCheckedChange = { onToggleAngle(game, it) }
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    // Symmetrical 3-segment Resolution/FPS bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Resolution & FPS",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ObsidianColors.TextSecondary,
                            modifier = Modifier.weight(1f)
                        )
                        InfoIconButton(onClick = {
                            onShowInfo(
                                InfoDialogContent(
                                    title = "Thermal Efficiency, FPS & AOT Compilation",
                                    whatItDoes = "• Eco 45·0.90: 90% resolution (~1100p, −19% GPU load) at steady 45 FPS (exact 2:1 cadence at 90 Hz without stutter).\n• Cool 45·0.85: 85% (~1080p, −27.8% GPU load) at 45 FPS to keep heavy ports under Joyose's 44 °C ceiling.\n• Bal. 60·0.85: 85% at 60 FPS (ideal with display set to 60 Hz).\n• Compile Speed (cmd package compile -m speed): pre-compiles code to native ARM64.",
                                    whatItAffects = "Persists in the system without Shizuku or Game Launcher. AOT Speed uses a few extra MB without touching save data.",
                                    howToRevert = "Tap 'Native' right here to restore 100% resolution."
                                )
                            )
                        })
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Native (100% res)",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = ObsidianColors.TextMuted
                    )
                    Spacer(Modifier.height(3.dp))
                    ObsidianSegmentedBar(
                        options = listOf(
                            SegmentOption("native", "Native", Icons.Rounded.Hd, ObsidianColors.EmeraldCool),
                            SegmentOption("native90", "90 FPS", Icons.Rounded.Speed, ObsidianColors.CyanNeon),
                            SegmentOption("native60", "60 FPS", Icons.Rounded.BatterySaver, ObsidianColors.AmberWarn)
                        ),
                        selected = currentProfileKey,
                        enabled = connected && !state.isBusy,
                        compact = true,
                        onSelect = { sel ->
                            when (sel) {
                                "native90" -> onSetCmdGame(game, "disable", 90)
                                "native60" -> onSetCmdGame(game, "disable", 60)
                                else -> onSetCmdGame(game, "disable", 120)
                            }
                        }
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Thermal efficiency (< 44 °C)",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = ObsidianColors.TextMuted
                    )
                    Spacer(Modifier.height(3.dp))
                    ObsidianSegmentedBar(
                        options = listOf(
                            SegmentOption("eco45", "Eco 45·0.90", Icons.Rounded.Eco, ObsidianColors.EmeraldCool),
                            SegmentOption("cold45", "Cool 45·0.85", Icons.Rounded.AcUnit, ObsidianColors.CobaltElectric),
                            SegmentOption("bal60", "Bal. 60·0.85", Icons.Rounded.Bolt, ObsidianColors.VioletCyber)
                        ),
                        selected = currentProfileKey,
                        enabled = connected && !state.isBusy,
                        compact = true,
                        onSelect = { sel ->
                            when (sel) {
                                "eco45" -> onSetCmdGame(game, "0.9", 45)
                                "cold45" -> onSetCmdGame(game, "0.85", 45)
                                "bal60" -> onSetCmdGame(game, "0.85", 60)
                            }
                        }
                    )
                    Spacer(Modifier.height(5.dp))
                    val profileSummary = when (currentProfileKey) {
                        "eco45" -> "90% res (~1100p) · steady 45 FPS (2:1 cadence at 90 Hz)"
                        "cold45" -> "85% res (~1080p) · 45 FPS · stays under 44 °C"
                        "bal60" -> "85% res (~1080p) · 60 FPS · ideal with 60 Hz display"
                        "native90" -> "100% res · 90 FPS cap (no downscaling)"
                        "native60" -> "100% res · 60 FPS cap · lower GPU drain"
                        else -> "100% res · no cmd game limits (native FPSGO / MAGT v3)"
                    }
                    Text(
                        text = profileSummary,
                        fontSize = 11.sp,
                        color = ObsidianColors.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(8.dp))
                    if (game.aotStatus == "speed") {
                        val canCompile = connected && !state.isBusy
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .tactilePressScale(enabled = canCompile)
                                .clip(RoundedCornerShape(10.dp))
                                .background(ObsidianColors.BgDeep.copy(alpha = 0.45f))
                                .border(0.8.dp, ObsidianColors.BorderSubtle.copy(alpha = 0.42f), RoundedCornerShape(10.dp))
                                .clickable(enabled = canCompile) { onCompileGameSpeed(game) }
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = ObsidianColors.EmeraldCool.copy(alpha = 0.85f),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "ART optimized with Speed",
                                fontSize = 11.5.sp,
                                color = ObsidianColors.TextSecondary,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "Re-compile",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ObsidianColors.TextMuted
                            )
                        }
                    } else {
                        OutlinedButton(
                            onClick = { onCompileGameSpeed(game) },
                            enabled = connected && !state.isBusy,
                            modifier = Modifier.tactilePressScale(enabled = connected && !state.isBusy).fillMaxWidth(),
                            border = BorderStroke(1.dp, ObsidianColors.EmeraldCool.copy(alpha = 0.5f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ObsidianColors.EmeraldCool),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Rounded.FlashOn, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "Compile Speed (ART · less stutter)",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStackTile(
    label: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(ObsidianColors.BgDeep.copy(alpha = 0.72f))
            .border(1.dp, accent.copy(alpha = 0.32f), RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Column {
            Text(label, fontSize = 10.5.sp, color = ObsidianColors.TextMuted, maxLines = 1)
            Text(value, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = accent, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
