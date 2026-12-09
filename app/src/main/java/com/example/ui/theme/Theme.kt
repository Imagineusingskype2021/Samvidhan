package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryDark,
    onPrimary = OnPrimaryDark,
    primaryContainer = PrimaryContainerDark,
    onPrimaryContainer = OnPrimaryContainerDark,
    secondary = AccentSaffronDark,
    onSecondary = OnAccentDark,
    secondaryContainer = AccentContainerSaffronDark,
    onSecondaryContainer = OnAccentContainerSaffronDark,
    tertiary = HighlightGoldDark,
    onTertiary = SurfaceDarkNavy,
    tertiaryContainer = HighlightContainerGoldDark,
    background = BackgroundInkNavy,
    onBackground = TextPrimaryDark,
    surface = SurfaceDarkNavy,
    onSurface = TextPrimaryDark,
    surfaceVariant = SurfaceDarkNavy,
    onSurfaceVariant = TextSecondaryDark,
    outline = SurfaceHairlineDark,
    outlineVariant = SurfaceHairlineDark,
    error = ErrorRedDark,
    errorContainer = ErrorRedContainerDark
)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryDeepInk,
    onPrimary = OnPrimaryWhite,
    primaryContainer = PrimaryContainerInk,
    onPrimaryContainer = OnPrimaryContainerInk,
    secondary = AccentSaffron,
    onSecondary = OnAccentWhite,
    secondaryContainer = AccentContainerSaffron,
    onSecondaryContainer = OnAccentContainerSaffron,
    tertiary = HighlightAntiqueGold,
    onTertiary = OnHighlightGold,
    tertiaryContainer = HighlightContainerGold,
    background = BackgroundIvory,
    onBackground = TextPrimaryInk,
    surface = SurfacePure,
    onSurface = TextPrimaryInk,
    surfaceVariant = BackgroundIvory,
    onSurfaceVariant = TextSecondary,
    outline = SurfaceHairline,
    outlineVariant = SurfaceHairline,
    error = ErrorRed,
    errorContainer = ErrorRedContainer
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}
