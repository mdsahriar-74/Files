package com.mdsahriar.files.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val LiquidGlassColorScheme = darkColorScheme(
    primary = AccentBlue,
    onPrimary = GlassBase,
    secondary = AccentCyan,
    onSecondary = GlassBase,
    tertiary = AccentViolet,
    background = GlassBase,
    onBackground = TextPrimary,
    surface = GlassSurface,
    onSurface = TextPrimary,
    surfaceVariant = GlassSurfaceHigh,
    onSurfaceVariant = TextSecondary,
    outline = TextTertiary,
    outlineVariant = GlassBorder
)

@Composable
fun FilesTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LiquidGlassColorScheme,
        typography = FilesTypography,
        content = content
    )
}
