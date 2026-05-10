package com.lumino.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Navy = Color(0xFF0D1B2A)
val Gold = Color(0xFFC9A84C)
val LuminoSurface = Color(0xFFF5F0E8)

private val LuminoColorScheme = lightColorScheme(
    primary = Navy,
    onPrimary = LuminoSurface,
    primaryContainer = Color(0xFF1E3550),
    onPrimaryContainer = LuminoSurface,
    secondary = Gold,
    onSecondary = Navy,
    secondaryContainer = Color(0xFFEEDFA8),
    onSecondaryContainer = Navy,
    background = LuminoSurface,
    onBackground = Navy,
    surface = LuminoSurface,
    onSurface = Navy,
    surfaceVariant = Color(0xFFE8E0D0),
    onSurfaceVariant = Color(0xFF6B6355),
    outline = Color(0xFFBFB8A8),
)

@Composable
fun LuminoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LuminoColorScheme,
        content = content,
    )
}
