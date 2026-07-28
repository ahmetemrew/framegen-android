package com.frameinterpolator.data.export

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.StatFs
import android.provider.MediaStore
import android.util.Log
import com.arthenica.ffmpegkit.FFmpegKit
import com.arthenica.ffmpegkit.FFmpegSession
import com.arthenica.ffmpegkit.ReturnCode
import com.frameinterpolator.data.local.RealESRGANProcessor
import com.frameinterpolator.data.model.OutputSize
import com.frameinterpolator.data.model.ProcessingConfig
import com.frameinterpolator.data.model.ProcessingState
import com.frameinterpolator.data.model.VideoMetadata
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.coroutines.coroutineContext
import kotlin.coroutines.resume

data class ExportResult(
    val outputUri: Uri,
    val displayName: String
)

class VideoExportPipeline(
    private val context: Context
) {
    private val realesrgan = RealESRGANProcessor(context)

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
        val sessionDir = File(context.cacheDir, "upscale_${System.currentTimeMillis()}").apply { mkdirs() }
        val inputFile = File(sessionDir, "source_${metadata.name}")
        val framesDir = File(sessionDir, "frames").apply { mkdirs() }
        val outputDir = File(sessionDir, "output").apply { mkdirs() }
        val tempOutputFile = File(sessionDir, "output.mp4")
        val audioFile = File(sessionDir, "audio.aac")

        if (!hasEnoughStorage(metadata, config.outputSize)) {
            throw ExportFailedException("Yetersiz depolama alanı. Upscale için daha fazla boş alan gerekli.", null)
        }

        return try {
            coroutineContext.ensureActive()
            onProgress(ProcessingState.Running(0.02f, "Video hazırlanıyor", null))
            copyInputVideo(metadata, inputFile)

            coroutineContext.ensureActive()
            onProgress(ProcessingState.Running(0.05f, "AI modeli hazırlanıyor", null))
            if (!realesrgan.isModelAvailable()) {
                if (!realesrgan.extractAssets(context)) {
                    throw ExportFailedException("AI model dosyaları çıkarılamadı.", null)
                }
            }
            if (!realesrgan.ensureInitialized()) {
                throw ExportFailedException("Real-ESRGAN başlatılamadı.", null)
            }

            coroutineContext.ensureActive()
            onProgress(ProcessingState.Running(0.08f, "Kareler çıkarılıyor", null))
            val frameCount = extractFrames(inputFile, framesDir, metadata.fps)
            if (frameCount <= 0) {
                throw ExportFailedException("Videodan kare çıkarılamadı.", null)
            }

            coroutineContext.ensureActive()
            extractAudio(inputFile, audioFile)

            coroutineContext.ensureActive()
            onProgress(ProcessingState.Running(0.10f, "AI upscale başlıyor", null))
            val targetWidth = config.outputSize.width
            val targetHeight = config.outputSize.height
            processFramesWithAI(
                sourceFramesDir = framesDir,
                outputFramesDir = outputDir,
                frameCount = frameCount,
                targetWidth = targetWidth,
                targetHeight = targetHeight,
                onProgress = { progress ->
                    onProgress(
                        ProcessingState.Running(
                            progress = 0.10f + progress * 0.80f,
                            stageLabel = "AI upscale yapılıyor",
                            etaMillis = null
                        )
                    )
                }
            )

            coroutineContext.ensureActive()
            onProgress(ProcessingState.Running(0.92f, "Video oluşturuluyor", null))
            encodeFromFrames(
                framesDir = outputDir,
                audioFile = audioFile,
                outputFile = tempOutputFile,
                fps = metadata.fps,
                config = config
            )

            coroutineContext.ensureActive()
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
            realesrgan.destroy()
            sessionDir.deleteRecursively()
        }
    }

    private fun copyInputVideo(metadata: VideoMetadata, inputFile: File) {
        context.contentResolver.openInputStream(metadata.uri)?.use { input ->
            inputFile.outputStream().use { output -> input.copyTo(output) }
        } ?: throw IllegalStateException("Seçilen video açılamadı.")
    }

    private suspend fun extractFrames(inputFile: File, framesDir: File, fps: Double): Int {
        val command = buildString {
            append("-y -i ")
            append(quote(inputFile.absolutePath))
            append(" -vf fps=")
            append(fps)
            append(" -q:v 1 -pix_fmt rgb24 ")
            append(quote(File(framesDir, "frame_%08d.png").absolutePath))
        }
        val session = executeCommand(command)
        validateSession(session, "Kareler çıkarılamadı.")

        return framesDir.listFiles { file -> file.name.startsWith("frame_") && file.name.endsWith(".png") }?.size ?: 0
    }

    private suspend fun extractAudio(inputFile: File, audioFile: File) {
        val command = buildString {
            append("-y -i ")
            append(quote(inputFile.absolutePath))
            append(" -vn -c:a aac -b:a 192k ")
            append(quote(audioFile.absolutePath))
        }
        val session = executeCommand(command)
        if (!ReturnCode.isSuccess(session.returnCode)) {
            audioFile.delete()
        }
    }

    private suspend fun processFramesWithAI(
        sourceFramesDir: File,
        outputFramesDir: File,
        frameCount: Int,
        targetWidth: Int,
        targetHeight: Int,
        onProgress: (Float) -> Unit
    ) {
        val frameFiles = sourceFramesDir.listFiles { file ->
            file.name.startsWith("frame_") && file.name.endsWith(".png")
        }?.sortedBy { it.name } ?: emptyList()

        val debugDir = File(context.cacheDir, "lumino_debug").apply { mkdirs() }
        frameFiles.forEachIndexed { index, frameFile ->
            coroutineContext.ensureActive()

            val sourceBitmap = BitmapFactory.decodeFile(frameFile.absolutePath)
                ?: throw ExportFailedException("Kare okunamadı: ${frameFile.name}", null)

            if (index == 0) {
                saveDebugBitmap(debugDir, "01_source.png", sourceBitmap)
                logBitmapStats("source", sourceBitmap)
            }

            val upscaledBitmap = realesrgan.upscale(sourceBitmap)
                ?: run {
                    sourceBitmap.recycle()
                    throw ExportFailedException("AI upscale başarısız: ${frameFile.name}", null)
                }

            if (index == 0) {
                saveDebugBitmap(debugDir, "02_upscaled.png", upscaledBitmap)
                logBitmapStats("upscaled", upscaledBitmap)
            }

            val finalBitmap = if (upscaledBitmap.width != targetWidth || upscaledBitmap.height != targetHeight) {
                Bitmap.createScaledBitmap(upscaledBitmap, targetWidth, targetHeight, true).also {
                    upscaledBitmap.recycle()
                }
            } else {
                upscaledBitmap
            }

            if (index == 0) {
                saveDebugBitmap(debugDir, "03_final.png", finalBitmap)
                logBitmapStats("final", finalBitmap)
            }

            sourceBitmap.recycle()

            val outputFile = File(outputFramesDir, frameFile.name)
            FileOutputStream(outputFile).use { output ->
                finalBitmap.compress(Bitmap.CompressFormat.PNG, 100, output)
            }
            finalBitmap.recycle()

            onProgress((index + 1) / frameCount.toFloat())
        }
    }

    private suspend fun encodeFromFrames(
        framesDir: File,
        audioFile: File,
        outputFile: File,
        fps: Double,
        config: ProcessingConfig
    ) {
        val hasAudio = audioFile.exists() && audioFile.length() > 1024
        val command = buildString {
            append("-y -framerate ")
            append(fps)
            append(" -i ")
            append(quote(File(framesDir, "frame_%08d.png").absolutePath))
            if (hasAudio) {
                append(" -i ")
                append(quote(audioFile.absolutePath))
                append(" -c:a copy")
            }
            append(" -c:v libx264 -preset ")
            append(config.quality.preset)
            append(" -crf ")
            append(config.quality.crf)
            append(" -pix_fmt yuv420p -movflags +faststart ")
            append(quote(outputFile.absolutePath))
        }
        val session = executeCommand(command)
        validateSession(session, "Video encode edilemedi.")
    }

    private suspend fun executeCommand(command: String): FFmpegSession = suspendCancellableCoroutine { continuation ->
        val session = FFmpegKit.executeAsync(command) { completedSession ->
            if (continuation.isActive) {
                continuation.resume(completedSession)
            }
        }
        continuation.invokeOnCancellation { session.cancel() }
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

    private fun saveDebugBitmap(debugDir: File, name: String, bitmap: Bitmap) {
        try {
            FileOutputStream(File(debugDir, name)).use { output ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)
            }
            Log.i("LuminoDebug", "Saved debug frame: ${File(debugDir, name).absolutePath}")
        } catch (e: Exception) {
            Log.e("LuminoDebug", "Failed to save debug frame $name", e)
        }
    }

    private fun logBitmapStats(label: String, bitmap: Bitmap) {
        val pixels = IntArray(bitmap.width * bitmap.height)
        bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
        var nonZero = 0
        var sumR = 0L
        var sumG = 0L
        var sumB = 0L
        pixels.forEach { pixel ->
            val r = (pixel shr 16) and 0xFF
            val g = (pixel shr 8) and 0xFF
            val b = pixel and 0xFF
            sumR += r
            sumG += g
            sumB += b
            if (r != 0 || g != 0 || b != 0) nonZero++
        }
        val count = pixels.size.toLong()
        Log.i(
            "LuminoDebug",
            "$label bitmap ${bitmap.width}x${bitmap.height}: nonZero=$nonZero/${pixels.size}, avgRGB=(${sumR / count},${sumG / count},${sumB / count})"
        )
    }

    private fun hasEnoughStorage(metadata: VideoMetadata, outputSize: OutputSize): Boolean {
        return try {
            val stat = StatFs(context.cacheDir.path)
            val availableBytes = stat.availableBlocksLong * stat.blockSizeLong
            val frameCount = ((metadata.duration / 1000.0) * metadata.fps).toLong().coerceAtLeast(1)
            val sourceFrameBytes = metadata.width * metadata.height * 4L
            val outputFrameBytes = outputSize.width * outputSize.height * 4L
            // PNG source frames (~0.3x) + JPEG output frames (~0.08x) + source copy + output video + model + safety.
            val requiredBytes = metadata.size +
                (frameCount * sourceFrameBytes * 0.3).toLong() +
                (frameCount * outputFrameBytes * 0.08).toLong() +
                metadata.size * 2 +
                200L * 1024 * 1024
            availableBytes >= requiredBytes
        } catch (_: Exception) {
            true
        }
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
