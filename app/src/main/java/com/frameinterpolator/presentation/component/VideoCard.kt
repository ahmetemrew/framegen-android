package com.frameinterpolator.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.VideoCall
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.frameinterpolator.data.model.VideoMetadata
import kotlin.math.roundToInt

@Composable
fun VideoSelectionCard(
    videoMetadata: VideoMetadata?,
    onSelectVideo: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (videoMetadata == null) {
                Button(
                    onClick = onSelectVideo,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.VideoCall,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.weight(1f, fill = false))
                    Text("Video seç")
                }
            } else {
                Text(
                    text = videoMetadata.name,
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetaChip("Çözünürlük", "${videoMetadata.width}x${videoMetadata.height}")
                    MetaChip("FPS", videoMetadata.fps.roundToInt().toString())
                    MetaChip("Codec", videoMetadata.codec.uppercase())
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetaChip("Süre", videoMetadata.durationFormatted)
                    MetaChip("Boyut", videoMetadata.sizeFormatted)
                }

                OutlinedButton(
                    onClick = onSelectVideo,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Değiştir")
                }
            }
        }
    }
}

@Composable
private fun MetaChip(label: String, value: String) {
    Box(
        modifier = Modifier
            .background(
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.75f),
                shape = MaterialTheme.shapes.small
            )
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text("$label: $value", style = MaterialTheme.typography.labelMedium)
    }
}
