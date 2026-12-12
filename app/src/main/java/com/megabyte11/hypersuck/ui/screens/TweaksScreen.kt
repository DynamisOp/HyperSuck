package com.megabyte11.hypersuck.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import com.megabyte11.hypersuck.domain.catalog.VerifiedTweaksCatalog
import com.megabyte11.hypersuck.domain.model.InfoDialogContent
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
                title = "Energía, Radio y Telemetría",
                subtitle = "${VerifiedTweaksCatalog.allTweaks.size} ajustes verificados en HyperOS 4 (cero placebos)",
                accent = ObsidianColors.CobaltElectric
            )
        }

        // Category Filter Row
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("Todos", fontSize = 12.sp) }
                    )
                }
                items(TweakCategory.entries) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat.title, fontSize = 12.sp) }
                    )
                }
            }
        }

        // Private DNS & Screen Timeout Smart Home Control Card
        item {
            ObsidianGlassCard(accentBorder = ObsidianColors.CyanNeon.copy(alpha = 0.5f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("DNS Privado Bloqueador", style = MaterialTheme.typography.titleMedium)
                    InfoIconButton(onClick = {
                        onShowInfo(
                            InfoDialogContent(
                                title = "DNS Privado (AdGuard / Cloudflare)",
                                whatItDoes = "Filtra anuncios y rastreadores dentro de apps y navegador directamente por DNS cifrado (DoT), sin gastar batería en una VPN local.",
                                whatItAffects = "Si un Wi-Fi público tiene portal cautivo (hotel/aeropuerto), ponlo en 'Off' 1 minuto para iniciar sesión y luego vuelve a AdGuard.",
                                howToRevert = "Toca el botón 'Off' aquí mismo."
                            )
                        )
                    })
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val isAdguard = state.telemetry.privateDnsMode == "hostname" &&
                        state.telemetry.privateDnsHost.contains("adguard")
                    val isCf = state.telemetry.privateDnsMode == "hostname" &&
                        state.telemetry.privateDnsHost.contains("cloudflare")
                    val isOff = state.telemetry.privateDnsMode == "off"

                    FilterChip(
                        selected = isAdguard,
                        enabled = connected && !state.isBusy,
                        onClick = { onSetPrivateDns("hostname", "dns.adguard-dns.com") },
                        label = { Text("AdGuard DNS", fontSize = 12.sp) }
                    )
                    FilterChip(
                        selected = isCf,
                        enabled = connected && !state.isBusy,
                        onClick = { onSetPrivateDns("hostname", "1dot1dot1dot1.cloudflare-dns.com") },
                        label = { Text("Cloudflare", fontSize = 12.sp) }
                    )
                    FilterChip(
                        selected = isOff,
                        enabled = connected && !state.isBusy,
                        onClick = { onSetPrivateDns("off", "") },
                        label = { Text("Off", fontSize = 12.sp) }
                    )
                }

                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = ObsidianColors.BorderSubtle.copy(alpha = 0.4f))
                Spacer(Modifier.height(10.dp))

                Text("Suspensión de Pantalla AMOLED", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(60_000 to "1 min", 120_000 to "2 min", 300_000 to "5 min").forEach { (ms, label) ->
                        FilterChip(
                            selected = state.telemetry.screenTimeoutMs == ms,
                            enabled = connected && !state.isBusy,
                            onClick = { onSetScreenTimeout(ms) },
                            label = { Text(label, fontSize = 12.sp) }
                        )
                    }
                }
            }
        }

        // All Verified Tweaks
        items(itemsToShow, key = { it.id }) { tweak ->
            val isOn = state.tweakStates[tweak.id] == true
            ObsidianGlassCard(
                accentBorder = if (isOn) ObsidianColors.CyanNeon.copy(alpha = 0.55f) else ObsidianColors.BorderSubtle
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(tweak.title, style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(2.dp))
                        Text(tweak.shortDesc, style = MaterialTheme.typography.bodySmall)
                        if (tweak.resetsOnReboot) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "HyperOS lo resetea al reiniciar · Cubierto por Post-Reinicio",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ObsidianColors.AmberWarn
                            )
                        }
                    }
                    InfoIconButton(onClick = {
                        onShowInfo(
                            InfoDialogContent(
                                title = tweak.title,
                                whatItDoes = tweak.detailedInfo,
                                whatItAffects = tweak.impactNote,
                                howToRevert = tweak.revertNote
                            )
                        )
                    })
                    Spacer(Modifier.width(4.dp))
                    ObsidianGlowSwitch(
                        checked = isOn,
                        enabled = connected && !state.isBusy,
                        onCheckedChange = { enable -> onToggleTweak(tweak, enable) }
                    )
                }
            }
        }
    }
}
