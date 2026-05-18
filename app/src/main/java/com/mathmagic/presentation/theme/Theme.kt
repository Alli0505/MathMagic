package com.mathmagic.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Purple700,
    onPrimary = Color.White,
    primaryContainer = Purple400,
    secondary = Pink500,
    onSecondary = Color.White,
    background = DeepPurple,
    onBackground = Color.White,
    surface = SurfaceAlpha08,
    onSurface = Color.White,
    surfaceVariant = SurfaceAlpha12,
    error = Red400,
    onError = Color.White,
)

@Composable
fun MathMagicTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content,
    )
}
