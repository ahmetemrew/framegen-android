package com.frameinterpolator.presentation.screen

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.frameinterpolator.data.model.BuiltInPreset
import com.frameinterpolator.data.model.OutputSize
import com.frameinterpolator.data.model.ProcessingConfig
import com.frameinterpolator.data.model.ProcessingState
import com.frameinterpolator.data.model.TextOverlay
import com.frameinterpolator.data.model.VideoFilter
import com.frameinterpolator.data.model.VideoMetadata
import com.frameinterpolator.presentation.component.EditOptionsCard
import com.frameinterpolator.presentation.component.FPSSelectorCard
import com.frameinterpolator.presentation.component.ProcessingCard
import com.frameinterpolator.presentation.component.QualityCard
import com.frameinterpolator.presentation.component.ResolutionCard
import com.frameinterpolator.presentation.component.VideoSelectionCard

@Composable
fun HomeRouteScreen(
    videoMetadata: VideoMetadata?,
    processingState: ProcessingState,
    targetFps: Int?,
    outputLabel: String?,
    quality: ProcessingConfig.QualityPreset,
    interpolationMode: ProcessingConfig.InterpolationMode,
    outputFormat: ProcessingConfig.OutputFormat,
    trimStartMs: Long,
    trimEndMs: Long,
    speed: Float,
    reverse: Boolean,
    mute: Boolean,
    normalizeAudio: Boolean,
    noiseReduction: Boolean,
    rotation: ProcessingConfig.Rotation,
    flip: ProcessingConfig.FlipMode,
    estimateLabel: String?,
    availableFps: List<Int>,
    availableSizes: List<OutputSize>,
    showLowFpsWarning: Boolean,
    onSelectVideo: () -> Unit,
    onSelectMultiple: () -> Unit,
    onSetTargetFps: (Int) -> Unit,
    onSetInterpolationMode: (ProcessingConfig.InterpolationMode) -> Unit,
    onApplyCustomFps: (String) -> Boolean,
    validateCustomFps: (String) -> String?,
    onSetOutputSize: (OutputSize) -> Unit,
    onSetQuality: (ProcessingConfig.QualityPreset) -> Unit,
    onSetOutputFormat: (ProcessingConfig.OutputFormat) -> Unit,
    onTrimChange: (Long, Long) -> Unit,
    onSetSpeed: (Float) -> Unit,
    onSetReverse: (Boolean) -> Unit,
    onSetMute: (Boolean) -> Unit,
    onSetNormalizeAudio: (Boolean) -> Unit,
    onSetNoiseReduction: (Boolean) -> Unit,
    onSetRotation: (ProcessingConfig.Rotation) -> Unit,
    onSetFlip: (ProcessingConfig.FlipMode) -> Unit,
    upscaleQuality: ProcessingConfig.UpscaleQuality,
    onSetUpscaleQuality: (ProcessingConfig.UpscaleQuality) -> Unit,
    audioOutputFormat: ProcessingConfig.AudioOutputFormat,
    onSetAudioOutputFormat: (ProcessingConfig.AudioOutputFormat) -> Unit,
    textOverlay: TextOverlay?,
    onSetTextOverlay: (TextOverlay?) -> Unit,
    videoFilter: VideoFilter,
    onSetVideoFilter: (VideoFilter) -> Unit,
    onStartProcessing: () -> Unit,
    onCancelProcessing: () -> Unit,
    onDismissProcessing: () -> Unit,
    onOpenVideo: (Uri) -> Unit,
    onShareVideo: (Uri) -> Unit
) {
    val isAudioMode = interpolationMode == ProcessingConfig.InterpolationMode.EXTRACT_AUDIO
    val exportEnabled = videoMetadata != null &&
        processingState != ProcessingState.Preparing &&
        processingState !is ProcessingState.Running &&
        (isAudioMode || (targetFps != null && outputLabel != null))

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            HeroPanel(
                sourceName = videoMetadata?.name,
                onSelectVideo = onSelectVideo,
                onSelectMultiple = onSelectMultiple
            )
        }

        item {
            VideoSelectionCard(
                videoMetadata = videoMetadata,
                onSelectVideo = onSelectVideo
            )
        }

        videoMetadata?.let { metadata ->
            item {
                FPSSelectorCard(
                    sourceFps = metadata.fps,
                    showLowFpsWarning = showLowFpsWarning,
                    selectedFps = targetFps,
                    availableFps = availableFps,
                    onFpsSelected = onSetTargetFps,
                    onApplyCustomFps = onApplyCustomFps,
                    validateCustomFps = validateCustomFps,
                    locked = interpolationMode == ProcessingConfig.InterpolationMode.SLOW_MOTION,
                    lockedMessage = targetFps?.let { "Süper yavaş modunda hedef FPS otomatik: $it FPS" }
                )
            }
            item {
                ModeSelectorCard(
                    selectedMode = interpolationMode,
                    onModeSelected = onSetInterpolationMode
                )
            }
            item {
                OutputFormatCard(
                    selectedFormat = outputFormat,
                    onFormatSelected = onSetOutputFormat
                )
            }
            item {
                TextOverlayCard(
                    overlay = textOverlay,
                    onOverlayChanged = onSetTextOverlay
                )
            }
            if (!isAudioMode) {
                item {
                    VideoFiltersCard(
                        filter = videoFilter,
                        onFilterChanged = onSetVideoFilter
                    )
                }
            }
            item {
                ResolutionCard(
                    selectedSize = availableSizes.firstOrNull { it.label == outputLabel } ?: availableSizes.firstOrNull(),
                    availableSizes = availableSizes,
                    onResolutionChanged = onSetOutputSize
                )
            }
            item {
                QualityCard(
                    selectedQuality = quality,
                    onQualityChanged = onSetQuality
                )
            }
            if (interpolationMode == ProcessingConfig.InterpolationMode.UPSCALE) {
                item {
                    UpscaleQualityCard(
                        selectedQuality = upscaleQuality,
                        onQualityChanged = onSetUpscaleQuality
                    )
                }
            }
            if (interpolationMode == ProcessingConfig.InterpolationMode.EXTRACT_AUDIO) {
                item {
                    AudioFormatCard(
                        selectedFormat = audioOutputFormat,
                        onFormatChanged = onSetAudioOutputFormat
                    )
                }
            }
            item {
                EditOptionsCard(
                    durationMillis = metadata.duration,
                    trimStartMs = trimStartMs,
                    trimEndMs = trimEndMs,
                    speed = speed,
                    reverse = reverse,
                    mute = mute,
                    normalizeAudio = normalizeAudio,
                    noiseReduction = noiseReduction,
                    rotation = rotation,
                    rotationEnabled = interpolationMode != ProcessingConfig.InterpolationMode.AI &&
                        interpolationMode != ProcessingConfig.InterpolationMode.SLOW_MOTION,
                    flip = flip,
                    normalizeAudioEnabled = !isAudioMode,
                    slowMotion = interpolationMode == ProcessingConfig.InterpolationMode.SLOW_MOTION,
                    onTrimChange = onTrimChange,
                    onSpeedChange = onSetSpeed,
                    onReverseChange = onSetReverse,
                    onMuteChange = onSetMute,
                    onNormalizeAudioChange = onSetNormalizeAudio,
                    onNoiseReductionChange = onSetNoiseReduction,
                    onRotationChange = onSetRotation,
                    onFlipChange = onSetFlip
                )
            }
        }

        item {
            ExportActionCard(
                targetFps = targetFps,
                outputLabel = outputLabel,
                qualityLabel = quality.label,
                interpolationMode = interpolationMode,
                outputFormat = outputFormat,
                estimateLabel = estimateLabel,
                enabled = exportEnabled,
                onStartProcessing = onStartProcessing
            )
        }

        item {
            ProcessingCard(
                state = processingState,
                onOpenVideo = onOpenVideo,
                onShareVideo = onShareVideo,
                onCancel = onCancelProcessing,
                onDismiss = onDismissProcessing
            )
        }

        item { Spacer(modifier = Modifier.height(90.dp)) }
    }
}

