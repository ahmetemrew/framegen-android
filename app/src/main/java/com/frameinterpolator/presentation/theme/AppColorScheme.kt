package com.frameinterpolator.presentation.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

enum class AppColorScheme(val displayName: String) {
    PREMIUM("Premium"),
    OCEAN("Ocean")
}

fun appDarkColorScheme(scheme: AppColorScheme) = when (scheme) {
    AppColorScheme.PREMIUM -> darkColorScheme(
        primary = AccentBlue,
        onPrimary = Color.White,
        primaryContainer = AccentBlue.copy(alpha = 0.18f),
        onPrimaryContainer = AccentBlue,
        secondary = AccentViolet,
        onSecondary = Color.White,
        secondaryContainer = AccentViolet.copy(alpha = 0.18f),
        onSecondaryContainer = AccentViolet,
        tertiary = AccentCyan,
        onTertiary = Color.Black,
        tertiaryContainer = AccentCyan.copy(alpha = 0.18f),
        onTertiaryContainer = AccentCyan,
        error = ErrorRed,
        onError = Color.White,
        errorContainer = ErrorRed.copy(alpha = 0.18f),
        onErrorContainer = ErrorRed,
        background = DeepBlack,
        onBackground = OnDarkPrimary,
        surface = ElevatedBlack,
        onSurface = OnDarkPrimary,
        surfaceVariant = SurfaceDark,
        onSurfaceVariant = OnDarkSecondary,
        surfaceTint = AccentBlue,
        outline = SurfaceHighlight,
        outlineVariant = SurfaceDark,
        scrim = Color.Black.copy(alpha = 0.72f)
    )

    AppColorScheme.OCEAN -> darkColorScheme(
        primary = AccentCyan,
        onPrimary = Color.Black,
        primaryContainer = AccentCyan.copy(alpha = 0.18f),
        onPrimaryContainer = AccentCyan,
        secondary = AccentBlue,
        onSecondary = Color.White,
        secondaryContainer = AccentBlue.copy(alpha = 0.18f),
        onSecondaryContainer = AccentBlue,
        tertiary = AccentViolet,
        onTertiary = Color.White,
        tertiaryContainer = AccentViolet.copy(alpha = 0.18f),
        onTertiaryContainer = AccentViolet,
        error = ErrorRed,
        onError = Color.White,
        errorContainer = ErrorRed.copy(alpha = 0.18f),
        onErrorContainer = ErrorRed,
        background = DeepBlack,
        onBackground = OnDarkPrimary,
        surface = ElevatedBlack,
        onSurface = OnDarkPrimary,
        surfaceVariant = SurfaceDark,
        onSurfaceVariant = OnDarkSecondary,
        surfaceTint = AccentCyan,
        outline = SurfaceHighlight,
        outlineVariant = SurfaceDark,
        scrim = Color.Black.copy(alpha = 0.72f)
    )
}

fun appLightColorScheme(scheme: AppColorScheme) = when (scheme) {
    AppColorScheme.PREMIUM -> lightColorScheme(
        primary = AccentBlue,
        onPrimary = Color.White,
        primaryContainer = AccentBlue.copy(alpha = 0.12f),
        onPrimaryContainer = AccentBlue,
        secondary = AccentViolet,
        onSecondary = Color.White,
        secondaryContainer = AccentViolet.copy(alpha = 0.12f),
        onSecondaryContainer = AccentViolet,
        tertiary = AccentCyan,
        onTertiary = Color.Black,
        tertiaryContainer = AccentCyan.copy(alpha = 0.12f),
        onTertiaryContainer = AccentCyan,
        error = ErrorRed,
        onError = Color.White,
        errorContainer = ErrorRed.copy(alpha = 0.12f),
        onErrorContainer = ErrorRed,
        background = LightBackground,
        onBackground = LightOnSurface,
        surface = LightSurface,
        onSurface = LightOnSurface,
        surfaceVariant = LightSurface,
        onSurfaceVariant = LightOnSurfaceVariant,
        surfaceTint = AccentBlue,
        outline = Color(0xFFE0E2EB),
        outlineVariant = Color(0xFFE0E2EB),
        scrim = Color.Black.copy(alpha = 0.48f)
    )

    AppColorScheme.OCEAN -> lightColorScheme(
        primary = AccentCyan,
        onPrimary = Color.Black,
        primaryContainer = AccentCyan.copy(alpha = 0.12f),
        onPrimaryContainer = AccentCyan,
        secondary = AccentBlue,
        onSecondary = Color.White,
        secondaryContainer = AccentBlue.copy(alpha = 0.12f),
        onSecondaryContainer = AccentBlue,
        tertiary = AccentViolet,
        onTertiary = Color.White,
        tertiaryContainer = AccentViolet.copy(alpha = 0.12f),
        onTertiaryContainer = AccentViolet,
        error = ErrorRed,
        onError = Color.White,
        errorContainer = ErrorRed.copy(alpha = 0.12f),
        onErrorContainer = ErrorRed,
        background = LightBackground,
        onBackground = LightOnSurface,
        surface = LightSurface,
        onSurface = LightOnSurface,
        surfaceVariant = LightSurface,
        onSurfaceVariant = LightOnSurfaceVariant,
        surfaceTint = AccentCyan,
        outline = Color(0xFFE0E2EB),
        outlineVariant = Color(0xFFE0E2EB),
        scrim = Color.Black.copy(alpha = 0.48f)
    )
}
