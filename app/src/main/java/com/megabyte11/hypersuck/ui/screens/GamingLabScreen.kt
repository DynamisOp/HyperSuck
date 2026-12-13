package com.megabyte11.hypersuck.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
    onShowInfo: (InfoDialogContent) -> Unit
) {
    val connected = state.shizukuStatus == ShizukuStatus.CONNECTED
    val joy = state.joyoseInfo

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
                subtitle = "Drivers gráficos, GPU Mali y stack MediaTek",
                accent = ObsidianColors.VioletCyber,
                trailing = {
                    IconButton(onClick = onLoad, enabled = connected && !state.isBusy) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Recargar", tint = ObsidianColors.VioletCyber)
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
                        text = "Motor Gráfico en Vivo",
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = 15.5.sp,
                        modifier = Modifier.weight(1f)
                    )
                    InfoIconButton(onClick = {
                        onShowInfo(
                            InfoDialogContent(
                                title = "Motor Joyose + MediaTek Dimensity",
                                whatItDoes = "Verifica en tiempo real tus servicios gráficos:\n• Joyose ${joy.installedVersion} (Cloud ${joy.cloudVersion}, techo ${joy.thermalThresholdRaw})\n• FPSGO: estabiliza los FPS\n• MAGT ${joy.magtVersion} & TurboSched v2: reparto inteligente de núcleos\n• Lista HighFPS: ${joy.highFpsGamesCount} juegos.",
                                whatItAffects = "Solo auditoría visual en vivo; no altera protecciones térmicas.",
                                howToRevert = "No modifica nada."
                            )
                        )
                    })
                }
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MiniStackTile(
                        label = "FPSGO",
                        value = if (joy.fpsgoRunning) "Activo" else "Inactivo",
                        icon = Icons.Rounded.Speed,
                        accent = if (joy.fpsgoRunning) ObsidianColors.EmeraldCool else ObsidianColors.TextMuted,
                        modifier = Modifier.weight(1f)
                    )
                    MiniStackTile(
                        label = "TurboSched v2",
                        value = if (joy.turboSchedV2) "Activo" else "Inactivo",
                        icon = Icons.Rounded.DeveloperBoard,
                        accent = if (joy.turboSchedV2) ObsidianColors.CyanNeon else ObsidianColors.TextMuted,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MiniStackTile(
                        label = "Driver MTK",
                        value = if (joy.mtkGameDriverInstalled) "Listo" else "No hallado",
                        icon = Icons.Rounded.GraphicEq,
                        accent = if (joy.mtkGameDriverInstalled) ObsidianColors.VioletCyber else ObsidianColors.AmberWarn,
                        modifier = Modifier.weight(1f)
                    )
                    MiniStackTile(
                        label = "Margen 30 s",
                        value = if (state.telemetry.thermalMarginPercent >= 0) {
                            "${state.telemetry.thermalMarginPercent}% libre"
                        } else joy.thermalThresholdRaw.ifBlank { "44 °C" },
                        icon = Icons.Rounded.Thermostat,
                        accent = if (state.telemetry.thermalMarginPercent in 0..35) ObsidianColors.CoralDanger else ObsidianColors.AmberWarn,
                        modifier = Modifier.weight(1f)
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
                        Text("Driver MediaTek + Lista Juegos", style = MaterialTheme.typography.titleMedium, fontSize = 15.5.sp)
                        Text(
                            "Activa Driver Mali-G720 y perf_proc_game_List",
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    InfoIconButton(onClick = {
                        onShowInfo(
                            InfoDialogContent(
                                title = "Driver MediaTek + Protección de Procesos",
                                whatItDoes = "Activa las librerías Vulkan/OpenGL ES optimizadas de MediaTek e inyecta automáticamente tus juegos y emuladores en 'system.perf_proc_game_List' (protección nativa de HyperOS 4).",
                                whatItAffects = "No choca con Game Turbo ni WildBoost. Reduce micro-tirones y evita que HyperOS cierre tus juegos al cambiar de app.",
                                howToRevert = "Apaga el interruptor en cualquier juego."
                            )
                        )
                    })
                }
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = onEnableMtkAll,
                    enabled = connected && state.gamesList.isNotEmpty() && !state.isBusy,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = ObsidianColors.VioletCyber),
                    shape = RoundedCornerShape(11.dp)
                ) {
                    Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Activar en Todos (${state.gamesList.size})", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onOpenPowerModeMenu,
                    enabled = connected && !state.isBusy,
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, ObsidianColors.CyanNeon.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ObsidianColors.CyanNeon),
                    shape = RoundedCornerShape(11.dp)
                ) {
                    Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Menú Oculto de Energía (HyperOS)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // ==================== PER-GAME CARDS WITH REAL ICONS ====================
        if (state.isBusy && state.gamesList.isEmpty()) {
            items(4) { ShimmerSkeletonCard(showBottomBar = true) }
        } else {
            items(state.gamesList, key = { it.packageName }) { game ->
                val currentProfileKey = when {
                    game.downscaleInfo.contains("0.85") -> "0.85"
                    game.downscaleInfo.contains("0.80") || game.downscaleInfo.contains("0.8") -> "0.80"
                    else -> "native"
                }

                ObsidianGlassCard(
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
                            Spacer(Modifier.height(4.dp))
                            StatusPill(
                                label = game.downscaleInfo,
                                accent = ObsidianColors.CyanNeon,
                                icon = Icons.Rounded.HighQuality
                            )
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
                        Text("Driver MediaTek", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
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
                                    whatItDoes = "Traduce juegos/emuladores antiguos de OpenGL ES a Vulkan nativo.",
                                    whatItAffects = "Útil solo en títulos viejos con tirones. Déjalo apagado en juegos modernos.",
                                    howToRevert = "Apaga este interruptor."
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
                            "Resolución y FPS",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ObsidianColors.TextSecondary,
                            modifier = Modifier.weight(1f)
                        )
                        InfoIconButton(onClick = {
                            onShowInfo(
                                InfoDialogContent(
                                    title = "Resolución y FPS (cmd game)",
                                    whatItDoes = "Permite elegir entre resolución nativa 100 % o reducirla ligeramente para bajar 4–5 °C jugando sin cooler.",
                                    whatItAffects = "Por defecto mantiene 100 % resolución nativa 1.5K.",
                                    howToRevert = "Selecciona 'Nativo' aquí mismo."
                                )
                            )
                        })
                    }
                    Spacer(Modifier.height(4.dp))
                    ObsidianSegmentedBar(
                        options = listOf(
                            SegmentOption("native", "Nativo", Icons.Rounded.Hd, ObsidianColors.EmeraldCool),
                            SegmentOption("0.85", "1080p·60", Icons.Rounded.AcUnit, ObsidianColors.CyanNeon),
                            SegmentOption("0.80", "0.80·90", Icons.Rounded.Speed, ObsidianColors.VioletCyber)
                        ),
                        selected = currentProfileKey,
                        enabled = connected && !state.isBusy,
                        compact = true,
                        onSelect = { sel ->
                            when (sel) {
                                "0.85" -> onSetCmdGame(game, "0.85", 60)
                                "0.80" -> onSetCmdGame(game, "0.80", 90)
                                else -> onSetCmdGame(game, "disable", 120)
                            }
                        }
                    )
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
