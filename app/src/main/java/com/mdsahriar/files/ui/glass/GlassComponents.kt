package com.mdsahriar.files.ui.glass

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.unit.dp
import com.mdsahriar.files.ui.theme.GlassBorder
import com.mdsahriar.files.ui.theme.GlassBorderStrong
import com.mdsahriar.files.ui.theme.GlassHighlight
import com.mdsahriar.files.ui.theme.GlassSurface
import com.mdsahriar.files.ui.theme.GlassSurfaceHigh

/**
 * Core Liquid Glass design system primitives.
 *
 * Every surface in the app is built from frosted, translucent glass:
 * - soft inner fill with light leaking from the top,
 * - a 1px light border that brightens at the top edge,
 * - a sweeping specular highlight along the top of the pane.
 */

/** Ambient background: deep space gradient with soft colored glows. */
@Composable
fun LiquidGlassBackground(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF101C33),
                        Color(0xFF0B1220),
                        Color(0xFF070D18)
                    )
                )
            )
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x265FE3D8), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(size.width * 0.15f, size.height * 0.08f),
                        radius = size.maxDimension * 0.55f
                    ),
                    radius = size.maxDimension * 0.55f,
                    center = androidx.compose.ui.geometry.Offset(size.width * 0.15f, size.height * 0.08f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x267CC5FF), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(size.width * 0.85f, size.height * 0.18f),
                        radius = size.maxDimension * 0.5f
                    ),
                    radius = size.maxDimension * 0.5f,
                    center = androidx.compose.ui.geometry.Offset(size.width * 0.85f, size.height * 0.18f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x22B39DFF), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(size.width * 0.5f, size.height * 1.05f),
                        radius = size.maxDimension * 0.6f
                    ),
                    radius = size.maxDimension * 0.6f,
                    center = androidx.compose.ui.geometry.Offset(size.width * 0.5f, size.height * 1.05f)
                )
            }
    )
}

/**
 * The base glass pane. Draws a translucent frosted surface with a
 * gradient border and a specular highlight strip near the top edge.
 */
@Composable
fun GlassPane(
    modifier: Modifier = Modifier,
    cornerRadius: Int = 24,
    elevated: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius.dp)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.98f else 1f,
        animationSpec = tween(durationMillis = 160),
        label = "glassScale"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .clip(shape)
            .drawBehind {
                // Frosted fill with light leaking in from the top.
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = if (elevated) {
                            listOf(GlassSurfaceHigh.copy(alpha = 0.75f), GlassSurface.copy(alpha = 0.45f))
                        } else {
                            listOf(GlassSurfaceHigh.copy(alpha = 0.5f), GlassSurface.copy(alpha = 0.25f))
                        }
                    )
                )
                // Specular highlight sweep along the top edge.
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(GlassHighlight.copy(alpha = 0.20f), Color.Transparent),
                        startY = 0f,
                        endY = size.height * 0.22f
                    )
                )
                // Diagonal sheen for that wet-glass feel.
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color.White.copy(alpha = 0.04f), Color.Transparent, Color.White.copy(alpha = 0.03f)),
                        start = androidx.compose.ui.geometry.Offset(0f, size.height),
                        end = androidx.compose.ui.geometry.Offset(size.width, 0f),
                        tileMode = TileMode.Clamp
                    )
                )
                // Hairline border, brighter at the top-left.
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(GlassBorderStrong, GlassBorder, GlassBorderStrong),
                        start = androidx.compose.ui.geometry.Offset.Zero,
                        end = androidx.compose.ui.geometry.Offset(size.width, size.height)
                    ),
                    topLeft = androidx.compose.ui.geometry.Offset.Zero,
                    size = androidx.compose.ui.geometry.Size(size.width, 1.dp.toPx())
                )
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(GlassBorderStrong, GlassBorder, GlassBorderStrong),
                        start = androidx.compose.ui.geometry.Offset(size.width, 0f),
                        end = androidx.compose.ui.geometry.Offset(0f, size.height)
                    ),
                    topLeft = androidx.compose.ui.geometry.Offset(0f, size.height - 1.dp.toPx()),
                    size = androidx.compose.ui.geometry.Size(size.width, 1.dp.toPx())
                )
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(GlassBorderStrong, GlassBorder),
                        startY = 0f,
                        endY = size.height
                    ),
                    topLeft = androidx.compose.ui.geometry.Offset.Zero,
                    size = androidx.compose.ui.geometry.Size(1.dp.toPx(), size.height)
                )
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(GlassBorder, GlassBorderStrong),
                        startY = 0f,
                        endY = size.height
                    ),
                    topLeft = androidx.compose.ui.geometry.Offset(size.width - 1.dp.toPx(), 0f),
                    size = androidx.compose.ui.geometry.Size(1.dp.toPx(), size.height)
                )
            },
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

/** Compact pill-shaped glass chip used for search bar and toolbar segments. */
@Composable
fun GlassChip(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0x24FFFFFF), Color(0x10FFFFFF))
                )
            )
            .drawBehind {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(GlassBorderStrong, GlassBorder),
                        startY = 0f,
                        endY = size.height
                    ),
                    topLeft = androidx.compose.ui.geometry.Offset.Zero,
                    size = androidx.compose.ui.geometry.Size(size.width, 1.dp.toPx())
                )
            },
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}
