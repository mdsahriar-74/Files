package com.sahriar.files.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LiquidGlassColorScheme = darkColorScheme(
    primary = GlassPrimary,
    onPrimary = Color(0xFF0B1020),
    primaryContainer = GlassPrimaryDim,
    onPrimaryContainer = Color(0xFFE7ECFF),
    secondary = GlassSecondary,
    onSecondary = Color(0xFF0B1020),
    tertiary = GlassTertiary,
    onTertiary = Color(0xFF0B1020),
    background = GlassBackground,
    onBackground = GlassOnSurface,
    surface = GlassSurface,
    onSurface = GlassOnSurface,
    surfaceVariant = GlassSurfaceDim,
    onSurfaceVariant = GlassOnSurfaceDim,
    outline = GlassOutline,
    error = GlassError,
    onError = Color(0xFF2B0A10)
)

val GlassShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun FilesTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LiquidGlassColorScheme,
        shapes = GlassShapes,
        content = content
    )
}
