package com.frameinterpolator.data.model

import kotlin.math.roundToInt

object ProcessingOptions {
    private val presetTargetFps = listOf(24, 30, 60, 120)

    fun availableTargetFps(sourceFps: Double): List<Int> {
        val greater = presetTargetFps.filter { it > sourceFps }
        return if (greater.isNotEmpty()) greater else presetTargetFps
    }

    fun isValidTargetFps(sourceFps: Double, targetFps: Int): Boolean {
        return targetFps in 1..240 && targetFps.toDouble() >= sourceFps
    }

    fun availableUpscaleSizes(width: Int, height: Int): List<OutputSize> {
        if (width <= 0 || height <= 0) return emptyList()

        val sourceArea = width * height
        val aspectRatio = width.toDouble() / height.toDouble()

        val presets = mutableListOf(OutputSize(width, height, "Orijinal"))

        listOf(
            "720p" to 1280,
            "1080p" to 1920,
            "1440p" to 2560,
            "2160p" to 3840
        ).forEach { (label, targetWidth) ->
            val targetHeight = (targetWidth / aspectRatio).roundToInt()
            if (targetWidth * targetHeight <= sourceArea * 1.02) return@forEach
            presets += OutputSize(targetWidth, targetHeight, label)
        }

        return presets.distinctBy { "${it.width}x${it.height}" }.sortedBy { it.width }
    }
}
