package com.frameinterpolator.data.export

import android.content.Context
import java.io.File

object FontProvider {
    private val candidatePaths = listOf(
        "/system/fonts/Roboto-Regular.ttf",
        "/system/fonts/DroidSans.ttf",
        "/system/fonts/DroidSansFallback.ttf",
        "/system/fonts/NotoSans-Regular.ttf",
        "/system/fonts/SansSerif-Regular.ttf",
        "/system/fonts/SourceSansPro-Regular.ttf"
    )

    fun getDefaultFontPath(): String? {
        return candidatePaths.firstOrNull { File(it).exists() && File(it).canRead() }
            ?: findFirstSystemFont()
    }

    private fun findFirstSystemFont(): String? {
        val systemFonts = File("/system/fonts")
        return systemFonts.listFiles { file ->
            file.isFile && file.extension.equals("ttf", ignoreCase = true)
        }?.firstOrNull { it.canRead() }?.absolutePath
    }
}
