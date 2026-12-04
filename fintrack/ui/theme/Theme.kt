package com.example.fintrack.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val EmeraldLightColorScheme = lightColorScheme(
    primary = FinTrackColors.Primary,
    onPrimary = FinTrackColors.OnPrimary,
    primaryContainer = FinTrackColors.PrimaryContainer,
    onPrimaryContainer = FinTrackColors.OnPrimaryContainer,
    background = FinTrackColors.SurfaceDim,
    onBackground = FinTrackColors.OnSurface,
    surface = FinTrackColors.Surface,
    onSurface = FinTrackColors.OnSurface,
    surfaceVariant = FinTrackColors.SurfaceContainer,
    onSurfaceVariant = FinTrackColors.OnSurfaceVariant,
    outline = FinTrackColors.Outline,
    outlineVariant = FinTrackColors.OutlineVariant,
    error = FinTrackColors.Error,
    onError = FinTrackColors.OnError
)

@Composable
fun FinTrackTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EmeraldLightColorScheme,
        typography = FinTrackMaterialTypography,
        content = content
    )
}
