package com.megabyte11.hypersuck.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.megabyte11.hypersuck.core.shizuku.ShizukuStatus
import com.megabyte11.hypersuck.domain.model.AppContainmentItem
import com.megabyte11.hypersuck.domain.model.ContainmentLevel
import com.megabyte11.hypersuck.domain.model.InfoDialogContent
import com.megabyte11.hypersuck.ui.components.*
import com.megabyte11.hypersuck.ui.theme.ObsidianColors
import com.megabyte11.hypersuck.ui.viewmodel.MainUiState

@Composable
fun ContainmentScreen(
    state: MainUiState,
    onLoadApps: () -> Unit,
    onSetLevel: (AppContainmentItem, ContainmentLevel) -> Unit,
    onToggleProtection: (AppContainmentItem) -> Unit,
    onApplyAllRecommended: () -> Unit,
    onCleanLockedApps: () -> Unit,
    onDisconnectShizuku: () -> Unit,
    onShowInfo: (InfoDialogContent) -> Unit
) {
    val context = LocalContext.current
    val connected = state.shizukuStatus == ShizukuStatus.CONNECTED
    var filter by remember { mutableStateOf("TARGET") }
    var searchQuery by remember { mutableStateOf("") }
    var showGuide by remember { mutableStateOf(false) }

    LaunchedEffect(connected) {
        if (connected && state.containmentApps.isEmpty()) onLoadApps()
    }

    val targetCount = remember(state.containmentApps) {
        state.containmentApps.count { !it.isProtectedCritical }
    }
    val strictCount = remember(state.containmentApps) {
        state.containmentApps.count { it.recommendedLevel == ContainmentLevel.STRICT_RESTRICTED }
    }
    val protectedCount = remember(state.containmentApps) {
        state.containmentApps.count { it.isProtectedCritical }
    }

    val shown = remember(state.containmentApps, filter, searchQuery) {
        val base = when (filter) {
            "TARGET" -> state.containmentApps.filter { !it.isProtectedCritical }
            "STRICT" -> state.containmentApps.filter { it.recommendedLevel == ContainmentLevel.STRICT_RESTRICTED }
            "PROTECTED" -> state.containmentApps.filter { it.isProtectedCritical }
            else -> state.containmentApps
        }
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) base
        else base.filter { it.label.lowercase().contains(q) || it.packageName.lowercase().contains(q) }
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
                icon = Icons.Rounded.AcUnit,
                title = "Control de Apps",
                subtitle = "Duerme apps en 2.º plano sin dejar Shizuku activo",
                accent = ObsidianColors.CyanNeon,
                trailing = {
                    IconButton(onClick = onLoadApps, enabled = connected && !state.isBusy) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Recargar", tint = ObsidianColors.CyanNeon)
                    }
                }
            )
        }

        // Clean symmetrical quick-action card (details tucked inside (i))
        item {
            ObsidianGlassCard(accentBorder = ObsidianColors.CyanNeon.copy(alpha = 0.45f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LeadingIconBadge(icon = Icons.Rounded.Bolt, accent = ObsidianColors.CyanNeon, size = 38.dp)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Contención en 1 Toque", style = MaterialTheme.typography.titleMedium, fontSize = 15.5.sp)
                        Text(
                            "Persiste aunque apagues Shizuku después",
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    InfoIconButton(onClick = {
                        onShowInfo(
                            InfoDialogContent(
                                title = "Cómo funcionan los 4 niveles",
                                whatItDoes = "• Libre: la app puede abrirse sola y usar red en segundo plano.\n• Dormida: no corre en segundo plano ni despierta el CPU hasta que la abras.\n• Congelada: restricción Android 17 + Auto-Inicio Xiaomi 10008 OFF + cortafuegos kernel netpolicy.\n• Hibernar: además de congelarla, activa App Hibernation (revoca permisos temporales y libera caché/artefactos; Android la deshiberna sola al abrirla).",
                                whatItAffects = "Persiste aunque apagues Shizuku. Protege automáticamente WhatsApp, Telegram, bancos, BatteryGuru, Grabador de pantalla nativo y utilidades Xiaomi.",
                                howToRevert = "Toca 'Libre' en cualquier app cuando quieras (restaura permisos, 10008, red y deshiberna)."
                            )
                        )
                    })
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onApplyAllRecommended,
                        enabled = connected && !state.isBusy,
                        modifier = Modifier.tactilePressScale(enabled = connected && !state.isBusy).weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = ObsidianColors.CobaltElectric),
                        shape = RoundedCornerShape(11.dp)
                    ) {
                        Icon(Icons.Rounded.AcUnit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Optimizar Todas", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onDisconnectShizuku,
                        enabled = connected,
                        modifier = Modifier.tactilePressScale(enabled = connected).weight(1f),
                        border = BorderStroke(1.dp, ObsidianColors.BorderSubtle),
                        shape = RoundedCornerShape(11.dp)
                    ) {
                        Icon(Icons.Rounded.PowerSettingsNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Apagar Shizuku", fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onCleanLockedApps,
                    enabled = connected && !state.isBusy,
                    modifier = Modifier.tactilePressScale(enabled = connected && !state.isBusy).fillMaxWidth(),
                    border = BorderStroke(1.dp, ObsidianColors.AmberWarn.copy(alpha = 0.45f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ObsidianColors.AmberWarn),
                    shape = RoundedCornerShape(11.dp)
                ) {
                    Icon(Icons.Rounded.LockOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Limpiar Candados RAM", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Symmetrical 3-segment filter bar with icons & counts
        item {
            ObsidianSegmentedBar(
                options = listOf(
                    SegmentOption("TARGET", "Optimizables", Icons.Rounded.Tune, ObsidianColors.CyanNeon, targetCount),
                    SegmentOption("STRICT", "Drenadoras", Icons.Rounded.LocalFireDepartment, ObsidianColors.AmberWarn, strictCount),
                    SegmentOption("PROTECTED", "Protegidas", Icons.Rounded.VerifiedUser, ObsidianColors.EmeraldCool, protectedCount)
                ),
                selected = filter,
                onSelect = { filter = it }
            )
        }

        item {
            ObsidianSearchField(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Buscar app instalada (nombre o paquete)...",
                accent = ObsidianColors.CyanNeon
            )
        }

        // Collapsible plain-Spanish legend explaining all 4 modes + badges
        item {
            val guideChevronRot by animateFloatAsState(
                targetValue = if (showGuide) 180f else 0f,
                animationSpec = HyperMotion.RevealSpring,
                label = "guideChevron"
            )
            ObsidianGlassCard(
                modifier = Modifier.animateContentSize(),
                accentBorder = ObsidianColors.BorderSubtle.copy(alpha = 0.65f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showGuide = !showGuide },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.HelpOutline, contentDescription = null, tint = ObsidianColors.CyanNeon, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "¿Diferencia entre Dormida, Congelar e Hibernar?",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ObsidianColors.TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = ObsidianColors.CyanNeon,
                        modifier = Modifier.graphicsLayer { rotationZ = guideChevronRot }
                    )
                }
                AnimatedVisibility(
                    visible = showGuide,
                    enter = expandVertically(spring(dampingRatio = 0.85f, stiffness = 380f)) + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(
                        modifier = Modifier.padding(top = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text("• Libre: funciona normal y puede abrirse sola en segundo plano.", fontSize = 11.5.sp, color = ObsidianColors.TextSecondary)
                        Text("• Dormida: se pausa al cerrarla. Ideal para apps de uso frecuente sin avisos urgentes.", fontSize = 11.5.sp, color = ObsidianColors.CobaltElectric)
                        Text("• Congelar: bloqueo fuerte (Sin auto-inicio + Sin red en fondo). Conserva caché y permisos.", fontSize = 11.5.sp, color = ObsidianColors.CyanNeon)
                        Text("• Hibernar: igual que Congelar, pero Android además vacía su caché y revoca permisos temporales hasta que vuelvas a abrirla.", fontSize = 11.5.sp, color = ObsidianColors.VioletCyber)
                        HorizontalDivider(color = ObsidianColors.BorderSubtle.copy(alpha = 0.35f), modifier = Modifier.padding(vertical = 3.dp))
                        Text("• Sin auto-inicio (MIUIOP 10008): apaga el Inicio Automático de HyperOS para que no arranque al encender el teléfono.", fontSize = 11.sp, color = ObsidianColors.TextMuted)
                        Text("• Sin red (netpolicy): corta su internet en segundo plano a nivel de kernel mientras está cerrada.", fontSize = 11.sp, color = ObsidianColors.CoralDanger)
                    }
                }
            }
        }

        // Shimmer Skeleton loading state
        if (state.isBusy && state.containmentApps.isEmpty()) {
            items(6) { ShimmerSkeletonCard(showBottomBar = true) }
        } else {
            items(shown, key = { it.packageName }) { item ->
                val currentLevel = when {
                    item.isHibernated -> ContainmentLevel.HIBERNATED
                    item.currentBgMode == "allow" -> ContainmentLevel.FREE
                    item.currentBucket >= 45 -> ContainmentLevel.STRICT_RESTRICTED
                    else -> ContainmentLevel.ON_DEMAND_RARE
                }

                // Human-readable semantic status
                val (statusLabel, statusIcon, statusColor) = when {
                    item.isProtectedCritical -> Triple("Protegida", Icons.Rounded.VerifiedUser, ObsidianColors.EmeraldCool)
                    currentLevel == ContainmentLevel.HIBERNATED -> Triple("Hibernada", Icons.Rounded.NightsStay, ObsidianColors.VioletCyber)
                    currentLevel == ContainmentLevel.STRICT_RESTRICTED -> Triple("Congelada", Icons.Rounded.AcUnit, ObsidianColors.CyanNeon)
                    currentLevel == ContainmentLevel.ON_DEMAND_RARE -> Triple("Dormida", Icons.Rounded.Bedtime, ObsidianColors.CobaltElectric)
                    else -> Triple("Libre", Icons.Rounded.Bolt, ObsidianColors.AmberWarn)
                }

                ObsidianGlassCard(
                    modifier = Modifier.animateItem(),
                    accentBorder = when {
                        item.isProtectedCritical -> ObsidianColors.EmeraldCool.copy(alpha = 0.45f)
                        currentLevel != ContainmentLevel.FREE -> statusColor.copy(alpha = 0.42f)
                        else -> ObsidianColors.BorderSubtle.copy(alpha = 0.55f)
                    }
                ) {
                    val haptics = LocalHapticFeedback.current
                    val shieldTint by animateColorAsState(
                        targetValue = if (item.isProtectedCritical) ObsidianColors.EmeraldCool else ObsidianColors.TextMuted.copy(alpha = 0.65f),
                        animationSpec = HyperMotion.ColorSpec,
                        label = "shieldTint"
                    )
                    val shieldScale by animateFloatAsState(
                        targetValue = if (item.isProtectedCritical) 1.14f else 1f,
                        animationSpec = HyperMotion.PressSpring,
                        label = "shieldScale"
                    )
                    val canAct = connected && !state.isBusy

                    // Top Row: Real App Icon + Title/Actions on Line 1 + Single-Row Status & Hibernar on Line 2
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RealAppIcon(
                            packageName = item.packageName,
                            fallbackIcon = if (item.isGame) Icons.Rounded.SportsEsports else Icons.Rounded.Apps,
                            accent = statusColor,
                            size = 46.dp
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontSize = 15.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                InfoIconButton(onClick = {
                                    onShowInfo(
                                        InfoDialogContent(
                                            title = item.label,
                                            whatItDoes = "Estado actual: $statusLabel.\nPaquete: ${item.packageName}\nTécnico: 2.º plano=${item.currentBgMode} · Auto-Inicio Xiaomi(10008)=${if (item.isAutoStartBlocked) "ignore" else "allow"} · WakeLock=${item.currentWakeLockMode} · Standby=${item.currentBucket} · Cortafuegos=${if (item.isNetBlocked) "Bloqueado" else "Libre"} · Hibernada=${item.isHibernated}.",
                                            whatItAffects = if (item.isGame)
                                                "Al ser juego, HyperSuck mantiene WakeLock activo para que la pantalla no se apague jugando."
                                            else
                                                "En 'Congelada' / 'Hibernar', bloquea Auto-Inicio 10008 + tráfico de red de fondo en kernel (cmd netpolicy). En Hibernar además limpia su caché hasta que la abras.",
                                            howToRevert = "Toca 'Libre' en la barra inferior de esta tarjeta."
                                        )
                                    )
                                })
                                IconButton(
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onToggleProtection(item)
                                    },
                                    modifier = Modifier
                                        .size(34.dp)
                                        .tactilePressScale(pressedScale = 0.85f)
                                ) {
                                    Icon(
                                        imageVector = if (item.isProtectedCritical) Icons.Rounded.VerifiedUser else Icons.Rounded.Shield,
                                        contentDescription = if (item.isProtectedCritical) "Quitar de Protegidas" else "Proteger app",
                                        tint = shieldTint,
                                        modifier = Modifier
                                            .graphicsLayer {
                                                scaleX = shieldScale
                                                scaleY = shieldScale
                                            }
                                            .size(18.dp)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                            data = Uri.parse("package:${item.packageName}")
                                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        }
                                        context.startActivity(intent)
                                    },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.BatterySaver,
                                        contentDescription = "Batería Xiaomi",
                                        tint = ObsidianColors.AmberWarn,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    StatusPill(label = statusLabel, accent = statusColor, icon = statusIcon)
                                    if (item.isGame) {
                                        MicroIconBadge(
                                            icon = Icons.Rounded.SportsEsports,
                                            accent = ObsidianColors.VioletCyber,
                                            contentDescription = "Juego"
                                        )
                                    }
                                    if (item.isAutoStartBlocked) {
                                        MicroIconBadge(
                                            icon = Icons.Rounded.Block,
                                            accent = ObsidianColors.VioletCyber,
                                            contentDescription = "Sin auto-inicio 10008"
                                        )
                                    }
                                    if (item.isNetBlocked) {
                                        MicroIconBadge(
                                            icon = Icons.Rounded.WifiOff,
                                            accent = ObsidianColors.CoralDanger,
                                            contentDescription = "Sin red en fondo"
                                        )
                                    }
                                }

                                if (!item.isProtectedCritical && !item.isGame) {
                                    val hibernated = currentLevel == ContainmentLevel.HIBERNATED
                                    Row(
                                        modifier = Modifier
                                            .tactilePressScale(enabled = canAct)
                                            .clip(CircleShape)
                                            .background(
                                                if (hibernated) ObsidianColors.VioletCyber.copy(alpha = 0.24f)
                                                else ObsidianColors.BgDeep.copy(alpha = 0.72f)
                                            )
                                            .border(
                                                width = 0.9.dp,
                                                color = if (hibernated) ObsidianColors.VioletCyber.copy(alpha = 0.72f)
                                                else ObsidianColors.VioletCyber.copy(alpha = 0.40f),
                                                shape = CircleShape
                                            )
                                            .clickable(enabled = canAct) {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onSetLevel(
                                                    item,
                                                    if (hibernated) ContainmentLevel.STRICT_RESTRICTED
                                                    else ContainmentLevel.HIBERNATED
                                                )
                                            }
                                            .padding(horizontal = 9.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.NightsStay,
                                            contentDescription = null,
                                            tint = if (hibernated) ObsidianColors.VioletCyber
                                            else ObsidianColors.VioletCyber.copy(alpha = 0.9f),
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = if (hibernated) "Hibernada" else "Hibernar",
                                            fontSize = 11.sp,
                                            fontWeight = if (hibernated) FontWeight.Bold else FontWeight.Medium,
                                            color = if (hibernated) ObsidianColors.VioletCyber
                                            else ObsidianColors.VioletCyber.copy(alpha = 0.9f),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Bottom Row: Symmetrical 3-segment control bar (Libre | Dormida | Congelar)
                    if (!item.isProtectedCritical) {
                        Spacer(Modifier.height(10.dp))
                        ObsidianSegmentedBar(
                            options = listOf(
                                SegmentOption(ContainmentLevel.FREE, "Libre", Icons.Rounded.Bolt, ObsidianColors.AmberWarn),
                                SegmentOption(ContainmentLevel.ON_DEMAND_RARE, "Dormida", Icons.Rounded.Bedtime, ObsidianColors.CobaltElectric),
                                SegmentOption(ContainmentLevel.STRICT_RESTRICTED, "Congelar", Icons.Rounded.AcUnit, ObsidianColors.CyanNeon)
                            ),
                            selected = currentLevel,
                            enabled = canAct,
                            compact = true,
                            onSelect = { lvl -> onSetLevel(item, lvl) }
                        )
                    }
                }
            }
        }
    }
}
