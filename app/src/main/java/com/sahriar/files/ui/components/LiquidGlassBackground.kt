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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.sahriar.files.ui.theme.GlassAccent
import com.sahriar.files.ui.theme.GlassBackground
import com.sahriar.files.ui.theme.GlassPrimary
import com.sahriar.files.ui.theme.GlassSecondary
import com.sahriar.files.ui.theme.GlassTertiary
import kotlin.math.PI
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
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 24_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "drift"
    )

    Box(modifier = modifier.fillMaxSize().background(GlassBackground)) {
        GlassOrb(
            color = GlassPrimary.copy(alpha = 0.50f),
            sizeDp = 300.dp,
            alignment = Alignment.TopStart,
            driftX = 36f * cos(drift),
            driftY = 28f * sin(drift)
        )
        GlassOrb(
            color = GlassTertiary.copy(alpha = 0.40f),
            sizeDp = 260.dp,
            alignment = Alignment.TopEnd,
            driftX = 30f * cos(drift + 1.1f),
            driftY = 24f * sin(drift + 1.1f)
        )
        GlassOrb(
            color = GlassSecondary.copy(alpha = 0.35f),
            sizeDp = 280.dp,
            alignment = Alignment.BottomStart,
            driftX = 32f * cos(drift + 2.2f),
            driftY = 26f * sin(drift + 2.2f)
        )
        GlassOrb(
            color = GlassAccent.copy(alpha = 0.28f),
            sizeDp = 220.dp,
            alignment = Alignment.BottomEnd,
            driftX = 28f * cos(drift + 3.3f),
            driftY = 22f * sin(drift + 3.3f)
        )
        // Soft vignette so foreground content stays readable
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0x00101838),
                            Color(0x990B1020)
                        )
                    )
                )
        )
    }
}

@Composable
private fun GlassOrb(
    color: Color,
    sizeDp: androidx.compose.ui.unit.Dp,
    alignment: Alignment,
    driftX: Float,
    driftY: Float
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .blur(70.dp),
        contentAlignment = alignment
    ) {
        Box(
            modifier = Modifier
                .offset(x = driftX.dp, y = driftY.dp)
                .size(sizeDp)
                .background(color, CircleShape)
        )
    }
}
