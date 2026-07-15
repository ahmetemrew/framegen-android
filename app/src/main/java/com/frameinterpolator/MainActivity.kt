package com.frameinterpolator

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.frameinterpolator.data.model.AppPreferences
import com.frameinterpolator.data.model.ProcessingState
import com.frameinterpolator.presentation.screen.MainScreen
import com.frameinterpolator.presentation.screen.OnboardingScreen
import com.frameinterpolator.presentation.theme.FrameInterpolatorTheme
import com.frameinterpolator.presentation.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val preferences by viewModel.preferences.collectAsState(initial = AppPreferences())
            var showOnboarding by remember { mutableStateOf(false) }

            val processingState by viewModel.processingState.collectAsState()

            LaunchedEffect(preferences.hasSeenOnboarding) {
                showOnboarding = !preferences.hasSeenOnboarding
            }

            LaunchedEffect(processingState, preferences.keepScreenOn) {
                if (preferences.keepScreenOn && processingState is ProcessingState.Running) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }

            FrameInterpolatorTheme(
                themeMode = preferences.themeMode,
                colorScheme = preferences.colorScheme,
                dynamicColor = preferences.dynamicColors
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (showOnboarding) {
                        OnboardingScreen(
                            onComplete = {
                                viewModel.completeOnboarding()
                                showOnboarding = false
                            },
                            onSkip = {
                                viewModel.completeOnboarding()
                                showOnboarding = false
                            }
                        )
                    } else {
                        MainScreen()
                    }
                }
            }
        }
    }
}
