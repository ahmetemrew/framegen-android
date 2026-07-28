package com.frameinterpolator.data.export

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import com.arthenica.ffmpegkit.FFmpegKit
import com.arthenica.ffmpegkit.FFmpegSession
import com.arthenica.ffmpegkit.ReturnCode
import com.frameinterpolator.data.model.ProcessingConfig
import com.frameinterpolator.data.model.ProcessingState
import com.frameinterpolator.data.model.VideoMetadata
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.coroutines.resume

data class ExportResult(
    val outputUri: Uri,
    val displayName: String
)

class VideoExportPipeline(
    private val context: Context
) {
    suspend fun export(
        metadata: VideoMetadata,
        config: ProcessingConfig,
        onProgress: (ProcessingState) -> Unit
    ): ExportResult = withContext(Dispatchers.IO) {
        when (config.mode) {
            ProcessingConfig.Mode.INTERPOLATE -> exportFastInterpolation(metadata, config, onProgress)
            ProcessingConfig.Mode.UPSCALE -> exportUpscale(metadata, config, onProgress)
        }
    }

    private suspend fun exportFastInterpolation(
        metadata: VideoMetadata,
        config: ProcessingConfig,
        onProgress: (ProcessingState) -> Unit
    ): ExportResult {
        val workDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val inputFile = File(workDir, "source_${System.currentTimeMillis()}_${metadata.name}")
        val tempOutputFile = File(workDir, "output_${System.currentTimeMillis()}.mp4")

        return try {
            onProgress(ProcessingState.Running(0.05f, "Video hazırlanıyor", null))
            copyInputVideo(metadata, inputFile)

            val command = ExportCommandBuilder.buildInterpolationCommand(
                ExportRequest(
                    inputPath = inputFile.absolutePath,
                    outputPath = tempOutputFile.absolutePath,
                    sourceDisplayName = metadata.name,
                    sourceDurationMillis = metadata.duration,
                    sourceWidth = metadata.width,
                    sourceHeight = metadata.height,
                    config = config
                )
            )

            val session = executeCommandWithStats(
                command = command,
                sourceDurationMillis = metadata.duration,
                stageLabel = "Kare hızı arttırılıyor",
                onProgress = onProgress
            )
            validateSession(session, "Export alınamadı.")

            onProgress(ProcessingState.Running(0.98f, "Galeriye kaydediliyor", null))
            val displayName = ExportCommandBuilder.createOutputDisplayName(
                sourceName = metadata.name,
                targetFps = config.targetFps,
                outputSize = config.outputSize,
                mode = config.mode,
                timestampMillis = System.currentTimeMillis()
            )
            val outputUri = publishToMediaStore(tempOutputFile, displayName, "video/mp4")
            ExportResult(outputUri, displayName)
        } finally {
            inputFile.delete()
            tempOutputFile.delete()
        }
    }

    private suspend fun exportUpscale(
        metadata: VideoMetadata,
        config: ProcessingConfig,
        onProgress: (ProcessingState) -> Unit
    ): ExportResult {
        val workDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val inputFile = File(workDir, "source_${System.currentTimeMillis()}_${metadata.name}")
        val tempOutputFile = File(workDir, "output_${System.currentTimeMillis()}.mp4")

        return try {
            onProgress(ProcessingState.Running(0.05f, "Video hazırlanıyor", null))
            copyInputVideo(metadata, inputFile)

            val command = ExportCommandBuilder.buildUpscaleCommand(
                ExportRequest(
                    inputPath = inputFile.absolutePath,
                    outputPath = tempOutputFile.absolutePath,
                    sourceDisplayName = metadata.name,
                    sourceDurationMillis = metadata.duration,
                    sourceWidth = metadata.width,
                    sourceHeight = metadata.height,
                    config = config
                )
            )

            val session = executeCommandWithStats(
                command = command,
                sourceDurationMillis = metadata.duration,
                stageLabel = "Upscale ediliyor",
                onProgress = onProgress
            )
            validateSession(session, "Upscale alınamadı.")

            onProgress(ProcessingState.Running(0.98f, "Galeriye kaydediliyor", null))
            val displayName = ExportCommandBuilder.createOutputDisplayName(
                sourceName = metadata.name,
                targetFps = metadata.fps.toInt(),
                outputSize = config.outputSize,
                mode = config.mode,
                timestampMillis = System.currentTimeMillis()
            )
            val outputUri = publishToMediaStore(tempOutputFile, displayName, "video/mp4")
            ExportResult(outputUri, displayName)
        } finally {
            inputFile.delete()
            tempOutputFile.delete()
        }
    }

    private fun copyInputVideo(metadata: VideoMetadata, inputFile: File) {
        context.contentResolver.openInputStream(metadata.uri)?.use { input ->
            inputFile.outputStream().use { output -> input.copyTo(output) }
        } ?: throw IllegalStateException("Seçilen video açılamadı.")
    }

    private suspend fun executeCommandWithStats(
        command: String,
        sourceDurationMillis: Long,
        stageLabel: String,
        onProgress: (ProcessingState) -> Unit
    ): FFmpegSession = suspendCancellableCoroutine { continuation ->
        val session = FFmpegKit.executeAsync(
            command,
            { completedSession ->
                if (continuation.isActive) {
                    continuation.resume(completedSession)
                }
            },
            null,
            { statistics ->
                val processedTime = statistics.time.toLong()
                val progress = if (sourceDurationMillis <= 0L) {
                    0.5f
                } else {
                    (processedTime / sourceDurationMillis.toFloat()).coerceIn(0f, 0.95f)
                }
                val eta = if (statistics.speed > 0.0 && sourceDurationMillis > 0L) {
                    (((sourceDurationMillis - processedTime).coerceAtLeast(0L)) / statistics.speed).toLong()
                } else null
                onProgress(
                    ProcessingState.Running(
                        progress = progress,
                        stageLabel = stageLabel,
                        etaMillis = eta
                    )
                )
            }
        )
        continuation.invokeOnCancellation { session.cancel() }
    }

    private fun validateSession(session: FFmpegSession, fallbackMessage: String) {
        when {
            ReturnCode.isCancel(session.returnCode) -> throw ExportCancelledException()
            !ReturnCode.isSuccess(session.returnCode) -> {
                val message = session.output?.takeIf { it.isNotBlank() } ?: session.allLogsAsString
                throw ExportFailedException(
                    message = message?.trim().orEmpty().ifEmpty { fallbackMessage },
                    ffmpegExitCode = session.returnCode?.value
                )
            }
        }
    }

    private fun publishToMediaStore(tempOutput: File, displayName: String, mimeType: String): Uri {
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, displayName)
            put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.MediaColumns.RELATIVE_PATH, ExportCommandBuilder.outputRelativePath())
                put(MediaStore.MediaColumns.IS_PENDING, 1)
            }
        }

        val uri = context.contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
            ?: throw IllegalStateException("Galeri kaydı oluşturulamadı.")

        try {
            context.contentResolver.openOutputStream(uri)?.use { output ->
                tempOutput.inputStream().use { input -> input.copyTo(output) }
            } ?: throw IllegalStateException("Export edilen video yazılamadı.")

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val finalizeValues = ContentValues().apply {
                    put(MediaStore.MediaColumns.IS_PENDING, 0)
                }
                context.contentResolver.update(uri, finalizeValues, null, null)
            }
            return uri
        } catch (error: Exception) {
            context.contentResolver.delete(uri, null, null)
            throw error
        }
    }

    private fun quote(value: String): String = "'${value.replace("'", "\\'")}'"
}

class ExportCancelledException : RuntimeException("Export iptal edildi")

class ExportFailedException(
    override val message: String,
    val ffmpegExitCode: Int?
) : RuntimeException(message)
