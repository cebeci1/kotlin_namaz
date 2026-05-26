package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    tertiary = DarkTertiary,
    background = DarkBackground,
    surface = DarkSurface,
    onBackground = DarkOnBackground,
    onSurface = DarkOnSurface
)

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    tertiary = LightTertiary,
    background = LightBackground,
    surface = LightSurface,
    onBackground = LightOnBackground,
    onSurface = LightOnSurface
)

private val AmberColorScheme = lightColorScheme(
    primary = Color(0xFFB25E00), // Golden Amber
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFFC49A45),
    onSecondary = Color(0xFFFFF7E6),
    tertiary = Color(0xFFE6A100),
    background = Color(0xFFFFFDF9), // Very light amber cream
    surface = Color(0xFFFFFAF1),
    onBackground = Color(0xFF2C1E00),
    onSurface = Color(0xFF3F2A00)
)

private val OceanColorScheme = lightColorScheme(
    primary = Color(0xFF0284C7), // Sky Indigo Blue
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFF0369A1),
    onSecondary = Color(0xFFEFF6FF),
    tertiary = Color(0xFF38BDF8),
    background = Color(0xFFF8FAFC), // Slate Blue background
    surface = Color(0xFFFFFFFF),
    onBackground = Color(0xFF0F172A),
    onSurface = Color(0xFF1E293B)
)

@Composable
fun MyApplicationTheme(
    themeName: String = "SYSTEM",
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when (themeName) {
        "EMERALD" -> LightColorScheme
        "MIDNIGHT" -> DarkColorScheme
        "AMBER" -> AmberColorScheme
        "OCEAN" -> OceanColorScheme
        else -> { // "SYSTEM"
            if (darkTheme) DarkColorScheme else LightColorScheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
