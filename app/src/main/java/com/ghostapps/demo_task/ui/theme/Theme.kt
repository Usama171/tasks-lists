package com.ghostapps.demo_task.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.ghostapps.demo_task.data.preferences.ThemePreferences

private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80,
    background = androidx.compose.ui.graphics.Color(0xFF121212),
    surface = androidx.compose.ui.graphics.Color(0xFF1E1E1E),
    onPrimary = androidx.compose.ui.graphics.Color.White,
    onSecondary = androidx.compose.ui.graphics.Color.White,
    onTertiary = androidx.compose.ui.graphics.Color.White,
    onBackground = androidx.compose.ui.graphics.Color(0xFFE0E0E0),
    onSurface = androidx.compose.ui.graphics.Color(0xFFE0E0E0)
)

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    secondary = LightSecondary,
    tertiary = LightTertiary,
    background = androidx.compose.ui.graphics.Color(0xFF7BBEDC),
    surface = LightSurface,
    surfaceVariant = LightSurfaceVariant,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    onSecondary = androidx.compose.ui.graphics.Color.White,
    onTertiary = androidx.compose.ui.graphics.Color.White,
    onBackground = androidx.compose.ui.graphics.Color(0xFF1C1B1F),
    onSurface = androidx.compose.ui.graphics.Color(0xFF1C1B1F),
    onSurfaceVariant = androidx.compose.ui.graphics.Color(0xFF49454F),
    primaryContainer = androidx.compose.ui.graphics.Color(0xFF9F87C7),
    onPrimaryContainer = androidx.compose.ui.graphics.Color(0xFF21005D),
    secondaryContainer = androidx.compose.ui.graphics.Color(0xFFF3DDFC),
    onSecondaryContainer = androidx.compose.ui.graphics.Color(0xFF4A148C),
    tertiaryContainer = androidx.compose.ui.graphics.Color(0xFFFFD8E4),
    onTertiaryContainer = androidx.compose.ui.graphics.Color(0xFF31111D)
)

@Composable
fun DemotaskTheme(
    themePreferences: ThemePreferences? = null,
    content: @Composable () -> Unit
) {
    val isDarkTheme = if (themePreferences != null) {
        val state by themePreferences.isDarkTheme.collectAsState(initial = isSystemInDarkTheme())
        state
    } else {
        isSystemInDarkTheme()
    }
    
    val useDynamicColor = if (themePreferences != null) {
        val state by themePreferences.useDynamicColor.collectAsState(initial = true)
        state
    } else {
        true
    }

    val colorScheme = when {
        useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (isDarkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        isDarkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    // Set status bar color for light theme to be different from theme
    val view = LocalView.current
    DisposableEffect(isDarkTheme) {
        val window = (view.context as? android.app.Activity)?.window
        if (!isDarkTheme && window != null) {
            // Set status bar color to be different from theme in light mode
            window.statusBarColor = LightStatusBar.toArgb()
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController?.isAppearanceLightStatusBars = true
        }
        onDispose { }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}