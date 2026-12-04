package com.Fawwose5.Hovwep.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val AtelierColors = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = BgDeep,
    primaryContainer = GoldDeep,
    onPrimaryContainer = TextPrimary,
    secondary = GoldHighlight,
    onSecondary = BgDeep,
    secondaryContainer = BgVelvet,
    onSecondaryContainer = TextPrimary,
    tertiary = GemEmerald,
    onTertiary = BgDeep,
    background = BgDeep,
    onBackground = TextPrimary,
    surface = BgSurface,
    onSurface = TextPrimary,
    surfaceVariant = BgRaised,
    onSurfaceVariant = TextSecondary,
    outline = OutlineSoft,
    outlineVariant = OutlineSoft,
    error = GemRuby,
    onError = TextPrimary
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AtelierColors,
        typography = AppTypography,
        content = content
    )
}
