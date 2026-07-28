package com.frameinterpolator.presentation.screen

import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Hd
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.frameinterpolator.data.model.OutputSize
import com.frameinterpolator.data.model.ProcessingConfig
import com.frameinterpolator.data.model.ProcessingState
import com.frameinterpolator.data.model.VideoMetadata
import com.frameinterpolator.presentation.theme.AccentBlue
import com.frameinterpolator.presentation.theme.AccentViolet
import com.frameinterpolator.presentation.theme.SurfaceDark
import com.frameinterpolator.util.Formatters

@Composable
fun HomeScreen(
    videoMetadata: VideoMetadata?,
    processingState: ProcessingState,
    mode: ProcessingConfig.Mode,
    targetFps: Int?,
    outputSize: OutputSize?,
    quality: ProcessingConfig.QualityPreset,
    upscaleQuality: ProcessingConfig.UpscaleQuality,
    interpolationEngine: ProcessingConfig.InterpolationEngine,
    availableFps: List<Int>,
    availableSizes: List<OutputSize>,
    onSelectVideo: () -> Unit,
    onModeChange: (ProcessingConfig.Mode) -> Unit,
    onTargetFpsChange: (Int) -> Unit,
    onOutputSizeChange: (OutputSize) -> Unit,
    onQualityChange: (ProcessingConfig.QualityPreset) -> Unit,
    onUpscaleQualityChange: (ProcessingConfig.UpscaleQuality) -> Unit,
    onInterpolationEngineChange: (ProcessingConfig.InterpolationEngine) -> Unit,
    onStartProcessing: () -> Unit,
    onCancelProcessing: () -> Unit,
    onDismissProcessing: () -> Unit,
    onOpenVideo: (Uri) -> Unit,
    onShareVideo: (Uri) -> Unit
) {
    val isProcessing = processingState == ProcessingState.Preparing || processingState is ProcessingState.Running
    val canStart = videoMetadata != null && !isProcessing &&
        (mode == ProcessingConfig.Mode.INTERPOLATE && targetFps != null ||
            mode == ProcessingConfig.Mode.UPSCALE && outputSize != null)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            HeaderText()
        }

        item {
            VideoPickerCard(
                videoMetadata = videoMetadata,
                onSelectVideo = onSelectVideo
            )
        }

        videoMetadata?.let {
            item {
                ModeSelector(
                    selectedMode = mode,
                    onModeChange = onModeChange
                )
            }

            item {
                OptionsPanel(
                    mode = mode,
                    targetFps = targetFps,
                    outputSize = outputSize,
                    quality = quality,
                    upscaleQuality = upscaleQuality,
                    interpolationEngine = interpolationEngine,
                    availableFps = availableFps,
                    availableSizes = availableSizes,
                    onTargetFpsChange = onTargetFpsChange,
                    onOutputSizeChange = onOutputSizeChange,
                    onQualityChange = onQualityChange,
                    onUpscaleQualityChange = onUpscaleQualityChange,
                    onInterpolationEngineChange = onInterpolationEngineChange
                )
            }
        }

        if (processingState != ProcessingState.Idle) {
            item {
                ProgressPanel(
                    state = processingState,
                    onOpenVideo = onOpenVideo,
                    onShareVideo = onShareVideo,
                    onCancel = onCancelProcessing,
                    onDismiss = onDismissProcessing
                )
            }
        }

        item {
            EnhanceButton(
                enabled = canStart,
                mode = mode,
                onClick = onStartProcessing
            )
        }

        item { Spacer(modifier = Modifier.height(32.dp)) }
    }
}

