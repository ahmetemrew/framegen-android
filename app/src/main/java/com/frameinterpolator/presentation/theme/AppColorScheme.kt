package com.frameinterpolator.presentation.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

enum class AppColorScheme(val displayName: String) {
    TEAL("Teal"),
    OCEAN("Ocean"),
    SUNSET("Sunset"),
    FOREST("Forest"),
    BERRY("Berry")
}

private val lightError = Color(0xFFB3261E)
private val lightOnError = Color(0xFFFFFFFF)
private val lightErrorContainer = Color(0xFFF9DEDC)
private val lightOnErrorContainer = Color(0xFF410E0B)

private val darkError = Color(0xFFF2B8B5)
private val darkOnError = Color(0xFF601410)
private val darkErrorContainer = Color(0xFF8C1D18)
private val darkOnErrorContainer = Color(0xFFF9DEDC)

fun appLightColorScheme(scheme: AppColorScheme) = when (scheme) {
    AppColorScheme.TEAL -> lightColorScheme(
        primary = Color(0xFF005F73),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFC8F0F5),
        onPrimaryContainer = Color(0xFF042D35),
        secondary = Color(0xFFBF5B24),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFFFDFC9),
        onSecondaryContainer = Color(0xFF4A2100),
        tertiary = Color(0xFFB5179E),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFF9D5F5),
        onTertiaryContainer = Color(0xFF47003F),
        error = lightError,
        onError = lightOnError,
        errorContainer = lightErrorContainer,
        onErrorContainer = lightOnErrorContainer,
        background = Color(0xFFF8FBFD),
        onBackground = Color(0xFF16232B),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF16232B)
    )

    AppColorScheme.OCEAN -> lightColorScheme(
        primary = Color(0xFF005FAF),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFD3E4FF),
        onPrimaryContainer = Color(0xFF001C3B),
        secondary = Color(0xFF006875),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFF9EF0FF),
        onSecondaryContainer = Color(0xFF001F24),
        tertiary = Color(0xFF5C5B7F),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFE2DFFF),
        onTertiaryContainer = Color(0xFF1A1836),
        error = lightError,
        onError = lightOnError,
        errorContainer = lightErrorContainer,
        onErrorContainer = lightOnErrorContainer,
        background = Color(0xFFF8F9FF),
        onBackground = Color(0xFF1A1C23),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF1A1C23)
    )

    AppColorScheme.SUNSET -> lightColorScheme(
        primary = Color(0xFF9C4146),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFFFDAD8),
        onPrimaryContainer = Color(0xFF400006),
        secondary = Color(0xFF775652),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFFFDAD6),
        onSecondaryContainer = Color(0xFF2C1513),
        tertiary = Color(0xFF715B2E),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFFCDFA6),
        onTertiaryContainer = Color(0xFF261900),
        error = lightError,
        onError = lightOnError,
        errorContainer = lightErrorContainer,
        onErrorContainer = lightOnErrorContainer,
        background = Color(0xFFFFF8F7),
        onBackground = Color(0xFF291817),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF291817)
    )

    AppColorScheme.FOREST -> lightColorScheme(
        primary = Color(0xFF3A6935),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFBCF0B2),
        onPrimaryContainer = Color(0xFF002202),
        secondary = Color(0xFF53634E),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFD7E8CD),
        onSecondaryContainer = Color(0xFF121F0F),
        tertiary = Color(0xFF386568),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFBCEBEF),
        onTertiaryContainer = Color(0xFF002022),
        error = lightError,
        onError = lightOnError,
        errorContainer = lightErrorContainer,
        onErrorContainer = lightOnErrorContainer,
        background = Color(0xFFF7FBF4),
        onBackground = Color(0xFF181D17),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF181D17)
    )

    AppColorScheme.BERRY -> lightColorScheme(
        primary = Color(0xFF9A348E),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFFFD7F2),
        onPrimaryContainer = Color(0xFF380035),
        secondary = Color(0xFF7B5267),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFFFD8E8),
        onSecondaryContainer = Color(0xFF2E1124),
        tertiary = Color(0xFF815343),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFFFDBCE),
        onTertiaryContainer = Color(0xFF321303),
        error = lightError,
        onError = lightOnError,
        errorContainer = lightErrorContainer,
        onErrorContainer = lightOnErrorContainer,
        background = Color(0xFFFFF7FA),
        onBackground = Color(0xFF211A1E),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF211A1E)
    )
}

