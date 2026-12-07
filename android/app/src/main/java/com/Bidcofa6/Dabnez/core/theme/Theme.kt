package com.Bidcofa6.Dabnez.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val TidalColorScheme = lightColorScheme(
    primary = TidalPalette.Primary,
    onPrimary = TidalPalette.PaperWhite,
    primaryContainer = TidalPalette.Surface1,
    onPrimaryContainer = TidalPalette.TextOnLight,
    secondary = TidalPalette.Secondary,
    onSecondary = TidalPalette.PaperWhite,
    secondaryContainer = TidalPalette.Surface2,
    onSecondaryContainer = TidalPalette.TextOnLight,
    tertiary = TidalPalette.KrillAmber,
    onTertiary = TidalPalette.Abyss,
    background = TidalPalette.IceBackground,
    onBackground = TidalPalette.TextOnLight,
    surface = TidalPalette.Surface1,
    onSurface = TidalPalette.TextOnLight,
    surfaceVariant = TidalPalette.Surface2,
    onSurfaceVariant = TidalPalette.TextOnLightSoft,
    outline = TidalPalette.Surface3,
    outlineVariant = TidalPalette.Surface2,
    error = TidalPalette.WarnCoral,
    onError = TidalPalette.PaperWhite,
    scrim = TidalPalette.Abyss
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TidalColorScheme,
        typography = AppTypography,
        content = content
    )
}
