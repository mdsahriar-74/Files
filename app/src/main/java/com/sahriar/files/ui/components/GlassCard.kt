package com.sahriar.files.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sahriar.files.ui.theme.GlassOnSurface
import com.sahriar.files.ui.theme.GlassPrimary
import com.sahriar.files.ui.theme.GlassSurfaceBright

/**
 * Liquid Glass surface: translucent panel with a light rim,
 * top specular highlight, and subtle inner sheen.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    contentAlignment: Alignment = Alignment.Center,
    containerColor: Color = Color(0x33FFFFFF),
    border: BorderStroke? = BorderStroke(1.dp, Color(0x22FFFFFF)),
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .graphicsLayer {
                // Slight translucency so backdrop orbs show through
                alpha = 0.98f
            }
            .clip(RoundedCornerShape(cornerRadius))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        containerColor,
                        containerColor.copy(alpha = containerColor.alpha * 0.6f)
                    )
                ),
                shape = RoundedCornerShape(cornerRadius)
            )
            .drawBehind {
                // Top specular highlight for the "glass" feel
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0x33FFFFFF),
                            Color(0x00FFFFFF)
                        ),
                        start = androidx.compose.ui.geometry.Offset(0f, 0f),
                        end = androidx.compose.ui.geometry.Offset(size.width, size.height * 0.35f)
                    )
                )
                // Bottom glow reflection
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0x00FFFFFF),
                            Color(0x14FFFFFF)
                        ),
                        start = androidx.compose.ui.geometry.Offset(0f, size.height * 0.7f),
                        end = androidx.compose.ui.geometry.Offset(0f, size.height)
                    )
                    ,
                    size = androidx.compose.ui.geometry.Size(size.width, size.height * 0.3f),
                    topLeft = androidx.compose.ui.geometry.Offset(0f, size.height * 0.7f)
                )
            },
        contentAlignment = contentAlignment
    ) {
        if (border != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Transparent, RoundedCornerShape(cornerRadius))
                    .drawBehind {
                        // Draw border ring manually for a precise glass rim
                        drawRoundRect(
                            color = Color(0x22FFFFFF),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(cornerRadius.toPx(), cornerRadius.toPx()),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx())
                        )
                    }
            )
        }
        Box(modifier = Modifier.padding(0.dp)) {
            content()
        }
    }
}

/**
 * Small frosted chip used for labels and metadata.
 */
@Composable
fun GlassChip(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = GlassPrimary
) {
    GlassCard(
        modifier = modifier,
        cornerRadius = 12.dp,
        containerColor = color.copy(alpha = 0.18f)
    ) {
        androidx.compose.material3.Text(
            text = text,
            color = GlassOnSurface,
            style = MaterialTheme.typography.labelLarge
        )
    }
}
