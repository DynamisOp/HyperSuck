package com.megabyte11.hypersuck.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Unified 120 FPS motion curves for HyperSuck's Obsidian Glass UI.
 */
object HyperMotion {
    val SlideSpring = spring<Dp>(dampingRatio = 0.76f, stiffness = 440f)
    val SwitchSpring = spring<Dp>(dampingRatio = 0.62f, stiffness = 520f)
    val PressSpring = spring<Float>(dampingRatio = 0.65f, stiffness = 620f)
    val RevealSpring = spring<Float>(dampingRatio = 0.82f, stiffness = 360f)
    val ColorSpec = tween<Color>(durationMillis = 260, easing = FastOutSlowInEasing)
}

/**
 * Adds crisp spring compression feedback on touch down without consuming pointer events,
 * so native ripples and click handlers continue working untouched.
 */
fun Modifier.tactilePressScale(
    enabled: Boolean = true,
    pressedScale: Float = 0.96f
): Modifier = composed {
    var isPressed by remember(enabled) { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) pressedScale else 1f,
        animationSpec = HyperMotion.PressSpring,
        label = "tactileScale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .pointerInput(enabled) {
            if (!enabled) {
                isPressed = false
                return@pointerInput
            }
            awaitPointerEventScope {
                while (true) {
                    awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    isPressed = true
                    waitForUpOrCancellation(pass = PointerEventPass.Initial)
                    isPressed = false
                }
            }
        }
}

/**
 * Live status beacon with expanding halo pulse only while [active] is true.
 */
@Composable
fun PulseDot(
    color: Color,
    active: Boolean = true,
    size: Dp = 8.dp
) {
    if (!active) {
        Canvas(modifier = Modifier.size(size)) {
            drawCircle(color = color, radius = this.size.minDimension / 2f)
        }
        return
    }

    val transition = rememberInfiniteTransition(label = "pulseDot")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseProgress"
    )

    Box(
        modifier = Modifier.size(size * 2.1f),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val baseR = (this.size.minDimension / 2.1f) * 0.5f
            val haloR = baseR * (1f + progress * 1.15f)
            val haloAlpha = (1f - progress) * 0.52f
            drawCircle(color = color.copy(alpha = haloAlpha), radius = haloR)
            drawCircle(color = color, radius = baseR)
        }
    }
}

/**
 * Rolls updated telemetry numbers smoothly vertically without layout jumps.
 */
@Composable
fun AnimatedMetricValue(
    text: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier
) {
    AnimatedContent(
        targetState = text,
        transitionSpec = {
            (slideInVertically(tween(220, easing = FastOutSlowInEasing)) { it / 3 } + fadeIn(tween(220))) togetherWith
                (slideOutVertically(tween(150)) { -it / 3 } + fadeOut(tween(150))) using
                SizeTransform(clip = false)
        },
        modifier = modifier,
        label = "metricRoll"
    ) { valueText ->
        Text(
            text = valueText,
            style = style,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
