package com.frameinterpolator.presentation.screen

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.frameinterpolator.data.model.ExportDiagnostics
import com.frameinterpolator.data.model.ExportHistoryItem
import com.frameinterpolator.data.model.ProcessingState
import com.frameinterpolator.data.model.QueueState
import java.util.Calendar
import java.util.concurrent.TimeUnit
import com.frameinterpolator.presentation.component.ProcessingCard
import com.frameinterpolator.util.Formatters

@Composable
fun ExportsRouteScreen(
    queueState: QueueState,
    processingState: ProcessingState,
    diagnostics: ExportDiagnostics?,
    history: List<ExportHistoryItem>,
    onSelectMultiple: () -> Unit,
    onRefreshHistory: () -> Unit,
    onClearQueue: () -> Unit,
    onClearDiagnostics: () -> Unit,
    onCancelExport: () -> Unit,
    onDismissProcessing: () -> Unit,
    onDeleteHistoryItem: (Uri) -> Unit,
    onRenameHistoryItem: (Uri, String) -> Unit,
    onOpenVideo: (Uri) -> Unit,
    onShareVideo: (Uri) -> Unit,
    onOpenOutputFolder: () -> Unit
) {
    val context = LocalContext.current
    val groupedHistory = remember(history) { groupHistoryByDate(history) }

    fun shareLabel(mimeType: String): String = when {
        mimeType.startsWith("image/") -> "GIF'i paylaş"
        mimeType.startsWith("audio/") -> "Sesi paylaş"
        else -> "Videoyu paylaş"
    }

    fun openHistoryItem(uri: Uri, mimeType: String) {
        context.startActivity(
            Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mimeType)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        )
    }

    fun shareHistoryItem(uri: Uri, mimeType: String) {
        context.startActivity(
            Intent.createChooser(
                Intent(Intent.ACTION_SEND).apply {
                    type = mimeType
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                },
                shareLabel(mimeType)
            )
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SectionHeader(
                title = "Çıktılar",
                body = "Aktif export'u, sırayı ve geçmiş kayıtlarını burada gör."
            )
        }
        item {
            QueuePanel(
                queueState = queueState,
                onSelectMultiple = onSelectMultiple,
                onClearQueue = onClearQueue
            )
        }
        item {
            ProcessingCard(
                state = processingState,
                onOpenVideo = onOpenVideo,
                onShareVideo = onShareVideo,
                onCancel = onCancelExport,
                onDismiss = onDismissProcessing
            )
        }
        diagnostics?.let {
            item {
                DiagnosticsPanel(diagnostics = it, onClear = onClearDiagnostics)
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Export geçmişi", style = MaterialTheme.typography.titleLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onOpenOutputFolder) {
                        Icon(Icons.Default.FolderOpen, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Klasör")
                    }
                    OutlinedButton(onClick = onRefreshHistory) {
                        Icon(Icons.Default.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Yenile")
                    }
                }
            }
        }
        groupedHistory.forEach { (label, items) ->
            item {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                )
            }
            items(items) { export ->
                val mimeType = when {
                    export.isGif -> "image/gif"
                    export.isAudio -> export.mimeType.takeIf { it.isNotBlank() } ?: "audio/mpeg"
                    else -> "video/mp4"
                }
                ExportHistoryCard(
                    item = export,
                    onOpenVideo = { openHistoryItem(export.uri, mimeType) },
                    onShareVideo = { shareHistoryItem(export.uri, mimeType) },
                    onDelete = { onDeleteHistoryItem(export.uri) },
                    onRename = { newName -> onRenameHistoryItem(export.uri, newName) }
                )
            }
        }
        item { Spacer(modifier = Modifier.height(90.dp)) }
    }
}

