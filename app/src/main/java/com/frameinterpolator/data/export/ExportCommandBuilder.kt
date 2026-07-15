package com.frameinterpolator.data.export

import com.frameinterpolator.data.model.OutputSize
import com.frameinterpolator.data.model.ProcessingConfig
import com.frameinterpolator.data.model.TextOverlay
import com.frameinterpolator.data.model.VideoFilter
import com.frameinterpolator.util.Constants
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ExportRequest(
    val inputPath: String,
    val outputPath: String,
    val sourceDisplayName: String,
    val sourceDurationMillis: Long,
    val sourceWidth: Int,
    val sourceHeight: Int,
    val config: ProcessingConfig
)

object ExportCommandBuilder {
    fun build(request: ExportRequest): String {
        val trimStartMs = request.config.trimStartMs.coerceAtLeast(0)
        val trimEndMs = if (request.config.trimEndMs > 0) {
            request.config.trimEndMs.coerceAtMost(request.sourceDurationMillis)
        } else {
            request.sourceDurationMillis
        }

        return when (request.config.interpolationMode) {
            ProcessingConfig.InterpolationMode.COMPRESS -> buildCompressCommand(request, trimStartMs, trimEndMs)
            ProcessingConfig.InterpolationMode.UPSCALE -> buildUpscaleCommand(request, trimStartMs, trimEndMs)
            ProcessingConfig.InterpolationMode.EXTRACT_AUDIO -> buildExtractAudioCommand(request, trimStartMs, trimEndMs)
            else -> {
                val filters = mutableListOf<String>()
                if (request.config.outputSize.width != request.sourceWidth ||
                    request.config.outputSize.height != request.sourceHeight
                ) {
                    filters += "scale=${request.config.outputSize.width}:${request.config.outputSize.height}:flags=lanczos"
                }
                appendVideoFilter(filters, request.config.videoFilter)
                appendRotationFilter(filters, request.config.rotation)
                appendFlipFilter(filters, request.config.flip)
                appendTextOverlayFilter(filters, request.config.textOverlay, request.config.fontPath)
                filters += "minterpolate=fps=${request.config.targetFps}"

                when (request.config.outputFormat) {
                    ProcessingConfig.OutputFormat.GIF -> buildGifCommand(request, filters, trimStartMs, trimEndMs)
                    else -> buildMp4Command(request, filters, trimStartMs, trimEndMs)
                }
            }
        }
    }

    private fun appendRotationFilter(filters: MutableList<String>, rotation: ProcessingConfig.Rotation) {
        rotation.transpose?.let { filters += it }
    }

    private fun appendFlipFilter(filters: MutableList<String>, flip: ProcessingConfig.FlipMode) {
        flip.filter?.let { filters += it }
    }

    private fun appendVideoFilter(filters: MutableList<String>, videoFilter: VideoFilter) {
        videoFilter.toFilterString()?.let { filters += it }
    }

    private fun appendTextOverlayFilter(filters: MutableList<String>, overlay: TextOverlay?, fontPath: String?) {
        if (overlay?.enabled != true || overlay.text.isBlank()) return
        val escaped = overlay.text.replace("'", "\\'")
        val fontFile = fontPath?.let { ":fontfile=${quote(it)}" }.orEmpty()
        filters += "drawtext=text='$escaped':fontcolor=${overlay.color}:fontsize=${overlay.size}:x=${overlay.position.x}:y=${overlay.position.y}$fontFile"
    }

    private fun buildCompressCommand(
        request: ExportRequest,
        trimStartMs: Long,
        trimEndMs: Long
    ): String {
        val filters = mutableListOf<String>()
        if (request.config.outputSize.width != request.sourceWidth ||
            request.config.outputSize.height != request.sourceHeight
        ) {
            filters += "scale=${request.config.outputSize.width}:${request.config.outputSize.height}:flags=lanczos"
        }
        appendVideoFilter(filters, request.config.videoFilter)
        appendRotationFilter(filters, request.config.rotation)
        appendFlipFilter(filters, request.config.flip)
        appendTextOverlayFilter(filters, request.config.textOverlay, request.config.fontPath)

        val command = mutableListOf(
            "-y",
            "-ss", (trimStartMs / 1000.0).toString(),
            "-to", (trimEndMs / 1000.0).toString(),
            "-i", quote(request.inputPath)
        )

        if (request.config.stripMetadata) {
            command += "-map_metadata"
            command += "-1"
        }

        command += listOf(
            "-map", "0:v:0",
            "-c:v", "libx264",
            "-preset", request.config.quality.preset,
            "-crf", request.config.quality.crf.toString(),
            "-pix_fmt", "yuv420p"
        )

        if (filters.isNotEmpty()) {
            command += "-vf"
            command += quote(filters.joinToString(","))
        }

        if (request.config.mute) {
            command += "-an"
        } else {
            command += listOf("-map", "0:a?", "-c:a", "aac", "-b:a", "192k")
            val audioFilters = mutableListOf<String>()
            if (request.config.noiseReduction && request.config.rnnoiseModelPath != null) {
                audioFilters += "arnndn=m=${quote(request.config.rnnoiseModelPath)}"
            }
            if (request.config.normalizeAudio) {
                audioFilters += "loudnorm=I=-16:TP=-1.5:LRA=11"
            }
            if (audioFilters.isNotEmpty()) {
                command += listOf("-af", audioFilters.joinToString(","))
            }
        }

        command += listOf("-movflags", "+faststart", quote(request.outputPath))

        return command.joinToString(" ")
    }

