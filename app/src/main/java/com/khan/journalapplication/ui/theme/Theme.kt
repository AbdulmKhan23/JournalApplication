package com.khan.journalapplication.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val AppColorScheme = lightColorScheme(
    primary = AppAccent,
    onPrimary = AppSurface,
    secondary = AppText,
    onSecondary = AppSurface,
    tertiary = AppAccent,
    background = AppBackground,
    onBackground = AppText,
    surface = AppBackground,
    onSurface = AppText,
    surfaceVariant = AppSurface,
    onSurfaceVariant = AppText,
    outline = AppText
)

@Composable
fun JournalApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AppColorScheme,
        typography = Typography,
        content = content
    )
}
