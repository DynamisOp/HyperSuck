package com.megabyte11.hypersuck.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
    var showMyths by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                icon = Icons.Rounded.Storage,
                title = "Disco y Mantenimiento",
                subtitle = "Salud ${tel.storageType}, limpieza ART y compilación rápida",
                accent = ObsidianColors.AmberWarn
            )
        }

        // ==================== SYMMETRICAL 2x2 DISK & SYSTEM HEALTH TILES ====================
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CompactHealthTile(
                    title = "Latencia UFS",
                    value = if (tel.ufsLatencyMs >= 0) "${tel.ufsLatencyMs} ms" else "-- ms",
                    badge = if (tel.ufsLatencyMs in 0..3) "Óptimo" else "Revisar",
                    icon = Icons.Rounded.Speed,
                    accent = ObsidianColors.EmeraldCool,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onShowInfo(
                            InfoDialogContent(
                                title = "Latencia ${tel.storageType}",
                                whatItDoes = "Mide la velocidad real de escritura del chip flash. 1–2 ms es el nivel óptimo.",
                                whatItAffects = "Si sube de 4 ms, ejecuta la limpieza ${tel.storageType} + TRIM de abajo.",
                                howToRevert = "Solo lectura informativa."
                            )
                        )
                    }
                )
                CompactHealthTile(
                    title = "Espacio Libre",
                    value = if (tel.dataFreePercent >= 0) "${tel.dataFreePercent}%" else "--%",
                    badge = if (tel.batteryHealthPercent > 0) "Bat ${tel.batteryHealthPercent}%" else "Almacenamiento",
                    icon = Icons.Rounded.DiscFull,
                    accent = ObsidianColors.CyanNeon,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onShowInfo(
                            InfoDialogContent(
                                title = "Espacio y Batería",
                                whatItDoes = "Espacio libre en /data y salud de batería reportada (${if (tel.batteryHealthPercent > 0) "${tel.batteryHealthPercent}%" else "N/A"}).",
                                whatItAffects = "Mantener >20% libre mantiene el almacenamiento ${tel.storageType} al máximo rendimiento.",
                                howToRevert = "Solo lectura."
                            )
                        )
                    }
                )
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CompactHealthTile(
                    title = "RAM Virtual",
                    value = if (tel.isMemoryExtensionOn) "Activa" else "Apagada",
                    badge = if (tel.isMemoryExtensionOn) "Toca para apagar" else "Óptimo ✓",
                    icon = Icons.Rounded.Memory,
                    accent = if (tel.isMemoryExtensionOn) ObsidianColors.CoralDanger else ObsidianColors.EmeraldCool,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        if (tel.isMemoryExtensionOn && connected && !state.isBusy) {
                            onDisableMemExt()
                        } else {
                            onShowInfo(
                                InfoDialogContent(
                                    title = "Extensión de Memoria (RAM Virtual ${tel.storageType})",
                                    whatItDoes = "Evita escribir swap en el chip ${tel.storageType}. Con ${if (tel.memTotalMb > 0) "${(tel.memTotalMb + 512) / 1024} GB" else "la RAM física"} + ZRAM no suele necesitarse swap en disco.",
                                    whatItAffects = "Menor desgaste del almacenamiento y menos micro-tirones.",
                                    howToRevert = "Ajustes > Ajustes adicionales > Extensión de memoria."
                                )
                            )
                        }
                    }
                )
                CompactHealthTile(
                    title = "Usuario 999",
                    value = if (tel.hasGhostUser999) "Detectado" else "Limpio",
                    badge = if (tel.hasGhostUser999) "Toca para quitar" else "Sin residuos ✓",
                    icon = Icons.Rounded.PersonOff,
                    accent = if (tel.hasGhostUser999) ObsidianColors.AmberWarn else ObsidianColors.EmeraldCool,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        if (tel.hasGhostUser999 && connected && !state.isBusy) {
                            onRemoveGhost999()
                        } else {
                            onShowInfo(
                                InfoDialogContent(
                                    title = "Usuario Fantasma 999 (Apps Duales)",
                                    whatItDoes = "Detecta residuos del perfil oculto 999 que HyperOS deja tras borrar aplicaciones duales.",
                                    whatItAffects = "Quítalo solo si no usas ninguna app dual activa.",
                                    howToRevert = "Se recrea automáticamente si vuelves a activar Apps Duales."
                                )
                            )
                        }
                    }
                )
            }
        }

        // ==================== CLEAN PRIMARY CTA: UFS TRIM + ART CLEANUP ====================
        item {
            ObsidianGlassCard(accentBorder = ObsidianColors.EmeraldCool.copy(alpha = 0.48f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LeadingIconBadge(icon = Icons.Rounded.CleaningServices, accent = ObsidianColors.EmeraldCool, size = 40.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Limpieza ${tel.storageType} + ART", style = MaterialTheme.typography.titleMedium, fontSize = 15.5.sp)
                        Text(
                            "Borra binarios viejos y ejecuta TRIM flash",
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    InfoIconButton(onClick = {
                        onShowInfo(
                            InfoDialogContent(
                                title = "Limpieza ${tel.storageType} + ART Post-OTA",
                                whatItDoes = "Ejecuta 'pm art cleanup' (borra restos .odex/.vdex huérfanos de actualizaciones) y 'sm idle-maint run' (TRIM real del chip ${tel.storageType}).",
                                whatItAffects = "Cero pérdida de datos personales. Mantiene la latencia flash óptima.",
                                howToRevert = "Mantenimiento nativo de Android (no requiere reversión)."
                            )
                        )
                    })
                }
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = onRunFstrimArt,
                    enabled = connected && !state.isBusy,
                    modifier = Modifier.tactilePressScale(enabled = connected && !state.isBusy).fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = ObsidianColors.CobaltElectric),
                    shape = RoundedCornerShape(11.dp)
                ) {
                    Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Ejecutar Limpieza Ahora", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }

        // ==================== SELECTIVE AOT COMPILER ====================
        item {
            ObsidianGlassCard(accentBorder = ObsidianColors.CyanNeon.copy(alpha = 0.42f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LeadingIconBadge(icon = Icons.Rounded.Bolt, accent = ObsidianColors.CyanNeon, size = 40.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Acelerador de Apps (ART)", style = MaterialTheme.typography.titleMedium, fontSize = 15.5.sp)
                        Text(
                            "Pre-compila tus apps para que abran más rápido",
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    InfoIconButton(onClick = {
                        onShowInfo(
                            InfoDialogContent(
                                title = "Compilador ART (arm64)",
                                whatItDoes = "Compila el código de una app a instrucciones nativas:\n• Profile: equilibrado y ligero.\n• Speed: máxima velocidad de arranque.",
                                whatItAffects = "Menor uso de CPU al abrir apps pesadas. Ocupa unos pocos MB extra.",
                                howToRevert = "Android lo gestiona automáticamente cada noche."
                            )
                        )
                    })
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onLoadCompiledApps,
                    enabled = connected && !state.isBusy,
                    modifier = Modifier.tactilePressScale(enabled = connected && !state.isBusy).fillMaxWidth(),
                    border = BorderStroke(1.dp, ObsidianColors.CyanNeon.copy(alpha = 0.55f)),
                    shape = RoundedCornerShape(11.dp)
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(16.dp), tint = ObsidianColors.CyanNeon)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        if (state.compiledApps.isEmpty()) "Analizar mis apps" else "Actualizar lista (${state.compiledApps.size})",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ObsidianColors.CyanNeon
                    )
                }
            }
        }

        if (state.isBusy && state.compiledApps.isEmpty()) {
            item { ShimmerSkeletonCard() }
        } else {
            items(state.compiledApps, key = { it.packageName }) { app ->
                val isFast = app.status.startsWith("speed")
                ObsidianGlassCard(
                    modifier = Modifier.animateItem(),
                    accentBorder = if (isFast) ObsidianColors.EmeraldCool.copy(alpha = 0.4f) else ObsidianColors.BorderSubtle.copy(alpha = 0.55f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RealAppIcon(
                            packageName = app.packageName,
                            fallbackIcon = Icons.Rounded.Apps,
                            accent = if (isFast) ObsidianColors.EmeraldCool else ObsidianColors.AmberWarn,
                            size = 42.dp
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = app.label,
                                style = MaterialTheme.typography.titleMedium,
                                fontSize = 15.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(3.dp))
                            StatusPill(
                                label = if (isFast) "Optimizada (${app.status})" else "Pendiente (${app.status})",
                                accent = if (isFast) ObsidianColors.EmeraldCool else ObsidianColors.AmberWarn,
                                icon = if (isFast) Icons.Rounded.CheckCircle else Icons.Rounded.Schedule
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onCompileApp(app.packageName, app.label, "speed-profile") },
                            enabled = connected && !state.isBusy,
                            modifier = Modifier.tactilePressScale(enabled = connected && !state.isBusy).weight(1f),
                            border = BorderStroke(1.dp, ObsidianColors.CyanNeon.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Profile", fontSize = 12.sp, color = ObsidianColors.CyanNeon, fontWeight = FontWeight.SemiBold)
                        }
                        Button(
                            onClick = { onCompileApp(app.packageName, app.label, "speed") },
                            enabled = connected && !state.isBusy,
                            modifier = Modifier.tactilePressScale(enabled = connected && !state.isBusy).weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = ObsidianColors.CobaltElectric),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Speed", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // ==================== PROGRESSIVE DISCLOSURE: ZERO MYTHS ACCORDION ====================
        item {
            val mythsChevronRot by animateFloatAsState(
                targetValue = if (showMyths) 180f else 0f,
                animationSpec = HyperMotion.RevealSpring,
                label = "mythsChevron"
            )
            ObsidianGlassCard(
                modifier = Modifier.animateContentSize(),
                accentBorder = ObsidianColors.CoralDanger.copy(alpha = 0.42f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showMyths = !showMyths },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LeadingIconBadge(icon = Icons.Rounded.VerifiedUser, accent = ObsidianColors.CoralDanger, size = 38.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Política Cero Mitos", style = MaterialTheme.typography.titleMedium, fontSize = 15.5.sp)
                        Text(
                            "${MythsCatalog.myths.size} trucos falsos descartados · Toca para leer",
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = ObsidianColors.CoralDanger,
                        modifier = Modifier.graphicsLayer { rotationZ = mythsChevronRot }
                    )
                }

                AnimatedVisibility(
                    visible = showMyths,
                    enter = expandVertically(spring(dampingRatio = 0.85f, stiffness = 380f)) + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(
                        modifier = Modifier.padding(top = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MythsCatalog.myths.forEach { myth ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ObsidianColors.BgDeep.copy(alpha = 0.72f))
                                    .border(1.dp, ObsidianColors.CoralDanger.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                                    .padding(10.dp)
                            ) {
                                StatusPill(myth.verdict, ObsidianColors.CoralDanger, Icons.Rounded.Block)
                                Spacer(Modifier.height(5.dp))
                                Text(myth.claim, style = MaterialTheme.typography.titleMedium, fontSize = 14.sp)
                                Spacer(Modifier.height(2.dp))
                                Text(myth.explanation, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactHealthTile(
    title: String,
    value: String,
    badge: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .tactilePressScale()
            .clip(RoundedCornerShape(16.dp))
            .background(ObsidianColors.SurfaceGlass)
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(13.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LeadingIconBadge(icon = icon, accent = accent, size = 34.dp)
            Icon(
                Icons.Rounded.Info,
                contentDescription = null,
                tint = ObsidianColors.TextMuted.copy(alpha = 0.6f),
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(Modifier.height(10.dp))
        AnimatedMetricValue(
            text = value,
            style = androidx.compose.ui.text.TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold),
            color = ObsidianColors.TextPrimary
        )
        Text(title, fontSize = 12.sp, color = ObsidianColors.TextSecondary, maxLines = 1)
        Spacer(Modifier.height(4.dp))
        Text(badge, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = accent, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