    private fun buildUpscaleCommand(
        request: ExportRequest,
        trimStartMs: Long,
        trimEndMs: Long
    ): String {
        val filters = mutableListOf<String>()
        val flags = request.config.upscaleQuality.scaleFlags
        filters += "scale=${request.config.outputSize.width}:${request.config.outputSize.height}:flags=$flags"
        appendVideoFilter(filters, request.config.videoFilter)
        appendRotationFilter(filters, request.config.rotation)
        appendFlipFilter(filters, request.config.flip)
        appendTextOverlayFilter(filters, request.config.textOverlay, request.config.fontPath)

        return when (request.config.outputFormat) {
            ProcessingConfig.OutputFormat.GIF -> buildGifCommand(request, filters, trimStartMs, trimEndMs)
            else -> buildMp4Command(request, filters, trimStartMs, trimEndMs)
        }
    }

    private fun buildExtractAudioCommand(
        request: ExportRequest,
        trimStartMs: Long,
        trimEndMs: Long
    ): String {
        val audio = request.config.audioOutputFormat
        val bitrate = when (audio) {
            ProcessingConfig.AudioOutputFormat.MP3 -> "192k"
            ProcessingConfig.AudioOutputFormat.M4A -> "192k"
            ProcessingConfig.AudioOutputFormat.WAV -> null
        }

        val command = mutableListOf(
            "-y",
            "-ss", (trimStartMs / 1000.0).toString(),
            "-to", (trimEndMs / 1000.0).toString(),
            "-i", quote(request.inputPath),
            "-vn",
            "-map", "0:a?",
            "-c:a", audio.codec
        )

        if (audio == ProcessingConfig.AudioOutputFormat.WAV) {
            command += listOf("-ar", "44100", "-ac", "2")
        } else {
            command += listOf("-b:a", bitrate!!)
        }

        if (request.config.normalizeAudio || request.config.noiseReduction) {
            val audioFilters = mutableListOf<String>()
            if (request.config.noiseReduction && request.config.rnnoiseModelPath != null) {
                audioFilters += "arnndn=m=${quote(request.config.rnnoiseModelPath)}"
            }
            if (request.config.normalizeAudio) {
                audioFilters += "loudnorm=I=-16:TP=-1.5:LRA=11"
            }
            command += listOf("-af", audioFilters.joinToString(","))
        }

        if (request.config.stripMetadata) {
            command += "-map_metadata"
            command += "-1"
        }

        command += quote(request.outputPath)
        return command.joinToString(" ")
    }

    /**
     * Builds the final encode command for AI-generated frame sequences.
     * Applies video filters (color, sharpness, text overlay, rotation, flip)
     * and audio processing (normalization, tempo) to the rendered frames.
     */
    fun buildAiEncodeCommand(
        request: ExportRequest,
        framePattern: String,
        effectiveFps: Float
    ): String {
        val filters = mutableListOf<String>()
        appendVideoFilter(filters, request.config.videoFilter)
        appendRotationFilter(filters, request.config.rotation)
        appendFlipFilter(filters, request.config.flip)
        appendTextOverlayFilter(filters, request.config.textOverlay, request.config.fontPath)

        val command = mutableListOf(
            "-y",
            "-framerate", effectiveFps.toString(),
            "-i", quote(framePattern),
            "-i", quote(request.inputPath)
        )

        if (request.config.stripMetadata) {
            command += "-map_metadata"
            command += "-1"
        }

        command += "-map"
        command += "0:v:0"

        if (filters.isNotEmpty()) {
            command += "-vf"
            command += quote(filters.joinToString(","))
        }

        val isWebM = request.config.outputFormat == ProcessingConfig.OutputFormat.WEBM
        val videoCodec = if (isWebM) "libvpx-vp9" else "libx264"
        val audioCodec = if (isWebM) "libopus" else "aac"
        val audioBitrate = if (isWebM) "128k" else "192k"
        val pixFmt = if (isWebM) "yuv420p" else "yuv420p"

        command += listOf(
            "-c:v", videoCodec,
            "-preset", request.config.quality.preset,
            "-crf", request.config.quality.crf.toString(),
            "-pix_fmt", pixFmt
        )

        if (request.config.mute) {
            command += "-an"
        } else {
            val audioFilters = mutableListOf<String>()
            if (request.config.noiseReduction && request.config.rnnoiseModelPath != null) {
                audioFilters += "arnndn=m=${quote(request.config.rnnoiseModelPath)}"
            }
            if (request.config.normalizeAudio) {
                audioFilters += "loudnorm=I=-16:TP=-1.5:LRA=11"
            }
            if (request.config.speed != 1f) {
                audioFilters += buildAtempoChain(1f / request.config.speed.coerceAtLeast(0.25f))
            }

            command += listOf("-map", "1:a?", "-c:a", audioCodec, "-b:a", audioBitrate)
            if (audioFilters.isNotEmpty()) {
                command += "-af"
                command += quote(audioFilters.joinToString(","))
            }
        }

        if (!isWebM) {
            command += listOf("-movflags", "+faststart")
        }

        command += listOf("-shortest", quote(request.outputPath))

        return command.joinToString(" ")
    }

