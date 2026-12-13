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
                            slotLabel = "Nueva actualización",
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
                                StatusPill("Nueva Release ${upd.latestTag}", ObsidianColors.EmeraldCool, Icons.Rounded.NewReleases)
                                IconButton(
                                    onClick = onDismissUpdate,
                                    modifier = Modifier.size(26.dp)
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Ocultar", tint = ObsidianColors.TextMuted, modifier = Modifier.size(16.dp))
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text("HyperSuck ${upd.latestTag} disponible", style = MaterialTheme.typography.titleMedium, fontSize = 15.sp)
                            Text(
                                text = upd.releaseNotes.ifBlank { "Toca 'Ver novedades' para revisar los cambios antes de actualizar." },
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
                                    Text("Novedades", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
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
                                    Text("Descargar", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = ObsidianColors.BgDeep, maxLines = 1)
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
                        slotLabel = "Mascota HyperSuck",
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
                                "Optimizador Real HyperOS (Sin Root)"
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
                                ShizukuStatus.CONNECTING -> "Conectando..." to ObsidianColors.AmberWarn
                                ShizukuStatus.PERMISSION_REQUIRED -> "Permiso pendiente" to ObsidianColors.AmberWarn
                                ShizukuStatus.NOT_RUNNING -> "Shizuku detenido" to ObsidianColors.CoralDanger
                                ShizukuStatus.NOT_INSTALLED -> "Instala Shizuku" to ObsidianColors.CoralDanger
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
                            Text("Conectar Shizuku", fontWeight = FontWeight.SemiBold)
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
                            Text("Auditar ahora", fontWeight = FontWeight.SemiBold)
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
                            Text("Desconectar", fontSize = 12.sp)
                        }
                    }
                }

                if (connected) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Ajustes verificados activos: $activeTweaksCount / $totalTweaks · DNS: ${if (tel.privateDnsMode == "hostname") tel.privateDnsHost else tel.privateDnsMode}",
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
                    title = "Térmica Batería / CPU",
                    value = if (tel.batteryTempC > 0f) "${"%.1f".format(tel.batteryTempC)} °C" else "-- °C",
                    subValue = buildString {
                        if (tel.cpuTempC > 0f) append("CPU ${"%.0f".format(tel.cpuTempC)}°")
                        else append("Bat ${tel.batteryLevel}%")
                        if (tel.thermalMarginPercent >= 0) append(" · Margen ${tel.thermalMarginPercent}%")
                        else if (tel.cpuTempC > 0f) append(" · ${tel.batteryLevel}%")
                    },
                    icon = Icons.Rounded.DeviceThermostat,
                    accent = tempColor,
                    modifier = Modifier.weight(1f),
                    onInfoClick = {
                        val headroomNote = if (tel.thermalMarginPercent >= 0) {
                            "\n\nMargen térmico predictivo (30 s): ${tel.thermalMarginPercent}% disponible antes de throttling severo (cmd thermalservice headroom 30)."
                        } else ""
                        onShowInfo(
                            InfoDialogContent(
                                title = "Temperatura Real + Margen Térmico",
                                whatItDoes = "Lee sensores reales de dumpsys battery y thermalservice. Verde <38 °C (fresco), Ámbar 38–42 °C (carga moderada), Rojo >42 °C (cerca del techo de 44 °C de Joyose).$headroomNote",
                                whatItAffects = "Solo lectura en tiempo real; no modifica frecuencias ni límites térmicos.",
                                howToRevert = "No aplica (indicador informativo)."
                            )
                        )
                    }
                )
                MetricTile(
                    title = "RAM Física Libre",
                    value = if (tel.memAvailableMb > 0) "${"%.1f".format(tel.memAvailableMb / 1024f)} GB" else "-- GB",
                    subValue = "ZRAM libre ${"%.1f".format(tel.swapFreeMb / 1024f)} GB",
                    icon = Icons.Rounded.Memory,
                    accent = ObsidianColors.CyanNeon,
                    modifier = Modifier.weight(1f),
                    onInfoClick = {
                        onShowInfo(
                            InfoDialogContent(
                                title = "RAM Física + ZRAM (/proc/meminfo)",
                                whatItDoes = "Muestra la RAM física disponible real (${if (tel.memTotalMb > 0) "${(tel.memTotalMb + 512) / 1024} GB totales" else "total detectado"}) y la ZRAM comprimida libre sin contar la Extensión de Memoria en disco.",
                                whatItAffects = "Con nuestras optimizaciones y contención en segundo plano suele liberar bastante memoria activa sin sacrificar notificaciones.",
                                howToRevert = "No aplica (lectura directa del kernel)."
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
                    title = "Servicios Activos",
                    value = if (tel.runningServicesCount > 0) "${tel.runningServicesCount}" else "--",
                    subValue = "Procesos ServiceRecord",
                    icon = Icons.Rounded.Layers,
                    accent = ObsidianColors.CobaltElectric,
                    modifier = Modifier.weight(1f),
                    onInfoClick = {
                        onShowInfo(
                            InfoDialogContent(
                                title = "Servicios Vivos en Segundo Plano",
                                whatItDoes = "Cuenta el número exacto de servicios activos (ServiceRecord) en el sistema ahora mismo.",
                                whatItAffects = "Un HyperOS 4 sin optimizar ronda 210–240 servicios. Con HyperSuck baja a ~125–140 servicios sin romper notificaciones.",
                                howToRevert = "No aplica (auditoría en vivo)."
                            )
                        )
                    }
                )
                MetricTile(
                    title = "Latencia ${tel.storageType}",
                    value = if (tel.ufsLatencyMs >= 0) "${tel.ufsLatencyMs} ms" else "-- ms",
                    subValue = if (tel.dataFreePercent >= 0) "${tel.dataFreePercent}% libre" else "Almacenamiento",
                    icon = Icons.Rounded.Storage,
                    accent = ObsidianColors.EmeraldCool,
                    modifier = Modifier.weight(1f),
                    onInfoClick = {
                        onShowInfo(
                            InfoDialogContent(
                                title = "Latencia de Escritura ${tel.storageType}",
                                whatItDoes = "Lee el test real de 512 B en dumpsys diskstats. 1–2 ms es el rendimiento óptimo en flash ${tel.storageType}.",
                                whatItAffects = "Si sube de 4 ms, ejecuta TRIM + pm art cleanup en la pestaña Disco.",
                                howToRevert = "No aplica."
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
                        Text("Monitor de Sesión en Vivo", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = if (state.liveAutoAuditEnabled)
                                "Eje Y: ${selectedChartMetric.label} · Eje X: hora (cada 8 s)"
                            else
                                "Auto-auditoría pausada",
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
                                text = if (state.liveAutoAuditEnabled) "8s ON" else "Pausa",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    )
                    InfoIconButton(onClick = {
                        onShowInfo(
                            InfoDialogContent(
                                title = "Monitor de Sesión en Vivo",
                                whatItDoes = "Muestra la evolución real en esta sesión de la métrica que elijas (RAM libre en GB, Temperatura de batería en °C o Servicios activos) frente a la hora exacta de cada lectura, más el cambio neto desde la primera lectura.",
                                whatItAffects = "Se actualiza en silencio cada 8 s y tras cada optimización, SOLO mientras HyperSuck está abierta (0 % en segundo plano).",
                                howToRevert = "Toca '8s ON' para pausar las lecturas automáticas."
                            )
                        )
                    })
                }
                Spacer(Modifier.height(10.dp))
                ObsidianSegmentedBar(
                    options = listOf(
                        SegmentOption(ChartMetric.RAM, "RAM libre", Icons.Rounded.Memory, ObsidianColors.CyanNeon),
                        SegmentOption(ChartMetric.TEMP, "Batería", Icons.Rounded.Thermostat, ObsidianColors.AmberWarn),
                        SegmentOption(ChartMetric.SERVICES, "Servicios", Icons.Rounded.Layers, ObsidianColors.VioletCyber)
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
                title = "Perfiles Rápidos",
                subtitle = "Preajustes completos para optimizar en 1 toque sin ir ajuste por ajuste",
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
                        Text("Ver cambios", fontSize = 12.sp, fontWeight = FontWeight.Medium)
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
                        Text("Aplicar", fontSize = 12.sp, fontWeight = FontWeight.Bold)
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
                            Text("Auditor de Wakeups, Syncs y Jobs", style = MaterialTheme.typography.titleMedium, fontSize = 15.sp)
                            Text(
                                text = if (audit.auditedAtMs > 0L)
                                    "Sincronizaciones periódicas activas: ${audit.totalPeriodicSyncs}"
                                else
                                    "Detecta qué app despierta más el teléfono",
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
                        Text("Auditar", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                AnimatedVisibility(
                    visible = audit.auditedAtMs > 0L,
                    enter = expandVertically(spring(dampingRatio = 0.85f, stiffness = 380f)) + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column {
                        Spacer(Modifier.height(10.dp))
                        Text("TOP 5 WAKEUPS DESDE ARRANQUE:", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = ObsidianColors.AmberWarn)
                        Spacer(Modifier.height(4.dp))
                        if (audit.topWakeups.isEmpty()) {
                            Text("Sin wakeups relevantes acumulados.", style = MaterialTheme.typography.bodySmall)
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
                            Text("TOP JOBS PENDIENTES:", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = ObsidianColors.CyanNeon)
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
                        Text("Respaldo Original (Backup JSON)", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = if (state.hasBackup)
                                "Guardado automáticamente (${state.backupDate?.take(10) ?: "OK"}). Puedes revertir en 1 toque."
                            else
                                "Se creará automáticamente antes de tu primera optimización.",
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
                        Text("Revertir", fontSize = 12.sp)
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
                    Text("Restaurar Todo (Ajustes + Apps a Libre)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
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
                            slotLabel = "Novedades ${upd.latestTag}",
                            size = 64.dp,
                            accent = ObsidianColors.EmeraldCool
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            StatusPill("Release ${upd.latestTag}", ObsidianColors.EmeraldCool, Icons.Rounded.NewReleases)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Novedades de HyperSuck ${upd.latestTag}",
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
                            text = upd.releaseNotes.ifBlank { "Mejoras de rendimiento, batería, estabilidad y optimizaciones verificadas para HyperOS." },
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
                        ) { Text("Cerrar") }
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
                            Text("Descargar APK", fontWeight = FontWeight.Bold, color = ObsidianColors.BgDeep)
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
            title = { Text("¿Restaurar todo a estado original?", color = ObsidianColors.TextPrimary) },
            text = {
                Text(
                    "Se restaurará tu Backup JSON de ajustes del sistema, se limpiarán todos los overrides de Telemetry/AdServices y todas tus apps de usuario volverán a estado Libre (incluyendo red de fondo, Auto-Inicio 10008 y deshibernación).",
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
                ) { Text("Sí, restaurar todo") }
            },
            dismissButton = {
                TextButton(onClick = { showFullRestoreConfirm = false }) {
                    Text("Cancelar", color = ObsidianColors.TextSecondary)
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
                    "QUÉ CAMBIA EXACTAMENTE:",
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
                    Text("QUÉ NO TOCA:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ObsidianColors.EmeraldCool)
                    Spacer(Modifier.height(2.dp))
                    Text(profile.whatItDoesNotTouch, style = MaterialTheme.typography.bodySmall, color = ObsidianColors.TextPrimary)
                }
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onDismissProfilePreview,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("Cancelar") }
                    Button(
                        onClick = { onApplyProfile(profile) },
                        enabled = connected && !state.isBusy,
                        modifier = Modifier.weight(1.4f),
                        colors = ButtonDefaults.buttonColors(containerColor = ObsidianColors.CobaltElectric),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Aplicar Perfil Ahora", fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}
