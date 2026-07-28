package com.frameinterpolator.data.model

import android.net.Uri
import android.os.Parcelable
import com.frameinterpolator.util.Formatters
import kotlinx.parcelize.Parcelize

@Parcelize
data class VideoMetadata(
    val uri: Uri,
    val name: String,
    val duration: Long,
    val width: Int,
    val height: Int,
    val fps: Double,
    val bitrate: Long,
    val size: Long,
    val format: String,
    val codec: String,
    val rotationDegrees: Int = 0,
    val dateAddedMillis: Long? = null
) : Parcelable {
    val aspectRatio: Double get() = if (height == 0) 1.0 else width.toDouble() / height
    val durationFormatted: String get() = Formatters.formatDuration(duration)
    val sizeFormatted: String get() = Formatters.formatFileSize(size)
}
