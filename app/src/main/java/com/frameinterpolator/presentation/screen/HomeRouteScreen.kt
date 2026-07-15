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
    selectedPreset: BuiltInPreset?,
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
                targetFps = targetFps,
                mode = interpolationMode,
                outputLabel = outputLabel,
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
                VideoInfoCard(metadata = metadata)
            }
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
                    sourceWidth = metadata.width,
                    sourceHeight = metadata.height,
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
                audioOutputFormat = audioOutputFormat,
                presetTitle = selectedPreset?.title,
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
    targetFps: Int?,
    mode: ProcessingConfig.InterpolationMode,
    outputLabel: String?,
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
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.82f)
                    ) {
                        Text(
                            text = "AI STÜDYO",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        text = sourceName ?: "Videonu gerçekten akıcı hale getir",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (sourceName == null) {
                            "Bir video seç, AI ya da hızlı modu belirle ve yeni MP4/GIF çıktını al."
                        } else {
                            "Şu an seçili motor: ${mode.label}. Ayarlarını yapıp export'u başlat."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.82f)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.padding(12.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard(
                    label = "Hedef",
                    value = targetFps?.let { "$it FPS" } ?: "Seçilmedi",
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    label = "Motor",
                    value = mode.shortLabel,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    label = "Çıktı",
                    value = outputLabel ?: "Seçilmedi",
                    modifier = Modifier.weight(1f)
                )
            }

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
                    Text("Toplu seç")
                }
            }
        }
    }
}

@Composable
private fun MetricCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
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
            Text("3. Motor", style = MaterialTheme.typography.titleLarge)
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
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
            ) {
                Text(
                    text = selectedMode.description,
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodySmall
                )
            }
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
            Text("4. Çıktı formatı", style = MaterialTheme.typography.titleLarge)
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
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
            ) {
                Text(
                    text = when (selectedFormat) {
                        ProcessingConfig.OutputFormat.MP4 -> "Standart video dosyası. Ses ve yüksek kalite desteği sunar."
                        ProcessingConfig.OutputFormat.MOV -> "Apple QuickTime formatı. Düzenleme yazılımlarıyla uyumludur."
                        ProcessingConfig.OutputFormat.WEBM -> "WebM formatı. Web ve modern oynatıcılar için verimli kodek sunar."
                        ProcessingConfig.OutputFormat.GIF -> "Animasyonlu GIF. Sessizdir ve sosyal medya paylaşımları için uygundur."
                    },
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodySmall
                )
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
                label = { Text("Görüntülenecek metin") },
                modifier = Modifier.fillMaxWidth(),
                enabled = current.enabled,
                singleLine = false,
                minLines = 2
            )

            Text("Konum", style = MaterialTheme.typography.titleMedium)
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

            Text("Renk", style = MaterialTheme.typography.titleMedium)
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

            Text("Boyut: ${current.size}sp", style = MaterialTheme.typography.titleMedium)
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
    audioOutputFormat: ProcessingConfig.AudioOutputFormat,
    presetTitle: String?,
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
            Text("6. Export al", style = MaterialTheme.typography.titleLarge)
            Text(
                text = if (enabled) {
                    listOfNotNull(
                        interpolationMode.label,
                        targetFps?.let { "$it FPS" },
                        outputLabel,
                        qualityLabel
                    ).joinToString(" • ")
                } else {
                    "Önce kaynak video, hedef FPS ve çıktı boyutunu seç."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (presetTitle != null || estimateLabel != null) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.34f)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        presetTitle?.let {
                            Text(
                                text = "Hazır ayar: $it",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        estimateLabel?.let {
                            Text(
                                text = "Tahmin: $it",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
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
                        ProcessingConfig.InterpolationMode.AI -> if (outputFormat == ProcessingConfig.OutputFormat.GIF) "AI GIF oluştur" else "AI export başlat"
                        ProcessingConfig.InterpolationMode.SLOW_MOTION -> if (outputFormat == ProcessingConfig.OutputFormat.GIF) "Yavaş GIF oluştur" else "Süper yavaş oluştur"
                        ProcessingConfig.InterpolationMode.UPSCALE -> if (outputFormat == ProcessingConfig.OutputFormat.GIF) "Upscale GIF oluştur" else "Upscale başlat"
                        ProcessingConfig.InterpolationMode.EXTRACT_AUDIO -> "${audioOutputFormat.label} ses çıkar"
                        else -> if (outputFormat == ProcessingConfig.OutputFormat.GIF) "Hızlı GIF oluştur" else "Hızlı export başlat"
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
            Text("Yükseltme algoritması", style = MaterialTheme.typography.titleLarge)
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
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
            ) {
                Text(
                    text = selectedQuality.description,
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodySmall
                )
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
            val description = when (selectedFormat) {
                ProcessingConfig.AudioOutputFormat.MP3 -> "Yaygın sıkıştırılmış ses formatı. Küçük dosya, geniş uyumluluk."
                ProcessingConfig.AudioOutputFormat.M4A -> "Apple AAC formatı. Yüksek kalite ve iOS uyumluluğu."
                ProcessingConfig.AudioOutputFormat.WAV -> "Sıkıştırılmamış ham ses. En yüksek kalite, en büyük dosya."
            }
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
            ) {
                Text(
                    text = description,
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun VideoInfoCard(metadata: VideoMetadata) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Video bilgisi", style = MaterialTheme.typography.titleLarge)
            Row(modifier = Modifier.fillMaxWidth()) {
                InfoItem(label = "Çözünürlük", value = "${metadata.width}×${metadata.height}", modifier = Modifier.weight(1f))
                InfoItem(label = "FPS", value = String.format(java.util.Locale.US, "%.2f", metadata.fps), modifier = Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                InfoItem(label = "Süre", value = metadata.durationFormatted, modifier = Modifier.weight(1f))
                InfoItem(label = "Boyut", value = metadata.sizeFormatted, modifier = Modifier.weight(1f))
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                InfoItem(label = "Format", value = metadata.format.substringAfter("/").uppercase(), modifier = Modifier.weight(1f))
                InfoItem(label = "Codec", value = metadata.codec.uppercase(), modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun InfoItem(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold
        )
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
