package com.megabyte11.hypersuck.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.megabyte11.hypersuck.domain.model.InfoDialogContent
import com.megabyte11.hypersuck.domain.model.TelemetrySample
import com.megabyte11.hypersuck.ui.theme.ObsidianColors
import com.megabyte11.hypersuck.ui.theme.TabularMetricStyle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class ChartMetric(val label: String, val unit: String) {
    RAM("RAM libre", "GB"),
    TEMP("Batería", "°C"),
    SERVICES("Servicios", "")
}

@Composable
fun ObsidianBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        ObsidianColors.BgMid,
                        ObsidianColors.BgDeep,
                        Color(0xFF040811)
                    )
                )
            )
    ) {
        // Subtle ambient Smart Home radial glow at top edge
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ObsidianColors.CobaltElectric.copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.18f, size.height * 0.08f),
                    radius = size.width * 0.85f
                ),
                radius = size.width * 0.85f,
                center = Offset(size.width * 0.18f, size.height * 0.08f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ObsidianColors.VioletCyber.copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.90f, size.height * 0.35f),
                    radius = size.width * 0.65f
                ),
                radius = size.width * 0.65f,
                center = Offset(size.width * 0.90f, size.height * 0.35f)
            )
        }
        content()
    }
}

@Composable
fun ObsidianGlassCard(
    modifier: Modifier = Modifier,
    accentBorder: Color = ObsidianColors.BorderSubtle,
    cornerRadius: Dp = 16.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val baseModifier = modifier
        .clip(shape)
        .background(
            Brush.linearGradient(
                colors = listOf(
                    ObsidianColors.SurfaceGlassStrong,
                    ObsidianColors.SurfaceGlass
                )
            )
        )
        .border(
            width = 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    accentBorder.copy(alpha = 0.7f),
                    ObsidianColors.BorderSubtle.copy(alpha = 0.35f)
                )
            ),
            shape = shape
        )
        .let { if (onClick != null) it.clickable(onClick = onClick) else it }

    Column(
        modifier = baseModifier.padding(14.dp),
        content = content
    )
}

/**
 * Smart Home inspired glowing electric cyan toggle switch.
 */
@Composable
fun ObsidianGlowSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true,
    activeColor: Color = ObsidianColors.CyanNeon
) {
    val trackColor by animateColorAsState(
        targetValue = if (checked) activeColor.copy(alpha = 0.28f) else ObsidianColors.BgDeep,
        animationSpec = tween(180),
        label = "track"
    )
    val borderColor by animateColorAsState(
        targetValue = if (checked) activeColor else ObsidianColors.BorderSubtle,
        animationSpec = tween(180),
        label = "border"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 2.dp,
        animationSpec = tween(180),
        label = "thumb"
    )

    Box(
        modifier = Modifier
            .width(48.dp)
            .height(26.dp)
            .clip(CircleShape)
            .background(trackColor)
            .border(1.dp, borderColor, CircleShape)
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .padding(2.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(20.dp)
                .clip(CircleShape)
                .background(
                    if (checked) Brush.linearGradient(listOf(activeColor, ObsidianColors.CobaltElectric))
                    else Brush.linearGradient(listOf(ObsidianColors.TextMuted, ObsidianColors.TextMuted))
                )
        )
    }
}

