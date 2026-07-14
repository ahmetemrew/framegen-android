package com.frameinterpolator.data.model

import android.net.Uri

data class ExportHistoryItem(
    val uri: Uri,
    val displayName: String,
    val targetFps: Int?,
    val width: Int,
    val height: Int,
    val sizeBytes: Long,
    val durationMillis: Long,
    val dateAddedMillis: Long,
    val mimeType: String = "video/mp4"
) {
    val resolutionLabel: String get() = "${width}x${height}"
    val isGif: Boolean get() = mimeType == "image/gif" || displayName.endsWith(".gif", ignoreCase = true)
}