    private fun buildAtempoChain(tempo: Float): String {
        val clamped = tempo.coerceAtLeast(0.25f).coerceAtMost(100f)
        if (clamped in 0.5f..2.0f) {
            return "atempo=$clamped"
        }
        val segments = mutableListOf<Float>()
        var remaining = clamped
        while (remaining > 2.0f) {
            segments += 2.0f
            remaining /= 2.0f
        }
        while (remaining < 0.5f) {
            segments += 0.5f
            remaining /= 0.5f
        }
        segments += remaining
        return segments.joinToString(",") { "atempo=$it" }
    }

    private fun buildMp4Command(
        request: ExportRequest,
        filters: List<String>,
        trimStartMs: Long,
        trimEndMs: Long
    ): String {
        val isWebM = request.config.outputFormat == ProcessingConfig.OutputFormat.WEBM
        val videoCodec = if (isWebM) "libvpx-vp9" else "libx264"
        val audioCodec = if (isWebM) "libopus" else "aac"
        val audioBitrate = if (isWebM) "128k" else "192k"

        val videoFilters = filters.toMutableList()
        appendTextOverlayFilter(videoFilters, request.config.textOverlay, request.config.fontPath)

        val command = mutableListOf(
            "-y",
            "-ss", (trimStartMs / 1000.0).toString(),
            "-to", (trimEndMs / 1000.0).toString(),
            "-i", quote(request.inputPath)
        )

        if (request.config.stripMetadata) {
            command += "-map_metadata"
            command += "-1"
        }

        command += listOf(
            "-map", "0:v:0",
            "-vf", quote(videoFilters.joinToString(",")),
            "-c:v", videoCodec,
            "-preset", request.config.quality.preset,
            "-crf", request.config.quality.crf.toString(),
            "-pix_fmt", "yuv420p"
        )

        if (request.config.mute) {
            command += "-an"
        } else {
            command += listOf("-map", "0:a?", "-c:a", audioCodec, "-b:a", audioBitrate)
            val audioFilters = mutableListOf<String>()
            if (request.config.noiseReduction && request.config.rnnoiseModelPath != null) {
                audioFilters += "arnndn=m=${quote(request.config.rnnoiseModelPath)}"
            }
            if (request.config.normalizeAudio) {
                audioFilters += "loudnorm=I=-16:TP=-1.5:LRA=11"
            }
            if (audioFilters.isNotEmpty()) {
                command += listOf("-af", audioFilters.joinToString(","))
            }
        }

        if (!isWebM) {
            command += listOf("-movflags", "+faststart")
        }

        command += quote(request.outputPath)

        return command.joinToString(" ")
    }

    private fun buildGifCommand(
        request: ExportRequest,
        filters: List<String>,
        trimStartMs: Long,
        trimEndMs: Long
    ): String {
        val gifFilters = filters.toMutableList()
        // Optimize palette and scale down if very large to keep GIF size reasonable
        gifFilters += "split[s0][s1];[s0]palettegen=max_colors=128[p];[s1][p]paletteuse=dither=bayer"

        val command = mutableListOf(
            "-y",
            "-ss", (trimStartMs / 1000.0).toString(),
            "-to", (trimEndMs / 1000.0).toString(),
            "-i", quote(request.inputPath),
            "-vf", quote(gifFilters.joinToString(",")),
            "-loop", "0"
        )

        command += quote(request.outputPath)
        return command.joinToString(" ")
    }

    fun createOutputDisplayName(
        sourceName: String,
        targetFps: Int,
        outputSize: OutputSize,
        interpolationMode: ProcessingConfig.InterpolationMode,
        outputFormat: ProcessingConfig.OutputFormat,
        timestampMillis: Long,
        audioOutputFormat: ProcessingConfig.AudioOutputFormat = ProcessingConfig.AudioOutputFormat.MP3
    ): String {
        val baseName = sourceName.substringBeforeLast('.')
            .replace(Regex("[^A-Za-z0-9._-]"), "_")
            .trim('_')
            .ifEmpty { "framegen" }
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date(timestampMillis))
        val extension = if (interpolationMode == ProcessingConfig.InterpolationMode.EXTRACT_AUDIO) {
            audioOutputFormat.extension
        } else {
            outputFormat.extension
        }
        return "${baseName}_${interpolationMode.shortLabel.lowercase(Locale.US)}_${targetFps}fps_${outputSize.label.lowercase(Locale.US)}_${timestamp}.${extension}"
    }

    fun outputRelativePath(): String = Constants.OUTPUT_DIRECTORY

    private fun quote(value: String): String = "'${value.replace("'", "\\'")}'"
}
