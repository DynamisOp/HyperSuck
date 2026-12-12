package com.megabyte11.hypersuck.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.megabyte11.hypersuck.ui.theme.ObsidianColors

enum class AppTab(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val accent: Color
) {
    DASHBOARD("dashboard", "Inicio", Icons.Rounded.SpaceDashboard, ObsidianColors.CyanNeon),
    DEBLOAT("debloat", "Debloat", Icons.Rounded.CleaningServices, ObsidianColors.EmeraldCool),
    TWEAKS("tweaks", "Ajustes", Icons.Rounded.Tune, ObsidianColors.CobaltElectric),
    CONTAINMENT("apps", "Apps", Icons.Rounded.AcUnit, ObsidianColors.CyanNeon),
    GAMING("gaming", "Gaming", Icons.Rounded.SportsEsports, ObsidianColors.VioletCyber),
    MAINTENANCE("storage", "Disco", Icons.Rounded.Memory, ObsidianColors.AmberWarn)
}

@Composable
fun ObsidianBottomNavBar(
    currentTab: AppTab,
    onSelect: (AppTab) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(ObsidianColors.SurfaceGlassStrong)
            .border(1.dp, ObsidianColors.BorderSubtle, RoundedCornerShape(20.dp))
            .padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppTab.entries.forEach { tab ->
            val selected = tab == currentTab
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (selected) tab.accent.copy(alpha = 0.16f) else Color.Transparent)
                    .clickable { onSelect(tab) }
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = tab.icon,
                    contentDescription = tab.label,
                    tint = if (selected) tab.accent else ObsidianColors.TextMuted,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = tab.label,
                    fontSize = 10.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) tab.accent else ObsidianColors.TextMuted,
                    maxLines = 1
                )
            }
        }
    }
}
