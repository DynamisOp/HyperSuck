package com.megabyte11.hypersuck.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.text.font.FontWeight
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
                title = "Gaming Lab · MediaTek & Joyose",
                subtitle = "Cada ajuste incluye botón (i) con explicación completa",
                accent = ObsidianColors.VioletCyber,
                trailing = {
                    IconButton(onClick = onLoad, enabled = connected && !state.isBusy) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Recargar", tint = ObsidianColors.VioletCyber)
                    }
                }
            )
        }

        // ==================== LIVE JOYOSE & MEDIATEK STACK INSPECTOR ====================
        item {
            ObsidianGlassCard(accentBorder = ObsidianColors.VioletCyber.copy(alpha = 0.6f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Inspector en Vivo · Joyose + Dimensity", style = MaterialTheme.typography.titleMedium, color = ObsidianColors.VioletCyber)
                    InfoIconButton(onClick = {
                        onShowInfo(
                            InfoDialogContent(
                                title = "Cómo trabajan Joyose + MediaTek en tu equipo",
                                whatItDoes = "Lee en vivo dumpsys activity service com.xiaomi.joyose y los demonios del kernel de MediaTek: FPSGO (estabiliza frame pacing), MAGT 3.0 (eficiencia adaptativa), TurboSched v2 (reparto de núcleos Cortex-A725) y el techo térmico de Joyose.",
                                whatItAffects = "Solo auditoría informativa. Te permite comprobar que tu stack de gaming está vivo y sin conflictos.",
                                howToRevert = "No modifica nada."
                            )
                        )
                    })
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "Joyose ${joy.installedVersion} · Cloud ${joy.cloudVersion} · Techo ${joy.thermalThresholdRaw}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ObsidianColors.TextPrimary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "FPSGO: ${if (joy.fpsgoRunning) "ACTIVO" else "OFF"} · MAGT: ${joy.magtVersion} · TurboSched v2: ${if (joy.turboSchedV2) "ON" else "OFF"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = ObsidianColors.CyanNeon
                )
                Text(
                    "mt6989.gamedriver: ${if (joy.mtkGameDriverInstalled) "Instalado" else "No"} · ANGLE: ${if (joy.angleInstalled) "Instalado" else "No"} · Lista HighFPS: ${joy.highFpsGamesCount} juegos",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        // ==================== MASTER ACTION: MEDIATEK GAME DRIVER ====================
        item {
            ObsidianGlassCard(accentBorder = ObsidianColors.CyanNeon.copy(alpha = 0.5f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("MediaTek Game Driver (Mali-G720)", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Inyecta com.mediatek.mt6989.gamedriver en todos tus juegos y emuladores.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    InfoIconButton(onClick = {
                        onShowInfo(
                            InfoDialogContent(
                                title = "MediaTek Updatable Game Driver (mt6989)",
                                whatItDoes = "Agrega tus juegos/emuladores a global.updatable_driver_production_opt_in_apps para cargar las librerías Vulkan/OpenGL ES optimizadas de MediaTek en vez de la ruta genérica.",
                                whatItAffects = "NO choca con Game Turbo ni con WildBoost. Reduce micro-tirones al compilar shaders en juegos y emuladores que Xiaomi no incluyó en su lista blanca.",
                                howToRevert = "Apaga el interruptor en cualquier juego o cámbialo en Opciones de desarrollador > Preferencias del controlador de gráficos."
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
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Rounded.RocketLaunch, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Activar Driver MediaTek en Todos (${state.gamesList.size})", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        // ==================== PER-GAME CONTROLS ====================
        items(state.gamesList, key = { it.packageName }) { game ->
            ObsidianGlassCard(accentBorder = ObsidianColors.BorderSubtle) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(game.label, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Modo: ${game.gameMode} · Resolución: ${game.downscaleInfo}",
                            style = MaterialTheme.typography.bodySmall,
                            color = ObsidianColors.CyanNeon
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))

                // Switch 1: MediaTek Driver
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Driver MediaTek (mt6989)", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    ObsidianGlowSwitch(
                        checked = game.mtkDriverEnabled,
                        enabled = connected && !state.isBusy,
                        activeColor = ObsidianColors.VioletCyber,
                        onCheckedChange = { onToggleMtk(game, it) }
                    )
                }

                Spacer(Modifier.height(8.dp))

                // Switch 2: Google ANGLE with dedicated (i) button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Google ANGLE (OpenGL → Vulkan)", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    InfoIconButton(onClick = {
                        onShowInfo(
                            InfoDialogContent(
                                title = "Google ANGLE (OpenGL ES sobre Vulkan)",
                                whatItDoes = "Traduce llamadas gráficas OpenGL ES antiguas a Vulkan nativo en tu Mali-G720 MC7.",
                                whatItAffects = "Útil SOLO en juegos o emuladores viejos hechos en OpenGL ES que sufren tirones. Déjalo APAGADO en juegos modernos que ya usan Vulkan.",
                                howToRevert = "Apaga este interruptor para volver inmediatamente al driver nativo."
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

                Spacer(Modifier.height(8.dp))
                HorizontalDivider(color = ObsidianColors.BorderSubtle.copy(alpha = 0.35f))
                Spacer(Modifier.height(8.dp))

                // Optional cmd game profile (default stays 100% Native!)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Perfil cmd game (Opcional)", style = MaterialTheme.typography.bodySmall, color = ObsidianColors.TextSecondary)
                    InfoIconButton(onClick = {
                        onShowInfo(
                            InfoDialogContent(
                                title = "Escalado y Techo de FPS Nativo (cmd game)",
                                whatItDoes = "Usa el GameManager oficial de Android 17 para bajar opcionalmente la resolución interna (ej. 0.85 ≈ 1080p) y fijar FPS.",
                                whatItAffects = "Si prefieres resolución nativa 1.5K al 100 %, déjalo en 'Nativo'. Usar 0.85 + 60 FPS baja ~4–5 °C jugando sin cooler.",
                                howToRevert = "Pulsa 'Nativo 100 %' en cualquier momento."
                            )
                        )
                    })
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = { onSetCmdGame(game, "disable", 120) },
                        enabled = connected && !state.isBusy,
                        border = BorderStroke(1.dp, ObsidianColors.EmeraldCool.copy(alpha = 0.6f)),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) { Text("Nativo 100 %", fontSize = 11.sp, color = ObsidianColors.EmeraldCool) }

                    OutlinedButton(
                        onClick = { onSetCmdGame(game, "0.85", 60) },
                        enabled = connected && !state.isBusy,
                        border = BorderStroke(1.dp, ObsidianColors.CyanNeon.copy(alpha = 0.5f)),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) { Text("1080p · 60 FPS", fontSize = 11.sp, color = ObsidianColors.CyanNeon) }

                    OutlinedButton(
                        onClick = { onSetCmdGame(game, "0.80", 90) },
                        enabled = connected && !state.isBusy,
                        border = BorderStroke(1.dp, ObsidianColors.VioletCyber.copy(alpha = 0.5f)),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) { Text("0.80 · 90 FPS", fontSize = 11.sp, color = ObsidianColors.VioletCyber) }
                }
            }
        }
    }
}