@Composable
private fun QueuePanel(
    queueState: QueueState,
    onSelectMultiple: () -> Unit,
    onClearQueue: () -> Unit
) {
    var showClearDialog by remember { mutableStateOf(false) }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Bekleyenleri temizle") },
            text = { Text("Sıradaki ${queueState.pendingItems.size} bekleyen işlem iptal edilecek. Emin misiniz?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDialog = false
                        onClearQueue()
                    }
                ) {
                    Text("Temizle", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Vazgeç")
                }
            }
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Sıra", style = MaterialTheme.typography.titleLarge)
            Text(
                text = "Toplam ${queueState.totalCount} iş • Bekleyen ${queueState.pendingItems.size} • Tamamlanan ${queueState.completedItems.size}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = onSelectMultiple) {
                    Text("Videolar ekle")
                }
                OutlinedButton(
                    onClick = { showClearDialog = true },
                    enabled = queueState.pendingItems.isNotEmpty()
                ) {
                    Text("Bekleyenleri temizle")
                }
            }
            queueState.activeItem?.let { active ->
                Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.primaryContainer) {
                    Text(
                        text = "Aktif: ${active.sourceName} • ${active.targetFps} FPS",
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            queueState.pendingItems.take(3).forEach { pending ->
                Text(
                    text = "Bekliyor: ${pending.sourceName} • ${pending.targetFps} FPS • ${pending.outputLabel}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun DiagnosticsPanel(
    diagnostics: ExportDiagnostics,
    onClear: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Son hata tanısı", style = MaterialTheme.typography.titleLarge)
            Text("Aşama: ${diagnostics.stage}", style = MaterialTheme.typography.bodySmall)
            diagnostics.ffmpegExitCode?.let {
                Text("FFmpeg çıkış kodu: $it", style = MaterialTheme.typography.bodySmall)
            }
            Text(diagnostics.message, style = MaterialTheme.typography.bodyMedium)
            OutlinedButton(onClick = onClear) {
                Text("Temizle")
            }
        }
    }
}

@Composable
private fun ExportHistoryCard(
    item: ExportHistoryItem,
    onOpenVideo: (Uri) -> Unit,
    onShareVideo: (Uri) -> Unit,
    onDelete: () -> Unit,
    onRename: (String) -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }

    val extension = remember(item.displayName) {
        item.displayName.substringAfterLast('.', "")
    }
    val baseName = remember(item.displayName) {
        item.displayName.substringBeforeLast('.', item.displayName)
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Çıktıyı sil") },
            text = { Text("${item.displayName} dosyasını kalıcı olarak silmek istediğinize emin misiniz?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDelete()
                    }
                ) {
                    Text("Sil", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("İptal")
                }
            }
        )
    }

    if (showRenameDialog) {
        var newName by remember { mutableStateOf(baseName) }
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text("Yeniden adlandır") },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text("Yeni dosya adı") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRenameDialog = false
                        val finalName = if (extension.isNotBlank()) "$newName.$extension" else newName
                        if (finalName.isNotBlank() && finalName != item.displayName) {
                            onRename(finalName)
                        }
                    }
                ) {
                    Text("Kaydet")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) {
                    Text("İptal")
                }
            }
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(item.displayName, style = MaterialTheme.typography.titleMedium)
            Text(
                text = listOfNotNull(
                    item.targetFps?.let { "$it FPS" },
                    item.resolutionLabel,
                    Formatters.formatFileSize(item.sizeBytes),
                    if (item.durationMillis > 0) Formatters.formatDuration(item.durationMillis) else null
                ).joinToString(" • "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = Formatters.formatDate(item.dateAddedMillis),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = { onOpenVideo(item.uri) }) {
                    Text("Aç")
                }
                OutlinedButton(onClick = { onShareVideo(item.uri) }) {
                    Text("Paylaş")
                }
                OutlinedButton(onClick = { showRenameDialog = true }) {
                    Text("Ad")
                }
                OutlinedButton(onClick = { showDeleteDialog = true }) {
                    Text("Sil")
                }
            }
        }
    }
}

private fun groupHistoryByDate(history: List<ExportHistoryItem>): List<Pair<String, List<ExportHistoryItem>>> {
    if (history.isEmpty()) return emptyList()

    val calendar = Calendar.getInstance()
    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)
    calendar.set(Calendar.MILLISECOND, 0)
    val todayStart = calendar.timeInMillis
    val yesterdayStart = todayStart - TimeUnit.DAYS.toMillis(1)
    val weekStart = todayStart - TimeUnit.DAYS.toMillis(7)
    val monthStart = todayStart - TimeUnit.DAYS.toMillis(30)

    val groups = linkedMapOf(
        "Bugün" to mutableListOf<ExportHistoryItem>(),
        "Dün" to mutableListOf(),
        "Bu hafta" to mutableListOf(),
        "Bu ay" to mutableListOf(),
        "Daha eski" to mutableListOf()
    )

    history.forEach { item ->
        val label = when {
            item.dateAddedMillis >= todayStart -> "Bugün"
            item.dateAddedMillis >= yesterdayStart -> "Dün"
            item.dateAddedMillis >= weekStart -> "Bu hafta"
            item.dateAddedMillis >= monthStart -> "Bu ay"
            else -> "Daha eski"
        }
        groups[label]?.add(item)
    }

    return groups.filter { it.value.isNotEmpty() }.toList()
}
