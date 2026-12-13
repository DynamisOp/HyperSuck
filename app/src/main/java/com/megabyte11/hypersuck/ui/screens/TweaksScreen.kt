package com.megabyte11.hypersuck.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import kotlinx.coroutines.launch
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.megabyte11.hypersuck.core.shizuku.ShizukuStatus
import com.megabyte11.hypersuck.domain.catalog.VerifiedTweaksCatalog
import com.megabyte11.hypersuck.domain.model.InfoDialogContent
import com.megabyte11.hypersuck.domain.model.TweakBackend
import com.megabyte11.hypersuck.domain.model.TweakCategory
import com.megabyte11.hypersuck.domain.model.TweakItem
import com.megabyte11.hypersuck.ui.components.*
import com.megabyte11.hypersuck.ui.theme.ObsidianColors
import com.megabyte11.hypersuck.ui.viewmodel.MainUiState

@Composable
fun TweaksScreen(
    state: MainUiState,
    onToggleTweak: (TweakItem, Boolean) -> Unit,
    onSetPrivateDns: (String, String) -> Unit,
    onSetScreenTimeout: (Int) -> Unit,
    onSetRefreshRate: (String) -> Unit,
    onShowInfo: (InfoDialogContent) -> Unit
) {
    val connected = state.shizukuStatus == ShizukuStatus.CONNECTED
    var selectedCategory by remember { mutableStateOf<TweakCategory?>(null) }

    val itemsToShow = remember(selectedCategory) {
        if (selectedCategory == null) VerifiedTweaksCatalog.allTweaks
        else VerifiedTweaksCatalog.allTweaks.filter { it.category == selectedCategory }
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
                icon = Icons.Rounded.Tune,
                title = "Ajustes del Sistema",
                subtitle = "${VerifiedTweaksCatalog.allTweaks.size} controles reales verificados en HyperOS 4",
                accent = ObsidianColors.CobaltElectric
            )
        }

        // Visual Category Bar with clear semantic icons and animated scrolling
        item {
            val catListState = rememberLazyListState()
            val scope = rememberCoroutineScope()
            LazyRow(
                state = catListState,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    CategoryIconPill(
                        label = "Todos",
                        icon = Icons.Rounded.GridView,
                        accent = ObsidianColors.CyanNeon,
                        selected = selectedCategory == null,
                        onClick = {
                            selectedCategory = null
                            scope.launch { catListState.animateScrollToItem(0) }
                        }
                    )
                }
                items(TweakCategory.entries) { cat ->
                    val (catIcon, shortLabel, catColor) = categoryVisuals(cat)
                    val targetIdx = TweakCategory.entries.indexOf(cat) + 1
                    CategoryIconPill(
                        label = shortLabel,
                        icon = catIcon,
                        accent = catColor,
                        selected = selectedCategory == cat,
                        onClick = {
                            selectedCategory = cat
                            scope.launch { catListState.animateScrollToItem(targetIdx) }
                        }
                    )
                }
            }
        }

        // Private DNS & Screen Timeout Symmetrical Control Card
        item {
            val dnsCurrent = when {
                state.telemetry.privateDnsMode == "hostname" && state.telemetry.privateDnsHost.contains("adguard") -> "adguard"
                state.telemetry.privateDnsMode == "hostname" && state.telemetry.privateDnsHost.contains("cloudflare") -> "cf"
                else -> "off"
            }

            ObsidianGlassCard(accentBorder = ObsidianColors.CyanNeon.copy(alpha = 0.45f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LeadingIconBadge(icon = Icons.Rounded.Dns, accent = ObsidianColors.CyanNeon, size = 36.dp)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "DNS Privado",
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = 15.5.sp,
                        modifier = Modifier.weight(1f)
                    )
                    InfoIconButton(onClick = {
                        onShowInfo(
                            InfoDialogContent(
                                title = "DNS Privado (AdGuard / Cloudflare)",
                                whatItDoes = "Filtra anuncios y rastreadores dentro de apps y navegador por DNS cifrado sin gastar batería en una VPN local.",
                                whatItAffects = "Si un Wi-Fi público tiene portal de inicio (hotel/aeropuerto), ponlo en 'Off' 1 minuto y luego vuelve a AdGuard.",
                                howToRevert = "Toca 'Off' aquí mismo."
                            )
                        )
                    })
                }
                Spacer(Modifier.height(8.dp))
                ObsidianSegmentedBar(
                    options = listOf(
                        SegmentOption("adguard", "AdGuard", Icons.Rounded.Shield, ObsidianColors.EmeraldCool),
                        SegmentOption("cf", "Cloudflare", Icons.Rounded.Bolt, ObsidianColors.CyanNeon),
                        SegmentOption("off", "Off", Icons.Rounded.PowerSettingsNew, ObsidianColors.TextSecondary)
                    ),
                    selected = dnsCurrent,
                    enabled = connected && !state.isBusy,
                    compact = true,
                    onSelect = { sel ->
                        when (sel) {
                            "adguard" -> onSetPrivateDns("hostname", "dns.adguard-dns.com")
                            "cf" -> onSetPrivateDns("hostname", "1dot1dot1dot1.cloudflare-dns.com")
                            else -> onSetPrivateDns("off", "")
                        }
                    }
                )

                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = ObsidianColors.BorderSubtle.copy(alpha = 0.35f))
                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LeadingIconBadge(icon = Icons.Rounded.ScreenLockPortrait, accent = ObsidianColors.VioletCyber, size = 36.dp)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Apagado de Pantalla",
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = 15.5.sp,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                ObsidianSegmentedBar(
                    options = listOf(
                        SegmentOption(60_000, "1 min", Icons.Rounded.Timer, ObsidianColors.CyanNeon),
                        SegmentOption(120_000, "2 min", Icons.Rounded.Timer, ObsidianColors.CobaltElectric),
                        SegmentOption(300_000, "5 min", Icons.Rounded.Timer, ObsidianColors.VioletCyber)
                    ),
                    selected = state.telemetry.screenTimeoutMs,
                    enabled = connected && !state.isBusy,
                    compact = true,
                    onSelect = { onSetScreenTimeout(it) }
                )

                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = ObsidianColors.BorderSubtle.copy(alpha = 0.35f))
                Spacer(Modifier.height(12.dp))

                val refreshCurrent = when {
                    state.telemetry.refreshRateMode == 1 && state.telemetry.userRefreshRate in 85..95 -> "90hz"
                    state.telemetry.refreshRateMode == 1 && state.telemetry.userRefreshRate in 55..65 -> "60hz"
                    else -> "adaptive"
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LeadingIconBadge(icon = Icons.Rounded.Speed, accent = ObsidianColors.EmeraldCool, size = 36.dp)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Tasa de Refresco (Hz)",
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = 15.5.sp,
                        modifier = Modifier.weight(1f)
                    )
                    InfoIconButton(onClick = {
                        onShowInfo(
                            InfoDialogContent(
                                title = "Selector Nativo de Hz (incluye 90 Hz)",
                                whatItDoes = "Permite elegir entre Adaptativo 60–120 Hz, 90 Hz Nativo oculto o 60 Hz máximo ahorro.",
                                whatItAffects = "Requiere panel que soporte 90 Hz nativos (verificado en POCO X7 Pro: [120, 90, 60, 30]).",
                                howToRevert = "Toca 'Adaptativo' aquí mismo."
                            )
                        )
                    })
                }
                Spacer(Modifier.height(8.dp))
                ObsidianSegmentedBar(
                    options = listOf(
                        SegmentOption("adaptive", "Adaptativo", Icons.Rounded.AutoAwesome, ObsidianColors.EmeraldCool),
                        SegmentOption("90hz", "90 Hz", Icons.Rounded.Speed, ObsidianColors.CyanNeon),
                        SegmentOption("60hz", "60 Hz", Icons.Rounded.BatterySaver, ObsidianColors.AmberWarn)
                    ),
                    selected = refreshCurrent,
                    enabled = connected && !state.isBusy,
                    compact = true,
                    onSelect = { onSetRefreshRate(it) }
                )
            }
        }

        // Symmetrical Tweak Cards with Icon Anchoring + Minimal Cognitive Load
        items(itemsToShow, key = { it.id }) { tweak ->
            val isOn = state.tweakStates[tweak.id] == true
            val (catIcon, _, catColor) = categoryVisuals(tweak.category)

            ObsidianGlassCard(
                modifier = Modifier.animateItem(),
                accentBorder = if (isOn) catColor.copy(alpha = 0.5f) else ObsidianColors.BorderSubtle.copy(alpha = 0.55f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LeadingIconBadge(
                        icon = catIcon,
                        accent = catColor,
                        size = 38.dp,
                        active = isOn
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tweak.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontSize = 15.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = tweak.shortDesc,
                            style = MaterialTheme.typography.bodySmall,
                            color = ObsidianColors.TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(5.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusPill(
                                label = if (isOn) "Optimizado" else "Stock",
                                accent = if (isOn) catColor else ObsidianColors.TextMuted,
                                icon = if (isOn) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked
                            )
                            if (tweak.resetsOnReboot) {
                                StatusPill(
                                    label = "Post-reinicio",
                                    accent = ObsidianColors.AmberWarn,
                                    icon = Icons.Rounded.RestartAlt
                                )
                            }
                            if (!tweak.includeInMasterProfile) {
                                StatusPill(
                                    label = "Opcional",
                                    accent = ObsidianColors.VioletCyber,
                                    icon = Icons.Rounded.Tune
                                )
                            }
                        }
                    }
                    InfoIconButton(onClick = {
                        val backendLabel = when (tweak.backend) {
                            TweakBackend.SETTINGS_GLOBAL -> "settings global"
                            TweakBackend.SETTINGS_SECURE -> "settings secure"
                            TweakBackend.SETTINGS_SYSTEM -> "settings system"
                            TweakBackend.DEVICE_CONFIG -> "device_config"
                            TweakBackend.DEVICE_CONFIG_OVERRIDE -> "device_config override"
                            TweakBackend.SYSPROP -> "propiedad sistema"
                            TweakBackend.DOZE_REMOVE -> "deviceidle whitelist"
                            TweakBackend.APPOPS_CONTAIN -> "appops + netpolicy"
                            TweakBackend.SHELL_ACTION -> "comando shell"
                        }
                        val nsPrefix = if (tweak.namespace.isNotBlank()) "${tweak.namespace}/" else ""
                        val valLabel = tweak.optimizedValue.ifBlank { "(vacío)" }
                        onShowInfo(
                            InfoDialogContent(
                                title = tweak.title,
                                whatItDoes = "${tweak.detailedInfo}\n\nParámetro técnico: $backendLabel · $nsPrefix${tweak.key} → $valLabel",
                                whatItAffects = if (tweak.warningNote.isNotBlank()) {
                                    "${tweak.warningNote}\n\n${tweak.impactNote}"
                                } else {
                                    tweak.impactNote
                                },
                                howToRevert = tweak.revertNote
                            )
                        )
                    })
                    Spacer(Modifier.width(4.dp))
                    ObsidianGlowSwitch(
                        checked = isOn,
                        enabled = connected && !state.isBusy,
                        activeColor = catColor,
                        onCheckedChange = { enable -> onToggleTweak(tweak, enable) }
                    )
                }
                if (tweak.warningNote.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(9.dp))
                            .background(ObsidianColors.AmberWarn.copy(alpha = 0.10f))
                            .border(
                                1.dp,
                                ObsidianColors.AmberWarn.copy(alpha = 0.32f),
                                RoundedCornerShape(9.dp)
                            )
                            .padding(horizontal = 9.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = ObsidianColors.AmberWarn,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = tweak.warningNote,
                            fontSize = 11.sp,
                            color = ObsidianColors.AmberWarn,
                            lineHeight = 14.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryIconPill(
    label: String,
    icon: ImageVector,
    accent: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val bg by animateColorAsState(
        targetValue = if (selected) accent.copy(alpha = 0.22f) else ObsidianColors.SurfaceGlass,
        animationSpec = HyperMotion.ColorSpec,
        label = "catBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) accent.copy(alpha = 0.72f) else ObsidianColors.BorderSubtle,
        animationSpec = HyperMotion.ColorSpec,
        label = "catBorder"
    )
    val iconTint by animateColorAsState(
        targetValue = if (selected) accent else ObsidianColors.TextSecondary,
        animationSpec = HyperMotion.ColorSpec,
        label = "catIconTint"
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) accent else ObsidianColors.TextPrimary,
        animationSpec = HyperMotion.ColorSpec,
        label = "catTextColor"
    )
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.04f else 1f,
        animationSpec = HyperMotion.PressSpring,
        label = "catScale"
    )
    Row(
        modifier = Modifier
            .tactilePressScale()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(width = 1.dp, color = borderColor, shape = RoundedCornerShape(12.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                if (!selected) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                onClick()
            }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = textColor
        )
    }
}

private fun categoryVisuals(cat: TweakCategory): Triple<ImageVector, String, Color> = when (cat) {
    TweakCategory.BLE_ECOSYSTEM -> Triple(Icons.Rounded.BluetoothDisabled, "BLE", ObsidianColors.CyanNeon)
    TweakCategory.NETWORK_DNS -> Triple(Icons.Rounded.Wifi, "Red y 5G", ObsidianColors.CobaltElectric)
    TweakCategory.TELEMETRY_AI -> Triple(Icons.Rounded.PrivacyTip, "Privacidad", ObsidianColors.EmeraldCool)
    TweakCategory.DISPLAY_UX -> Triple(Icons.Rounded.Speed, "Fluidez", ObsidianColors.VioletCyber)
    TweakCategory.ANDROID_ENGINE -> Triple(Icons.Rounded.BatteryChargingFull, "Motor", ObsidianColors.AmberWarn)
}
