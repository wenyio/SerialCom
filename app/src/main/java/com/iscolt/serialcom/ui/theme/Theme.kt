package com.iscolt.serialcom.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = White,
    onPrimary = Black,
    secondary = Gray300,
    onSecondary = Black,
    tertiary = Gray300,
    onTertiary = Black,
    primaryContainer = Gray800,
    onPrimaryContainer = White,
    secondaryContainer = Gray800,
    onSecondaryContainer = White,
    tertiaryContainer = Gray800,
    onTertiaryContainer = White,
    background = Black,
    onBackground = White,
    surface = Gray950,
    onSurface = White,
    surfaceVariant = Gray800,
    onSurfaceVariant = Gray300,
    surfaceContainer = Gray900,
    surfaceContainerLow = Gray950,
    surfaceContainerHighest = Gray800,
    outline = Gray500,
    outlineVariant = Gray800
)

private val LightColorScheme = lightColorScheme(
    primary = Black,
    onPrimary = White,
    secondary = Gray700,
    onSecondary = White,
    tertiary = Gray700,
    onTertiary = White,
    primaryContainer = Gray200,
    onPrimaryContainer = Black,
    secondaryContainer = Gray200,
    onSecondaryContainer = Black,
    tertiaryContainer = Gray200,
    onTertiaryContainer = Black,
    background = White,
    onBackground = Black,
    surface = White,
    onSurface = Black,
    surfaceVariant = Gray100,
    onSurfaceVariant = Gray700,
    surfaceContainer = Gray100,
    surfaceContainerLow = White,
    surfaceContainerHighest = Gray200,
    outline = Gray500,
    outlineVariant = Gray200
)

@Composable
fun SerialComTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography(),
        content = content
    )
}
