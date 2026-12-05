package com.noshorts.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val NoShortsRed = Color(0xFFFF3D3D)
val SurfaceDark = Color(0xFF0F0F0F)
val SurfaceRaised = Color(0xFF1C1C1E)
val TextDim = Color(0xFFA5A5A8)

private val DarkColors = darkColorScheme(
    primary = NoShortsRed,
    onPrimary = Color.White,
    background = SurfaceDark,
    onBackground = Color.White,
    surface = SurfaceDark,
    onSurface = Color.White,
    surfaceVariant = SurfaceRaised,
    onSurfaceVariant = TextDim,
    secondary = SurfaceRaised,
    onSecondary = Color.White
)

@Composable
fun NoShortsTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        content = content
    )
}
