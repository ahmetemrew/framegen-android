package com.frameinterpolator.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.frameinterpolator.data.model.ProcessingConfig
import com.frameinterpolator.util.Formatters

private val speedPresets = listOf(0.25f, 0.5f, 0.75f, 1f, 1.5f, 2f, 4f)

@Composable
fun EditOptionsCard(
    durationMillis: Long,
    trimStartMs: Long,
    trimEndMs: Long,
    speed: Float,
    reverse: Boolean,
    mute: Boolean,
    normalizeAudio: Boolean,
    noiseReduction: Boolean,
    rotation: ProcessingConfig.Rotation,
    rotationEnabled: Boolean,
    flip: ProcessingConfig.FlipMode,
    normalizeAudioEnabled: Boolean,
    slowMotion: Boolean,
    onTrimChange: (Long, Long) -> Unit,
    onSpeedChange: (Float) -> Unit,
    onReverseChange: (Boolean) -> Unit,
    onMuteChange: (Boolean) -> Unit,
    onNormalizeAudioChange: (Boolean) -> Unit,
    onNoiseReductionChange: (Boolean) -> Unit,
    onRotationChange: (ProcessingConfig.Rotation) -> Unit,
    onFlipChange: (ProcessingConfig.FlipMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val duration = durationMillis.coerceAtLeast(1)
    val start = trimStartMs.coerceIn(0, duration)
    val end = if (trimEndMs <= 0) duration else trimEndMs.coerceIn(0, duration)

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("5. Düzenleme", style = MaterialTheme.typography.titleLarge)

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Kırpma", style = MaterialTheme.typography.bodyLarge)
                    Text(
                        text = "${Formatters.formatDuration(start)} - ${Formatters.formatDuration(end)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                RangeSlider(
                    value = start.toFloat()..end.toFloat(),
                    onValueChange = { range ->
                        onTrimChange(range.start.toLong(), range.endInclusive.toLong())
                    },
                    valueRange = 0f..duration.toFloat(),
                    steps = 0
                )
                Text(
                    text = "Videonun işlenecek bölümünü seç. Tümünü kullanmak için uçlarda bırak.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            HorizontalDivider()

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Hız", style = MaterialTheme.typography.bodyLarge)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(speedPresets) { preset ->
                        FilterChip(
                            selected = speed == preset,
                            onClick = { if (!slowMotion) onSpeedChange(preset) },
                            label = { Text("${preset}x") },
                            enabled = !slowMotion,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    }
                }
                Text(
                    text = if (slowMotion) {
                        "Süper yavaş modunda hız sabittir (0.25x)."
                    } else {
                        "1x dışında bir değer seçilirse ses de aynı oranda hızlandırılır/yavaşlatılır."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            HorizontalDivider()

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Döndür", style = MaterialTheme.typography.bodyLarge)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(ProcessingConfig.Rotation.entries) { option ->
                        FilterChip(
                            selected = rotation == option,
                            onClick = { if (rotationEnabled) onRotationChange(option) },
                            label = { Text(option.label) },
                            enabled = rotationEnabled,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    }
                }
                Text(
                    text = if (rotationEnabled) {
                        "Videoyu istediğin yöne döndür."
                    } else {
                        "Döndürme sadece Hızlı ve Sıkıştır modlarında kullanılabilir."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            HorizontalDivider()

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Çevir", style = MaterialTheme.typography.bodyLarge)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(ProcessingConfig.FlipMode.entries) { option ->
                        FilterChip(
                            selected = flip == option,
                            onClick = { onFlipChange(option) },
                            label = { Text(option.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    }
                }
                Text(
                    text = "Videoyu yatay veya dikey olarak aynala.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Ters çevir", style = MaterialTheme.typography.bodyLarge)
                    Text(
                        text = "Videoyu sondan başa doğru export et.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = reverse, onCheckedChange = onReverseChange)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Sessiz", style = MaterialTheme.typography.bodyLarge)
                    Text(
                        text = "Çıktıya ses dahil edilmez.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = mute, onCheckedChange = onMuteChange)
            }

            if (normalizeAudioEnabled) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Ses normalize", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            text = "Ses seviyesini standartlara göre dengeler (EBU R128).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = normalizeAudio,
                        onCheckedChange = onNormalizeAudioChange,
                        enabled = !mute
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("AI gürültü azaltma", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            text = "Arka plan gürültüsünü RNNoise ile temizler.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = noiseReduction,
                        onCheckedChange = onNoiseReductionChange,
                        enabled = !mute
                    )
                }
            }
        }
    }
}