@Composable
fun InfoIconButton(
    onClick: () -> Unit,
    tint: Color = ObsidianColors.TextSecondary
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(32.dp)
    ) {
        Icon(
            imageVector = Icons.Outlined.Info,
            contentDescription = "Información",
            tint = tint,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
fun MetricTile(
    title: String,
    value: String,
    subValue: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onInfoClick: (() -> Unit)? = null
) {
    ObsidianGlassCard(
        modifier = modifier,
        accentBorder = accent.copy(alpha = 0.55f),
        cornerRadius = 16.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            }
            if (onInfoClick != null) {
                InfoIconButton(onClick = onInfoClick, tint = ObsidianColors.TextMuted)
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(text = value, style = TabularMetricStyle, color = ObsidianColors.TextPrimary, maxLines = 1)
        Spacer(Modifier.height(2.dp))
        Text(text = title, style = MaterialTheme.typography.labelMedium, color = ObsidianColors.TextSecondary, maxLines = 1)
        Text(
            text = subValue,
            style = MaterialTheme.typography.bodySmall,
            color = accent.copy(alpha = 0.9f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Mascot slot that displays the user's PNG drawable cleanly without harsh frames.
 */
@Composable
fun MascotSlot(
    @DrawableRes drawableRes: Int,
    slotLabel: String,
    size: Dp = 94.dp,
    accent: Color = ObsidianColors.CyanNeon
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.30f),
                        Color(0xFF15294D),
                        ObsidianColors.BgDeep
                    )
                )
            )
            .border(1.2.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(20.dp)),
        contentAlignment = Alignment.BottomCenter
    ) {
        Crossfade(
            targetState = drawableRes,
            animationSpec = tween(260),
            label = "mascotCrossfade"
        ) { targetRes ->
            Image(
                painter = painterResource(id = targetRes),
                contentDescription = slotLabel,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

/**
 * Real labeled Area-Line Telemetry Chart (RAM GB / Battery °C / Running Services)
 * with explicit Y-axis min/mid/max scale, X-axis timestamps, and live session delta.
 * Never shows fake data when fewer than 2 real samples exist.
 */
@Composable
fun TelemetryAreaChart(
    samples: List<TelemetrySample>,
    metric: ChartMetric,
    modifier: Modifier = Modifier
) {
    val timeFmt = SimpleDateFormat("HH:mm:ss", Locale.US)

    fun extract(s: TelemetrySample): Float = when (metric) {
        ChartMetric.RAM -> s.ramAvailableMb / 1024f
        ChartMetric.TEMP -> s.batteryTempC
        ChartMetric.SERVICES -> s.runningServices.toFloat()
    }

    fun formatVal(v: Float): String = when (metric) {
        ChartMetric.RAM -> "${"%.1f".format(v)} GB"
        ChartMetric.TEMP -> "${"%.1f".format(v)}°"
        ChartMetric.SERVICES -> "${v.toInt()}"
    }

    val lineAccent = when (metric) {
        ChartMetric.RAM -> ObsidianColors.CyanNeon
        ChartMetric.TEMP -> ObsidianColors.AmberWarn
        ChartMetric.SERVICES -> ObsidianColors.VioletCyber
    }

    if (samples.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(126.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(ObsidianColors.BgDeep.copy(alpha = 0.55f))
                .border(1.dp, ObsidianColors.BorderSubtle.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Conecta Shizuku para graficar lecturas reales de esta sesión",
                style = MaterialTheme.typography.bodySmall,
                color = ObsidianColors.TextMuted
            )
        }
        return
    }

    val rawValues = samples.map { extract(it) }
    val plotValues = if (rawValues.size == 1) listOf(rawValues.first(), rawValues.first()) else rawValues
    val actualMin = plotValues.minOrNull() ?: 0f
    val actualMax = plotValues.maxOrNull() ?: 1f
    val padding = when (metric) {
        ChartMetric.RAM -> 0.4f
        ChartMetric.TEMP -> 1.5f
        ChartMetric.SERVICES -> 8f
    }
    val minAxis = (actualMin - padding).coerceAtLeast(0f)
    val maxAxis = (actualMax + padding).coerceAtLeast(minAxis + 1f)
    val midAxis = (minAxis + maxAxis) / 2f

    val delta = rawValues.last() - rawValues.first()
    val deltaText = when {
        rawValues.size < 2 -> "Actual: ${formatVal(rawValues.last())} · Esperando 2ª lectura (8 s)..."
        else -> {
            val sign = if (delta >= 0f) "+" else ""
            val formattedDelta = when (metric) {
                ChartMetric.RAM -> "$sign${"%.2f".format(delta)} GB"
                ChartMetric.TEMP -> "$sign${"%.1f".format(delta)} °C"
                ChartMetric.SERVICES -> "$sign${delta.toInt()}"
            }
            "Actual: ${formatVal(rawValues.last())} · Cambio en sesión: $formattedDelta"
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = deltaText,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = lineAccent
        )
        Spacer(Modifier.height(6.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(114.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Real Y-axis labels
            Column(
                modifier = Modifier
                    .width(46.dp)
                    .fillMaxHeight()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End
            ) {
                Text(formatVal(maxAxis), fontSize = 10.sp, color = ObsidianColors.TextMuted)
                Text(formatVal(midAxis), fontSize = 10.sp, color = ObsidianColors.TextMuted)
                Text(formatVal(minAxis), fontSize = 10.sp, color = ObsidianColors.TextMuted)
            }
            Spacer(Modifier.width(8.dp))

            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                val w = size.width
                val h = size.height
                val padTop = 8f
                val padBottom = 8f
                val usableH = (h - padTop - padBottom).coerceAtLeast(1f)

                for (i in 0..2) {
                    val gy = padTop + usableH * (i / 2f)
                    drawLine(
                        color = ObsidianColors.BorderSubtle.copy(alpha = 0.45f),
                        start = Offset(0f, gy),
                        end = Offset(w, gy),
                        strokeWidth = 1f
                    )
                }

                val coords = plotValues.mapIndexed { idx, v ->
                    val x = (idx.toFloat() / (plotValues.size - 1)) * w
                    val norm = ((v - minAxis) / (maxAxis - minAxis)).coerceIn(0f, 1f)
                    val y = padTop + usableH * (1f - norm)
                    Offset(x, y)
                }

                val linePath = Path().apply {
                    moveTo(coords.first().x, coords.first().y)
                    for (i in 1 until coords.size) {
                        val prev = coords[i - 1]
                        val curr = coords[i]
                        val midX = (prev.x + curr.x) / 2f
                        cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                    }
                }

                val fillPath = Path().apply {
                    addPath(linePath)
                    lineTo(coords.last().x, h)
                    lineTo(coords.first().x, h)
                    close()
                }

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            lineAccent.copy(alpha = 0.34f),
                            lineAccent.copy(alpha = 0.08f),
                            Color.Transparent
                        )
                    )
                )

                drawPath(
                    path = linePath,
                    brush = Brush.horizontalGradient(
                        listOf(ObsidianColors.CobaltElectric, lineAccent)
                    ),
                    style = Stroke(width = 4.2f, cap = StrokeCap.Round)
                )

                val last = coords.last()
                drawCircle(color = lineAccent.copy(alpha = 0.28f), radius = 11f, center = last)
                drawCircle(color = lineAccent, radius = 5f, center = last)
            }
        }

        // Real X-axis timestamps
        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 54.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = timeFmt.format(Date(samples.first().timestampMs)),
                fontSize = 10.sp,
                color = ObsidianColors.TextMuted
            )
            Text(
                text = "${samples.size} lecturas",
                fontSize = 10.sp,
                color = ObsidianColors.TextMuted
            )
            Text(
                text = timeFmt.format(Date(samples.last().timestampMs)),
                fontSize = 10.sp,
                color = ObsidianColors.TextMuted
            )
        }
    }
}

@Composable
fun SectionHeader(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color = ObsidianColors.CyanNeon,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(accent.copy(alpha = 0.16f))
                .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(21.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleLarge)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall)
        }
        if (trailing != null) trailing()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ObsidianInfoSheet(
    info: InfoDialogContent,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ObsidianColors.BgElevated,
        contentColor = ObsidianColors.TextPrimary,
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .navigationBarsPadding()
        ) {
            Text(
                text = info.title,
                style = MaterialTheme.typography.titleLarge,
                color = ObsidianColors.CyanNeon
            )
            Spacer(Modifier.height(14.dp))

            InfoBlock(label = "Qué hace", body = info.whatItDoes, accent = ObsidianColors.CyanNeon)
            Spacer(Modifier.height(10.dp))
            InfoBlock(label = "En qué afecta", body = info.whatItAffects, accent = ObsidianColors.AmberWarn)
            Spacer(Modifier.height(10.dp))
            InfoBlock(label = "Cómo se revierte", body = info.howToRevert, accent = ObsidianColors.EmeraldCool)

            Spacer(Modifier.height(18.dp))
            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ObsidianColors.CobaltElectric,
                    contentColor = ObsidianColors.TextPrimary
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Entendido", fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun InfoBlock(label: String, body: String, accent: Color) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(ObsidianColors.BgDeep.copy(alpha = 0.7f))
            .border(BorderStroke(1.dp, accent.copy(alpha = 0.35f)), RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Text(
            text = label.uppercase(),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = accent,
            letterSpacing = 0.6.sp
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = ObsidianColors.TextPrimary
        )
    }
}
