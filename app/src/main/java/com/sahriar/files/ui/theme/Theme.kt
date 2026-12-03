package com.sahriar.files.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val LiquidGlassColorScheme = darkColorScheme(
    primary = GlassCyan,
    onPrimary = NightBlue,
    secondary = GlassPurple,
    onSecondary = NightBlue,
    tertiary = GlassBlue,
    background = NightBlue,
    onBackground = FrostedWhite,
    surface = DeepSpace,
    onSurface = FrostedWhite,
    surfaceVariant = DeepSpaceLight,
    onSurfaceVariant = Mist,
    error = Rose,
    onError = NightBlue
)

@Composable
fun FilesTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LiquidGlassColorScheme,
        typography = AppTypography,
        content = content
    )
}
