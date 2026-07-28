package com.frameinterpolator.data.export

import com.frameinterpolator.data.model.AppPreferences
import com.frameinterpolator.data.model.ProcessingConfig
import com.frameinterpolator.data.model.ProcessingState
import com.frameinterpolator.data.model.VideoMetadata
import kotlinx.coroutines.flow.StateFlow

interface VideoExportRepository {
    val processingState: StateFlow<ProcessingState>

    fun startExport(metadata: VideoMetadata, config: ProcessingConfig, preferences: AppPreferences)

    fun cancelExport()

    fun resetState()
}
