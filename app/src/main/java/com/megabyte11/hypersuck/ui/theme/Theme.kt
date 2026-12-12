package com.megabyte11.hypersuck.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val ObsidianColorScheme = darkColorScheme(
    primary = ObsidianColors.CyanNeon,
    onPrimary = ObsidianColors.BgDeep,
    secondary = ObsidianColors.VioletCyber,
    onSecondary = ObsidianColors.TextPrimary,
    tertiary = ObsidianColors.CobaltElectric,
    background = ObsidianColors.BgDeep,
    onBackground = ObsidianColors.TextPrimary,
    surface = ObsidianColors.BgElevated,
    onSurface = ObsidianColors.TextPrimary,
    surfaceVariant = ObsidianColors.SurfaceGlass,
    onSurfaceVariant = ObsidianColors.TextSecondary,
    error = ObsidianColors.CoralDanger,
    outline = ObsidianColors.BorderSubtle
)

@Composable
fun HyperSuckTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ObsidianColorScheme,
        typography = HyperSuckTypography,
        content = content
    )
}
