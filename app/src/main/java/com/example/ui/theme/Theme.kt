package com.example.ui.theme

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val NavyChromeDarkColorScheme = darkColorScheme(
    primary = GoldAccent,
    onPrimary = NavyDeepBackground,
    primaryContainer = NavyPrimary,
    onPrimaryContainer = ChromeSilverBright,
    secondary = ChromeSilverSatin,
    onSecondary = NavyDeepBackground,
    secondaryContainer = NavySurfaceContainer,
    onSecondaryContainer = ChromeSilverBright,
    tertiary = ChromeBlueAccent,
    onTertiary = NavyDeepBackground,
    background = NavyDeepBackground,
    onBackground = ChromeSilverBright,
    surface = NavyDarkSurface,
    onSurface = ChromeSilverBright,
    surfaceVariant = NavyCard,
    onSurfaceVariant = ChromeSilverMuted,
    outline = ChromeBorder,
    outlineVariant = ChromeBorderBright,
    error = ChromeError,
    onError = NavyDeepBackground
)

private val NavyChromeLightColorScheme = lightColorScheme(
    primary = NavyDarkSurface,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE8EEF5),
    onPrimaryContainer = NavyDarkSurface,
    secondary = GoldAccent,
    onSecondary = NavyDarkSurface,
    secondaryContainer = Color(0xFFF6F1E8),
    onSecondaryContainer = Color(0xFF735A2D),
    tertiary = Color(0xFF0284C7),
    background = LightBg,
    onBackground = LightInk,
    surface = Color.White,
    onSurface = LightInk,
    surfaceVariant = Color(0xFFEEF2F5),
    onSurfaceVariant = LightMuted,
    outline = LightLine,
    error = Color(0xFFDC2626),
    onError = Color.White
)

@Composable
fun LexIaTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> NavyChromeDarkColorScheme
        else -> NavyChromeLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) = LexIaTheme(darkTheme = darkTheme, dynamicColor = dynamicColor, content = content)
