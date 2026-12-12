package com.megabyte11.hypersuck.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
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
    onApplyAllRecommended: () -> Unit,
    onCleanLockedApps: () -> Unit,
    onDisconnectShizuku: () -> Unit,
    onShowInfo: (InfoDialogContent) -> Unit
) {
    val context = LocalContext.current
    val connected = state.shizukuStatus == ShizukuStatus.CONNECTED
    var filter by remember { mutableStateOf("TARGET") }

    LaunchedEffect(connected) {
        if (connected && state.containmentApps.isEmpty()) onLoadApps()
    }

    val shown = remember(state.containmentApps, filter) {
        when (filter) {
            "TARGET" -> state.containmentApps.filter { !it.isProtectedCritical }
            "STRICT" -> state.containmentApps.filter { it.recommendedLevel == ContainmentLevel.STRICT_RESTRICTED }
            "PROTECTED" -> state.containmentApps.filter { it.isProtectedCritical }
            else -> state.containmentApps
        }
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
                title = "Contención de Apps (stay_stopped)",
                subtitle = "Quedan restringidas aunque apagues Shizuku después",
                accent = ObsidianColors.CyanNeon,
                trailing = {
                    IconButton(onClick = onLoadApps, enabled = connected && !state.isBusy) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Recargar", tint = ObsidianColors.CyanNeon)
                    }
                }
            )
        }

        // Zero-Background-Shizuku Workflow Card (specifically requested by user!)
        item {
            ObsidianGlassCard(accentBorder = ObsidianColors.CyanNeon.copy(alpha = 0.55f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Sin Shizuku en Segundo Plano", style = MaterialTheme.typography.titleMedium, color = ObsidianColors.CyanNeon)
                    InfoIconButton(onClick = {
                        onShowInfo(
                            InfoDialogContent(
                                title = "Cómo dejarlas restringidas sin Shizuku activo",
                                whatItDoes = "Al pulsar 'Congelar Recomendadas', HyperSuck aplica la pila máxima de Android 17: appops RUN_ANY_IN_BACKGROUND=ignore, RUN_IN_BACKGROUND=ignore, WAKE_LOCK=ignore (en juegos conserva wake_lock para que no duerma pantalla), bucket restricted/rare y am force-stop (stay_stopped=true).",
                                whatItAffects = "Las restricciones appops sobreviven reinicios en HyperOS 4. Además, el botón 'PowerKeeper' en cada app abre directo su menú nativo de Batería por si quieres fijar 'Restringir actividad en segundo plano' de forma eterna, y luego puedes apagar Shizuku por completo.",
                                howToRevert = "Pon cualquier app en 'Libre' aquí mismo o cambia su perfil en Ajustes > Batería."
                            )
                        )
                    })
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "1) Aplica el congelado estricto (stay_stopped). 2) Si una app es terca, toca el ícono de Batería para fijarla en PowerKeeper. 3) Desconecta/apaga Shizuku sin miedo.",
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onApplyAllRecommended,
                        enabled = connected && !state.isBusy,
                        modifier = Modifier.weight(1.3f),
                        colors = ButtonDefaults.buttonColors(containerColor = ObsidianColors.CobaltElectric),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Rounded.AcUnit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Congelar Recomendadas", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onDisconnectShizuku,
                        enabled = connected,
                        border = BorderStroke(1.dp, ObsidianColors.BorderSubtle),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Apagar Shizuku", fontSize = 11.sp)
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onCleanLockedApps,
                    enabled = connected && !state.isBusy,
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, ObsidianColors.AmberWarn.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ObsidianColors.AmberWarn),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Rounded.LockOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Limpiar Candados RAM (dejar solo BatteryGuru)", fontSize = 12.sp)
                }
            }
        }

        // Filter Chips
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("TARGET" to "Optimizables", "STRICT" to "Drenadoras", "PROTECTED" to "Protegidas").forEach { (k, lbl) ->
                    FilterChip(
                        selected = filter == k,
                        onClick = { filter = k },
                        label = { Text(lbl, fontSize = 12.sp) }
                    )
                }
            }
        }

        items(shown, key = { it.packageName }) { item ->
            val isContained = item.currentBgMode == "ignore"
            ObsidianGlassCard(
                accentBorder = when {
                    item.isProtectedCritical -> ObsidianColors.EmeraldCool.copy(alpha = 0.5f)
                    isContained -> ObsidianColors.CyanNeon.copy(alpha = 0.5f)
                    else -> ObsidianColors.BorderSubtle
                }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(item.label, style = MaterialTheme.typography.titleMedium)
                            if (item.isProtectedCritical) {
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    "ESCUDO",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ObsidianColors.EmeraldCool
                                )
                            } else if (item.isGame) {
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    "JUEGO",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ObsidianColors.VioletCyber
                                )
                            }
                        }
                        Text(
                            "bg=${item.currentBgMode} · wl=${item.currentWakeLockMode} · bucket=${item.currentBucket}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isContained) ObsidianColors.CyanNeon else ObsidianColors.TextMuted
                        )
                    }
                    // Direct shortcut to native HyperOS App Info / Battery (PowerKeeper)
                    IconButton(
                        onClick = {
                            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                data = Uri.parse("package:${item.packageName}")
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            context.startActivity(intent)
                        }
                    ) {
                        Icon(
                            Icons.Rounded.BatterySaver,
                            contentDescription = "Abrir Batería en PowerKeeper",
                            tint = ObsidianColors.AmberWarn,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                if (!item.isProtectedCritical) {
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ContainmentLevel.entries.forEach { lvl ->
                            val selected = when (lvl) {
                                ContainmentLevel.FREE -> item.currentBgMode == "allow"
                                ContainmentLevel.ON_DEMAND_RARE -> item.currentBgMode == "ignore" && item.currentBucket in 35..42
                                ContainmentLevel.STRICT_RESTRICTED -> item.currentBgMode == "ignore" && item.currentBucket >= 45
                            }
                            FilterChip(
                                selected = selected,
                                enabled = connected && !state.isBusy,
                                onClick = { onSetLevel(item, lvl) },
                                label = {
                                    Text(
                                        text = when (lvl) {
                                            ContainmentLevel.FREE -> "Libre"
                                            ContainmentLevel.ON_DEMAND_RARE -> "Rare"
                                            ContainmentLevel.STRICT_RESTRICTED -> "Strict"
                                        },
                                        fontSize = 11.sp
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
