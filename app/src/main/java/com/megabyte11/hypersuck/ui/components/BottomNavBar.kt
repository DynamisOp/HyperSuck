package com.megabyte11.hypersuck.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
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
    val haptics = LocalHapticFeedback.current
    val tabs = AppTab.entries
    val selectedIndex = tabs.indexOf(currentTab).coerceAtLeast(0)
    val indicatorColor by animateColorAsState(
        targetValue = currentTab.accent,
        animationSpec = HyperMotion.ColorSpec,
        label = "navAccent"
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(ObsidianColors.SurfaceGlassStrong)
            .border(1.dp, ObsidianColors.BorderSubtle, RoundedCornerShape(20.dp))
            .padding(horizontal = 5.dp, vertical = 5.dp)
    ) {
        val slotWidth = maxWidth / tabs.size
        val indicatorOffset by animateDpAsState(
            targetValue = slotWidth * selectedIndex,
            animationSpec = HyperMotion.SlideSpring,
            label = "navSlideOffset"
        )

        // Single sliding glowing color capsule behind the active tab
        Box(
            modifier = Modifier
                .offset(x = indicatorOffset)
                .width(slotWidth)
                .height(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            indicatorColor.copy(alpha = 0.24f),
                            indicatorColor.copy(alpha = 0.08f)
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    color = indicatorColor.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(14.dp)
                ),
            contentAlignment = Alignment.TopCenter
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 3.dp)
                    .width(22.dp)
                    .height(2.5.dp)
                    .clip(CircleShape)
                    .background(indicatorColor)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEach { tab ->
                val selected = tab == currentTab
                val fg by animateColorAsState(
                    targetValue = if (selected) tab.accent else ObsidianColors.TextMuted,
                    animationSpec = HyperMotion.ColorSpec,
                    label = "tabFg"
                )
                val iconScale by animateFloatAsState(
                    targetValue = if (selected) 1.14f else 1f,
                    animationSpec = HyperMotion.PressSpring,
                    label = "tabScale"
                )
                val iconLift by animateDpAsState(
                    targetValue = if (selected) (-1.5).dp else 0.dp,
                    animationSpec = HyperMotion.SlideSpring,
                    label = "tabLift"
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            if (!selected) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelect(tab)
                            }
                        }
                        .padding(top = 4.dp, bottom = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label,
                        tint = fg,
                        modifier = Modifier
                            .offset(y = iconLift)
                            .graphicsLayer {
                                scaleX = iconScale
                                scaleY = iconScale
                            }
                            .size(20.dp)
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = tab.label,
                        fontSize = 10.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = fg,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
