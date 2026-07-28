package com.frameinterpolator.data.export

import com.frameinterpolator.data.model.OutputSize
import com.frameinterpolator.data.model.ProcessingConfig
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

    fun buildInterpolationCommand(request: ExportRequest): String {
        val filters = mutableListOf<String>()
        if (request.config.outputSize.width != request.sourceWidth ||
            request.config.outputSize.height != request.sourceHeight
        ) {
            filters += "scale=${request.config.outputSize.width}:${request.config.outputSize.height}:flags=lanczos"
        }
        filters += "minterpolate=fps=${request.config.targetFps}:mi_mode=mci:mc_mode=aobmc:me_mode=bidir:vsbmc=1"

        return buildMp4Command(
            request = request,
            filters = filters,
            stageLabel = "Kare hızı arttırılıyor"
        )
    }

    fun buildUpscaleCommand(request: ExportRequest): String {
        val flags = request.config.upscaleQuality.scaleFlags
        val filters = mutableListOf(
            "scale=${request.config.outputSize.width}:${request.config.outputSize.height}:flags=$flags"
        )

        return buildMp4Command(
            request = request,
            filters = filters,
            stageLabel = "Upscale ediliyor"
        )
    }

    fun buildAiInterpolationCommand(
        request: ExportRequest,
        framePattern: String,
        targetFps: Int
    ): String {
        val command = mutableListOf(
            "-y",
            "-framerate", targetFps.toString(),
            "-i", quote(framePattern),
            "-i", quote(request.inputPath),
            "-map", "0:v:0",
            "-map", "1:a?",
            "-c:v", "libx264",
            "-preset", request.config.quality.preset,
            "-crf", request.config.quality.crf.toString(),
            "-pix_fmt", "yuv420p",
            "-c:a", "aac",
            "-b:a", "192k",
            "-movflags", "+faststart",
            "-shortest",
            quote(request.outputPath)
        )
        return command.joinToString(" ")
    }

    private fun buildMp4Command(
        request: ExportRequest,
        filters: List<String>,
        stageLabel: String
    ): String {
        val command = mutableListOf(
            "-y",
            "-i", quote(request.inputPath),
            "-map", "0:v:0",
            "-map", "0:a?",
            "-vf", quote(filters.joinToString(",")),
            "-c:v", "libx264",
            "-preset", request.config.quality.preset,
            "-crf", request.config.quality.crf.toString(),
            "-pix_fmt", "yuv420p",
            "-c:a", "aac",
            "-b:a", "192k",
            "-movflags", "+faststart",
            quote(request.outputPath)
        )
        return command.joinToString(" ")
    }

    fun createOutputDisplayName(
        sourceName: String,
        targetFps: Int,
        outputSize: OutputSize,
        mode: ProcessingConfig.Mode,
        timestampMillis: Long
    ): String {
        val baseName = sourceName.substringBeforeLast('.')
            .replace(Regex("[^A-Za-z0-9._-]"), "_")
            .trim('_')
            .ifEmpty { "frameforge" }
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date(timestampMillis))
        val modeLabel = when (mode) {
            ProcessingConfig.Mode.INTERPOLATE -> "smooth"
            ProcessingConfig.Mode.UPSCALE -> "upscale"
        }
        return "${baseName}_${modeLabel}_${targetFps}fps_${outputSize.label.lowercase(Locale.US)}_${timestamp}.mp4"
    }

    fun outputRelativePath(): String = Constants.OUTPUT_DIRECTORY

    private fun quote(value: String): String = "'${value.replace("'", "\\'")}'"
}
