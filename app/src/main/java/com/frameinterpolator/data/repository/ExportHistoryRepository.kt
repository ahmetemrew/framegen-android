package com.frameinterpolator.data.repository

import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import com.frameinterpolator.data.model.ExportHistoryItem
import com.frameinterpolator.data.model.ProcessingConfig
import com.frameinterpolator.util.Constants
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ExportHistoryRepository(
    private val context: Context
) {
    suspend fun loadHistory(limit: Int = 50): List<ExportHistoryItem> = withContext(Dispatchers.IO) {
        val projection = arrayOf(
            MediaStore.MediaColumns._ID,
            MediaStore.MediaColumns.DISPLAY_NAME,
            MediaStore.MediaColumns.DATE_ADDED,
            MediaStore.MediaColumns.SIZE,
            MediaStore.MediaColumns.WIDTH,
            MediaStore.MediaColumns.HEIGHT,
            MediaStore.MediaColumns.RELATIVE_PATH,
            MediaStore.MediaColumns.DURATION
        )

        val history = mutableListOf<ExportHistoryItem>()
        val sortOrder = "${MediaStore.MediaColumns.DATE_ADDED} DESC"

        context.contentResolver.query(
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
            projection,
            null,
            null,
            sortOrder
        )?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns._ID)
            val nameColumn = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DISPLAY_NAME)
            val dateColumn = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DATE_ADDED)
            val durationColumn = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DURATION)
            val sizeColumn = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.SIZE)
            val widthColumn = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.WIDTH)
            val heightColumn = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.HEIGHT)
            val pathColumn = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.RELATIVE_PATH)

            while (cursor.moveToNext() && history.size < limit) {
                val relativePath = cursor.getString(pathColumn).orEmpty()
                if (!relativePath.contains(Constants.OUTPUT_DIRECTORY, ignoreCase = true)) {
                    continue
                }

                val id = cursor.getLong(idColumn)
                val displayName = cursor.getString(nameColumn).orEmpty()
                history += ExportHistoryItem(
                    uri = ContentUris.withAppendedId(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, id),
                    displayName = displayName,
                    targetFps = parseTargetFps(displayName),
                    width = cursor.getInt(widthColumn),
                    height = cursor.getInt(heightColumn),
                    sizeBytes = cursor.getLong(sizeColumn),
                    durationMillis = cursor.getLong(durationColumn),
                    dateAddedMillis = cursor.getLong(dateColumn) * 1000L,
                    mode = parseMode(displayName)
                )
            }
        }

        history
            .filter { it.displayName.isNotBlank() }
            .sortedByDescending { it.dateAddedMillis }
            .take(limit)
    }

    suspend fun deleteHistoryItem(uri: Uri): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            context.contentResolver.delete(uri, null, null) > 0
        }.getOrDefault(false)
    }

    suspend fun renameHistoryItem(uri: Uri, newDisplayName: String): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, newDisplayName)
            }
            context.contentResolver.update(uri, values, null, null) > 0
        }.getOrDefault(false)
    }

    private fun parseTargetFps(displayName: String): Int? {
        return Regex("_(\\d+)fps_", RegexOption.IGNORE_CASE)
            .find(displayName)
            ?.groupValues
            ?.getOrNull(1)
            ?.toIntOrNull()
    }

    private fun parseMode(displayName: String): ProcessingConfig.Mode {
        return when {
            displayName.contains("_upscale_", ignoreCase = true) -> ProcessingConfig.Mode.UPSCALE
            else -> ProcessingConfig.Mode.INTERPOLATE
        }
    }
}
