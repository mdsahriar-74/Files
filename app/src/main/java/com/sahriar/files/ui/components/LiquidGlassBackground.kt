package com.sahriar.files.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import kotlin.math.cos
import kotlin.math.sin

/**
 * Ambient animated backdrop behind the Liquid Glass UI:
 * drifting, heavily blurred color orbs over the deep background.
 */
@Composable
fun LiquidGlassBackground(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "glass-bg")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 24_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "drift"
    )

    val orb = @Composable { color: Color, radius: Float, cx: Float, cy: Float, phase: Float ->
        val x = cx + 0.08f * cos(drift + phase)
        val y = cy + 0.08f * sin(drift + phase)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .blur(90.dp)
        ) {
            Box(
                modifier = Modifier
                    .offset(x = (x * 1000).dp, y = (y * 1000).dp)
                    .size(radius.dp)
                    .background(color.copy(alpha = 0.55f), CircleShape)
            )
        }
    }

    Box(modifier = modifier.fillMaxSize().background(GlassBackground)) {
        orb(GlassPrimary.copy(alpha = 0.6f), 280f, 0.1f, 0.1f, 0f)
        orb(GlassTertiary.copy(alpha = 0.5f), 240f, 0.85f, 0.2f, 1.2f)
        orb(GlassSecondary.copy(alpha = 0.45f), 260f, 0.4f, 0.85f, 2.4f)
        orb(GlassAccent.copy(alpha = 0.35f), 200f, 0.75f, 0.8f, 3.8f)
        // Soft vignette so content stays readable
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0x33101838),
                            Color(0xCC0B1020)
                        ),
                        center = Offset(0.5f, 0.45f),
                        tileMode = TileMode.Clamp
                    )
                )
        )
    }
}

private val Any.dp: androidx.compose.ui.unit.Dp
    get() = androidx.compose.ui.unit.Dp(0f)
