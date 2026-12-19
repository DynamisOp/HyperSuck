package com.megabyte11.hypersuck.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
    onToggleProtection: (AppContainmentItem) -> Unit,
    onApplyAllRecommended: () -> Unit,
    onCleanLockedApps: () -> Unit,
    onDisconnectShizuku: () -> Unit,
    onShowInfo: (InfoDialogContent) -> Unit
) {
    val context = LocalContext.current
    val connected = state.shizukuStatus == ShizukuStatus.CONNECTED
    var filter by remember { mutableStateOf("TARGET") }
    var searchQuery by remember { mutableStateOf("") }
    var showGuide by remember { mutableStateOf(false) }

    LaunchedEffect(connected) {
        if (connected && state.containmentApps.isEmpty()) onLoadApps()
    }

    val targetCount = remember(state.containmentApps) {
        state.containmentApps.count { !it.isProtectedCritical }
    }
    val strictCount = remember(state.containmentApps) {
        state.containmentApps.count { it.recommendedLevel == ContainmentLevel.STRICT_RESTRICTED }
    }
    val protectedCount = remember(state.containmentApps) {
        state.containmentApps.count { it.isProtectedCritical }
    }

    val shown = remember(state.containmentApps, filter, searchQuery) {
        val base = when (filter) {
            "TARGET" -> state.containmentApps.filter { !it.isProtectedCritical }
            "STRICT" -> state.containmentApps.filter { it.recommendedLevel == ContainmentLevel.STRICT_RESTRICTED }
            "PROTECTED" -> state.containmentApps.filter { it.isProtectedCritical }
            else -> state.containmentApps
        }
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) base
        else base.filter { it.label.lowercase().contains(q) || it.packageName.lowercase().contains(q) }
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
                title = "App Control",
                subtitle = "Put background apps to sleep without keeping Shizuku active",
                accent = ObsidianColors.CyanNeon,
                trailing = {
                    IconButton(onClick = onLoadApps, enabled = connected && !state.isBusy) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Reload", tint = ObsidianColors.CyanNeon)
                    }
                }
            )
        }

        // Clean symmetrical quick-action card (details tucked inside (i))
        item {
            ObsidianGlassCard(accentBorder = ObsidianColors.CyanNeon.copy(alpha = 0.45f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LeadingIconBadge(icon = Icons.Rounded.Bolt, accent = ObsidianColors.CyanNeon, size = 38.dp)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("1-Tap Containment", style = MaterialTheme.typography.titleMedium, fontSize = 15.5.sp)
                        Text(
                            "Persists even after you stop Shizuku",
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    InfoIconButton(onClick = {
                        onShowInfo(
                            InfoDialogContent(
                                title = "How the 4 levels work",
                                whatItDoes = "• Free: the app can launch itself and use background network.\n• Asleep: does not run in the background or wake the CPU until you open it.\n• Frozen: Android 17 restriction + Xiaomi Auto-Start 10008 OFF + kernel netpolicy firewall.\n• Hibernate: in addition to freezing it, enables App Hibernation (revokes temporary permissions and clears cache/artifacts; Android un-hibernates it automatically when opened).",
                                whatItAffects = "Persists even if you stop Shizuku. Automatically protects WhatsApp, Telegram, banking apps, BatteryGuru, the native Screen Recorder, and Xiaomi utilities.",
                                howToRevert = "Tap 'Free' on any app anytime (restores permissions, 10008, network, and un-hibernates)."
                            )
                        )
                    })
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onApplyAllRecommended,
                        enabled = connected && !state.isBusy,
                        modifier = Modifier.tactilePressScale(enabled = connected && !state.isBusy).weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = ObsidianColors.CobaltElectric),
                        shape = RoundedCornerShape(11.dp)
                    ) {
                        Icon(Icons.Rounded.AcUnit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Optimize All", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onDisconnectShizuku,
                        enabled = connected,
                        modifier = Modifier.tactilePressScale(enabled = connected).weight(1f),
                        border = BorderStroke(1.dp, ObsidianColors.BorderSubtle),
                        shape = RoundedCornerShape(11.dp)
                    ) {
                        Icon(Icons.Rounded.PowerSettingsNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Stop Shizuku", fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onCleanLockedApps,
                    enabled = connected && !state.isBusy,
                    modifier = Modifier.tactilePressScale(enabled = connected && !state.isBusy).fillMaxWidth(),
                    border = BorderStroke(1.dp, ObsidianColors.AmberWarn.copy(alpha = 0.45f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ObsidianColors.AmberWarn),
                    shape = RoundedCornerShape(11.dp)
                ) {
                    Icon(Icons.Rounded.LockOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Clean RAM Locks", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Symmetrical 3-segment filter bar with icons & counts
        item {
            ObsidianSegmentedBar(
                options = listOf(
                    SegmentOption("TARGET", "Optimizable", Icons.Rounded.Tune, ObsidianColors.CyanNeon, targetCount),
                    SegmentOption("STRICT", "Drainers", Icons.Rounded.LocalFireDepartment, ObsidianColors.AmberWarn, strictCount),
                    SegmentOption("PROTECTED", "Protected", Icons.Rounded.VerifiedUser, ObsidianColors.EmeraldCool, protectedCount)
                ),
                selected = filter,
                onSelect = { filter = it }
            )
        }

        item {
            ObsidianSearchField(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Search installed app (name or package)...",
                accent = ObsidianColors.CyanNeon
            )
        }

        // Collapsible plain-English legend explaining all 4 modes + badges
        item {
            val guideChevronRot by animateFloatAsState(
                targetValue = if (showGuide) 180f else 0f,
                animationSpec = HyperMotion.RevealSpring,
                label = "guideChevron"
            )
            ObsidianGlassCard(
                modifier = Modifier.animateContentSize(),
                accentBorder = ObsidianColors.BorderSubtle.copy(alpha = 0.65f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showGuide = !showGuide },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.HelpOutline, contentDescription = null, tint = ObsidianColors.CyanNeon, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Difference between Asleep, Freeze & Hibernate?",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ObsidianColors.TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = ObsidianColors.CyanNeon,
                        modifier = Modifier.graphicsLayer { rotationZ = guideChevronRot }
                    )
                }
                AnimatedVisibility(
                    visible = showGuide,
                    enter = expandVertically(spring(dampingRatio = 0.85f, stiffness = 380f)) + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(
                        modifier = Modifier.padding(top = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text("• Free: works normally and can start itself in the background.", fontSize = 11.5.sp, color = ObsidianColors.TextSecondary)
                        Text("• Asleep: paused when closed. Ideal for frequently used apps without urgent alerts.", fontSize = 11.5.sp, color = ObsidianColors.CobaltElectric)
                        Text("• Freeze: strong lock (No auto-start + No background network). Keeps cache and permissions.", fontSize = 11.5.sp, color = ObsidianColors.CyanNeon)
                        Text("• Hibernate: same as Freeze, plus Android clears its cache and revokes temporary permissions until you open it again.", fontSize = 11.5.sp, color = ObsidianColors.VioletCyber)
                        HorizontalDivider(color = ObsidianColors.BorderSubtle.copy(alpha = 0.35f), modifier = Modifier.padding(vertical = 3.dp))
                        Text("• No auto-start (MIUIOP 10008): turns off HyperOS Auto-Start so it won't launch at boot.", fontSize = 11.sp, color = ObsidianColors.TextMuted)
                        Text("• No network (netpolicy): cuts background internet at the kernel level while closed.", fontSize = 11.sp, color = ObsidianColors.CoralDanger)
                    }
                }
            }
        }

        // Shimmer Skeleton loading state
        if (state.isBusy && state.containmentApps.isEmpty()) {
            items(6) { ShimmerSkeletonCard(showBottomBar = true) }
        } else {
            items(shown, key = { it.packageName }) { item ->
                val currentLevel = when {
                    item.isHibernated -> ContainmentLevel.HIBERNATED
                    item.currentBgMode == "allow" -> ContainmentLevel.FREE
                    item.currentBucket >= 45 -> ContainmentLevel.STRICT_RESTRICTED
                    else -> ContainmentLevel.ON_DEMAND_RARE
                }

                // Human-readable semantic status
                val (statusLabel, statusIcon, statusColor) = when {
                    item.isProtectedCritical -> Triple("Protected", Icons.Rounded.VerifiedUser, ObsidianColors.EmeraldCool)
                    currentLevel == ContainmentLevel.HIBERNATED -> Triple("Hibernated", Icons.Rounded.NightsStay, ObsidianColors.VioletCyber)
                    currentLevel == ContainmentLevel.STRICT_RESTRICTED -> Triple("Frozen", Icons.Rounded.AcUnit, ObsidianColors.CyanNeon)
                    currentLevel == ContainmentLevel.ON_DEMAND_RARE -> Triple("Asleep", Icons.Rounded.Bedtime, ObsidianColors.CobaltElectric)
                    else -> Triple("Free", Icons.Rounded.Bolt, ObsidianColors.AmberWarn)
                }

                ObsidianGlassCard(
                    modifier = Modifier.animateItem(),
                    accentBorder = when {
                        item.isProtectedCritical -> ObsidianColors.EmeraldCool.copy(alpha = 0.45f)
                        currentLevel != ContainmentLevel.FREE -> statusColor.copy(alpha = 0.42f)
                        else -> ObsidianColors.BorderSubtle.copy(alpha = 0.55f)
                    }
                ) {
                    val haptics = LocalHapticFeedback.current
                    val shieldTint by animateColorAsState(
                        targetValue = if (item.isProtectedCritical) ObsidianColors.EmeraldCool else ObsidianColors.TextMuted.copy(alpha = 0.65f),
                        animationSpec = HyperMotion.ColorSpec,
                        label = "shieldTint"
                    )
                    val shieldScale by animateFloatAsState(
                        targetValue = if (item.isProtectedCritical) 1.14f else 1f,
                        animationSpec = HyperMotion.PressSpring,
                        label = "shieldScale"
                    )
                    val canAct = connected && !state.isBusy

                    // Top Row: Real App Icon + Title/Actions on Line 1 + Single-Row Status & Hibernate on Line 2
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RealAppIcon(
                            packageName = item.packageName,
                            fallbackIcon = if (item.isGame) Icons.Rounded.SportsEsports else Icons.Rounded.Apps,
                            accent = statusColor,
                            size = 46.dp
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontSize = 15.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                InfoIconButton(onClick = {
                                    onShowInfo(
                                        InfoDialogContent(
                                            title = item.label,
                                            whatItDoes = "Current state: $statusLabel.\nPackage: ${item.packageName}\nTechnical: background=${item.currentBgMode} · Xiaomi Auto-Start(10008)=${if (item.isAutoStartBlocked) "ignore" else "allow"} · WakeLock=${item.currentWakeLockMode} · Standby=${item.currentBucket} · Firewall=${if (item.isNetBlocked) "Blocked" else "Open"} · Hibernated=${item.isHibernated}.",
                                            whatItAffects = if (item.isGame)
                                                "Since this is a game, HyperSuck keeps WakeLock active so the screen won't turn off while playing."
                                            else
                                                "In 'Frozen' / 'Hibernate', blocks Auto-Start 10008 + background network traffic in the kernel (cmd netpolicy). Hibernate also clears its cache until you open it.",
                                            howToRevert = "Tap 'Free' on the bottom bar of this card."
                                        )
                                    )
                                })
                                IconButton(
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onToggleProtection(item)
                                    },
                                    modifier = Modifier
                                        .size(34.dp)
                                        .tactilePressScale(pressedScale = 0.85f)
                                ) {
                                    Icon(
                                        imageVector = if (item.isProtectedCritical) Icons.Rounded.VerifiedUser else Icons.Rounded.Shield,
                                        contentDescription = if (item.isProtectedCritical) "Remove from Protected" else "Protect app",
                                        tint = shieldTint,
                                        modifier = Modifier
                                            .graphicsLayer {
                                                scaleX = shieldScale
                                                scaleY = shieldScale
                                            }
                                            .size(18.dp)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                            data = Uri.parse("package:${item.packageName}")
                                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        }
                                        context.startActivity(intent)
                                    },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.BatterySaver,
                                        contentDescription = "Xiaomi Battery",
                                        tint = ObsidianColors.AmberWarn,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    StatusPill(label = statusLabel, accent = statusColor, icon = statusIcon)
                                    if (item.isGame) {
                                        MicroIconBadge(
                                            icon = Icons.Rounded.SportsEsports,
                                            accent = ObsidianColors.VioletCyber,
                                            contentDescription = "Game"
                                        )
                                    }
                                    if (item.isAutoStartBlocked) {
                                        MicroIconBadge(
                                            icon = Icons.Rounded.Block,
                                            accent = ObsidianColors.VioletCyber,
                                            contentDescription = "No auto-start 10008"
                                        )
                                    }
                                    if (item.isNetBlocked) {
                                        MicroIconBadge(
                                            icon = Icons.Rounded.WifiOff,
                                            accent = ObsidianColors.CoralDanger,
                                            contentDescription = "No background network"
                                        )
                                    }
                                }

                                if (!item.isProtectedCritical && !item.isGame) {
                                    val hibernated = currentLevel == ContainmentLevel.HIBERNATED
                                    Row(
                                        modifier = Modifier
                                            .tactilePressScale(enabled = canAct)
                                            .clip(CircleShape)
                                            .background(
                                                if (hibernated) ObsidianColors.VioletCyber.copy(alpha = 0.24f)
                                                else ObsidianColors.BgDeep.copy(alpha = 0.72f)
                                            )
                                            .border(
                                                width = 0.9.dp,
                                                color = if (hibernated) ObsidianColors.VioletCyber.copy(alpha = 0.72f)
                                                else ObsidianColors.VioletCyber.copy(alpha = 0.40f),
                                                shape = CircleShape
                                            )
                                            .clickable(enabled = canAct) {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onSetLevel(
                                                    item,
                                                    if (hibernated) ContainmentLevel.STRICT_RESTRICTED
                                                    else ContainmentLevel.HIBERNATED
                                                )
                                            }
                                            .padding(horizontal = 9.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.NightsStay,
                                            contentDescription = null,
                                            tint = if (hibernated) ObsidianColors.VioletCyber
                                            else ObsidianColors.VioletCyber.copy(alpha = 0.9f),
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = if (hibernated) "Hibernated" else "Hibernate",
                                            fontSize = 11.sp,
                                            fontWeight = if (hibernated) FontWeight.Bold else FontWeight.Medium,
                                            color = if (hibernated) ObsidianColors.VioletCyber
                                            else ObsidianColors.VioletCyber.copy(alpha = 0.9f),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Bottom Row: Symmetrical 3-segment control bar (Free | Asleep | Freeze)
                    if (!item.isProtectedCritical) {
                        Spacer(Modifier.height(10.dp))
                        ObsidianSegmentedBar(
                            options = listOf(
                                SegmentOption(ContainmentLevel.FREE, "Free", Icons.Rounded.Bolt, ObsidianColors.AmberWarn),
                                SegmentOption(ContainmentLevel.ON_DEMAND_RARE, "Asleep", Icons.Rounded.Bedtime, ObsidianColors.CobaltElectric),
                                SegmentOption(ContainmentLevel.STRICT_RESTRICTED, "Freeze", Icons.Rounded.AcUnit, ObsidianColors.CyanNeon)
                            ),
                            selected = currentLevel,
                            enabled = canAct,
                            compact = true,
                            onSelect = { lvl -> onSetLevel(item, lvl) }
                        )
                    }
                }
            }
        }
    }
}
