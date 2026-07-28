package com.frameinterpolator.data.export

import android.content.Context
import androidx.core.content.ContextCompat
import com.frameinterpolator.data.model.AppPreferences
import com.frameinterpolator.data.model.ProcessingConfig
import com.frameinterpolator.data.model.ProcessingState
import com.frameinterpolator.data.model.VideoMetadata
import kotlinx.coroutines.flow.StateFlow

class ForegroundVideoExportRepository(
    private val context: Context
) : VideoExportRepository {

    override val processingState: StateFlow<ProcessingState> = ExportSessionStore.processingState

    override fun startExport(metadata: VideoMetadata, config: ProcessingConfig, preferences: AppPreferences) {
        ExportSessionStore.updatePreferences(preferences)
        ExportSessionStore.resetProcessingState()
        ContextCompat.startForegroundService(
            context,
            VideoExportService.createStartIntent(context, metadata, config)
        )
    }

    override fun cancelExport() {
        context.startService(VideoExportService.createCancelIntent(context))
    }

    override fun resetState() {
        val state = processingState.value
        if (state != ProcessingState.Preparing && state !is ProcessingState.Running) {
            ExportSessionStore.resetProcessingState()
        }
    }
}
