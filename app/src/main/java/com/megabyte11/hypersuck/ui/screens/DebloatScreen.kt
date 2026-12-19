package com.megabyte11.hypersuck.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
    onRemove: (DebloatEntry, Boolean) -> Unit,
    onRestore: (DebloatEntry) -> Unit,
    onShowInfo: (InfoDialogContent) -> Unit
) {
    val connected = state.shizukuStatus == ShizukuStatus.CONNECTED
    var selectedFilter by remember { mutableStateOf("SAFE") }
    var searchQuery by remember { mutableStateOf("") }
    var pendingProtectedEntry by remember { mutableStateOf<DebloatEntry?>(null) }
    var protectedRiskAccepted by remember { mutableStateOf(false) }

    pendingProtectedEntry?.let { riskyEntry ->
        androidx.compose.material3.AlertDialog(
            onDismissRequest = {
                pendingProtectedEntry = null
                protectedRiskAccepted = false
            },
            containerColor = ObsidianColors.BgElevated,
            titleContentColor = ObsidianColors.CoralDanger,
            icon = {
                androidx.compose.foundation.layout.Box(
                    modifier = androidx.compose.ui.Modifier
                        .size(52.dp)
                        .clip(androidx.compose.foundation.shape.CircleShape)
                        .background(ObsidianColors.CoralDanger.copy(alpha = 0.18f)),
                    contentAlignment = androidx.compose.ui.Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = ObsidianColors.CoralDanger,
                        modifier = androidx.compose.ui.Modifier.size(28.dp)
                    )
                }
            },
            title = {
                Text(
                    "⚠️ CRITICAL SYSTEM WARNING",
                    fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold,
                    color = ObsidianColors.CoralDanger
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "You are about to uninstall or neutralize a protected HyperOS / Android component:",
                        style = MaterialTheme.typography.bodySmall,
                        color = ObsidianColors.TextPrimary
                    )
                    Surface(
                        color = ObsidianColors.CoralDanger.copy(alpha = 0.14f),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            ObsidianColors.CoralDanger.copy(alpha = 0.55f)
                        )
                    ) {
                        Column(
                            modifier = androidx.compose.ui.Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                "${riskyEntry.name} (${riskyEntry.packageName})",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                                color = ObsidianColors.TextPrimary
                            )
                            Text(
                                riskyEntry.ecosystemWarning,
                                style = MaterialTheme.typography.bodySmall,
                                color = ObsidianColors.CoralDanger,
                                fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
                            )
                        }
                    }
                    Text(
                        "REAL RISK: Removing protected modules without an installed alternative (another keyboard, SMS app, or critical app) can cause severe system failures, loss of essential features, or instability/bootloop requiring a factory reset. If the phone still boots normally, you can restore it from Trash.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ObsidianColors.TextMuted
                    )
                    Row(
                        modifier = androidx.compose.ui.Modifier
                            .fillMaxWidth()
                            .clip(androidx.compose.foundation.shape.RoundedCornerShape(10.dp))
                            .clickable { protectedRiskAccepted = !protectedRiskAccepted }
                            .padding(vertical = 4.dp),
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {
                        androidx.compose.material3.Checkbox(
                            checked = protectedRiskAccepted,
                            onCheckedChange = { protectedRiskAccepted = it },
                            colors = androidx.compose.material3.CheckboxDefaults.colors(
                                checkedColor = ObsidianColors.CoralDanger,
                                uncheckedColor = ObsidianColors.CoralDanger
                            )
                        )
                        Text(
                            "I understand the risk of failure or bootloop and accept responsibility",
                            style = MaterialTheme.typography.labelMedium,
                            color = ObsidianColors.TextPrimary,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
                        )
                    }
                }
            },
            confirmButton = {
                androidx.compose.material3.Button(
                    onClick = {
                        pendingProtectedEntry = null
                        protectedRiskAccepted = false
                        onRemove(riskyEntry, true)
                    },
                    enabled = protectedRiskAccepted && !state.isBusy,
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = ObsidianColors.CoralDanger,
                        contentColor = androidx.compose.ui.graphics.Color.White
                    )
                ) {
                    Text("Remove at my own risk", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(
                    onClick = {
                        pendingProtectedEntry = null
                        protectedRiskAccepted = false
                    }
                ) {
                    Text("Cancel", color = ObsidianColors.TextPrimary)
                }
            }
        )
    }

    LaunchedEffect(connected) {
        if (connected && state.debloatList.isEmpty()) onLoad()
    }

    val safeCount = remember(state.debloatList) {
        state.debloatList.count { it.tier == DebloatTier.SAFE && it.isInstalled && !it.isSuspended }
    }
    val ecoCount = remember(state.debloatList) {
        state.debloatList.count { it.tier == DebloatTier.CAUTION_ECOSYSTEM && it.isInstalled && !it.isSuspended }
    }
    val lockedCount = remember(state.debloatList) {
        state.debloatList.count { it.tier == DebloatTier.PROTECTED_LOCKED && it.isInstalled && !it.isSuspended }
    }
    val trashCount = remember(state.debloatList) {
        state.debloatList.count { !it.isInstalled || it.isSuspended }
    }

    val filtered = remember(state.debloatList, selectedFilter, searchQuery) {
        val base = when (selectedFilter) {
            "SAFE" -> state.debloatList.filter { it.tier == DebloatTier.SAFE && it.isInstalled && !it.isSuspended }
            "CAUTION" -> state.debloatList.filter { it.tier == DebloatTier.CAUTION_ECOSYSTEM && it.isInstalled && !it.isSuspended }
            "LOCKED" -> state.debloatList.filter { it.tier == DebloatTier.PROTECTED_LOCKED && it.isInstalled && !it.isSuspended }
            else -> state.debloatList.filter { !it.isInstalled || it.isSuspended }
        }
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) base
        else base.filter { it.name.lowercase().contains(q) || it.packageName.lowercase().contains(q) }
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
                title = "Safe Debloat",
                subtitle = "Remove bloatware and telemetry safely",
                accent = ObsidianColors.EmeraldCool,
                trailing = {
                    IconButton(onClick = onLoad, enabled = connected && !state.isBusy) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Reload", tint = ObsidianColors.EmeraldCool)
                    }
                }
            )
        }

        // Symmetrical 4-segment visual bar with semantic icons + live counters
        item {
            ObsidianSegmentedBar(
                options = listOf(
                    SegmentOption("SAFE", "Safe", Icons.Rounded.CheckCircle, ObsidianColors.EmeraldCool, safeCount),
                    SegmentOption("CAUTION", "Ecosystem", Icons.Rounded.DevicesOther, ObsidianColors.AmberWarn, ecoCount),
                    SegmentOption("LOCKED", "Protected", Icons.Rounded.Shield, ObsidianColors.CoralDanger, lockedCount),
                    SegmentOption("TRASH", "Trash", Icons.Rounded.RestoreFromTrash, ObsidianColors.CyanNeon, trashCount)
                ),
                selected = selectedFilter,
                onSelect = { selectedFilter = it }
            )
        }

        item {
            ObsidianSearchField(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Search package or app (e.g. analytics, msa, cleaner)...",
                accent = ObsidianColors.EmeraldCool
            )
        }

        // Compact 1-line zone strip (full explanation disclosed on (i) tap)
        item {
            val (zoneIcon, zoneTitle, zoneDetail, zoneColor) = when (selectedFilter) {
                "SAFE" -> QuadInfo(
                    Icons.Rounded.Verified,
                    "100% safe to remove",
                    DebloatTier.SAFE.bannerNote,
                    ObsidianColors.EmeraldCool
                )
                "CAUTION" -> QuadInfo(
                    Icons.Rounded.WarningAmber,
                    "Only if you do NOT use the Xiaomi ecosystem",
                    DebloatTier.CAUTION_ECOSYSTEM.bannerNote,
                    ObsidianColors.AmberWarn
                )
                "LOCKED" -> QuadInfo(
                    Icons.Rounded.Lock,
                    "Anti-bootloop lock active",
                    DebloatTier.PROTECTED_LOCKED.bannerNote,
                    ObsidianColors.CoralDanger
                )
                else -> QuadInfo(
                    Icons.Rounded.History,
                    "Restore any app in 1 tap",
                    "Packages removed from your user profile. You can recover them instantly without losing system data.",
                    ObsidianColors.CyanNeon
                )
            }
            val animatedZoneColor by animateColorAsState(
                targetValue = zoneColor,
                animationSpec = HyperMotion.ColorSpec,
                label = "zoneStripColor"
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(13.dp))
                    .background(animatedZoneColor.copy(alpha = 0.11f))
                    .border(1.dp, animatedZoneColor.copy(alpha = 0.35f), RoundedCornerShape(13.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedContent(
                    targetState = Triple(zoneIcon, zoneTitle, animatedZoneColor),
                    transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(140)) },
                    modifier = Modifier.weight(1f),
                    label = "zoneStripContent"
                ) { (zIcon, zTitle, zColor) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(zIcon, contentDescription = null, tint = zColor, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = zTitle,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = zColor,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                InfoIconButton(onClick = {
                    onShowInfo(
                        InfoDialogContent(
                            title = zoneTitle,
                            whatItDoes = zoneDetail,
                            whatItAffects = if (selectedFilter == "CAUTION")
                                "Affects cross-device Xiaomi features (tablet, PC, watch, Cast, or Gallery AI)."
                            else
                                "No negative impact on stability or updates.",
                            howToRevert = "Use the Trash tab to reinstall in 1 tap."
                        )
                    )
                })
            }
        }

        // Skeleton loading state while scanning packages
        if (state.isBusy && state.debloatList.isEmpty()) {
            items(5) { ShimmerSkeletonCard() }
        } else if (filtered.isEmpty()) {
            item {
                ObsidianGlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LeadingIconBadge(
                            icon = Icons.Rounded.DoneAll,
                            accent = ObsidianColors.EmeraldCool,
                            size = 40.dp
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = if (selectedFilter == "SAFE")
                                "All clean here. Zero active bloatware."
                            else
                                "No packages in this section.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ObsidianColors.TextPrimary
                        )
                    }
                }
            }
        } else {
            items(filtered, key = { it.packageName }) { entry ->
                val accent = when (entry.tier) {
                    DebloatTier.SAFE -> ObsidianColors.EmeraldCool
                    DebloatTier.CAUTION_ECOSYSTEM -> ObsidianColors.AmberWarn
                    DebloatTier.PROTECTED_LOCKED -> ObsidianColors.CoralDanger
                }
                val fallbackIcon = when (entry.tier) {
                    DebloatTier.SAFE -> Icons.Rounded.Extension
                    DebloatTier.CAUTION_ECOSYSTEM -> Icons.Rounded.DevicesOther
                    DebloatTier.PROTECTED_LOCKED -> Icons.Rounded.Shield
                }

                ObsidianGlassCard(
                    modifier = Modifier.animateItem(),
                    accentBorder = accent.copy(alpha = 0.4f)
                ) {
                    // Row 1: Real App Icon + Large Crisp Name + 1-line summary + (i)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RealAppIcon(
                            packageName = entry.packageName,
                            fallbackIcon = fallbackIcon,
                            accent = accent,
                            size = 46.dp
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = entry.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontSize = 15.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = entry.whatItDoes,
                                style = MaterialTheme.typography.bodySmall,
                                color = ObsidianColors.TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (entry.tier == DebloatTier.CAUTION_ECOSYSTEM && selectedFilter != "TRASH") {
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = entry.ecosystemWarning,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = ObsidianColors.AmberWarn,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        InfoIconButton(onClick = {
                            onShowInfo(
                                InfoDialogContent(
                                    title = "${entry.name}\n(${entry.packageName})",
                                    whatItDoes = entry.whatItDoes,
                                    whatItAffects = entry.ecosystemWarning,
                                    howToRevert = if (entry.tier == DebloatTier.PROTECTED_LOCKED)
                                        "Locked for safety to prevent bootloop."
                                    else
                                        "From HyperSuck's Trash tab in 1 tap."
                                )
                            )
                        })
                    }

                    Spacer(Modifier.height(10.dp))

                    // Row 2: Symmetrical bottom bar — Left Status Pill, Right Action Pill
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        when {
                            selectedFilter == "TRASH" -> {
                                if (entry.isSuspended) {
                                    StatusPill("Frozen (HyperOS 4)", ObsidianColors.VioletCyber, Icons.Rounded.AcUnit)
                                } else {
                                    StatusPill("Uninstalled (Tap Restore)", ObsidianColors.CyanNeon, Icons.Rounded.DeleteOutline)
                                }
                            }
                            entry.tier == DebloatTier.PROTECTED_LOCKED -> {
                                StatusPill("Critical risk · Protected", ObsidianColors.CoralDanger, Icons.Rounded.Security)
                            }
                            entry.isAppOpsNeutralized && entry.isInstalled -> {
                                StatusPill("Asleep · 0% usage", ObsidianColors.CyanNeon, Icons.Rounded.Bedtime)
                            }
                            entry.tier == DebloatTier.CAUTION_ECOSYSTEM -> {
                                StatusPill("Ecosystem only", ObsidianColors.AmberWarn, Icons.Rounded.DevicesOther)
                            }
                            else -> {
                                StatusPill("Safe to remove", ObsidianColors.EmeraldCool, Icons.Rounded.CheckCircle)
                            }
                        }

                        when {
                            entry.tier == DebloatTier.PROTECTED_LOCKED && entry.isInstalled && !entry.isSuspended -> {
                                androidx.compose.material3.OutlinedButton(
                                    onClick = {
                                        protectedRiskAccepted = false
                                        pendingProtectedEntry = entry
                                    },
                                    enabled = connected && !state.isBusy,
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.dp,
                                        ObsidianColors.CoralDanger.copy(alpha = 0.7f)
                                    ),
                                    colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                                        containerColor = ObsidianColors.CoralDanger.copy(alpha = 0.12f),
                                        contentColor = ObsidianColors.CoralDanger
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = androidx.compose.ui.Modifier
                                        .tactilePressScale(enabled = connected && !state.isBusy)
                                        .height(34.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.Lock,
                                        contentDescription = null,
                                        modifier = androidx.compose.ui.Modifier.size(14.dp)
                                    )
                                    Spacer(androidx.compose.ui.Modifier.width(5.dp))
                                    Text(
                                        "Remove (Risk)",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                                    )
                                }
                            }
                            selectedFilter == "TRASH" -> {
                                OutlinedButton(
                                    onClick = { onRestore(entry) },
                                    enabled = connected && !state.isBusy,
                                    modifier = Modifier.tactilePressScale(enabled = connected && !state.isBusy),
                                    border = BorderStroke(1.dp, ObsidianColors.CyanNeon.copy(alpha = 0.7f)),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(16.dp), tint = ObsidianColors.CyanNeon)
                                    Spacer(Modifier.width(5.dp))
                                    Text("Restore", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ObsidianColors.CyanNeon)
                                }
                            }
                            else -> {
                                Button(
                                    onClick = { onRemove(entry, false) },
                                    enabled = connected && !state.isBusy,
                                    modifier = Modifier.tactilePressScale(enabled = connected && !state.isBusy),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = accent.copy(alpha = 0.22f),
                                        contentColor = accent
                                    ),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Rounded.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = if (entry.isAppOpsNeutralized) "Re-apply" else "Remove",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class QuadInfo(
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val title: String,
    val detail: String,
    val color: androidx.compose.ui.graphics.Color
)