@Composable
private fun HeroPanel(
    sourceName: String?,
    onSelectVideo: () -> Unit,
    onSelectMultiple: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = sourceName ?: "Video seç ve akıcı hale getir",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onSelectVideo,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.VideoLibrary, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Video seç")
                }
                OutlinedButton(
                    onClick = onSelectMultiple,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.FolderOpen, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Toplu")
                }
            }
        }
    }
}

@Composable
private fun ModeSelectorCard(
    selectedMode: ProcessingConfig.InterpolationMode,
    onModeSelected: (ProcessingConfig.InterpolationMode) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Motor", style = MaterialTheme.typography.titleLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ProcessingConfig.InterpolationMode.entries.forEach { mode ->
                    FilterChip(
                        selected = mode == selectedMode,
                        onClick = { onModeSelected(mode) },
                        label = { Text(mode.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
            }
            Text(
                text = selectedMode.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun OutputFormatCard(
    selectedFormat: ProcessingConfig.OutputFormat,
    onFormatSelected: (ProcessingConfig.OutputFormat) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Format", style = MaterialTheme.typography.titleLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ProcessingConfig.OutputFormat.entries.forEach { format ->
                    FilterChip(
                        selected = format == selectedFormat,
                        onClick = { onFormatSelected(format) },
                        label = { Text(format.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun TextOverlayCard(
    overlay: TextOverlay?,
    onOverlayChanged: (TextOverlay?) -> Unit
) {
    val current = overlay ?: TextOverlay(text = "", enabled = false)
    var localText by remember(current.text) { mutableStateOf(current.text) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Metin / Altyazı", style = MaterialTheme.typography.titleLarge)
                Switch(
                    checked = current.enabled,
                    onCheckedChange = { enabled ->
                        onOverlayChanged(current.copy(enabled = enabled).takeIf { it.text.isNotBlank() || enabled })
                    }
                )
            }

            OutlinedTextField(
                value = localText,
                onValueChange = {
                    localText = it
                    onOverlayChanged(current.copy(text = it).takeIf { o -> o.text.isNotBlank() || o.enabled })
                },
                label = { Text("Metin") },
                modifier = Modifier.fillMaxWidth(),
                enabled = current.enabled,
                singleLine = false,
                minLines = 2
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextOverlay.Position.entries.forEach { position ->
                    FilterChip(
                        selected = position == current.position,
                        onClick = { onOverlayChanged(current.copy(position = position)) },
                        label = { Text(position.label) },
                        enabled = current.enabled,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
            }

            val colors = listOf("white" to "Beyaz", "black" to "Siyah", "yellow" to "Sarı", "red" to "Kırmızı")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                colors.forEach { (value, label) ->
                    FilterChip(
                        selected = value == current.color,
                        onClick = { onOverlayChanged(current.copy(color = value)) },
                        label = { Text(label) },
                        enabled = current.enabled,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Boyut", style = MaterialTheme.typography.bodyMedium)
                Text("${current.size}sp", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Slider(
                value = current.size.toFloat(),
                onValueChange = { onOverlayChanged(current.copy(size = it.toInt())) },
                valueRange = 12f..72f,
                steps = 14,
                enabled = current.enabled
            )
        }
    }
}

@Composable
private fun ExportActionCard(
    targetFps: Int?,
    outputLabel: String?,
    qualityLabel: String,
    interpolationMode: ProcessingConfig.InterpolationMode,
    outputFormat: ProcessingConfig.OutputFormat,
    estimateLabel: String?,
    enabled: Boolean,
    onStartProcessing: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Export", style = MaterialTheme.typography.titleLarge)
            Text(
                text = if (enabled) {
                    listOfNotNull(
                        interpolationMode.shortLabel,
                        targetFps?.let { "$it FPS" },
                        outputLabel,
                        qualityLabel
                    ).joinToString(" • ")
                } else {
                    "Video, FPS ve boyut seç."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            estimateLabel?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Button(
                onClick = onStartProcessing,
                enabled = enabled,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    when (interpolationMode) {
                        ProcessingConfig.InterpolationMode.EXTRACT_AUDIO -> "Ses çıkar"
                        else -> if (outputFormat == ProcessingConfig.OutputFormat.GIF) "GIF oluştur" else "Export başlat"
                    }
                )
            }
        }
    }
}

@Composable
private fun UpscaleQualityCard(
    selectedQuality: ProcessingConfig.UpscaleQuality,
    onQualityChanged: (ProcessingConfig.UpscaleQuality) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Algoritma", style = MaterialTheme.typography.titleLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ProcessingConfig.UpscaleQuality.entries.forEach { quality ->
                    FilterChip(
                        selected = quality == selectedQuality,
                        onClick = { onQualityChanged(quality) },
                        label = { Text(quality.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun AudioFormatCard(
    selectedFormat: ProcessingConfig.AudioOutputFormat,
    onFormatChanged: (ProcessingConfig.AudioOutputFormat) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Ses formatı", style = MaterialTheme.typography.titleLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ProcessingConfig.AudioOutputFormat.entries.forEach { format ->
                    FilterChip(
                        selected = format == selectedFormat,
                        onClick = { onFormatChanged(format) },
                        label = { Text(format.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun VideoFiltersCard(
    filter: VideoFilter,
    onFilterChanged: (VideoFilter) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Görüntü filtreleri", style = MaterialTheme.typography.titleLarge)
                if (filter.isActive) {
                    TextButton(onClick = { onFilterChanged(VideoFilter()) }) {
                        Text("Sıfırla")
                    }
                }
            }

            VideoFilterSlider(
                label = "Parlaklık",
                value = filter.brightness,
                valueRange = -0.5f..0.5f,
                steps = 19,
                onValueChange = { onFilterChanged(filter.copy(brightness = it)) }
            )
            VideoFilterSlider(
                label = "Kontrast",
                value = filter.contrast,
                valueRange = 0.5f..1.5f,
                steps = 19,
                onValueChange = { onFilterChanged(filter.copy(contrast = it)) }
            )
            VideoFilterSlider(
                label = "Doygunluk",
                value = filter.saturation,
                valueRange = 0f..2f,
                steps = 19,
                onValueChange = { onFilterChanged(filter.copy(saturation = it)) }
            )
            VideoFilterSlider(
                label = "Keskinlik",
                value = filter.sharpness,
                valueRange = 0f..1.5f,
                steps = 14,
                onValueChange = { onFilterChanged(filter.copy(sharpness = it)) }
            )
        }
    }
}

@Composable
private fun VideoFilterSlider(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    onValueChange: (Float) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = String.format(java.util.Locale.US, "%.2f", value),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps
        )
    }
}
