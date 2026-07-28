package com.frameinterpolator.presentation.screen

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.frameinterpolator.data.model.ProcessingState
import com.frameinterpolator.presentation.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: MainViewModel = viewModel()
) {
    val context = LocalContext.current
    val navController = rememberNavController()

    val videoMetadata by viewModel.videoMetadata.collectAsState()
    val processingState by viewModel.processingState.collectAsState()
    val history by viewModel.history.collectAsState()
    val preferences by viewModel.preferences.collectAsState()
    val mode by viewModel.mode.collectAsState()
    val targetFps by viewModel.targetFps.collectAsState()
    val outputSize by viewModel.outputSize.collectAsState()
    val quality by viewModel.quality.collectAsState()
    val upscaleQuality by viewModel.upscaleQuality.collectAsState()
    val interpolationEngine by viewModel.interpolationEngine.collectAsState()

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let(viewModel::onVideoSelected)
    }

    fun selectVideo() {
        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
    }

    fun openVideo(uri: Uri) {
        context.startActivity(
            Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "video/mp4")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        )
    }

    fun shareVideo(uri: Uri) {
        context.startActivity(
            Intent.createChooser(
                Intent(Intent.ACTION_SEND).apply {
                    type = "video/mp4"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                },
                "Videoyu paylaş"
            )
        )
    }

    fun openOutputFolder() {
        val folderUri = Uri.parse("content://com.android.externalstorage.documents/document/primary:Movies/FrameForge")
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(folderUri, "vnd.android.document/directory")
        }
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "Çıktı klasörü: Movies/FrameForge", Toast.LENGTH_LONG).show()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
                    actionIconContentColor = MaterialTheme.colorScheme.onBackground
                ),
                title = {
                    Text(
                        text = "FrameForge",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                actions = {
                    IconButton(onClick = { navController.navigate("history") }) {
                        Icon(Icons.Default.History, contentDescription = "Geçmiş")
                    }
                    IconButton(onClick = { navController.navigate("settings") }) {
                        Icon(Icons.Default.Settings, contentDescription = "Ayarlar")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
                            MaterialTheme.colorScheme.background
                        )
                    )
                )
                .padding(paddingValues)
        ) {
            NavHost(
                navController = navController,
                startDestination = "home"
            ) {
                composable("home") {
                    HomeScreen(
                        videoMetadata = videoMetadata,
                        processingState = processingState,
                        mode = mode,
                        targetFps = targetFps,
                        outputSize = outputSize,
                        quality = quality,
                        upscaleQuality = upscaleQuality,
                        interpolationEngine = interpolationEngine,
                        availableFps = viewModel.getAvailableTargetFps(),
                        availableSizes = viewModel.getAvailableOutputSizes(),
                        onSelectVideo = ::selectVideo,
                        onModeChange = viewModel::setMode,
                        onTargetFpsChange = viewModel::setTargetFps,
                        onOutputSizeChange = viewModel::setOutputSize,
                        onQualityChange = viewModel::setQuality,
                        onUpscaleQualityChange = viewModel::setUpscaleQuality,
                        onInterpolationEngineChange = viewModel::setInterpolationEngine,
                        onStartProcessing = viewModel::startProcessing,
                        onCancelProcessing = viewModel::cancelProcessing,
                        onDismissProcessing = viewModel::resetProcessing,
                        onOpenVideo = ::openVideo,
                        onShareVideo = ::shareVideo
                    )
                }

                composable("history") {
                    HistoryScreen(
                        history = history,
                        onBack = { navController.popBackStack() },
                        onRefresh = viewModel::refreshHistory,
                        onOpenVideo = ::openVideo,
                        onShareVideo = ::shareVideo,
                        onDelete = viewModel::deleteHistoryItem,
                        onRename = viewModel::renameHistoryItem,
                        onOpenFolder = ::openOutputFolder
                    )
                }

                composable("settings") {
                    SettingsScreen(
                        preferences = preferences,
                        onBack = { navController.popBackStack() },
                        onQualityChanged = viewModel::updateDefaultQuality,
                        onNotifyChanged = viewModel::updateNotifyOnCompletion,
                        onThemeModeChanged = viewModel::updateThemeMode,
                        onColorSchemeChanged = viewModel::updateColorScheme,
                        onDynamicColorsChanged = viewModel::updateDynamicColors,
                        onKeepScreenOnChanged = viewModel::updateKeepScreenOn,
                        onAutoShareChanged = viewModel::updateAutoShareOnComplete,
                        onResetSettings = viewModel::resetSettings,
                        onClearCache = viewModel::clearCache
                    )
                }
            }
        }
    }
}
