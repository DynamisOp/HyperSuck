package com.megabyte11.hypersuck.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.megabyte11.hypersuck.R
import com.megabyte11.hypersuck.core.shizuku.ShizukuStatus
import com.megabyte11.hypersuck.domain.catalog.QuickProfilesCatalog
import com.megabyte11.hypersuck.domain.catalog.VerifiedTweaksCatalog
import com.megabyte11.hypersuck.domain.model.InfoDialogContent
import com.megabyte11.hypersuck.domain.model.QuickProfile
import com.megabyte11.hypersuck.ui.components.*
import com.megabyte11.hypersuck.ui.theme.ObsidianColors
import com.megabyte11.hypersuck.ui.viewmodel.MainUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    state: MainUiState,
    onConnectShizuku: () -> Unit,
    onDisconnectShizuku: () -> Unit,
    onRefresh: () -> Unit,
    onPreviewProfile: (QuickProfile) -> Unit,
    onApplyProfile: (QuickProfile) -> Unit,
    onDismissProfilePreview: () -> Unit,
    onRestoreBackup: () -> Unit,
    onRestoreFullSystemAndApps: () -> Unit,
    onRunBackgroundAudit: () -> Unit,
    onDismissUpdate: () -> Unit,
    onToggleLiveAudit: () -> Unit,
    onOpenDebugConsole: () -> Unit,
    onShowInfo: (InfoDialogContent) -> Unit
) {
    val context = LocalContext.current
    val tel = state.telemetry
    val connected = state.shizukuStatus == ShizukuStatus.CONNECTED
    val activeTweaksCount = state.tweakStates.values.count { it }
    val totalTweaks = VerifiedTweaksCatalog.allTweaks.size
    var secretTapCount by remember { mutableIntStateOf(0) }
    var lastTapMs by remember { mutableLongStateOf(0L) }
    var selectedChartMetric by remember { mutableStateOf(ChartMetric.RAM) }
    var showFullRestoreConfirm by remember { mutableStateOf(false) }
    var showUpdateNotesSheet by remember { mutableStateOf(false) }

    val tempColor = when {
        tel.batteryTempC <= 0f -> ObsidianColors.TextMuted
        tel.batteryTempC < 38f -> ObsidianColors.EmeraldCool
        tel.batteryTempC < 42f -> ObsidianColors.AmberWarn
        else -> ObsidianColors.CoralDanger
    }

    val mascotRes = when {
        !connected -> R.drawable.mascot_shizuku_idle
        state.showCelebrationMascot -> R.drawable.mascot_chill
        else -> R.drawable.mascot_optimizing
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // ==================== NEW GITHUB RELEASE BANNER ====================
        state.availableUpdate?.let { upd ->
            item {
                ObsidianGlassCard(accentBorder = ObsidianColors.EmeraldCool.copy(alpha = 0.7f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MascotSlot(
                            drawableRes = R.drawable.mascot_update,
                            slotLabel = "New update",
                            size = 82.dp,
                            accent = ObsidianColors.EmeraldCool
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusPill("New Release ${upd.latestTag}", ObsidianColors.EmeraldCool, Icons.Rounded.NewReleases)
                                IconButton(
                                    onClick = onDismissUpdate,
                                    modifier = Modifier.size(26.dp)
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Dismiss", tint = ObsidianColors.TextMuted, modifier = Modifier.size(16.dp))
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text("HyperSuck ${upd.latestTag} available", style = MaterialTheme.typography.titleMedium, fontSize = 15.sp)
                            Text(
                                text = upd.releaseNotes.ifBlank { "Tap 'What's new' to review changes before updating." },
                                style = MaterialTheme.typography.bodySmall,
                                color = ObsidianColors.TextSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { showUpdateNotesSheet = true },
                                    modifier = Modifier.tactilePressScale().weight(1f),
                                    border = BorderStroke(1.dp, ObsidianColors.EmeraldCool.copy(alpha = 0.6f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ObsidianColors.EmeraldCool),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("What's new", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                }
                                Button(
                                    onClick = {
                                        runCatching {
                                            context.startActivity(
                                                Intent(Intent.ACTION_VIEW, Uri.parse(upd.releaseUrl)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                            )
                                        }
                                    },
                                    modifier = Modifier.tactilePressScale().weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = ObsidianColors.EmeraldCool),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(15.dp), tint = ObsidianColors.BgDeep)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Download", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = ObsidianColors.BgDeep, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        }

        // ==================== HERO HUD CARD (NO CIRCULAR DIAL) ====================
        item {
            ObsidianGlassCard(
                accentBorder = if (connected) ObsidianColors.CyanNeon else ObsidianColors.VioletCyber,
                cornerRadius = 20.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            val now = System.currentTimeMillis()
                            secretTapCount = if (now - lastTapMs <= 1200L) secretTapCount + 1 else 1
                            lastTapMs = now
                            if (secretTapCount >= 3) {
                                secretTapCount = 0
                                onOpenDebugConsole()
                            }
                        },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MascotSlot(
                        drawableRes = mascotRes,
                        slotLabel = "HyperSuck Mascot",
                        size = 94.dp,
                        accent = when {
                            !connected -> ObsidianColors.VioletCyber
                            state.showCelebrationMascot -> ObsidianColors.EmeraldCool
                            else -> ObsidianColors.CyanNeon
                        }
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (connected) tel.deviceModel else "HyperSuck",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            text = if (connected) {
                                buildString {
                                    append("${tel.osVersion} · Android ${tel.androidVersion}")
                                    if (tel.socName.isNotBlank()) append(" · ${tel.socName}")
                                }
                            } else {
                                "Real HyperOS Optimizer (No Root)"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = ObsidianColors.CyanNeon
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val (statusText, statusColor) = when (state.shizukuStatus) {
                                ShizukuStatus.CONNECTED -> "Shizuku · ${state.shizukuEngineMode.label}" to ObsidianColors.EmeraldCool
                                ShizukuStatus.CONNECTING -> "Connecting..." to ObsidianColors.AmberWarn
                                ShizukuStatus.PERMISSION_REQUIRED -> "Permission required" to ObsidianColors.AmberWarn
                                ShizukuStatus.NOT_RUNNING -> "Shizuku stopped" to ObsidianColors.CoralDanger
                                ShizukuStatus.NOT_INSTALLED -> "Install Shizuku" to ObsidianColors.CoralDanger
                            }
                            Row(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(statusColor.copy(alpha = 0.15f))
                                    .border(1.dp, statusColor.copy(alpha = 0.5f), CircleShape)
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                PulseDot(color = statusColor, active = connected, size = 7.dp)
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = statusText,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = statusColor
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (!connected) {
                        Button(
                            onClick = onConnectShizuku,
                            modifier = Modifier.tactilePressScale().weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ObsidianColors.CobaltElectric,
                                contentColor = ObsidianColors.TextPrimary
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Connect Shizuku", fontWeight = FontWeight.SemiBold)
                        }
                    } else {
                        Button(
                            onClick = onRefresh,
                            modifier = Modifier.tactilePressScale().weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ObsidianColors.CobaltElectric,
                                contentColor = ObsidianColors.TextPrimary
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Audit now", fontWeight = FontWeight.SemiBold)
                        }
                        OutlinedButton(
                            onClick = onDisconnectShizuku,
                            modifier = Modifier.tactilePressScale(),
                            border = BorderStroke(1.dp, ObsidianColors.BorderSubtle),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ObsidianColors.TextSecondary),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.PowerSettingsNew, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Disconnect", fontSize = 12.sp)
                        }
                    }
                }

                if (connected) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Active verified tweaks: $activeTweaksCount / $totalTweaks · DNS: ${if (tel.privateDnsMode == "hostname") tel.privateDnsHost else tel.privateDnsMode}",
                        style = MaterialTheme.typography.bodySmall,
                        color = ObsidianColors.TextSecondary
                    )
                }
            }
        }

        // ==================== 2x2 SMART HOME METRIC TILES ====================
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricTile(
                    title = "Battery / CPU Temp",
                    value = if (tel.batteryTempC > 0f) "${"%.1f".format(tel.batteryTempC)} °C" else "-- °C",
                    subValue = buildString {
                        if (tel.cpuTempC > 0f) append("CPU ${"%.0f".format(tel.cpuTempC)}°")
                        else append("Bat ${tel.batteryLevel}%")
                        if (tel.thermalMarginPercent >= 0) append(" · Margin ${tel.thermalMarginPercent}%")
                        else if (tel.cpuTempC > 0f) append(" · ${tel.batteryLevel}%")
                    },
                    icon = Icons.Rounded.DeviceThermostat,
                    accent = tempColor,
                    modifier = Modifier.weight(1f),
                    onInfoClick = {
                        val headroomNote = if (tel.thermalMarginPercent >= 0) {
                            "\n\nPredictive thermal headroom (30 s): ${tel.thermalMarginPercent}% available before severe throttling (cmd thermalservice headroom 30)."
                        } else ""
                        onShowInfo(
                            InfoDialogContent(
                                title = "Real Temperature + Thermal Headroom",
                                whatItDoes = "Reads live sensors from dumpsys battery and thermalservice. Green <38 °C (cool), Amber 38–42 °C (moderate load), Red >42 °C (near Joyose's 44 °C ceiling).$headroomNote",
                                whatItAffects = "Real-time read-only metric; does not alter clock speeds or thermal limits.",
                                howToRevert = "N/A (informational indicator)."
                            )
                        )
                    }
                )
                MetricTile(
                    title = "Free Physical RAM",
                    value = if (tel.memAvailableMb > 0) "${"%.1f".format(tel.memAvailableMb / 1024f)} GB" else "-- GB",
                    subValue = "Free ZRAM ${"%.1f".format(tel.swapFreeMb / 1024f)} GB",
                    icon = Icons.Rounded.Memory,
                    accent = ObsidianColors.CyanNeon,
                    modifier = Modifier.weight(1f),
                    onInfoClick = {
                        onShowInfo(
                            InfoDialogContent(
                                title = "Physical RAM + ZRAM (/proc/meminfo)",
                                whatItDoes = "Shows real available physical RAM (${if (tel.memTotalMb > 0) "${(tel.memTotalMb + 512) / 1024} GB total" else "detected total"}) and free compressed ZRAM without counting disk-backed Memory Extension.",
                                whatItAffects = "With our optimizations and background containment, this typically frees substantial active memory without breaking notifications.",
                                howToRevert = "N/A (direct kernel readout)."
                            )
                        )
                    }
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricTile(
                    title = "Active Services",
                    value = if (tel.runningServicesCount > 0) "${tel.runningServicesCount}" else "--",
                    subValue = "ServiceRecord processes",
                    icon = Icons.Rounded.Layers,
                    accent = ObsidianColors.CobaltElectric,
                    modifier = Modifier.weight(1f),
                    onInfoClick = {
                        onShowInfo(
                            InfoDialogContent(
                                title = "Live Background Services",
                                whatItDoes = "Counts the exact number of active system services (ServiceRecord) running right now.",
                                whatItAffects = "An unoptimized HyperOS 4 build hovers around 210–240 services. HyperSuck lowers this to ~125–140 without breaking notifications.",
                                howToRevert = "N/A (live audit)."
                            )
                        )
                    }
                )
                MetricTile(
                    title = "${tel.storageType} Latency",
                    value = if (tel.ufsLatencyMs >= 0) "${tel.ufsLatencyMs} ms" else "-- ms",
                    subValue = if (tel.dataFreePercent >= 0) "${tel.dataFreePercent}% free" else "Storage",
                    icon = Icons.Rounded.Storage,
                    accent = ObsidianColors.EmeraldCool,
                    modifier = Modifier.weight(1f),
                    onInfoClick = {
                        onShowInfo(
                            InfoDialogContent(
                                title = "${tel.storageType} Write Latency",
                                whatItDoes = "Reads the real 512 B test from dumpsys diskstats. 1–2 ms is optimal performance on ${tel.storageType} flash.",
                                whatItAffects = "If it exceeds 4 ms, run TRIM + pm art cleanup in the Storage tab.",
                                howToRevert = "N/A."
                            )
                        )
                    }
                )
            }
        }

        // ==================== SMART HOME GLOWING TELEMETRY CHART ====================
        item {
            ObsidianGlassCard(accentBorder = ObsidianColors.BorderGlowCyan) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Live Session Monitor", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = if (state.liveAutoAuditEnabled)
                                "Y-axis: ${selectedChartMetric.label} · X-axis: time (every 8 s)"
                            else
                                "Auto-audit paused",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    FilterChip(
                        selected = state.liveAutoAuditEnabled,
                        onClick = onToggleLiveAudit,
                        leadingIcon = {
                            PulseDot(
                                color = if (state.liveAutoAuditEnabled) ObsidianColors.EmeraldCool else ObsidianColors.TextMuted,
                                active = state.liveAutoAuditEnabled,
                                size = 6.dp
                            )
                        },
                        label = {
                            Text(
                                text = if (state.liveAutoAuditEnabled) "8s ON" else "Paused",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    )
                    InfoIconButton(onClick = {
                        onShowInfo(
                            InfoDialogContent(
                                title = "Live Session Monitor",
                                whatItDoes = "Plots live session evolution for your chosen metric (Free RAM in GB, Battery temperature in °C, or Active services) against the exact timestamp of each reading, plus net change since the first reading.",
                                whatItAffects = "Updates silently every 8 s and after each optimization, ONLY while HyperSuck is open (0% background).",
                                howToRevert = "Tap '8s ON' to pause automatic readings."
                            )
                        )
                    })
                }
                Spacer(Modifier.height(10.dp))
                ObsidianSegmentedBar(
                    options = listOf(
                        SegmentOption(ChartMetric.RAM, "Free RAM", Icons.Rounded.Memory, ObsidianColors.CyanNeon),
                        SegmentOption(ChartMetric.TEMP, "Battery", Icons.Rounded.Thermostat, ObsidianColors.AmberWarn),
                        SegmentOption(ChartMetric.SERVICES, "Services", Icons.Rounded.Layers, ObsidianColors.VioletCyber)
                    ),
                    selected = selectedChartMetric,
                    onSelect = { selectedChartMetric = it },
                    compact = true
                )
                Spacer(Modifier.height(8.dp))
                TelemetryAreaChart(
                    samples = state.telemetryHistory,
                    metric = selectedChartMetric
                )
            }
        }

        // ==================== QUICK PROFILES ====================
        item {
            SectionHeader(
                icon = Icons.Rounded.AutoAwesome,
                title = "Quick Profiles",
                subtitle = "Complete presets to optimize in 1 tap instead of tweak by tweak",
                accent = ObsidianColors.CyanNeon
            )
        }

        items(QuickProfilesCatalog.profiles, key = { it.id }) { profile ->
            val (profIcon, profAccent) = when {
                profile.runPostRebootCleanup -> Icons.Rounded.RestartAlt to ObsidianColors.CyanNeon
                profile.runStrictContainment -> Icons.Rounded.Bolt to ObsidianColors.CobaltElectric
                else -> Icons.Rounded.PrivacyTip to ObsidianColors.EmeraldCool
            }
            ObsidianGlassCard(accentBorder = profAccent.copy(alpha = 0.4f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LeadingIconBadge(icon = profIcon, accent = profAccent, size = 42.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = profile.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontSize = 15.5.sp,
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Spacer(Modifier.width(8.dp))
                            StatusPill(label = profile.badge, accent = profAccent)
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = profile.tagline,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onPreviewProfile(profile) },
                        modifier = Modifier.tactilePressScale().weight(1f),
                        border = BorderStroke(1.dp, profAccent.copy(alpha = 0.5f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = profAccent),
                        shape = RoundedCornerShape(11.dp)
                    ) {
                        Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("See changes", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                    Button(
                        onClick = { onPreviewProfile(profile) },
                        enabled = connected && !state.isBusy,
                        modifier = Modifier.tactilePressScale(enabled = connected && !state.isBusy).weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ObsidianColors.CobaltElectric,
                            contentColor = ObsidianColors.TextPrimary
                        ),
                        shape = RoundedCornerShape(11.dp)
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Apply", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // ==================== LIVE WAKEUPS, SYNCS & JOBS AUDITOR ====================
        item {
            val audit = state.backgroundAudit
            ObsidianGlassCard(
                modifier = Modifier.animateContentSize(),
                accentBorder = ObsidianColors.VioletCyber.copy(alpha = 0.45f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        LeadingIconBadge(icon = Icons.Rounded.NotificationsPaused, accent = ObsidianColors.VioletCyber, size = 38.dp)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("Wakeups, Syncs & Jobs Auditor", style = MaterialTheme.typography.titleMedium, fontSize = 15.sp)
                            Text(
                                text = if (audit.auditedAtMs > 0L)
                                    "Active periodic syncs: ${audit.totalPeriodicSyncs}"
                                else
                                    "Spots which app wakes the phone the most",
                                style = MaterialTheme.typography.bodySmall,
                                color = ObsidianColors.TextSecondary
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = onRunBackgroundAudit,
                        enabled = connected && !state.isBusy,
                        modifier = Modifier.tactilePressScale(enabled = connected && !state.isBusy),
                        border = BorderStroke(1.dp, ObsidianColors.VioletCyber.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ObsidianColors.VioletCyber),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Rounded.QueryStats, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Audit", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                AnimatedVisibility(
                    visible = audit.auditedAtMs > 0L,
                    enter = expandVertically(spring(dampingRatio = 0.85f, stiffness = 380f)) + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column {
                        Spacer(Modifier.height(10.dp))
                        Text("TOP 5 WAKEUPS SINCE BOOT:", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = ObsidianColors.AmberWarn)
                        Spacer(Modifier.height(4.dp))
                        if (audit.topWakeups.isEmpty()) {
                            Text("No significant wakeups recorded.", style = MaterialTheme.typography.bodySmall)
                        } else {
                            audit.topWakeups.forEach { w ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = w.packageName,
                                        fontSize = 12.sp,
                                        color = ObsidianColors.TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "${w.wakeups} wakes (${w.runningTime})",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = ObsidianColors.AmberWarn
                                    )
                                }
                            }
                        }

                        if (audit.topPendingJobs.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            Text("TOP PENDING JOBS:", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = ObsidianColors.CyanNeon)
                            Spacer(Modifier.height(4.dp))
                            audit.topPendingJobs.forEach { (pkg, cnt) ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = pkg,
                                        fontSize = 12.sp,
                                        color = ObsidianColors.TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "$cnt jobs",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = ObsidianColors.CyanNeon
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // ==================== BACKUP & RESTORE CARD ====================
        item {
            ObsidianGlassCard(accentBorder = ObsidianColors.EmeraldCool.copy(alpha = 0.45f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Original Backup (JSON)", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = if (state.hasBackup)
                                "Saved automatically (${state.backupDate?.take(10) ?: "OK"}). You can revert in 1 tap."
                            else
                                "Will be created automatically before your first optimization.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    OutlinedButton(
                        onClick = onRestoreBackup,
                        enabled = connected && state.hasBackup && !state.isBusy,
                        modifier = Modifier.tactilePressScale(enabled = connected && state.hasBackup && !state.isBusy),
                        border = BorderStroke(1.dp, ObsidianColors.EmeraldCool.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ObsidianColors.EmeraldCool),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Rounded.History, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Revert", fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { showFullRestoreConfirm = true },
                    enabled = connected && !state.isBusy,
                    modifier = Modifier.tactilePressScale(enabled = connected && !state.isBusy).fillMaxWidth(),
                    border = BorderStroke(1.dp, ObsidianColors.CoralDanger.copy(alpha = 0.45f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ObsidianColors.CoralDanger),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Rounded.SettingsBackupRestore, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Restore All (Settings + Apps to Free)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }

    if (showUpdateNotesSheet) {
        state.availableUpdate?.let { upd ->
            ModalBottomSheet(
                onDismissRequest = { showUpdateNotesSheet = false },
                containerColor = ObsidianColors.BgElevated,
                shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                        .navigationBarsPadding()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        MascotSlot(
                            drawableRes = R.drawable.mascot_update,
                            slotLabel = "What's new ${upd.latestTag}",
                            size = 64.dp,
                            accent = ObsidianColors.EmeraldCool
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            StatusPill("Release ${upd.latestTag}", ObsidianColors.EmeraldCool, Icons.Rounded.NewReleases)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "What's new in HyperSuck ${upd.latestTag}",
                                style = MaterialTheme.typography.titleLarge,
                                color = ObsidianColors.TextPrimary
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 340.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(ObsidianColors.BgDeep.copy(alpha = 0.75f))
                            .border(1.dp, ObsidianColors.BorderSubtle.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                            .verticalScroll(rememberScrollState())
                            .padding(14.dp)
                    ) {
                        Text(
                            text = upd.releaseNotes.ifBlank { "Performance, battery, stability improvements, and verified optimizations for HyperOS." },
                            style = MaterialTheme.typography.bodyMedium,
                            color = ObsidianColors.TextPrimary,
                            lineHeight = 20.sp
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { showUpdateNotesSheet = false },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("Close") }
                        Button(
                            onClick = {
                                showUpdateNotesSheet = false
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse(upd.releaseUrl)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    )
                                }
                            },
                            modifier = Modifier.weight(1.4f),
                            colors = ButtonDefaults.buttonColors(containerColor = ObsidianColors.EmeraldCool),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp), tint = ObsidianColors.BgDeep)
                            Spacer(Modifier.width(6.dp))
                            Text("Download APK", fontWeight = FontWeight.Bold, color = ObsidianColors.BgDeep)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }

    if (showFullRestoreConfirm) {
        AlertDialog(
            onDismissRequest = { showFullRestoreConfirm = false },
            containerColor = ObsidianColors.BgElevated,
            title = { Text("Restore everything to stock?", color = ObsidianColors.TextPrimary) },
            text = {
                Text(
                    "Your system settings JSON Backup will be restored, all Telemetry/AdServices overrides will be cleared, and all user apps will return to Free (including background network, Auto-Start 10008, and un-hibernation).",
                    color = ObsidianColors.TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showFullRestoreConfirm = false
                        onRestoreFullSystemAndApps()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ObsidianColors.CoralDanger)
                ) { Text("Yes, restore all") }
            },
            dismissButton = {
                TextButton(onClick = { showFullRestoreConfirm = false }) {
                    Text("Cancel", color = ObsidianColors.TextSecondary)
                }
            }
        )
    }

    // Profile Transparency Preview BottomSheet (always explains EVERY single step before applying!)
    state.activeProfilePreview?.let { profile ->
        ModalBottomSheet(
            onDismissRequest = onDismissProfilePreview,
            containerColor = ObsidianColors.BgElevated,
            shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .navigationBarsPadding()
            ) {
                Text(profile.name, style = MaterialTheme.typography.titleLarge, color = ObsidianColors.CyanNeon)
                Spacer(Modifier.height(4.dp))
                Text(profile.tagline, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(14.dp))
                Text(
                    "WHAT CHANGES EXACTLY:",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = ObsidianColors.CyanNeon
                )
                Spacer(Modifier.height(6.dp))
                profile.whatItDoesList.forEach { line ->
                    Row(modifier = Modifier.padding(vertical = 3.dp)) {
                        Text("• ", color = ObsidianColors.CyanNeon, fontWeight = FontWeight.Bold)
                        Text(line, style = MaterialTheme.typography.bodyMedium, color = ObsidianColors.TextPrimary)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ObsidianColors.EmeraldCool.copy(alpha = 0.1f))
                        .border(1.dp, ObsidianColors.EmeraldCool.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .padding(10.dp)
                ) {
                    Text("WHAT IT DOES NOT TOUCH:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ObsidianColors.EmeraldCool)
                    Spacer(Modifier.height(2.dp))
                    Text(profile.whatItDoesNotTouch, style = MaterialTheme.typography.bodySmall, color = ObsidianColors.TextPrimary)
                }
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onDismissProfilePreview,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("Cancel") }
                    Button(
                        onClick = { onApplyProfile(profile) },
                        enabled = connected && !state.isBusy,
                        modifier = Modifier.weight(1.4f),
                        colors = ButtonDefaults.buttonColors(containerColor = ObsidianColors.CobaltElectric),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Apply Profile Now", fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}
