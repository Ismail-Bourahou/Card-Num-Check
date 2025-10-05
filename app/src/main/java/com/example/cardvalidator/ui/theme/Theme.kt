package com.example.cardvalidator.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

private val DarkColors = darkColorScheme(
    primary = Primary,
    onPrimary = White,
    primaryContainer = PrimaryVariant,
    onPrimaryContainer = White,
    secondary = Secondary,
    onSecondary = Black,
    error = ErrorRed,
    onError = White,
    background = BackgroundDark,
    onBackground = White,
    surface = SurfaceDark,
    onSurface = White,
    outline = OutlineDark,
    outlineVariant = OutlineDark
)

@Composable
fun CardValidatorTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColors,
        typography = AppTypography,
        content = content
    )
}