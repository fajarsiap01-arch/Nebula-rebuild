package com.reszx.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val BgDark = Color(0xFF1C1B20)
val BgSurface = Color(0xFF2A2830)
val BgElevated = Color(0xFF35323D)
val Purple = Color(0xFF8B5CF6)
val PurpleLight = Color(0xFFC4B5FD)
val PurpleDark = Color(0xFF6D28D9)
val GrayText = Color(0xFF9CA3AF)
val White = Color(0xFFFFFFFF)
val GreenOk = Color(0xFF10B981)
val RedWarn = Color(0xFFEF4444)

private val scheme = darkColorScheme(
    primary = Purple,
    onPrimary = White,
    secondary = PurpleLight,
    background = BgDark,
    surface = BgSurface,
    onSurface = White
)

@Composable
fun ReszxTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, content = content)
}