fun appDarkColorScheme(scheme: AppColorScheme) = when (scheme) {
    AppColorScheme.TEAL -> darkColorScheme(
        primary = Color(0xFF7AE2F1),
        onPrimary = Color(0xFF00363F),
        primaryContainer = Color(0xFF004D59),
        onPrimaryContainer = Color(0xFFC8F0F5),
        secondary = Color(0xFFFFB68B),
        onSecondary = Color(0xFF512200),
        secondaryContainer = Color(0xFF783600),
        onSecondaryContainer = Color(0xFFFFDFC9),
        tertiary = Color(0xFFF3A9EA),
        onTertiary = Color(0xFF5D0C53),
        tertiaryContainer = Color(0xFF7D1A6F),
        onTertiaryContainer = Color(0xFFF9D5F5),
        error = darkError,
        onError = darkOnError,
        errorContainer = darkErrorContainer,
        onErrorContainer = darkOnErrorContainer,
        background = Color(0xFF10171A),
        onBackground = Color(0xFFDCE7EC),
        surface = Color(0xFF162126),
        onSurface = Color(0xFFDCE7EC)
    )

    AppColorScheme.OCEAN -> darkColorScheme(
        primary = Color(0xFF9FCAFF),
        onPrimary = Color(0xFF00315C),
        primaryContainer = Color(0xFF004882),
        onPrimaryContainer = Color(0xFFD3E4FF),
        secondary = Color(0xFF51D7ED),
        onSecondary = Color(0xFF00363D),
        secondaryContainer = Color(0xFF004F58),
        onSecondaryContainer = Color(0xFF9EF0FF),
        tertiary = Color(0xFFC5C4EB),
        onTertiary = Color(0xFF2E2D4D),
        tertiaryContainer = Color(0xFF444364),
        onTertiaryContainer = Color(0xFFE2DFFF),
        error = darkError,
        onError = darkOnError,
        errorContainer = darkErrorContainer,
        onErrorContainer = darkOnErrorContainer,
        background = Color(0xFF101219),
        onBackground = Color(0xFFE2E2EC),
        surface = Color(0xFF161B24),
        onSurface = Color(0xFFE2E2EC)
    )

    AppColorScheme.SUNSET -> darkColorScheme(
        primary = Color(0xFFFFB3B0),
        onPrimary = Color(0xFF5F1218),
        primaryContainer = Color(0xFF7D2A2D),
        onPrimaryContainer = Color(0xFFFFDAD8),
        secondary = Color(0xFFE7BDB7),
        onSecondary = Color(0xFF442927),
        secondaryContainer = Color(0xFF5D3F3C),
        onSecondaryContainer = Color(0xFFFFDAD6),
        tertiary = Color(0xFFDFC38C),
        onTertiary = Color(0xFF3F2E04),
        tertiaryContainer = Color(0xFF574419),
        onTertiaryContainer = Color(0xFFFCDFA6),
        error = darkError,
        onError = darkOnError,
        errorContainer = darkErrorContainer,
        onErrorContainer = darkOnErrorContainer,
        background = Color(0xFF1A1110),
        onBackground = Color(0xFFF1DEDC),
        surface = Color(0xFF251B1A),
        onSurface = Color(0xFFF1DEDC)
    )

    AppColorScheme.FOREST -> darkColorScheme(
        primary = Color(0xFFA1D69A),
        onPrimary = Color(0xFF0A390F),
        primaryContainer = Color(0xFF23511F),
        onPrimaryContainer = Color(0xFFBCF0B2),
        secondary = Color(0xFFBBCBB1),
        onSecondary = Color(0xFF273421),
        secondaryContainer = Color(0xFF3D4B37),
        onSecondaryContainer = Color(0xFFD7E8CD),
        tertiary = Color(0xFFA0CFD3),
        onTertiary = Color(0xFF00363A),
        tertiaryContainer = Color(0xFF1E4D51),
        onTertiaryContainer = Color(0xFFBCEBEF),
        error = darkError,
        onError = darkOnError,
        errorContainer = darkErrorContainer,
        onErrorContainer = darkOnErrorContainer,
        background = Color(0xFF10150F),
        onBackground = Color(0xFFDDE5D8),
        surface = Color(0xFF161D14),
        onSurface = Color(0xFFDDE5D8)
    )

    AppColorScheme.BERRY -> darkColorScheme(
        primary = Color(0xFFFFADE8),
        onPrimary = Color(0xFF5D0054),
        primaryContainer = Color(0xFF731968),
        onPrimaryContainer = Color(0xFFFFD7F2),
        secondary = Color(0xFFEBB8CE),
        onSecondary = Color(0xFF442232),
        secondaryContainer = Color(0xFF5D384A),
        onSecondaryContainer = Color(0xFFFFD8E8),
        tertiary = Color(0xFFF6B9A4),
        onTertiary = Color(0xFF4A2618),
        tertiaryContainer = Color(0xFF643B2C),
        onTertiaryContainer = Color(0xFFFFDBCE),
        error = darkError,
        onError = darkOnError,
        errorContainer = darkErrorContainer,
        onErrorContainer = darkOnErrorContainer,
        background = Color(0xFF1A1216),
        onBackground = Color(0xFFECDFE4),
        surface = Color(0xFF24191E),
        onSurface = Color(0xFFECDFE4)
    )
}
