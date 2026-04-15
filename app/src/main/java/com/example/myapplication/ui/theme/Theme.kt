package com.example.myapplication.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Amber,
    onPrimary = Color(0xFF1A1A2E),
    primaryContainer = Color(0xFF3D2E00),
    onPrimaryContainer = Color(0xFFFFDDB3),
    secondary = SoftLavender,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF2D2950),
    onSecondaryContainer = Color(0xFFE8DEFF),
    tertiary = MintGreen,
    onTertiary = Color(0xFF0F0F1A),
    error = CoralRed,
    onError = Color.White,
    background = DarkBg,
    onBackground = PaleText,
    surface = DarkSurface,
    onSurface = PaleText,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = MutedText,
    outline = Color(0xFF444466),
)

private val LightColorScheme = lightColorScheme(
    primary = WarmOrange,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDDB3),
    onPrimaryContainer = Color(0xFF3D2E00),
    secondary = SoftLavender,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE8DEFF),
    onSecondaryContainer = Color(0xFF2D2950),
    tertiary = MintGreen,
    onTertiary = Color.White,
    error = CoralRed,
    onError = Color.White,
    background = LightBg,
    onBackground = Color(0xFF1C1B1F),
    surface = LightSurfaceColor,
    onSurface = Color(0xFF1C1B1F),
    surfaceVariant = Color(0xFFF0E8DD),
    onSurfaceVariant = Color(0xFF666666),
    outline = Color(0xFFCCBBAA),
)

@Composable
fun ShimejiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
