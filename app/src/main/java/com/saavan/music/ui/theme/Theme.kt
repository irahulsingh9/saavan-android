package com.saavan.music.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Bg = Color(0xFF0C0E16)
val BgTop = Color(0xFF151A3A)
val BgPurple = Color(0xFF241A4A)
val Card = Color(0xFF151A28)
val CardSoft = Color(0xFF1A2030)
val CardBorder = Color(0xFF262E42)
val Blue = Color(0xFF2F6BFF)
val BlueSoft = Color(0xFF3B82F6)
val Green = Color(0xFF35D0A5)
val Purple = Color(0xFF5B3FD4)
val Lavender = Color(0xFF8B7BF7)
val TextPrimary = Color(0xFFF5F7FB)
val TextSecondary = Color(0xFF98A2B3)
val TextMuted = Color(0xFF6B768C)
val Danger = Color(0xFFF87171)
val NavBg = Color(0xFF121624)

private val SaavanColors = darkColorScheme(
    primary = Blue,
    onPrimary = Color.White,
    secondary = Green,
    onSecondary = Color(0xFF04140F),
    background = Bg,
    onBackground = TextPrimary,
    surface = Card,
    onSurface = TextPrimary,
    surfaceVariant = CardSoft,
    onSurfaceVariant = TextSecondary,
    outline = CardBorder,
    error = Danger,
)

@Composable
fun SaavanTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = SaavanColors, content = content)
}
