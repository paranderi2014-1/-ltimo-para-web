package com.example.ui.theme

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

val LocalLexIsDarkTheme = staticCompositionLocalOf { false }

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
    secondary = GoldDeepContrast,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF6F1E8),
    onSecondaryContainer = Color(0xFF735A2D),
    tertiary = CorporateBlueDeep,
    onTertiary = Color.White,
    background = LightBg,
    onBackground = LightInk,
    surface = LightSurfaceWhite,
    onSurface = LightInk,
    surfaceVariant = LightSurfaceWhite,
    onSurfaceVariant = LightMuted,
    outline = LightLine,
    outlineVariant = Color(0xFFCBD5E1),
    error = Color(0xFFDC2626),
    onError = Color.White
)

object LexThemeTokens {
    val isDark: Boolean
        @Composable
        @ReadOnlyComposable
        get() = LocalLexIsDarkTheme.current

    val goldText: Color
        @Composable
        @ReadOnlyComposable
        get() = if (LocalLexIsDarkTheme.current) GoldAccent else GoldDeepContrast

    val blueText: Color
        @Composable
        @ReadOnlyComposable
        get() = if (LocalLexIsDarkTheme.current) ChromeBlueAccent else CorporateBlueDeep

    val successColor: Color
        @Composable
        @ReadOnlyComposable
        get() = if (LocalLexIsDarkTheme.current) ChromeSuccessBright else ChromeSuccess

    val subtleContainer: Color
        @Composable
        @ReadOnlyComposable
        get() = if (LocalLexIsDarkTheme.current) NavySurfaceContainer else LightSurfaceMuted
}

@Composable
fun LexIaTheme(
    darkTheme: Boolean = false,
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

    CompositionLocalProvider(LocalLexIsDarkTheme provides darkTheme) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) = LexIaTheme(darkTheme = darkTheme, dynamicColor = dynamicColor, content = content)
