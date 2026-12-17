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
    onCompileAllApps: (String) -> Unit,
    onShowInfo: (InfoDialogContent) -> Unit
) {
    val connected = state.shizukuStatus == ShizukuStatus.CONNECTED
    val tel = state.telemetry
    var showMyths by remember { mutableStateOf(false) }
    var showBulkDialog by remember { mutableStateOf(false) }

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
                if (state.compiledApps.isEmpty()) {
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
                            "Analizar mis apps",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ObsidianColors.CyanNeon
                        )
                    }
                } else {
                    val pendingAny = state.compiledApps.count { it.status != "speed" }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onLoadCompiledApps,
                            enabled = connected && !state.isBusy,
                            modifier = Modifier.tactilePressScale(enabled = connected && !state.isBusy).weight(1f),
                            border = BorderStroke(1.dp, ObsidianColors.CyanNeon.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(11.dp)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(15.dp), tint = ObsidianColors.CyanNeon)
                            Spacer(Modifier.width(5.dp))
                            Text(
                                "Actualizar (${state.compiledApps.size})",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ObsidianColors.CyanNeon,
                                maxLines = 1
                            )
                        }
                        Button(
                            onClick = { showBulkDialog = true },
                            enabled = connected && !state.isBusy,
                            modifier = Modifier.tactilePressScale(enabled = connected && !state.isBusy).weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = ObsidianColors.CobaltElectric),
                            shape = RoundedCornerShape(11.dp)
                        ) {
                            Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                if (pendingAny > 0) "Acelerar Todas ($pendingAny)" else "Acelerar Todas",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        if (state.isBusy && state.compiledApps.isEmpty()) {
            item { ShimmerSkeletonCard() }
        } else {
            items(state.compiledApps, key = { it.packageName }) { app ->
                val (statusLabel, statusAccent, statusIcon) = when (app.status) {
                    "speed" -> Triple("Optimizada (speed)", ObsidianColors.EmeraldCool, Icons.Rounded.CheckCircle)
                    "speed-profile" -> Triple("Optimizada (profile)", ObsidianColors.CyanNeon, Icons.Rounded.CheckCircle)
                    else -> Triple("Pendiente (${app.status})", ObsidianColors.AmberWarn, Icons.Rounded.Schedule)
                }
                ObsidianGlassCard(
                    modifier = Modifier.animateItem(),
                    accentBorder = when (app.status) {
                        "speed" -> ObsidianColors.EmeraldCool.copy(alpha = 0.42f)
                        "speed-profile" -> ObsidianColors.CyanNeon.copy(alpha = 0.36f)
                        else -> ObsidianColors.BorderSubtle.copy(alpha = 0.55f)
                    }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RealAppIcon(
                            packageName = app.packageName,
                            fallbackIcon = Icons.Rounded.Apps,
                            accent = statusAccent,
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
                                label = statusLabel,
                                accent = statusAccent,
                                icon = statusIcon
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    ObsidianSegmentedBar(
                        options = listOf(
                            SegmentOption("speed-profile", "Profile", Icons.Rounded.Tune, ObsidianColors.CyanNeon),
                            SegmentOption("speed", "Speed", Icons.Rounded.Bolt, ObsidianColors.EmeraldCool)
                        ),
                        selected = app.status,
                        enabled = connected && !state.isBusy,
                        compact = true,
                        onSelect = { mode -> onCompileApp(app.packageName, app.label, mode) }
                    )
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

    if (showBulkDialog) {
        val pendingProfile = state.compiledApps.count { it.status != "speed-profile" && it.status != "speed" }
        val pendingSpeed = state.compiledApps.count { it.status != "speed" }
        AlertDialog(
            onDismissRequest = { showBulkDialog = false },
            containerColor = ObsidianColors.BgElevated,
            titleContentColor = ObsidianColors.CyanNeon,
            textContentColor = ObsidianColors.TextPrimary,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    "Aceleración masiva ART",
                    style = MaterialTheme.typography.titleLarge,
                    fontSize = 18.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Elige el perfil de compilación para tus ${state.compiledApps.size} apps analizadas (omite las que ya lo tienen):",
                        style = MaterialTheme.typography.bodySmall,
                        color = ObsidianColors.TextSecondary
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(ObsidianColors.BgDeep.copy(alpha = 0.75f))
                            .border(1.dp, ObsidianColors.CyanNeon.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                            .clickable(enabled = pendingProfile > 0) {
                                showBulkDialog = false
                                onCompileAllApps("speed-profile")
                            }
                            .padding(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Tune, contentDescription = null, tint = ObsidianColors.CyanNeon, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "Profile · Equilibrado ($pendingProfile pendientes)",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = ObsidianColors.CyanNeon
                            )
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(
                            "Rápido y ligero. Compila rutas frecuentes sin gastar almacenamiento extra.",
                            fontSize = 11.5.sp,
                            color = ObsidianColors.TextSecondary
                        )
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(ObsidianColors.BgDeep.copy(alpha = 0.75f))
                            .border(1.dp, ObsidianColors.EmeraldCool.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                            .clickable(enabled = pendingSpeed > 0) {
                                showBulkDialog = false
                                onCompileAllApps("speed")
                            }
                            .padding(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Bolt, contentDescription = null, tint = ObsidianColors.EmeraldCool, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "Speed · Máxima velocidad ($pendingSpeed pendientes)",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = ObsidianColors.EmeraldCool
                            )
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(
                            "Pre-compila todo el código nativo ARM64. Tarda más y usa unos MB extra.",
                            fontSize = 11.5.sp,
                            color = ObsidianColors.TextSecondary
                        )
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showBulkDialog = false }) {
                    Text("Cancelar", color = ObsidianColors.TextSecondary)
                }
            }
        )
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
