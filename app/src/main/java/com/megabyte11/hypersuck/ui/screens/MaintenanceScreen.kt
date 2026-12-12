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
import com.megabyte11.hypersuck.domain.catalog.MythsCatalog
import com.megabyte11.hypersuck.domain.model.InfoDialogContent
import com.megabyte11.hypersuck.ui.components.*
import com.megabyte11.hypersuck.ui.theme.ObsidianColors
import com.megabyte11.hypersuck.ui.viewmodel.MainUiState

@Composable
fun MaintenanceScreen(
    state: MainUiState,
    onRunFstrimArt: () -> Unit,
    onDisableMemExt: () -> Unit,
    onRemoveGhost999: () -> Unit,
    onLoadCompiledApps: () -> Unit,
    onCompileApp: (String, String, String) -> Unit,
    onShowInfo: (InfoDialogContent) -> Unit
) {
    val connected = state.shizukuStatus == ShizukuStatus.CONNECTED
    val tel = state.telemetry

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                icon = Icons.Rounded.Memory,
                title = "UFS 4.0, ART y Mantenimiento",
                subtitle = "Cada herramienta incluye botón (i) explicando su efecto",
                accent = ObsidianColors.AmberWarn
            )
        }

        // ==================== UFS 4.0 + PM ART CLEANUP ====================
        item {
            ObsidianGlassCard(accentBorder = ObsidianColors.EmeraldCool.copy(alpha = 0.55f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Limpieza UFS 4.0 + ART Post-OTA", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Latencia actual: ${if (tel.ufsLatencyMs >= 0) "${tel.ufsLatencyMs} ms" else "--"} · Espacio libre: ${if (tel.dataFreePercent >= 0) "${tel.dataFreePercent}%" else "--"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = ObsidianColors.EmeraldCool
                        )
                    }
                    InfoIconButton(onClick = {
                        onShowInfo(
                            InfoDialogContent(
                                title = "fstrim (UFS 4.0) + pm art cleanup",
                                whatItDoes = "1) pm art cleanup borra binarios .odex/.vdex/.art huérfanos de actualizaciones viejas (tras una OTA libera cientos de MB). 2) sm idle-maint run ejecuta TRIM en tu chip UFS 4.0 para mantener la latencia en ~1 ms.",
                                whatItAffects = "Cero pérdida de datos personales ni cachés de tus apps. Acelera escrituras y prolonga la vida del almacenamiento flash.",
                                howToRevert = "Mantenimiento nativo de Android (no requiere reversión)."
                            )
                        )
                    })
                }
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = onRunFstrimArt,
                    enabled = connected && !state.isBusy,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = ObsidianColors.CobaltElectric),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Rounded.CleaningServices, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Ejecutar pm art cleanup + fstrim", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        // ==================== SYSTEM HEALTH CHECKS ====================
        item {
            ObsidianGlassCard(accentBorder = ObsidianColors.AmberWarn.copy(alpha = 0.5f)) {
                Text("Chequeo de Salud del Sistema", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(10.dp))

                // Memory Extension
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Extensión de Memoria (RAM Virtual UFS)", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            if (tel.isMemoryExtensionOn) "ACTIVADA (recomendado apagarla)" else "Desactivada · Óptimo (12 GB LPDDR5X + ZRAM)",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (tel.isMemoryExtensionOn) ObsidianColors.CoralDanger else ObsidianColors.EmeraldCool
                        )
                    }
                    InfoIconButton(onClick = {
                        onShowInfo(
                            InfoDialogContent(
                                title = "Extensión de Memoria (isExternalRamOn)",
                                whatItDoes = "Apaga el swap en disco UFS. Con 12 GB físicos + 12 GB ZRAM en RAM pura, el swap en disco solo mete latencia y desgasta el almacenamiento.",
                                whatItAffects = "Menos micro-tirones al cambiar apps pesadas y menor desgaste flash.",
                                howToRevert = "Ajustes > Ajustes adicionales > Extensión de memoria."
                            )
                        )
                    })
                    if (tel.isMemoryExtensionOn) {
                        OutlinedButton(onClick = onDisableMemExt, enabled = connected && !state.isBusy) {
                            Text("Apagar", fontSize = 11.sp)
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = ObsidianColors.BorderSubtle.copy(alpha = 0.35f))
                Spacer(Modifier.height(10.dp))

                // Ghost User 999
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Usuario Fantasma 999 (Apps Duales)", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            if (tel.hasGhostUser999) "Detectado usuario 999 residual" else "Limpio (sin usuario 999 fantasma)",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (tel.hasGhostUser999) ObsidianColors.AmberWarn else ObsidianColors.EmeraldCool
                        )
                    }
                    InfoIconButton(onClick = {
                        onShowInfo(
                            InfoDialogContent(
                                title = "Usuario 999 (XSpace / Aplicaciones Duales)",
                                whatItDoes = "Si alguna vez activaste Apps Duales y luego las borraste, HyperOS suele dejar vivo un usuario secundario 999 duplicando procesos.",
                                whatItAffects = "Quítalo SOLO si NO usas ninguna aplicación dual activa.",
                                howToRevert = "Se recrea automáticamente si vuelves a activar Aplicaciones Duales."
                            )
                        )
                    })
                    if (tel.hasGhostUser999) {
                        OutlinedButton(onClick = onRemoveGhost999, enabled = connected && !state.isBusy) {
                            Text("Eliminar", fontSize = 11.sp)
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = ObsidianColors.BorderSubtle.copy(alpha = 0.35f))
                Spacer(Modifier.height(10.dp))

                Text(
                    "Salud de Batería reportada: ${if (tel.batteryHealthPercent > 0) "${tel.batteryHealthPercent}%" else "N/A"} · Auto-Sync global: ${if (tel.autoSyncEnabled) "ON" else "OFF (óptimo)"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = ObsidianColors.TextSecondary
                )
            }
        }

        // ==================== SELECTIVE AOT COMPILER ====================
        item {
            ObsidianGlassCard(accentBorder = ObsidianColors.CyanNeon.copy(alpha = 0.45f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Compilador ART Selectivo (arm64)", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Compila apps pesadas que estén en 'verify' a código nativo 'speed-profile' o 'speed'.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    InfoIconButton(onClick = {
                        onShowInfo(
                            InfoDialogContent(
                                title = "Compilación AOT de Android Runtime (ART)",
                                whatItDoes = "Pre-compila el código DEX de una app a instrucciones nativas ARM64 (speed-profile = equilibrado y ligero; speed = compilación total para apps/juegos que abres todos los días).",
                                whatItAffects = "Apertura más rápida y menos uso de CPU JIT al abrir la app. Ocupa unos pocos MB extra de disco (los juegos NDK nativos siempre mostrarán 'verify', es normal).",
                                howToRevert = "Android lo gestiona automáticamente en su tarea nocturna bg-dexopt."
                            )
                        )
                    })
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onLoadCompiledApps,
                    enabled = connected && !state.isBusy,
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, ObsidianColors.CyanNeon.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        if (state.compiledApps.isEmpty()) "Auditar estado ART de mis apps" else "Refrescar lista ART (${state.compiledApps.size})",
                        fontSize = 12.sp,
                        color = ObsidianColors.CyanNeon
                    )
                }
            }
        }

        items(state.compiledApps, key = { it.packageName }) { app ->
            ObsidianGlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(app.label, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Estado arm64: ${app.status}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (app.status.startsWith("speed")) ObsidianColors.EmeraldCool else ObsidianColors.AmberWarn
                        )
                    }
                    OutlinedButton(
                        onClick = { onCompileApp(app.packageName, app.label, "speed-profile") },
                        enabled = connected && !state.isBusy,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) { Text("Profile", fontSize = 11.sp) }
                    Spacer(Modifier.width(6.dp))
                    Button(
                        onClick = { onCompileApp(app.packageName, app.label, "speed") },
                        enabled = connected && !state.isBusy,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ObsidianColors.CobaltElectric),
                        shape = RoundedCornerShape(8.dp)
                    ) { Text("Speed", fontSize = 11.sp) }
                }
            }
        }

        // ==================== ZERO MYTHS SECTION ====================
        item {
            SectionHeader(
                icon = Icons.Rounded.VerifiedUser,
                title = "Política Cero Mitos",
                subtitle = "Por qué HyperSuck NO incluye trucos virales falsos o peligrosos",
                accent = ObsidianColors.CoralDanger
            )
        }

        items(MythsCatalog.myths, key = { it.claim }) { myth ->
            ObsidianGlassCard(accentBorder = ObsidianColors.CoralDanger.copy(alpha = 0.35f)) {
                Text(myth.verdict, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = ObsidianColors.CoralDanger)
                Spacer(Modifier.height(2.dp))
                Text(myth.claim, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(myth.explanation, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
