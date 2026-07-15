package com.frameinterpolator.presentation.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.frameinterpolator.data.export.FontProvider
import com.frameinterpolator.data.export.ForegroundVideoExportRepository
import com.frameinterpolator.data.export.RnnoiseModelProvider
import com.frameinterpolator.data.export.VideoExportRepository
import com.frameinterpolator.data.model.AppPreferences
import com.frameinterpolator.data.model.BuiltInPreset
import com.frameinterpolator.data.model.ExportDiagnostics
import com.frameinterpolator.data.model.ExportHistoryItem
import com.frameinterpolator.data.model.OutputSize
import com.frameinterpolator.data.model.PreviewState
import com.frameinterpolator.data.model.ProcessingConfig
import com.frameinterpolator.data.model.ProcessingOptions
import com.frameinterpolator.data.model.ProcessingState
import com.frameinterpolator.data.model.QueueState
import com.frameinterpolator.data.model.TextOverlay
import com.frameinterpolator.data.model.ThemeMode
import com.frameinterpolator.data.model.VideoFilter
import com.frameinterpolator.data.model.VideoMetadata
import com.frameinterpolator.data.repository.AppPreferencesRepository
import com.frameinterpolator.data.repository.ExportHistoryRepository
import com.frameinterpolator.data.repository.PresetRepository
import com.frameinterpolator.data.repository.VideoRepository
import com.frameinterpolator.util.ExportEstimate
import com.frameinterpolator.util.ExportEstimator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val videoRepository = VideoRepository(application)
    private val exportRepository: VideoExportRepository = ForegroundVideoExportRepository(application)
    private val preferencesRepository = AppPreferencesRepository(application)
    private val historyRepository = ExportHistoryRepository(application)
    private val presetRepository = PresetRepository()

    private val _videoMetadata = MutableStateFlow<VideoMetadata?>(null)
    val videoMetadata: StateFlow<VideoMetadata?> = _videoMetadata.asStateFlow()

    private val _processingState = MutableStateFlow<ProcessingState>(ProcessingState.Idle)
    val processingState: StateFlow<ProcessingState> = _processingState.asStateFlow()

    private val _queueState = MutableStateFlow(QueueState())
    val queueState: StateFlow<QueueState> = _queueState.asStateFlow()

    private val _previewState = MutableStateFlow<PreviewState>(PreviewState.Idle)
    val previewState: StateFlow<PreviewState> = _previewState.asStateFlow()

    private val _diagnostics = MutableStateFlow<ExportDiagnostics?>(null)
    val diagnostics: StateFlow<ExportDiagnostics?> = _diagnostics.asStateFlow()

    private val _history = MutableStateFlow<List<ExportHistoryItem>>(emptyList())
    val history: StateFlow<List<ExportHistoryItem>> = _history.asStateFlow()

    private val _preferences = MutableStateFlow(AppPreferences())
    val preferences: StateFlow<AppPreferences> = _preferences.asStateFlow()

    private val _targetFps = MutableStateFlow<Int?>(null)
    val targetFps: StateFlow<Int?> = _targetFps.asStateFlow()

    private val _outputSize = MutableStateFlow<OutputSize?>(null)
    val outputSize: StateFlow<OutputSize?> = _outputSize.asStateFlow()

    private val _quality = MutableStateFlow(ProcessingConfig.QualityPreset.MEDIUM)
    val quality: StateFlow<ProcessingConfig.QualityPreset> = _quality.asStateFlow()

    private val _outputFormat = MutableStateFlow(ProcessingConfig.OutputFormat.MP4)
    val outputFormat: StateFlow<ProcessingConfig.OutputFormat> = _outputFormat.asStateFlow()

    private val _interpolationMode = MutableStateFlow(ProcessingConfig.InterpolationMode.AI)
    val interpolationMode: StateFlow<ProcessingConfig.InterpolationMode> = _interpolationMode.asStateFlow()

    private val _trimStartMs = MutableStateFlow(0L)
    val trimStartMs: StateFlow<Long> = _trimStartMs.asStateFlow()

    private val _trimEndMs = MutableStateFlow(-1L)
    val trimEndMs: StateFlow<Long> = _trimEndMs.asStateFlow()

    private val _speed = MutableStateFlow(1f)
    val speed: StateFlow<Float> = _speed.asStateFlow()

    private val _reverse = MutableStateFlow(false)
    val reverse: StateFlow<Boolean> = _reverse.asStateFlow()

    private val _mute = MutableStateFlow(false)
    val mute: StateFlow<Boolean> = _mute.asStateFlow()

    private val _rotation = MutableStateFlow(ProcessingConfig.Rotation.NONE)
    val rotation: StateFlow<ProcessingConfig.Rotation> = _rotation.asStateFlow()

    private val _flip = MutableStateFlow(ProcessingConfig.FlipMode.NONE)
    val flip: StateFlow<ProcessingConfig.FlipMode> = _flip.asStateFlow()

    private val _upscaleQuality = MutableStateFlow(ProcessingConfig.UpscaleQuality.QUALITY)
    val upscaleQuality: StateFlow<ProcessingConfig.UpscaleQuality> = _upscaleQuality.asStateFlow()

    private val _audioOutputFormat = MutableStateFlow(ProcessingConfig.AudioOutputFormat.MP3)
    val audioOutputFormat: StateFlow<ProcessingConfig.AudioOutputFormat> = _audioOutputFormat.asStateFlow()

    private val _textOverlay = MutableStateFlow<TextOverlay?>(null)
    val textOverlay: StateFlow<TextOverlay?> = _textOverlay.asStateFlow()

    private val _normalizeAudio = MutableStateFlow(false)
    val normalizeAudio: StateFlow<Boolean> = _normalizeAudio.asStateFlow()

    private val _noiseReduction = MutableStateFlow(false)
    val noiseReduction: StateFlow<Boolean> = _noiseReduction.asStateFlow()

    private val _videoFilter = MutableStateFlow(VideoFilter())
    val videoFilter: StateFlow<VideoFilter> = _videoFilter.asStateFlow()

    private val _stripMetadata = MutableStateFlow(false)
    val stripMetadata: StateFlow<Boolean> = _stripMetadata.asStateFlow()

    private val _selectedPreset = MutableStateFlow<BuiltInPreset?>(null)
    val selectedPreset: StateFlow<BuiltInPreset?> = _selectedPreset.asStateFlow()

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
            exportRepository.queueState.collect { _queueState.value = it }
        }
        viewModelScope.launch {
            exportRepository.previewState.collect { _previewState.value = it }
        }
        viewModelScope.launch {
            exportRepository.diagnostics.collect { _diagnostics.value = it }
        }
        viewModelScope.launch {
            preferencesRepository.preferences.collect { prefs ->
                _preferences.value = prefs
                _stripMetadata.value = prefs.stripMetadata
                if (_videoMetadata.value == null || !prefs.rememberLastSelections) {
                    _quality.value = prefs.defaultQuality
                    if (!prefs.rememberLastSelections) {
                        _interpolationMode.value = ProcessingConfig.InterpolationMode.AI
                    }
                }
            }
        }
        refreshHistory()
    }

    fun builtInPresets(): List<BuiltInPreset> = presetRepository.presets()

    fun onVideoSelected(uri: Uri) {
        exportRepository.resetState()
        exportRepository.clearPreview()
        viewModelScope.launch {
            videoRepository.getVideoMetadata(uri).fold(
                onSuccess = { metadata ->
                    _videoMetadata.value = metadata
                    _trimStartMs.value = 0L
                    _trimEndMs.value = -1L
                    applyDefaultsForMetadata(metadata)
                    _processingState.value = ProcessingState.Idle
                },
                onFailure = { error ->
                    _videoMetadata.value = null
                    _targetFps.value = null
                    _outputSize.value = null
                    _processingState.value = ProcessingState.Error(
                        message = error.message ?: "Seçilen video okunamadı.",
                        recoverable = true
                    )
                }
            )
        }
    }

    fun queueSelectedUris(uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            val jobs = uris.map { uri ->
                async {
                    videoRepository.getVideoMetadata(uri).getOrNull()
                }
            }.awaitAll()
                .filterNotNull()
                .map { metadata ->
                    metadata to buildConfigFor(metadata)
                }

            if (jobs.isNotEmpty()) {
                exportRepository.enqueueExports(jobs, _preferences.value)
            }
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

    fun refreshHistory() {
        viewModelScope.launch {
            _history.value = historyRepository.loadHistory()
        }
    }

    fun getAvailableFps(): List<Int> {
        val sourceFps = _videoMetadata.value?.fps ?: return emptyList()
        return ProcessingOptions.availableTargetFps(sourceFps)
    }

    fun isLowSourceFps(): Boolean {
        val sourceFps = _videoMetadata.value?.fps ?: return false
        return ProcessingOptions.isLowSourceFps(sourceFps)
    }

    fun getAvailableOutputSizes(): List<OutputSize> {
        val metadata = _videoMetadata.value ?: return emptyList()
        return if (_interpolationMode.value == ProcessingConfig.InterpolationMode.UPSCALE) {
            ProcessingOptions.availableUpscaleSizes(metadata.width, metadata.height)
        } else {
            ProcessingOptions.availableOutputSizes(metadata.width, metadata.height)
        }
    }

    fun setTargetFps(fps: Int) {
        if (_interpolationMode.value == ProcessingConfig.InterpolationMode.COMPRESS ||
            _interpolationMode.value == ProcessingConfig.InterpolationMode.UPSCALE
        ) return
        val sourceFps = _videoMetadata.value?.fps ?: return
        if (ProcessingOptions.isValidTargetFps(sourceFps, fps)) {
            _targetFps.value = fps
        }
    }

    fun setInterpolationMode(mode: ProcessingConfig.InterpolationMode) {
        _interpolationMode.value = mode
        if (mode == ProcessingConfig.InterpolationMode.AI ||
            mode == ProcessingConfig.InterpolationMode.SLOW_MOTION
        ) {
            _rotation.value = ProcessingConfig.Rotation.NONE
        }
        val metadata = _videoMetadata.value
        when (mode) {
            ProcessingConfig.InterpolationMode.COMPRESS,
            ProcessingConfig.InterpolationMode.UPSCALE -> {
                _targetFps.value = metadata?.fps?.toInt()
                _speed.value = 1f
            }
            ProcessingConfig.InterpolationMode.SLOW_MOTION -> {
                val sourceFps = metadata?.fps ?: 30.0
                _targetFps.value = (sourceFps * 4).toInt().coerceAtMost(240)
                _speed.value = 0.25f
            }
            else -> {
                _speed.value = 1f
                if (_targetFps.value == null) {
                    _targetFps.value = getAvailableFps().firstOrNull()
                }
            }
        }
        // Re-evaluate output size so upscale mode cannot keep a smaller resolution
        applyOutputSizeForMode()
    }

    fun setOutputFormat(format: ProcessingConfig.OutputFormat) {
        _outputFormat.value = format
    }

    fun setTrimStartMs(value: Long) {
        val duration = _videoMetadata.value?.duration ?: return
        _trimStartMs.value = value.coerceIn(0, duration)
        if (_trimEndMs.value > 0 && _trimStartMs.value >= _trimEndMs.value) {
            _trimEndMs.value = duration
        }
    }

    fun setTrimEndMs(value: Long) {
        val duration = _videoMetadata.value?.duration ?: return
        _trimEndMs.value = if (value <= 0) duration else value.coerceIn(0, duration)
        if (_trimStartMs.value >= _trimEndMs.value) {
            _trimStartMs.value = 0
        }
    }

    fun setSpeed(value: Float) {
        _speed.value = value.coerceIn(0.25f, 4f)
    }

    fun setReverse(enabled: Boolean) {
        _reverse.value = enabled
    }

    fun setMute(enabled: Boolean) {
        _mute.value = enabled
    }

    fun setRotation(rotation: ProcessingConfig.Rotation) {
        _rotation.value = rotation
    }

    fun setFlip(flip: ProcessingConfig.FlipMode) {
        _flip.value = flip
    }

    fun setUpscaleQuality(quality: ProcessingConfig.UpscaleQuality) {
        _upscaleQuality.value = quality
    }

    fun setAudioOutputFormat(format: ProcessingConfig.AudioOutputFormat) {
        _audioOutputFormat.value = format
    }

    fun setTextOverlay(overlay: TextOverlay?) {
        _textOverlay.value = overlay
    }

    fun setNormalizeAudio(enabled: Boolean) {
        _normalizeAudio.value = enabled
    }

    fun setNoiseReduction(enabled: Boolean) {
        _noiseReduction.value = enabled
    }

    fun setVideoFilter(filter: VideoFilter) {
        _videoFilter.value = filter
    }

    fun validateCustomTargetFps(input: String): String? {
        if (_interpolationMode.value == ProcessingConfig.InterpolationMode.COMPRESS ||
            _interpolationMode.value == ProcessingConfig.InterpolationMode.UPSCALE ||
            _interpolationMode.value == ProcessingConfig.InterpolationMode.SLOW_MOTION
        ) {
            return "Bu modda FPS değiştirilmez."
        }
        val sourceFps = _videoMetadata.value?.fps ?: return "Önce bir video seç."
        val targetFps = input.trim().toIntOrNull() ?: return "Tam sayı gir."

        return when {
            targetFps.toDouble() <= sourceFps -> "Hedef FPS kaynak videodan daha yüksek olmalı."
            targetFps > 240 -> "Hedef FPS en fazla 240 olabilir."
            else -> null
        }
    }

    fun applyCustomTargetFps(input: String): Boolean {
        if (_interpolationMode.value == ProcessingConfig.InterpolationMode.COMPRESS ||
            _interpolationMode.value == ProcessingConfig.InterpolationMode.UPSCALE ||
            _interpolationMode.value == ProcessingConfig.InterpolationMode.SLOW_MOTION
        ) return false
        val error = validateCustomTargetFps(input)
        if (error == null) {
            _targetFps.value = input.trim().toInt()
            return true
        }
        return false
    }

    fun setOutputSize(size: OutputSize) {
        if (getAvailableOutputSizes().any { it.width == size.width && it.height == size.height }) {
            _outputSize.value = size
        }
    }

    fun setQuality(quality: ProcessingConfig.QualityPreset) {
        _quality.value = quality
    }

    fun applyPreset(preset: BuiltInPreset) {
        _selectedPreset.value = preset
        val metadata = _videoMetadata.value ?: return
        val resolved = presetRepository.resolvePreset(preset, metadata)
        _outputSize.value = resolved.outputSize
        _quality.value = resolved.quality
        if (preset == BuiltInPreset.COMPACT) {
            _interpolationMode.value = ProcessingConfig.InterpolationMode.COMPRESS
            _targetFps.value = metadata.fps.toInt()
        } else {
            _interpolationMode.value = ProcessingConfig.InterpolationMode.AI
            _targetFps.value = resolved.targetFps
        }
    }

    fun startProcessing() {
        val metadata = _videoMetadata.value ?: return
        exportRepository.startExport(metadata, buildConfigFor(metadata), _preferences.value)
    }

    fun cancelProcessing() {
        exportRepository.cancelExport()
    }

    fun clearQueue() {
        exportRepository.clearQueue()
    }

    fun generatePreview() {
        val metadata = _videoMetadata.value ?: return
        viewModelScope.launch {
            exportRepository.generatePreview(metadata, buildConfigFor(metadata))
        }
    }

    fun clearPreview() {
        exportRepository.clearPreview()
    }

    fun clearDiagnostics() {
        exportRepository.clearDiagnostics()
    }

    fun resetProcessing() {
        exportRepository.resetState()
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

    fun updateDetailedDiagnostics(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.updateDetailedDiagnostics(enabled)
            if (!enabled) {
                exportRepository.clearDiagnostics()
            }
        }
    }

    fun updateThemeMode(themeMode: ThemeMode) {
        viewModelScope.launch {
            preferencesRepository.updateThemeMode(themeMode)
        }
    }

    fun updateColorScheme(colorScheme: com.frameinterpolator.presentation.theme.AppColorScheme) {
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

    fun updateStripMetadata(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.updateStripMetadata(enabled)
        }
    }

    fun updateAutoShareOnComplete(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.updateAutoShareOnComplete(enabled)
        }
    }

    fun updateVibrateOnCompletion(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.updateVibrateOnCompletion(enabled)
        }
    }

    fun updateHasSeenOnboarding(seen: Boolean) {
        viewModelScope.launch {
            preferencesRepository.updateHasSeenOnboarding(seen)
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
            getApplication<android.app.Application>().cacheDir.deleteRecursively()
        }
    }

    fun currentEstimate(): ExportEstimate? {
        val metadata = _videoMetadata.value ?: return null
        val target = _targetFps.value ?: return null
        val size = _outputSize.value ?: return null
        return ExportEstimator.estimate(metadata, target, size, _quality.value)
    }

    private fun applyDefaultsForMetadata(metadata: VideoMetadata) {
        val preset = _selectedPreset.value
        if (preset != null) {
            val resolved = presetRepository.resolvePreset(preset, metadata)
            _targetFps.value = resolved.targetFps
            _outputSize.value = resolved.outputSize
            _quality.value = resolved.quality
            return
        }

        if (_preferences.value.rememberLastSelections) {
            when (_interpolationMode.value) {
                ProcessingConfig.InterpolationMode.COMPRESS,
                ProcessingConfig.InterpolationMode.UPSCALE -> {
                    _targetFps.value = metadata.fps.toInt()
                    _speed.value = 1f
                }
                ProcessingConfig.InterpolationMode.SLOW_MOTION -> {
                    _targetFps.value = (metadata.fps * 4).toInt().coerceAtMost(240)
                    _speed.value = 0.25f
                }
                else -> {
                    _speed.value = 1f
                    _targetFps.value = _targetFps.value?.takeIf {
                        ProcessingOptions.isValidTargetFps(metadata.fps, it)
                    } ?: getAvailableFps().firstOrNull()
                }
            }
            _outputSize.value = _outputSize.value?.takeIf { selected ->
                getAvailableOutputSizes().any { it.width == selected.width && it.height == selected.height }
            } ?: getAvailableOutputSizes().firstOrNull()
        } else {
            _targetFps.value = getAvailableFps().firstOrNull()
            _outputSize.value = getAvailableOutputSizes().firstOrNull()
            _quality.value = _preferences.value.defaultQuality
            _interpolationMode.value = ProcessingConfig.InterpolationMode.AI
            _outputFormat.value = ProcessingConfig.OutputFormat.MP4
            _trimStartMs.value = 0L
            _trimEndMs.value = -1L
            _speed.value = 1f
            _reverse.value = false
            _mute.value = false
            _rotation.value = ProcessingConfig.Rotation.NONE
            _upscaleQuality.value = ProcessingConfig.UpscaleQuality.QUALITY
            _flip.value = ProcessingConfig.FlipMode.NONE
            _videoFilter.value = VideoFilter()
            _noiseReduction.value = false
        }
    }

    private fun applyOutputSizeForMode() {
        _outputSize.value = _outputSize.value?.takeIf { selected ->
            getAvailableOutputSizes().any { it.width == selected.width && it.height == selected.height }
        } ?: getAvailableOutputSizes().firstOrNull()
    }

    private fun buildConfigFor(metadata: VideoMetadata): ProcessingConfig {
        val fallbackSize = getAvailableOutputSizes().firstOrNull()
            ?: OutputSize(metadata.width, metadata.height, "Orijinal")

        return ProcessingConfig(
            targetFps = _targetFps.value
                ?: getAvailableFps().firstOrNull()
                ?: (metadata.fps.toInt() + 1).coerceAtMost(240),
            outputSize = _outputSize.value ?: fallbackSize,
            quality = _quality.value,
            interpolationMode = _interpolationMode.value,
            outputFormat = _outputFormat.value,
            trimStartMs = _trimStartMs.value,
            trimEndMs = _trimEndMs.value,
            speed = _speed.value,
            reverse = _reverse.value,
            mute = _mute.value,
            rotation = _rotation.value,
            upscaleQuality = _upscaleQuality.value,
            flip = _flip.value,
            stripMetadata = _stripMetadata.value,
            audioOutputFormat = _audioOutputFormat.value,
            textOverlay = _textOverlay.value,
            normalizeAudio = _normalizeAudio.value,
            noiseReduction = _noiseReduction.value,
            rnnoiseModelPath = if (_noiseReduction.value) {
                RnnoiseModelProvider.getModelFile(getApplication())?.absolutePath
            } else null,
            fontPath = FontProvider.getDefaultFontPath(),
            videoFilter = _videoFilter.value
        )
    }
}