@Composable
private fun HeaderText() {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "Videonu iyileştir",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Kare hızını AI ile arttır veya çözünürlüğü yükselt. Tümü cihazında, offline.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun VideoPickerCard(
    videoMetadata: VideoMetadata?,
    onSelectVideo: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .clickable(onClick = onSelectVideo),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = SurfaceDark.copy(alpha = 0.6f)
        )
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (videoMetadata == null) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = AccentBlue.copy(alpha = 0.18f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddPhotoAlternate,
                            contentDescription = null,
                            modifier = Modifier
                                .size(56.dp)
                                .padding(14.dp),
                            tint = AccentBlue
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Video seç",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Galerinden bir video yükle",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = AccentBlue.copy(alpha = 0.18f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(48.dp)
                                    .padding(12.dp),
                                tint = AccentBlue
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = videoMetadata.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${videoMetadata.width}×${videoMetadata.height}  •  ${videoMetadata.fps.toInt()} FPS  •  ${videoMetadata.durationFormatted}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = onSelectVideo,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Başka video seç")
                    }
                }
            }
        }
    }
}

@Composable
private fun ModeSelector(
    selectedMode: ProcessingConfig.Mode,
    onModeChange: (ProcessingConfig.Mode) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Mod",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ModeCard(
                modifier = Modifier.weight(1f),
                title = "Kare Hızı",
                subtitle = "FPS arttır",
                icon = Icons.Default.Speed,
                gradient = Brush.linearGradient(listOf(AccentBlue, AccentBlue.copy(alpha = 0.7f))),
                selected = selectedMode == ProcessingConfig.Mode.INTERPOLATE,
                onClick = { onModeChange(ProcessingConfig.Mode.INTERPOLATE) }
            )
            ModeCard(
                modifier = Modifier.weight(1f),
                title = "Upscale",
                subtitle = "Çözünürlük",
                icon = Icons.Default.Hd,
                gradient = Brush.linearGradient(listOf(AccentViolet, AccentViolet.copy(alpha = 0.7f))),
                selected = selectedMode == ProcessingConfig.Mode.UPSCALE,
                onClick = { onModeChange(ProcessingConfig.Mode.UPSCALE) }
            )
        }
    }
}

@Composable
private fun ModeCard(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    gradient: Brush,
    selected: Boolean,
    onClick: () -> Unit
) {
    val borderColor by animateColorAsState(
        targetValue = if (selected) AccentBlue else Color.Transparent,
        label = "border"
    )

    Card(
        modifier = modifier
            .height(140.dp)
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = SurfaceDark.copy(alpha = 0.5f)
        ),
        border = androidx.compose.foundation.BorderStroke(2.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.12f)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier
                        .size(44.dp)
                        .padding(10.dp),
                    tint = Color.White
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.75f)
                )
            }
        }
    }
}

@Composable
private fun OptionsPanel(
    mode: ProcessingConfig.Mode,
    targetFps: Int?,
    outputSize: OutputSize?,
    quality: ProcessingConfig.QualityPreset,
    upscaleQuality: ProcessingConfig.UpscaleQuality,
    interpolationEngine: ProcessingConfig.InterpolationEngine,
    availableFps: List<Int>,
    availableSizes: List<OutputSize>,
    onTargetFpsChange: (Int) -> Unit,
    onOutputSizeChange: (OutputSize) -> Unit,
    onQualityChange: (ProcessingConfig.QualityPreset) -> Unit,
    onUpscaleQualityChange: (ProcessingConfig.UpscaleQuality) -> Unit,
    onInterpolationEngineChange: (ProcessingConfig.InterpolationEngine) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        AnimatedContent(targetState = mode, label = "options") { currentMode ->
            Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                when (currentMode) {
                    ProcessingConfig.Mode.INTERPOLATE -> {
                        OptionSection(title = "Hedef FPS") {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(availableFps) { fps ->
                                    SelectableChip(
                                        selected = targetFps == fps,
                                        onClick = { onTargetFpsChange(fps) },
                                        label = "$fps FPS"
                                    )
                                }
                            }
                        }
                        OptionSection(title = "Motor") {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(ProcessingConfig.InterpolationEngine.entries) { engine ->
                                    SelectableChip(
                                        selected = interpolationEngine == engine,
                                        onClick = { onInterpolationEngineChange(engine) },
                                        label = engine.label
                                    )
                                }
                            }
                        }
                    }
                    ProcessingConfig.Mode.UPSCALE -> {
                        OptionSection(title = "Hedef Çözünürlük") {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(availableSizes) { size ->
                                    SelectableChip(
                                        selected = outputSize?.width == size.width && outputSize.height == size.height,
                                        onClick = { onOutputSizeChange(size) },
                                        label = size.label
                                    )
                                }
                            }
                        }
                        OptionSection(title = "Algoritma") {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(ProcessingConfig.UpscaleQuality.entries) { qualityOption ->
                                    SelectableChip(
                                        selected = upscaleQuality == qualityOption,
                                        onClick = { onUpscaleQualityChange(qualityOption) },
                                        label = qualityOption.label
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        OptionSection(title = "Kalite") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ProcessingConfig.QualityPreset.entries) { preset ->
                    SelectableChip(
                        selected = quality == preset,
                        onClick = { onQualityChange(preset) },
                        label = preset.label
                    )
                }
            }
        }
    }
}

