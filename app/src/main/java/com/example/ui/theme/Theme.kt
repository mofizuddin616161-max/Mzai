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
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

enum class NovaThemeMode(val label: String, val subtitle: String) {
    DARK("Cosmic Dark", "Deep obsidian glass & electric cyan"),
    AMOLED("Pure AMOLED", "Pitch-black #000000 battery saver"),
    LIGHT("Daylight", "Crisp high-contrast bright mode"),
    SYSTEM("Follow System", "Adapts automatically to Android")
}

private val NovaDarkColorScheme = darkColorScheme(
    primary = NovaCyan,
    onPrimary = Color(0xFF002026),
    primaryContainer = Color(0xFF003B47),
    onPrimaryContainer = Color(0xFFB5F8FF),
    secondary = NovaViolet,
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFF2E1B5B),
    onSecondaryContainer = Color(0xFFE9DDFF),
    tertiary = NovaEmerald,
    onTertiary = Color(0xFF002419),
    tertiaryContainer = Color(0xFF093E2D),
    onTertiaryContainer = Color(0xFFA7F3D0),
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    outline = DarkOutline,
    error = NovaCoral,
    onError = Color(0xFFFFFFFF)
)

private val NovaAmoledColorScheme = darkColorScheme(
    primary = NovaCyan,
    onPrimary = Color(0xFF002026),
    primaryContainer = Color(0xFF002D36),
    onPrimaryContainer = Color(0xFFB5F8FF),
    secondary = NovaViolet,
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFF221345),
    onSecondaryContainer = Color(0xFFE9DDFF),
    tertiary = NovaEmerald,
    onTertiary = Color(0xFF002419),
    tertiaryContainer = Color(0xFF072E22),
    onTertiaryContainer = Color(0xFFA7F3D0),
    background = AmoledBackground,
    onBackground = DarkOnBackground,
    surface = AmoledSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = AmoledSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerHigh = AmoledSurfaceContainerHigh,
    outline = AmoledOutline,
    error = NovaCoral,
    onError = Color(0xFFFFFFFF)
)

private val NovaLightColorScheme = lightColorScheme(
    primary = NovaCyanDeep,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFCCF5FA),
    onPrimaryContainer = Color(0xFF00353D),
    secondary = NovaVioletDeep,
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFEDE9FE),
    onSecondaryContainer = Color(0xFF2E1065),
    tertiary = NovaEmerald,
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFD1FAE5),
    onTertiaryContainer = Color(0xFF064E3B),
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    outline = LightOutline,
    error = NovaCoral,
    onError = Color(0xFFFFFFFF)
)

@Composable
fun NovaAiTheme(
    themeMode: NovaThemeMode = NovaThemeMode.DARK,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDarkIcons = when (themeMode) {
        NovaThemeMode.LIGHT -> true
        NovaThemeMode.SYSTEM -> !systemDark
        NovaThemeMode.DARK, NovaThemeMode.AMOLED -> false
    }

    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val dynamic = if (useDarkIcons) {
                dynamicLightColorScheme(context)
            } else {
                dynamicDarkColorScheme(context)
            }
            if (themeMode == NovaThemeMode.AMOLED) {
                dynamic.copy(
                    background = AmoledBackground,
                    surface = AmoledSurface,
                    surfaceVariant = AmoledSurfaceVariant
                )
            } else {
                dynamic
            }
        }
        themeMode == NovaThemeMode.AMOLED -> NovaAmoledColorScheme
        themeMode == NovaThemeMode.LIGHT -> NovaLightColorScheme
        themeMode == NovaThemeMode.SYSTEM -> if (systemDark) NovaDarkColorScheme else NovaLightColorScheme
        else -> NovaDarkColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = useDarkIcons
                controller.isAppearanceLightNavigationBars = useDarkIcons
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = NovaTypography,
        shapes = NovaShapes,
        content = content
    )
}
