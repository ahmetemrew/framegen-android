package com.frameinterpolator.presentation.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.frameinterpolator.data.export.ForegroundVideoExportRepository
import com.frameinterpolator.data.export.VideoExportRepository
import com.frameinterpolator.data.model.AppPreferences
import com.frameinterpolator.data.model.ExportHistoryItem
import com.frameinterpolator.data.model.OutputSize
import com.frameinterpolator.data.model.ProcessingConfig
import com.frameinterpolator.data.model.ProcessingOptions
import com.frameinterpolator.data.model.ProcessingState
import com.frameinterpolator.data.model.ThemeMode
import com.frameinterpolator.data.model.VideoMetadata
import com.frameinterpolator.data.repository.AppPreferencesRepository
import com.frameinterpolator.data.repository.ExportHistoryRepository
import com.frameinterpolator.data.repository.VideoRepository
import com.frameinterpolator.presentation.theme.AppColorScheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val videoRepository = VideoRepository(application)
    private val exportRepository: VideoExportRepository = ForegroundVideoExportRepository(application)
    private val preferencesRepository = AppPreferencesRepository(application)
    private val historyRepository = ExportHistoryRepository(application)

    private val _videoMetadata = MutableStateFlow<VideoMetadata?>(null)
    val videoMetadata: StateFlow<VideoMetadata?> = _videoMetadata.asStateFlow()

    private val _processingState = MutableStateFlow<ProcessingState>(ProcessingState.Idle)
    val processingState: StateFlow<ProcessingState> = _processingState.asStateFlow()

    private val _history = MutableStateFlow<List<ExportHistoryItem>>(emptyList())
    val history: StateFlow<List<ExportHistoryItem>> = _history.asStateFlow()

    private val _preferences = MutableStateFlow(AppPreferences())
    val preferences: StateFlow<AppPreferences> = _preferences.asStateFlow()

    private val _mode = MutableStateFlow(ProcessingConfig.Mode.INTERPOLATE)
    val mode: StateFlow<ProcessingConfig.Mode> = _mode.asStateFlow()

    private val _targetFps = MutableStateFlow<Int?>(null)
    val targetFps: StateFlow<Int?> = _targetFps.asStateFlow()

    private val _outputSize = MutableStateFlow<OutputSize?>(null)
    val outputSize: StateFlow<OutputSize?> = _outputSize.asStateFlow()

    private val _quality = MutableStateFlow(ProcessingConfig.QualityPreset.MEDIUM)
    val quality: StateFlow<ProcessingConfig.QualityPreset> = _quality.asStateFlow()

    private val _upscaleQuality = MutableStateFlow(ProcessingConfig.UpscaleQuality.QUALITY)
    val upscaleQuality: StateFlow<ProcessingConfig.UpscaleQuality> = _upscaleQuality.asStateFlow()

    private val _interpolationEngine = MutableStateFlow(ProcessingConfig.InterpolationEngine.AI)
    val interpolationEngine: StateFlow<ProcessingConfig.InterpolationEngine> = _interpolationEngine.asStateFlow()

    init {
        viewModelScope.launch {
            exportRepository.processingState.collect { state ->
                _processingState.value = state
                if (state is ProcessingState.Success) {
                    refreshHistory()
                }
            }
        }
        viewModelScope.launch {
            preferencesRepository.preferences.collect { prefs ->
                _preferences.value = prefs
                _quality.value = prefs.defaultQuality
            }
        }
        refreshHistory()
    }

    fun onVideoSelected(uri: Uri) {
        exportRepository.resetState()
        viewModelScope.launch {
            videoRepository.getVideoMetadata(uri).fold(
                onSuccess = { metadata ->
                    _videoMetadata.value = metadata
                    applyDefaultsForMetadata(metadata)
                    _processingState.value = ProcessingState.Idle
                },
                onFailure = { error ->
                    _videoMetadata.value = null
                    _processingState.value = ProcessingState.Error(
                        message = error.message ?: "Seçilen video okunamadı.",
                        recoverable = true
                    )
                }
            )
        }
    }

    fun setMode(mode: ProcessingConfig.Mode) {
        _mode.value = mode
        _videoMetadata.value?.let(::applyDefaultsForMetadata)
    }

    fun setTargetFps(fps: Int) {
        val sourceFps = _videoMetadata.value?.fps ?: return
        if (ProcessingOptions.isValidTargetFps(sourceFps, fps)) {
            _targetFps.value = fps
        }
    }

    fun setOutputSize(size: OutputSize) {
        if (getAvailableOutputSizes().any { it.width == size.width && it.height == size.height }) {
            _outputSize.value = size
        }
    }

    fun setQuality(quality: ProcessingConfig.QualityPreset) {
        _quality.value = quality
    }

    fun setUpscaleQuality(quality: ProcessingConfig.UpscaleQuality) {
        _upscaleQuality.value = quality
    }

    fun setInterpolationEngine(engine: ProcessingConfig.InterpolationEngine) {
        _interpolationEngine.value = engine
    }

    fun startProcessing() {
        val metadata = _videoMetadata.value ?: return
        exportRepository.startExport(metadata, buildConfigFor(metadata), _preferences.value)
    }

    fun cancelProcessing() {
        exportRepository.cancelExport()
    }

    fun resetProcessing() {
        exportRepository.resetState()
    }

    fun refreshHistory() {
        viewModelScope.launch {
            _history.value = historyRepository.loadHistory()
        }
    }

    fun deleteHistoryItem(uri: Uri) {
        viewModelScope.launch {
            if (historyRepository.deleteHistoryItem(uri)) {
                refreshHistory()
            }
        }
    }

    fun renameHistoryItem(uri: Uri, newDisplayName: String) {
        viewModelScope.launch {
            if (historyRepository.renameHistoryItem(uri, newDisplayName)) {
                refreshHistory()
            }
        }
    }

    fun getAvailableTargetFps(): List<Int> {
        val sourceFps = _videoMetadata.value?.fps ?: return emptyList()
        return ProcessingOptions.availableTargetFps(sourceFps)
    }

    fun getAvailableOutputSizes(): List<OutputSize> {
        val metadata = _videoMetadata.value ?: return emptyList()
        return ProcessingOptions.availableUpscaleSizes(metadata.width, metadata.height)
    }

    fun updateDefaultQuality(quality: ProcessingConfig.QualityPreset) {
        viewModelScope.launch {
            preferencesRepository.updateDefaultQuality(quality)
        }
    }

    fun updateNotifyOnCompletion(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.updateNotifyOnCompletion(enabled)
        }
    }

    fun updateRememberSelections(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.updateRememberLastSelections(enabled)
        }
    }

    fun updateThemeMode(themeMode: ThemeMode) {
        viewModelScope.launch {
            preferencesRepository.updateThemeMode(themeMode)
        }
    }

    fun updateColorScheme(colorScheme: AppColorScheme) {
        viewModelScope.launch {
            preferencesRepository.updateColorScheme(colorScheme)
        }
    }

    fun updateDynamicColors(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.updateDynamicColors(enabled)
        }
    }

    fun updateKeepScreenOn(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.updateKeepScreenOn(enabled)
        }
    }

    fun updateAutoShareOnComplete(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.updateAutoShareOnComplete(enabled)
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            preferencesRepository.updateHasSeenOnboarding(true)
        }
    }

    fun resetSettings() {
        viewModelScope.launch {
            preferencesRepository.clearPreferences()
        }
    }

    fun clearCache() {
        viewModelScope.launch(Dispatchers.IO) {
            getApplication<Application>().cacheDir.deleteRecursively()
        }
    }

    private fun applyDefaultsForMetadata(metadata: VideoMetadata) {
        val availableSizes = getAvailableOutputSizes()
        val availableFps = getAvailableTargetFps()

        if (_preferences.value.rememberLastSelections) {
            _outputSize.value = _outputSize.value?.takeIf { selected ->
                availableSizes.any { it.width == selected.width && it.height == selected.height }
            } ?: availableSizes.firstOrNull()

            _targetFps.value = _targetFps.value?.takeIf {
                ProcessingOptions.isValidTargetFps(metadata.fps, it)
            } ?: availableFps.firstOrNull()
        } else {
            _outputSize.value = availableSizes.firstOrNull()
            _targetFps.value = availableFps.firstOrNull()
            _quality.value = _preferences.value.defaultQuality
            _upscaleQuality.value = ProcessingConfig.UpscaleQuality.QUALITY
            _interpolationEngine.value = ProcessingConfig.InterpolationEngine.AI
        }
    }

    private fun buildConfigFor(metadata: VideoMetadata): ProcessingConfig {
        val fallbackSize = getAvailableOutputSizes().firstOrNull()
            ?: OutputSize(metadata.width, metadata.height, "Orijinal")

        return ProcessingConfig(
            targetFps = _targetFps.value ?: metadata.fps.toInt().coerceAtLeast(30),
            outputSize = _outputSize.value ?: fallbackSize,
            quality = _quality.value,
            mode = _mode.value,
            upscaleQuality = _upscaleQuality.value,
            interpolationEngine = _interpolationEngine.value
        )
    }
}
