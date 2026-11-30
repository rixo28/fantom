package com.fantom.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val FantomYellow = Color(0xFFFFFC00)
val SurfaceDark = Color(0xFF121212)
val SurfaceDarker = Color(0xFF0A0A0A)
val BubbleOut = Color(0xFF2E7DFF)
val BubbleIn = Color(0xFF262626)

private val DarkColors = darkColorScheme(
    primary = FantomYellow,
    onPrimary = Color.Black,
    background = SurfaceDark,
    onBackground = Color.White,
    surface = SurfaceDark,
    onSurface = Color.White,
    surfaceVariant = SurfaceDarker,
    onSurfaceVariant = Color(0xFFB8B8B8),
    secondary = BubbleOut,
    onSecondary = Color.White
)

@Composable
fun FantomTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        content = content
    )
}
