package com.kirti.batterytwin.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object Palette {
    val Teal = Color(0xFF0FA5A0)
    val TealDeep = Color(0xFF0B7F7B)
    val TealTint = Color(0xFFE3F4F1)
    val Orange = Color(0xFFF08A24)
    val OrangeTint = Color(0xFFFCEFE0)
    val Ink = Color(0xFF0F1F2E)
    val InkSoft = Color(0xFF6B7785)
    val Background = Color(0xFFF8F6F1)
    val Card = Color(0xFFFFFFFF)

    // chart lines
    val Normal = Color(0xFFE5534B)   // conventional (red)
    val Saver = Color(0xFFF2A516)    // system battery saver (amber)
    val Twin = Teal                  // BatteryTwin (teal)
}

private val LightColors = lightColorScheme(
    primary = Palette.Teal,
    onPrimary = Color.White,
    primaryContainer = Palette.TealTint,
    onPrimaryContainer = Palette.TealDeep,
    secondary = Palette.TealDeep,
    onSecondary = Color.White,
    secondaryContainer = Palette.TealTint,
    onSecondaryContainer = Palette.TealDeep,
    tertiary = Palette.Orange,
    background = Palette.Background,
    onBackground = Palette.Ink,
    surface = Palette.Card,
    onSurface = Palette.Ink,
    surfaceVariant = Color(0xFFEEF2F1),
    onSurfaceVariant = Palette.InkSoft,
    surfaceTint = Color.White,
    outline = Color(0xFFC9D2D0),
    outlineVariant = Color(0xFFE4EAE8),
    error = Palette.Normal
)

@Composable
fun BatteryTwinTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LightColors, content = content)
}