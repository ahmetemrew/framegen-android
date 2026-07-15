package com.frameinterpolator.data.model

data class OutputSize(
    val width: Int,
    val height: Int,
    val label: String
)

data class TextOverlay(
    val text: String,
    val position: Position = Position.BOTTOM,
    val size: Int = 24,
    val color: String = "white",
    val enabled: Boolean = false
) {
    enum class Position(
        val label: String,
        val x: String,
        val y: String
    ) {
        TOP("Üst", "(w-text_w)/2", "24"),
        CENTER("Orta", "(w-text_w)/2", "(h-text_h)/2"),
        BOTTOM("Alt", "(w-text_w)/2", "h-24-text_h")
    }
}

data class VideoFilter(
    val brightness: Float = 0f,
    val contrast: Float = 1f,
    val saturation: Float = 1f,
    val sharpness: Float = 0f
) {
    val isActive: Boolean
        get() = brightness != 0f || contrast != 1f || saturation != 1f || sharpness != 0f

    fun toFilterString(): String? {
        if (!isActive) return null
        val parts = mutableListOf<String>()
        if (brightness != 0f || contrast != 1f || saturation != 1f) {
            val b = String.format(java.util.Locale.US, "%.2f", brightness)
            val c = String.format(java.util.Locale.US, "%.2f", contrast)
            val s = String.format(java.util.Locale.US, "%.2f", saturation)
            parts += "eq=brightness=$b:contrast=$c:saturation=$s"
        }
        if (sharpness != 0f) {
            val luma = String.format(java.util.Locale.US, "%.2f", sharpness.coerceIn(0f, 2f))
            parts += "unsharp=3:3:$luma"
        }
        return parts.joinToString(",")
    }
}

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
    val mute: Boolean = false,
    val rotation: Rotation = Rotation.NONE,
    val upscaleQuality: UpscaleQuality = UpscaleQuality.QUALITY,
    val flip: FlipMode = FlipMode.NONE,
    val stripMetadata: Boolean = false,
    val audioOutputFormat: AudioOutputFormat = AudioOutputFormat.MP3,
    val textOverlay: TextOverlay? = null,
    val normalizeAudio: Boolean = false,
    val noiseReduction: Boolean = false,
    val rnnoiseModelPath: String? = null,
    val fontPath: String? = null,
    val videoFilter: VideoFilter = VideoFilter()
) {
    enum class FlipMode(
        val label: String,
        val filter: String?
    ) {
        NONE("Yok", null),
        HORIZONTAL("Yatay", "hflip"),
        VERTICAL("Dikey", "vflip"),
        BOTH("Her ikisi", "hflip,vflip")
    }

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
        SLOW_MOTION(
            label = "Süper Yavaş",
            shortLabel = "Yavaş",
            description = "AI ile ara kare üreterek videoyu akıcı bir şekilde yavaşlatır."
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
        ),
        UPSCALE(
            label = "Yükselt",
            shortLabel = "Upscale",
            description = "Videoyu daha yüksek çözünürlüğe çıkarır. Hızlı veya kaliteli algoritma seçenekleri sunar."
        ),
        EXTRACT_AUDIO(
            label = "Ses Çıkar",
            shortLabel = "Ses",
            description = "Videodaki ses parçasını MP3, M4A veya WAV olarak kaydeder."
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

    enum class UpscaleQuality(
        val label: String,
        val description: String,
        val scaleFlags: String
    ) {
        FAST(
            label = "Hızlı",
            description = "Bilinear ölçekleme. Düşük cihazlarda daha hızlı render alır.",
            scaleFlags = "fast_bilinear"
        ),
        QUALITY(
            label = "Kaliteli",
            description = "Lanczos ölçekleme. Daha keskin kenarlar ve detay.",
            scaleFlags = "lanczos"
        )
    }

    enum class AudioOutputFormat(
        val extension: String,
        val mimeType: String,
        val codec: String,
        val label: String
    ) {
        MP3("mp3", "audio/mpeg", "libmp3lame", "MP3"),
        M4A("m4a", "audio/mp4", "aac", "M4A"),
        WAV("wav", "audio/wav", "pcm_s16le", "WAV")
    }

    enum class Rotation(
        val degrees: Int,
        val label: String,
        val transpose: String?
    ) {
        NONE(0, "Yok", null),
        CLOCKWISE_90(90, "Saat 90°", "transpose=1"),
        CLOCKWISE_180(180, "180°", "transpose=2,transpose=2"),
        COUNTER_CLOCKWISE_90(270, "Saat yönü tersi 90°", "transpose=2")
    }

    enum class OutputFormat(
        val extension: String,
        val mimeType: String,
        val label: String
    ) {
        MP4("mp4", "video/mp4", "MP4 Video"),
        MOV("mov", "video/quicktime", "MOV Video"),
        WEBM("webm", "video/webm", "WebM Video"),
        GIF("gif", "image/gif", "Animasyon GIF")
    }
}
