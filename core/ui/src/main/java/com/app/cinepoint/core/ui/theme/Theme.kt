package com.app.cinepoint.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val CinePointDarkColorScheme = darkColorScheme(
    primary = CrimsonPrimary,
    onPrimary = CrimsonOnPrimary,
    primaryContainer = CrimsonContainer,
    onPrimaryContainer = CrimsonOnContainer,
    secondary = CinemaGold,
    background = ObsidianBackground,
    onBackground = SoftWhite,
    surface = ObsidianSurface,
    onSurface = SoftWhite,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = WarmMutedGrey,
    outlineVariant = CrimsonOutline,
    error = ErrorCoral,
)

@Composable
fun CinePointTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = CinePointDarkColorScheme,
        typography = Typography,
        content = content,
    )
}
