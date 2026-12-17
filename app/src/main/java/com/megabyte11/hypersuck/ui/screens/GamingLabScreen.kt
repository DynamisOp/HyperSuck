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
                        value = if (joy.mtkGameDriverInstalled) "UGD Activo" else "Nativo /vendor",
                        icon = Icons.Rounded.GraphicEq,
                        accent = if (joy.mtkGameDriverInstalled) ObsidianColors.VioletCyber else ObsidianColors.EmeraldCool,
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
                val batTemp = state.telemetry.batteryTempC
                val marginPct = state.telemetry.thermalMarginPercent
                if (batTemp > 0f) {
                    val tempText = String.format(java.util.Locale.US, "%.1f", batTemp)
                    val (alertAccent, alertIcon, alertMsg) = when {
                        batTemp >= 42.0f || marginPct in 0..19 -> Triple(
                            ObsidianColors.CoralDanger,
                            Icons.Rounded.WarningAmber,
                            "Pre-corte Joyose ($tempText °C / 44 °C): usa Frío 45·0.85 + 90 Hz"
                        )
                        batTemp >= 39.0f || marginPct in 20..35 -> Triple(
                            ObsidianColors.AmberWarn,
                            Icons.Rounded.Thermostat,
                            "Aviso preventivo ($tempText °C): recomendado Eco 45·0.90 + 90 Hz"
                        )
                        else -> Triple(
                            ObsidianColors.EmeraldCool,
                            Icons.Rounded.VerifiedUser,
                            "Térmica óptima ($tempText °C · margen lejos de 44 °C)"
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

        // ==================== EFICIENCIA EN GAMING (< 44 °C · 0% FONDO) ====================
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
                        Text("Eficiencia en Gaming (< 44 °C)", style = MaterialTheme.typography.titleMedium, fontSize = 15.sp)
                        Text(
                            "Refresco exacto + silencio de red · sigue activo sin Shizuku",
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    InfoIconButton(onClick = {
                        onShowInfo(
                            InfoDialogContent(
                                title = "Sesión Eficiente (< 44 °C · 0 % 2.º plano)",
                                whatItDoes = "• Refresco de panel real (secure.miui_refresh_rate): en este panel discreto sin VRR (30/60/90/120 Hz), 90 Hz entrega cadencia exacta 2:1 para juegos a 45 FPS (22.2 ms fijos sin judder) y 60 Hz evita refrescar a 120 Hz innecesariamente.\n• Silencio de Red en Fondo (cmd netpolicy): activa el Ahorro de Datos nativo durante la sesión respetando el juego activo, GMS y WhatsApp/Telegram en lista blanca.",
                                whatItAffects = "HyperSuck NO corre en segundo plano: todo queda aplicado en Android y persiste aunque desactives Shizuku. Respaldado en tu Backup JSON.",
                                howToRevert = "Toca 'Adaptativo' y apaga 'Silencio de Red en Fondo' al terminar."
                            )
                        )
                    })
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Sincronización de pantalla para la sesión",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ObsidianColors.TextSecondary
                )
                Spacer(Modifier.height(5.dp))
                ObsidianSegmentedBar(
                    options = listOf(
                        SegmentOption("90hz", "90 Hz · 45 FPS", Icons.Rounded.Speed, ObsidianColors.CyanNeon),
                        SegmentOption("60hz", "60 Hz · 60 FPS", Icons.Rounded.BatterySaver, ObsidianColors.EmeraldCool),
                        SegmentOption("adaptive", "Adaptativo", Icons.Rounded.AutoAwesome, ObsidianColors.VioletCyber)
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
                        Text("Silencio de Red en Fondo", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "Ahorro de datos nativo sin tocar GMS ni mensajería",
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
                        Text("Protección RAM Juegos + Limpiar TurboSched", style = MaterialTheme.typography.titleMedium, fontSize = 15.sp)
                        Text(
                            "Protege tus juegos en RAM y limpia bloatware de TurboSched",
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    InfoIconButton(onClick = {
                        onShowInfo(
                            InfoDialogContent(
                                title = "Protección RAM Juegos (Cero Game Launcher)",
                                whatItDoes = "• Protección en RAM (system.perf_proc_game_List): registra tus juegos para que HyperOS no los mate en segundo plano.\n• Limpieza TurboSched v2 (system.turbo_sched_core_app_list): purga bloatware comercial (AliExpress, Shein, WPS) dejando TurboSched v2 libre para apps UI sin chocar con FPSGO/MAGT v3.\n• Driver GPU: ${if (joy.mtkGameDriverInstalled) "activa el paquete UGD detectado" else "tu ROM usa driver Mali nativo en /vendor (SUPPORT_UGD=false)"}.",
                                whatItAffects = "Se configura una sola vez y queda guardado en el sistema: HyperSuck NO intercepta el lanzamiento de juegos ni corre en segundo plano.",
                                howToRevert = "Apaga el interruptor en cualquier juego."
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
                    game.downscaleInfo.contains("Eco 45") -> "eco45"
                    game.downscaleInfo.contains("Frío 45") -> "cold45"
                    game.downscaleInfo.contains("Equil. 60") -> "bal60"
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
                        Text("Protección RAM + Opt-In", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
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
                                    title = "Eficiencia Térmica, FPS y Compilación AOT",
                                    whatItDoes = "• Eco 45·0.90: 90 % resolución (~1100p, −19 % carga GPU) a 45 FPS estables (cadencia exacta 2:1 en 90 Hz sin tirones).\n• Frío 45·0.85: 85 % (~1080p, −27.8 % carga GPU) a 45 FPS para aguantar ports pesados bajo los 44 °C de Joyose.\n• Equil. 60·0.85: 85 % a 60 FPS (ideal con pantalla en 60 Hz).\n• Compilar Speed (cmd package compile -m speed): pre-compila código a ARM64 nativo.",
                                    whatItAffects = "Persiste en el sistema sin Shizuku ni Game Launcher. AOT Speed usa unos MB extra sin tocar tu partida.",
                                    howToRevert = "Toca 'Nativo' aquí mismo para restaurar 100 % resolución."
                                )
                            )
                        })
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Nativo (100 % res)",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = ObsidianColors.TextMuted
                    )
                    Spacer(Modifier.height(3.dp))
                    ObsidianSegmentedBar(
                        options = listOf(
                            SegmentOption("native", "Nativo", Icons.Rounded.Hd, ObsidianColors.EmeraldCool),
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
                        text = "Eficiencia térmica (< 44 °C)",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = ObsidianColors.TextMuted
                    )
                    Spacer(Modifier.height(3.dp))
                    ObsidianSegmentedBar(
                        options = listOf(
                            SegmentOption("eco45", "Eco 45·0.90", Icons.Rounded.Eco, ObsidianColors.EmeraldCool),
                            SegmentOption("cold45", "Frío 45·0.85", Icons.Rounded.AcUnit, ObsidianColors.CobaltElectric),
                            SegmentOption("bal60", "Equil. 60·0.85", Icons.Rounded.Bolt, ObsidianColors.VioletCyber)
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
                        "eco45" -> "90 % res (~1100p) · 45 FPS estables (cadencia 2:1 en 90 Hz)"
                        "cold45" -> "85 % res (~1080p) · 45 FPS · aguanta bajo 44 °C"
                        "bal60" -> "85 % res (~1080p) · 60 FPS · ideal con pantalla 60 Hz"
                        "native90" -> "100 % res · techo 90 FPS (sin reescalado)"
                        "native60" -> "100 % res · techo 60 FPS · menor consumo GPU"
                        else -> "100 % res · sin límites cmd game (FPSGO / MAGT v3 nativo)"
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
                                text = "ART optimizado en Speed",
                                fontSize = 11.5.sp,
                                color = ObsidianColors.TextSecondary,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "Re-compilar",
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
                                text = "Compilar Speed (ART · menos tirones)",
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
