package com.frameinterpolator.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class ProcessingConfig(
    val targetFps: Int,
    val outputSize: OutputSize,
    val quality: QualityPreset,
    val mode: Mode = Mode.INTERPOLATE
) : Parcelable {
    enum class Mode(
        val label: String,
        val shortLabel: String
    ) {
        INTERPOLATE("Kare Hızı Arttır", "Smooth"),
        UPSCALE("Upscale", "Upscale")
    }

    enum class QualityPreset(
        val crf: Int,
        val preset: String,
        val label: String
    ) {
        LOW(26, "veryfast", "Hızlı"),
        MEDIUM(23, "medium", "Dengeli"),
        HIGH(20, "slow", "Yüksek Kalite")
    }
}