@Composable
private fun OptionSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        content()
    }
}

@Composable
private fun SelectableChip(
    selected: Boolean,
    onClick: () -> Unit,
    label: String
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = AccentBlue.copy(alpha = 0.2f),
            selectedLabelColor = AccentBlue,
            containerColor = SurfaceDark.copy(alpha = 0.5f),
            labelColor = MaterialTheme.colorScheme.onSurface
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = if (selected) AccentBlue else SurfaceDark,
            selectedBorderColor = AccentBlue
        )
    )
}

@Composable
private fun ProgressPanel(
    state: ProcessingState,
    onOpenVideo: (Uri) -> Unit,
    onShareVideo: (Uri) -> Unit,
    onCancel: () -> Unit,
    onDismiss: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = when (state) {
                is ProcessingState.Error -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f)
                is ProcessingState.Success -> AccentBlue.copy(alpha = 0.12f)
                else -> SurfaceDark.copy(alpha = 0.5f)
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (state) {
                ProcessingState.Preparing -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                        Text("Hazırlanıyor", style = MaterialTheme.typography.titleMedium)
                    }
                }
                is ProcessingState.Running -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(state.stageLabel, style = MaterialTheme.typography.titleMedium)
                        Text("%${(state.progress * 100).toInt()}", style = MaterialTheme.typography.bodyMedium)
                    }
                    LinearProgressIndicator(
                        progress = { state.progress },
                        modifier = Modifier.fillMaxWidth(),
                        color = AccentBlue,
                        trackColor = SurfaceDark
                    )
                    state.etaMillis?.let {
                        Text(
                            text = "Kalan: ${Formatters.formatDuration(it)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Cancel, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("İptal")
                    }
                }
                is ProcessingState.Success -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = AccentBlue,
                            modifier = Modifier.size(28.dp)
                        )
                        Text("Tamamlandı", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    }
                    Text(
                        text = state.displayName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onOpenVideo(state.outputUri) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Aç")
                        }
                        OutlinedButton(
                            onClick = { onShareVideo(state.outputUri) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Paylaş")
                        }
                    }
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                        Text("Kapat")
                    }
                }
                is ProcessingState.Error -> {
                    Text("Başarısız", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(state.message, style = MaterialTheme.typography.bodyMedium)
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                        Text("Kapat")
                    }
                }
                ProcessingState.Cancelled -> {
                    Text("İptal edildi", style = MaterialTheme.typography.titleMedium)
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                        Text("Kapat")
                    }
                }
                else -> Unit
            }
        }
    }
}

@Composable
private fun EnhanceButton(
    enabled: Boolean,
    mode: ProcessingConfig.Mode,
    onClick: () -> Unit
) {
    val label = when (mode) {
        ProcessingConfig.Mode.INTERPOLATE -> "Kare Hızını Arttır"
        ProcessingConfig.Mode.UPSCALE -> "Upscale Et"
    }

    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp),
        shape = MaterialTheme.shapes.large,
        colors = ButtonDefaults.buttonColors(
            containerColor = AccentBlue,
            disabledContainerColor = SurfaceDark.copy(alpha = 0.5f)
        )
    ) {
        Icon(Icons.Default.AutoFixHigh, contentDescription = null)
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}
