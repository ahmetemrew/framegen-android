package com.frameinterpolator.data.model

import kotlin.math.roundToInt

object ProcessingOptions {
    private val presetTargetFps = listOf(24, 30, 60, 120)

    fun availableTargetFps(sourceFps: Double): List<Int> {
        val greater = presetTargetFps.filter { it > sourceFps }
        val equalOrLower = presetTargetFps.filter { it <= sourceFps }
        return if (greater.isNotEmpty()) greater + equalOrLower else equalOrLower
    }

    fun isLowSourceFps(sourceFps: Double): Boolean {
        return sourceFps <= 15.0
    }

    fun isValidTargetFps(sourceFps: Double, targetFps: Int): Boolean {
        return targetFps in 1..240 && targetFps.toDouble() >= sourceFps
    }

    fun availableOutputSizes(width: Int, height: Int): List<OutputSize> {
        if (width <= 0 || height <= 0) {
            return emptyList()
        }

        val aspectRatio = width.toDouble() / height.toDouble()
        val presets = mutableListOf(
            OutputSize(width, height, "Orijinal")
        )

        // Standard resolution presets (width in pixels)
        val resolutionPresets = listOf(
            "360p" to 640,
            "480p" to 854,
            "720p" to 1280,
            "1080p" to 1920,
            "1440p" to 2560,
            "2160p" to 3840
        )

        resolutionPresets.forEach { (label, targetWidth) ->
            // Skip if too close to original (within 5% width difference)
            if (kotlin.math.abs(targetWidth - width) <= width * 0.05) return@forEach

            presets += OutputSize(
                width = targetWidth,
                height = (targetWidth / aspectRatio).roundToInt(),
                label = label
            )
        }

        return presets.distinctBy { "${it.width}x${it.height}" }
            .sortedBy { it.width }
    }

    /**
     * Returns only output sizes that are equal to or larger than the source resolution.
     * Used by the dedicated upscale mode so users cannot accidentally downscale.
     */
    fun availableUpscaleSizes(width: Int, height: Int): List<OutputSize> {
        if (width <= 0 || height <= 0) {
            return emptyList()
        }

        val sourceArea = width * height
        val aspectRatio = width.toDouble() / height.toDouble()

        val presets = mutableListOf(
            OutputSize(width, height, "Orijinal")
        )

        val resolutionPresets = listOf(
            "360p" to 640,
            "480p" to 854,
            "720p" to 1280,
            "1080p" to 1920,
            "1440p" to 2560,
            "2160p" to 3840
        )

        resolutionPresets.forEach { (label, targetWidth) ->
            val targetHeight = (targetWidth / aspectRatio).roundToInt()
            val targetArea = targetWidth * targetHeight
            // Require at least 2% area increase to avoid nearly-identical presets
            if (targetArea <= sourceArea * 1.02) return@forEach

            presets += OutputSize(
                width = targetWidth,
                height = targetHeight,
                label = label
            )
        }

        return presets.distinctBy { "${it.width}x${it.height}" }
            .sortedBy { it.width }
    }
}
