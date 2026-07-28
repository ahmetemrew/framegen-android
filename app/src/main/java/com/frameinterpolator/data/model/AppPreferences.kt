package com.frameinterpolator.data.model

import com.frameinterpolator.presentation.theme.AppColorScheme

data class AppPreferences(
    val defaultQuality: ProcessingConfig.QualityPreset = ProcessingConfig.QualityPreset.MEDIUM,
    val notifyOnCompletion: Boolean = true,
    val rememberLastSelections: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val colorScheme: AppColorScheme = AppColorScheme.PREMIUM,
    val dynamicColors: Boolean = false,
    val keepScreenOn: Boolean = true,
    val autoShareOnComplete: Boolean = false,
    val hasSeenOnboarding: Boolean = false
)
