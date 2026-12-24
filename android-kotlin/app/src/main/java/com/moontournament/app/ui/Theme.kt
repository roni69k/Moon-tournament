package com.moontournament.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object MoonColors {
    val Black = Color(0xFF000000)
    val GlassCard = Color(0x24FFFFFF).let { Color(0xFF0B1020).copy(alpha = 0.72f) }
    val GlassStrong = Color(0xFF0C1224).copy(alpha = 0.88f)
    val GlassBorder = Color.White.copy(alpha = 0.14f)
    val GlassInput = Color(0xFF04070F)

    val Cyan = Color(0xFF00E5FF)
    val Violet = Color(0xFFA78BFA)
    val Indigo = Color(0xFF6366F1)
    val Gold = Color(0xFFFFD166)
    val Emerald = Color(0xFF00F5A0)
    val Rose = Color(0xFFFF5C8A)

    val TextPrimary = Color(0xFFFFFFFF)
    val TextSoft = Color(0xCCFFFFFF)
    val TextMuted = Color(0x88FFFFFF)
}

private val MoonColorScheme = darkColorScheme(
    primary = MoonColors.Cyan,
    secondary = MoonColors.Gold,
    tertiary = MoonColors.Violet,
    background = MoonColors.Black,
    surface = Color(0xFF070B16),
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onBackground = Color.White,
    onSurface = Color.White
)

@Composable
fun MoonTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MoonColorScheme,
        content = content
    )
}

