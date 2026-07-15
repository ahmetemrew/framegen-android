package com.frameinterpolator.data.export

import android.content.Context
import java.io.File

object RnnoiseModelProvider {
    private const val ASSET_MODEL_PATH = "rnnoise/std.rnnn"
    private const val CACHE_MODEL_NAME = "rnnoise_std.rnnn"

    fun getModelFile(context: Context): File? {
        val cacheFile = File(context.cacheDir, CACHE_MODEL_NAME)
        return try {
            if (!cacheFile.exists()) {
                context.assets.open(ASSET_MODEL_PATH).use { input ->
                    cacheFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
            }
            cacheFile.takeIf { it.exists() && it.length() > 0 }
        } catch (_: Exception) {
            null
        }
    }
}
