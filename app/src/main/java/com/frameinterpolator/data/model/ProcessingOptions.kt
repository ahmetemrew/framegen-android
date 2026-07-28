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

        return listOf(
            OutputSize(width * 2, height * 2, "2x AI"),
            OutputSize(width * 4, height * 4, "4x AI")
        )
    }
}
