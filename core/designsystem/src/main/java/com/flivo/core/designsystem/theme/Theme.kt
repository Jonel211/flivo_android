package com.flivo.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val FlivoLightColorScheme = lightColorScheme(
    primary = FiColors.FiTeal,
    onPrimary = Color.White,
    secondary = FiColors.FiGold,
    onSecondary = Color.White,
    background = FiColors.FiCanvas,
    onBackground = FiColors.FiTextPrimary,
    surface = Color.White,
    onSurface = FiColors.FiTextPrimary,
    error = FiColors.FiDanger,
    onError = Color.White
)

@Composable
fun FlivoTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = FlivoLightColorScheme,
        typography = FlivoTypography,
        content = content
    )
}
