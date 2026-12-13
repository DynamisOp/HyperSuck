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
    onCompileGameSpeed: (GameEntry) -> Unit,
    onToggleFixedPerf: (Boolean) -> Unit,
    onShowInfo: (InfoDialogContent) -> Unit
) {
    val connected = state.shizukuStatus == ShizukuStatus.CONNECTED
    val joy = state.joyoseInfo
    val gpuLabel = state.telemetry.gpuName.ifBlank { "GPU del sistema" }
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
                subtitle = "$gpuLabel · $socLabel · Inyección única (sin Game Launcher)",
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
                                title = "Motor Joyose + $socLabel",
                                whatItDoes = "Verifica en tiempo real tus servicios gráficos:\n• Joyose ${joy.installedVersion} (Cloud ${joy.cloudVersion}, techo ${joy.thermalThresholdRaw})\n• Driver GPU: ${joy.gfxDriverPackage.ifBlank { "No declarado (ro.gfx.driver.0)" }}\n• FPSGO: estabiliza los FPS\n• MAGT ${joy.magtVersion} & TurboSched v2: reparto inteligente de núcleos\n• Lista HighFPS: ${joy.highFpsGamesCount} juegos.",
                                whatItAffects = "Solo auditoría visual en vivo; no altera protecciones térmicas ni actúa como Game Launcher.",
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
                        label = "Driver GPU",
                        value = if (joy.mtkGameDriverInstalled) "Listo" else "Stock",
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
                        Text("Driver Gráfico + Lista Juegos + TurboSched", style = MaterialTheme.typography.titleMedium, fontSize = 15.sp)
                        Text(
                            "Activa driver GPU, protección en RAM y núcleos rápidos",
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    InfoIconButton(onClick = {
                        onShowInfo(
                            InfoDialogContent(
                                title = "Inyección Única Gaming (Cero Game Launcher)",
                                whatItDoes = "Sincroniza 3 listas nativas en 1 toque:\n• Driver Gráfico (global.updatable_driver_production_opt_in_apps → ${joy.gfxDriverPackage.ifBlank { "ro.gfx.driver.0" }}): usa el driver GPU dedicado de tu procesador.\n• Protección en RAM (system.perf_proc_game_List): marca tus juegos para que HyperOS no los cierre en segundo plano.\n• Núcleos rápidos (system.turbo_sched_core_app_list): quita bloatware (AliExpress, Shein, WPS) y asigna núcleos rápidos de TurboSched v2 a tus juegos.",
                                whatItAffects = "Se configura una sola vez y queda guardado en el sistema: HyperSuck NO intercepta el lanzamiento de juegos ni corre en segundo plano.",
                                howToRevert = "Apaga el interruptor 'Driver Gráfico' en cualquier juego."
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
                    Text("Activar en Todos (${state.gamesList.size})", fontWeight = FontWeight.Bold, fontSize = 13.sp)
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
                    Text("Menú Oculto de Energía (HyperOS)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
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
                            Text("Modo Rendimiento Fijo", style = MaterialTheme.typography.titleMedium, fontSize = 15.sp)
                            Spacer(Modifier.width(6.dp))
                            StatusPill("Opcional", ObsidianColors.CoralDanger, Icons.Rounded.WarningAmber)
                        }
                        Text(
                            "Fija relojes altos vía cmd power (se quita al reiniciar)",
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
                        text = "SOLO CON COOLER O BENCHMARK: sube calor y consumo sin saltar el techo térmico de 44 °C.",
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
                    game.downscaleInfo.contains("0.85") -> "0.85"
                    game.downscaleInfo.contains("0.80") || game.downscaleInfo.contains("0.8") -> "0.80"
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
                            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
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
                                    StatusPill(
                                        label = "TurboSched",
                                        accent = ObsidianColors.VioletCyber,
                                        icon = Icons.Rounded.DeveloperBoard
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
                        Text("Driver Gráfico (Opt-In)", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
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
                                    title = "Resolución, FPS y Compilación AOT Speed",
                                    whatItDoes = "• cmd game set --mode 4: ajusta resolución de renderizado y tope de FPS nativos (60 / 90 / 120) para bajar 4–5 °C jugando sin cooler.\n• Compilar Speed (cmd package compile -m speed): pre-compila el código del juego a binario nativo ARM64 para reducir micro-tirones al cargar mapas o texturas.",
                                    whatItAffects = "Por defecto mantiene 100 % resolución nativa y AOT Speed ocupa unos MB extra sin tocar tu partida.",
                                    howToRevert = "Selecciona 'Nativo' aquí mismo para restaurar la resolución."
                                )
                            )
                        })
                    }
                    Spacer(Modifier.height(4.dp))
                    ObsidianSegmentedBar(
                        options = listOf(
                            SegmentOption("native", "Nativo", Icons.Rounded.Hd, ObsidianColors.EmeraldCool),
                            SegmentOption("native90", "Nativo·90", Icons.Rounded.Speed, ObsidianColors.CyanNeon),
                            SegmentOption("native60", "Nativo·60", Icons.Rounded.BatterySaver, ObsidianColors.AmberWarn)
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
                    ObsidianSegmentedBar(
                        options = listOf(
                            SegmentOption("0.85", "1080p·60", Icons.Rounded.AcUnit, ObsidianColors.CobaltElectric),
                            SegmentOption("0.80", "0.80·90", Icons.Rounded.Bolt, ObsidianColors.VioletCyber)
                        ),
                        selected = currentProfileKey,
                        enabled = connected && !state.isBusy,
                        compact = true,
                        onSelect = { sel ->
                            when (sel) {
                                "0.85" -> onSetCmdGame(game, "0.85", 60)
                                "0.80" -> onSetCmdGame(game, "0.80", 90)
                            }
                        }
                    )
                    Spacer(Modifier.height(8.dp))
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
                            text = if (game.aotStatus == "speed") "Re-compilar Speed (ART ya en speed)" else "Compilar Speed (ART · menos tirones)",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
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
