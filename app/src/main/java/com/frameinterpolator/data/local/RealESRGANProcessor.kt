package com.frameinterpolator.data.local

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import java.io.File
import java.io.FileOutputStream

class RealESRGANProcessor(
    context: Context
) {
    private val cacheDir: File = context.cacheDir
    @Volatile
    private var initialized = false

    fun ensureInitialized(): Boolean = synchronized(this) {
        if (initialized) return@synchronized true

        val paramFile = File(cacheDir, "realesrgan-x4plus.param")
        val binFile = File(cacheDir, "realesrgan-x4plus.bin")

        if (!paramFile.exists() || !binFile.exists()) {
            return@synchronized false
        }

        initialized = nativeInit(paramFile.absolutePath, binFile.absolutePath, -1)
        if (!initialized) {
            Log.e("RealESRGANProcessor", "Native init failed")
        }
        initialized
    }

    fun isModelAvailable(): Boolean {
        val paramFile = File(cacheDir, "realesrgan-x4plus.param")
        val binFile = File(cacheDir, "realesrgan-x4plus.bin")
        return paramFile.exists() && binFile.exists()
    }

    fun extractAssets(context: Context): Boolean {
        return try {
            val paramFile = File(cacheDir, "realesrgan-x4plus.param")
            val binFile = File(cacheDir, "realesrgan-x4plus.bin")
            copyAsset(context, "models/realesrgan-x4plus.param", paramFile)
            copyAsset(context, "models/realesrgan-x4plus.bin", binFile)
            true
        } catch (e: Exception) {
            Log.e("RealESRGANProcessor", "Failed to extract assets", e)
            false
        }
    }

    fun upscale(bitmap: Bitmap): Bitmap? {
        if (!initialized && !ensureInitialized()) {
            return null
        }
        return nativeUpscale(bitmap)
    }

    fun destroy() = synchronized(this) {
        if (initialized) {
            nativeDestroy()
            initialized = false
        }
    }

    private fun copyAsset(context: Context, assetName: String, outputFile: File) {
        context.assets.open(assetName).use { input ->
            FileOutputStream(outputFile).use { output ->
                input.copyTo(output)
            }
        }
    }

    private external fun nativeInit(paramPath: String, binPath: String, gpuId: Int): Boolean
    private external fun nativeUpscale(bitmap: Bitmap): Bitmap?
    private external fun nativeDestroy()

    companion object {
        init {
            System.loadLibrary("rife_processor")
        }
    }
}
