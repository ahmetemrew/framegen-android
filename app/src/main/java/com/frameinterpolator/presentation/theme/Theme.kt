package com.frameinterpolator.presentation.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.frameinterpolator.data.model.ThemeMode

/**
 * Main theme composable for the frameGEN app.
 * Supports Material You dynamic colors on Android 12+,
 * light/dark/OLED modes and multiple color palettes.
 */
@Composable
fun FrameInterpolatorTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    colorScheme: AppColorScheme = AppColorScheme.TEAL,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK, ThemeMode.OLED -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val materialColorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        themeMode == ThemeMode.OLED -> appDarkColorScheme(colorScheme).copy(
            background = Color.Black,
            surface = Color(0xFF0A0F12)
        )
        darkTheme -> appDarkColorScheme(colorScheme)
        else -> appLightColorScheme(colorScheme)
    }

    MaterialTheme(
        colorScheme = materialColorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}
