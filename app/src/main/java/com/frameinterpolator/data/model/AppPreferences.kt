package com.frameinterpolator.data.model

data class AppPreferences(
    val defaultQuality: ProcessingConfig.QualityPreset = ProcessingConfig.QualityPreset.MEDIUM,
    val notifyOnCompletion: Boolean = true,
    val rememberLastSelections: Boolean = true,
    val enableDetailedDiagnostics: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val colorScheme: com.frameinterpolator.presentation.theme.AppColorScheme = com.frameinterpolator.presentation.theme.AppColorScheme.TEAL,
    val dynamicColors: Boolean = false,
    val keepScreenOn: Boolean = true,
    val stripMetadata: Boolean = false,
    val autoShareOnComplete: Boolean = false,
    val vibrateOnCompletion: Boolean = true,
    val hasSeenOnboarding: Boolean = false
)
