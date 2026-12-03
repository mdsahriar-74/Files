package com.sahriar.files.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.sahriar.files.ui.theme.GlassBlue
import com.sahriar.files.ui.theme.GlassCyan
import com.sahriar.files.ui.theme.GlassPurple

/**
 * Animated "liquid" gradient backdrop: deep night-blue base with slowly
 * drifting color blobs that glass surfaces refract on top of.
 */
@Composable
fun GlassBackground(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "liquid")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(14000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "drift"
    )

    Box(
        modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF070B22),
                        Color(0xFF101638),
                        Color(0xFF070B22)
                    )
                )
            )
    )
    Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawCircle(
            brush = Brush.radialGradient(
                listOf(GlassPurple.copy(alpha = 0.30f), Color.Transparent)
            ),
            radius = w * 0.55f,
            center = Offset(w * (0.15f + 0.08f * drift), h * 0.18f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                listOf(GlassCyan.copy(alpha = 0.22f), Color.Transparent)
            ),
            radius = w * 0.60f,
            center = Offset(w * (0.85f - 0.08f * drift), h * 0.45f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                listOf(GlassBlue.copy(alpha = 0.25f), Color.Transparent)
            ),
            radius = w * 0.50f,
            center = Offset(w * (0.50f + 0.06f * drift), h * (0.90f - 0.05f * drift))
        )
    }
}
