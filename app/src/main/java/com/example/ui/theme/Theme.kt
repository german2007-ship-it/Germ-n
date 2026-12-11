package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = AquaPulse,
    onPrimary = DeepCosmos,
    primaryContainer = AquaContainer,
    onPrimaryContainer = TextPrimary,
    secondary = CoralWarmth,
    onSecondary = DeepCosmos,
    secondaryContainer = CoralContainer,
    onSecondaryContainer = TextPrimary,
    tertiary = LavenderCalm,
    onTertiary = DeepCosmos,
    tertiaryContainer = LavenderContainer,
    onTertiaryContainer = TextPrimary,
    background = DeepCosmos,
    onBackground = TextPrimary,
    surface = MidnightSlate,
    onSurface = TextPrimary,
    surfaceVariant = ElevatedCard,
    onSurfaceVariant = TextSecondary,
    outline = SoftBorder
)

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCFF7EE),
    onPrimaryContainer = Color(0xFF00201C),
    secondary = LightSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFDAD2),
    onSecondaryContainer = Color(0xFF3E0800),
    tertiary = LightTertiary,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE7DEFF),
    onTertiaryContainer = Color(0xFF1A0062),
    background = LightSky,
    onBackground = LightTextPrimary,
    surface = LightCard,
    onSurface = LightTextPrimary,
    surfaceVariant = Color(0xFFE5EEF5),
    onSurfaceVariant = LightTextSecondary,
    outline = Color(0xFFC4D4E4)
)

@Composable
fun VitalPetTheme(
    darkTheme: Boolean = true, // Nocturnal bioluminescent sanctuary default
    useSystemTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val isDark = if (useSystemTheme) isSystemInDarkTheme() else darkTheme
    val colorScheme = if (isDark) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = VitalPetTypography,
        content = content
    )
}
