package io.github.kstvmx.pinset

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFFD7261D),
    onPrimary = Color.White,
    background = Color(0xFFF6F7FB),
    onBackground = Color(0xFF0B1020),
    surface = Color.White,
    onSurface = Color(0xFF0B1020),
    surfaceVariant = Color(0xFFEBEDF4),
    onSurfaceVariant = Color(0xFF5A6073),
    outlineVariant = Color(0xFFDDE0EA),
    secondaryContainer = Color(0xFFFFE1DE),
    onSecondaryContainer = Color(0xFF410200),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFFF6A5E),
    onPrimary = Color(0xFF3A0300),
    background = Color(0xFF0A1020),
    onBackground = Color(0xFFE8EAF2),
    surface = Color(0xFF121A2E),
    onSurface = Color(0xFFE8EAF2),
    surfaceVariant = Color(0xFF1C2640),
    onSurfaceVariant = Color(0xFFA9B0C4),
    outlineVariant = Color(0xFF2A3452),
    secondaryContainer = Color(0xFF5C1A15),
    onSecondaryContainer = Color(0xFFFFDAD6),
)

@Composable
fun PinsetTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        content = content,
    )
}

/** Зелёный для статуса «ярлык на экране». */
@Composable
fun successColor(): Color = if (isSystemInDarkTheme()) Color(0xFF7BD88F) else Color(0xFF2E7D32)
