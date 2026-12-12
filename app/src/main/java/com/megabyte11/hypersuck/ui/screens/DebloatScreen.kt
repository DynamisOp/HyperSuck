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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.megabyte11.hypersuck.core.shizuku.ShizukuStatus
import com.megabyte11.hypersuck.domain.model.DebloatEntry
import com.megabyte11.hypersuck.domain.model.DebloatTier
import com.megabyte11.hypersuck.domain.model.InfoDialogContent
import com.megabyte11.hypersuck.ui.components.*
import com.megabyte11.hypersuck.ui.theme.ObsidianColors
import com.megabyte11.hypersuck.ui.viewmodel.MainUiState

@Composable
fun DebloatScreen(
    state: MainUiState,
    onLoad: () -> Unit,
    onRemove: (DebloatEntry) -> Unit,
    onRestore: (DebloatEntry) -> Unit,
    onShowInfo: (InfoDialogContent) -> Unit
) {
    val connected = state.shizukuStatus == ShizukuStatus.CONNECTED
    var selectedFilter by remember { mutableStateOf("SAFE") }

    LaunchedEffect(connected) {
        if (connected && state.debloatList.isEmpty()) onLoad()
    }

    val filtered = remember(state.debloatList, selectedFilter) {
        when (selectedFilter) {
            "SAFE" -> state.debloatList.filter { it.tier == DebloatTier.SAFE && it.isInstalled }
            "CAUTION" -> state.debloatList.filter { it.tier == DebloatTier.CAUTION_ECOSYSTEM && it.isInstalled }
            "LOCKED" -> state.debloatList.filter { it.tier == DebloatTier.PROTECTED_LOCKED }
            else -> state.debloatList.filter { !it.isInstalled && it.tier != DebloatTier.PROTECTED_LOCKED }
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
                icon = Icons.Rounded.CleaningServices,
                title = "Debloat Inteligente (UAD-NG)",
                subtitle = "Vía Shizuku + fallback stay_stopped en Android 17",
                accent = ObsidianColors.EmeraldCool,
                trailing = {
                    IconButton(onClick = onLoad, enabled = connected && !state.isBusy) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Recargar", tint = ObsidianColors.EmeraldCool)
                    }
                }
            )
        }

        // Filter Chips
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val tabs = listOf(
                    "SAFE" to "Seguro",
                    "CAUTION" to "Ecosistema",
                    "LOCKED" to "Protegidos",
                    "TRASH" to "Papelera"
                )
                tabs.forEach { (key, label) ->
                    val active = selectedFilter == key
                    val color = when (key) {
                        "SAFE" -> ObsidianColors.EmeraldCool
                        "CAUTION" -> ObsidianColors.AmberWarn
                        "LOCKED" -> ObsidianColors.CoralDanger
                        else -> ObsidianColors.CyanNeon
                    }
                    FilterChip(
                        selected = active,
                        onClick = { selectedFilter = key },
                        label = { Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                        modifier = Modifier.weight(1f),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = color.copy(alpha = 0.2f),
                            selectedLabelColor = color
                        )
                    )
                }
            }
        }

        // Contextual Tier Advice Banner (especially Yellow Ecosystem warning requested by user!)
        item {
            val (bannerTitle, bannerBody, bannerColor) = when (selectedFilter) {
                "SAFE" -> Triple(
                    "Zona Verde · 100 % Seguro",
                    DebloatTier.SAFE.bannerNote,
                    ObsidianColors.EmeraldCool
                )
                "CAUTION" -> Triple(
                    "Zona Amarilla · Solo si NO usas ecosistema Xiaomi",
                    DebloatTier.CAUTION_ECOSYSTEM.bannerNote,
                    ObsidianColors.AmberWarn
                )
                "LOCKED" -> Triple(
                    "Zona Roja · Candado Anti-Bootloop",
                    DebloatTier.PROTECTED_LOCKED.bannerNote,
                    ObsidianColors.CoralDanger
                )
                else -> Triple(
                    "Papelera · Restauración en 1 Toque",
                    "Paquetes del catálogo que ya no están instalados en tu usuario 0. Puedes restaurarlos al instante si alguna vez los necesitas.",
                    ObsidianColors.CyanNeon
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(bannerColor.copy(alpha = 0.12f))
                    .border(1.dp, bannerColor.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                    .padding(12.dp)
            ) {
                Text(bannerTitle, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = bannerColor)
                Spacer(Modifier.height(4.dp))
                Text(bannerBody, style = MaterialTheme.typography.bodySmall, color = ObsidianColors.TextPrimary)
            }
        }

        if (filtered.isEmpty()) {
            item {
                ObsidianGlassCard {
                    Text(
                        text = if (selectedFilter == "SAFE")
                            "Tu equipo ya está limpio en esta categoría. Cero bloatware activo aquí."
                        else
                            "No hay paquetes en esta lista ahora mismo.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        items(filtered, key = { it.packageName }) { entry ->
            val accent = when (entry.tier) {
                DebloatTier.SAFE -> ObsidianColors.EmeraldCool
                DebloatTier.CAUTION_ECOSYSTEM -> ObsidianColors.AmberWarn
                DebloatTier.PROTECTED_LOCKED -> ObsidianColors.CoralDanger
            }
            ObsidianGlassCard(accentBorder = accent.copy(alpha = 0.45f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(entry.name, style = MaterialTheme.typography.titleMedium)
                        Text(entry.packageName, style = MaterialTheme.typography.bodySmall, color = ObsidianColors.TextMuted)
                        Spacer(Modifier.height(4.dp))
                        Text(entry.whatItDoes, style = MaterialTheme.typography.bodySmall, color = ObsidianColors.TextSecondary)
                        if (entry.tier == DebloatTier.CAUTION_ECOSYSTEM) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = entry.ecosystemWarning,
                                fontSize = 11.sp,
                                color = ObsidianColors.AmberWarn
                            )
                        }
                        if (entry.isAppOpsNeutralized && entry.isInstalled) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Neutralizado con appops + stay_stopped (0 % consumo)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ObsidianColors.CyanNeon
                            )
                        }
                    }
                    InfoIconButton(onClick = {
                        onShowInfo(
                            InfoDialogContent(
                                title = entry.name,
                                whatItDoes = entry.whatItDoes,
                                whatItAffects = entry.ecosystemWarning,
                                howToRevert = if (entry.tier == DebloatTier.PROTECTED_LOCKED)
                                    "No se puede eliminar (bloqueado por seguridad)."
                                else
                                    "Desde la pestaña Papelera de HyperSuck en 1 toque (cmd package install-existing --user 0)."
                            )
                        )
                    })
                }
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    when {
                        entry.tier == DebloatTier.PROTECTED_LOCKED -> {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ObsidianColors.CoralDanger.copy(alpha = 0.16f))
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Lock, contentDescription = null, tint = ObsidianColors.CoralDanger, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Bloqueado Anti-Bootloop", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ObsidianColors.CoralDanger)
                            }
                        }
                        selectedFilter == "TRASH" -> {
                            OutlinedButton(
                                onClick = { onRestore(entry) },
                                enabled = connected && !state.isBusy,
                                border = BorderStroke(1.dp, ObsidianColors.CyanNeon),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Restaurar", fontSize = 12.sp)
                            }
                        }
                        else -> {
                            Button(
                                onClick = { onRemove(entry) },
                                enabled = connected && !state.isBusy,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = accent.copy(alpha = 0.22f),
                                    contentColor = accent
                                ),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Rounded.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Quitar / Neutralizar", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
