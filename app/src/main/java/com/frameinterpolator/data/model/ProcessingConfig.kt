package com.frameinterpolator.data.model

data class OutputSize(
    val width: Int,
    val height: Int,
    val label: String
)

data class ProcessingConfig(
    val targetFps: Int,
    val outputSize: OutputSize,
    val quality: QualityPreset,
    val interpolationMode: InterpolationMode = InterpolationMode.AI,
    val outputFormat: OutputFormat = OutputFormat.MP4,
    val trimStartMs: Long = 0L,
    val trimEndMs: Long = -1L,
    val speed: Float = 1f,
    val reverse: Boolean = false,
    val mute: Boolean = false
) {
    enum class InterpolationMode(
        val label: String,
        val shortLabel: String,
        val description: String
    ) {
        AI(
            label = "Yapay Zeka",
            shortLabel = "AI",
            description = "RIFE modeliyle gerçek ara kare üretir. Daha yavaş ama daha güçlüdür."
        ),
        CLASSIC(
            label = "Hızlı",
            shortLabel = "Klasik",
            description = "FFmpeg minterpolate kullanır. Daha hızlıdır ama AI değildir."
        ),
        COMPRESS(
            label = "Sıkıştır",
            shortLabel = "Sıkıştır",
            description = "FPS değiştirmeden sadece çözünürlük ve kaliteyle yeniden kodlar."
        )
    }

    enum class QualityPreset(
        val crf: Int,
        val preset: String,
        val label: String,
        val description: String
    ) {
        LOW(26, "veryfast", "Düşük", "En hızlı export ve en küçük dosya boyutu."),
        MEDIUM(23, "medium", "Orta", "Kalite ve hız arasında dengeli seçim."),
        HIGH(20, "slow", "Yüksek", "Daha net görüntü ve daha büyük çıktı dosyası.")
    }

    enum class OutputFormat(
        val extension: String,
        val mimeType: String,
        val label: String
    ) {
        MP4("mp4", "video/mp4", "MP4 Video"),
        GIF("gif", "image/gif", "Animasyon GIF")
    }
}
