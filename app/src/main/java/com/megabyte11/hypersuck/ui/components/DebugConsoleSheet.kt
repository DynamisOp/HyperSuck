package com.megabyte11.hypersuck.ui.components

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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.megabyte11.hypersuck.core.debug.DebugLogger
import com.megabyte11.hypersuck.core.debug.LogLevel
import com.megabyte11.hypersuck.ui.theme.ObsidianColors

/**
 * Hidden 3-tap Diagnostics & Debug Log Console.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DebugConsoleSheet(
    diagnosticsLine: String,
    onRunSelfTest: () -> Unit,
    onForceDirectEngine: () -> Unit,
    onDismiss: () -> Unit
) {
    val entries by DebugLogger.entries.collectAsStateWithLifecycle()
    val clipboard = LocalClipboardManager.current
    var copiedNotice by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ObsidianColors.BgElevated,
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 380.dp, max = 600.dp)
                .padding(horizontal = 16.dp)
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Terminal, contentDescription = null, tint = ObsidianColors.CyanNeon)
                    Spacer(Modifier.width(8.dp))
                    Text("Consola de Depuración Oculta", style = MaterialTheme.typography.titleMedium, color = ObsidianColors.CyanNeon)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Cerrar", tint = ObsidianColors.TextSecondary)
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(ObsidianColors.BgDeep)
                    .border(1.dp, ObsidianColors.BorderSubtle, RoundedCornerShape(10.dp))
                    .padding(10.dp)
            ) {
                Text(
                    text = diagnosticsLine,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = ObsidianColors.EmeraldCool
                )
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedButton(
                    onClick = onForceDirectEngine,
                    border = BorderStroke(1.dp, ObsidianColors.CyanNeon.copy(alpha = 0.6f)),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(8.dp)
                ) { Text("Forzar Direct", fontSize = 11.sp, color = ObsidianColors.CyanNeon) }

                OutlinedButton(
                    onClick = onRunSelfTest,
                    border = BorderStroke(1.dp, ObsidianColors.VioletCyber.copy(alpha = 0.6f)),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(8.dp)
                ) { Text("Test id", fontSize = 11.sp, color = ObsidianColors.VioletCyber) }

                OutlinedButton(
                    onClick = {
                        clipboard.setText(AnnotatedString("$diagnosticsLine\n\n${DebugLogger.exportAllText()}"))
                        copiedNotice = true
                    },
                    border = BorderStroke(1.dp, ObsidianColors.EmeraldCool.copy(alpha = 0.6f)),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(8.dp)
                ) { Text(if (copiedNotice) "Copiado" else "Copiar", fontSize = 11.sp, color = ObsidianColors.EmeraldCool) }

                OutlinedButton(
                    onClick = { DebugLogger.clear() },
                    border = BorderStroke(1.dp, ObsidianColors.CoralDanger.copy(alpha = 0.5f)),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(8.dp)
                ) { Text("Limpiar", fontSize = 11.sp, color = ObsidianColors.CoralDanger) }
            }

            Spacer(Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ObsidianColors.BgDeep)
                    .border(1.dp, ObsidianColors.BorderSubtle, RoundedCornerShape(12.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(entries.reversed()) { entry ->
                    val color = when (entry.level) {
                        LogLevel.OK -> ObsidianColors.EmeraldCool
                        LogLevel.WARN -> ObsidianColors.AmberWarn
                        LogLevel.ERROR -> ObsidianColors.CoralDanger
                        LogLevel.CMD -> ObsidianColors.CyanNeon
                        LogLevel.INFO -> ObsidianColors.TextSecondary
                    }
                    Text(
                        text = entry.formatLine(),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        lineHeight = 14.sp,
                        fontWeight = if (entry.level == LogLevel.ERROR) FontWeight.Bold else FontWeight.Normal,
                        color = color
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}
