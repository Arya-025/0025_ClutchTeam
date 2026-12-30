package com.example.clutchteam.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Warna mengikuti rancangan mockup: gelap dengan aksen ungu dan cyan
private val ClutchColors = darkColorScheme(
    primary = Color(0xFF6D4AFF),
    onPrimary = Color.White,
    secondary = Color(0xFF22D3EE),
    onSecondary = Color(0xFF0B0E1A),
    background = Color(0xFF0B0E1A),
    onBackground = Color(0xFFF4F6FF),
    surface = Color(0xFF151A2E),
    onSurface = Color(0xFFF4F6FF),
    surfaceVariant = Color(0xFF222A47),
    onSurfaceVariant = Color(0xFFA9B1CC),
    error = Color(0xFFF08A84),
    onError = Color(0xFF0B0E1A),
    outline = Color(0xFF3A4466)
)

@Composable
fun ClutchTeamTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ClutchColors,
        typography = Typography,
        content = content
    )
}
