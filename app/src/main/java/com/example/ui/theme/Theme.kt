package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.data.AppThemeMode

data class AppThemeColors(
    val isDark: Boolean,
    val primaryAccent: Color,
    val primaryAccentDark: Color,
    val primaryAccentContainer: Color,
    val onPrimaryAccentContainer: Color,
    val secondaryAccent: Color,
    val translatorGradient: Brush,
    val cardBackground: Color,
    val secondaryBackground: Color,
    val elevatedCard: Color,
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val success: Color,
    val warning: Color,
    val iconBlue: Color
)

val LightAppColors = AppThemeColors(
    isDark = false,
    primaryAccent = OceanBluePrimary,
    primaryAccentDark = OceanBlueDark,
    primaryAccentContainer = OceanBlueLight,
    onPrimaryAccentContainer = OceanBlueDark,
    secondaryAccent = OceanBlueAccent,
    translatorGradient = OceanBlueGradient,
    cardBackground = OceanCard,
    secondaryBackground = OceanBackgroundSecondary,
    elevatedCard = OceanCard,
    border = OceanBorder,
    textPrimary = OceanTextPrimary,
    textSecondary = OceanTextSecondary,
    success = OceanSuccess,
    warning = OceanWarning,
    iconBlue = OceanIconBlue
)

val DarkAppColors = AppThemeColors(
    isDark = true,
    primaryAccent = MidnightOrangePrimary,
    primaryAccentDark = MidnightOrangeDark,
    primaryAccentContainer = Color(0xFF281D10),
    onPrimaryAccentContainer = MidnightOrangePrimary,
    secondaryAccent = MidnightBlueAccent,
    translatorGradient = MidnightOrangeGradient,
    cardBackground = MidnightCard,
    secondaryBackground = MidnightBackgroundSecondary,
    elevatedCard = MidnightCardElevated,
    border = MidnightBorder,
    textPrimary = MidnightTextPrimary,
    textSecondary = MidnightTextSecondary,
    success = MidnightSuccess,
    warning = MidnightWarning,
    iconBlue = MidnightBlueAccent
)

val LocalAppThemeColors = staticCompositionLocalOf { LightAppColors }

val MaterialTheme.appColors: AppThemeColors
    @Composable
    get() = LocalAppThemeColors.current

private val LightColorScheme = lightColorScheme(
    primary = OceanBluePrimary,
    onPrimary = Color.White,
    primaryContainer = OceanBlueLight,
    onPrimaryContainer = OceanBlueDark,
    secondary = OceanBlueAccent,
    onSecondary = Color.White,
    secondaryContainer = OceanBlueLight,
    onSecondaryContainer = OceanBlueAccent,
    tertiary = OceanBlueAccent,
    onTertiary = Color.White,
    background = OceanBackground,
    onBackground = OceanTextPrimary,
    surface = OceanCard,
    onSurface = OceanTextPrimary,
    surfaceVariant = OceanBackgroundSecondary,
    onSurfaceVariant = OceanTextSecondary,
    outline = OceanBorder,
    outlineVariant = OceanBorder,
    error = SignalRed
)

private val DarkColorScheme = darkColorScheme(
    primary = MidnightOrangePrimary,
    onPrimary = Color(0xFF0B1220),
    primaryContainer = MidnightCardElevated,
    onPrimaryContainer = MidnightOrangePrimary,
    secondary = MidnightBlueAccent,
    onSecondary = Color(0xFF0B1220),
    secondaryContainer = MidnightCardElevated,
    onSecondaryContainer = MidnightBlueAccent,
    tertiary = MidnightOrangePrimary,
    onTertiary = Color(0xFF0B1220),
    background = MidnightBackground,
    onBackground = MidnightTextPrimary,
    surface = MidnightCard,
    onSurface = MidnightTextPrimary,
    surfaceVariant = MidnightBackgroundSecondary,
    onSurfaceVariant = MidnightTextSecondary,
    outline = MidnightBorder,
    outlineVariant = MidnightBorder,
    error = SignalRed
)

@Composable
fun MorseStudioTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val appColors = if (darkTheme) DarkAppColors else LightAppColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalAppThemeColors provides appColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

