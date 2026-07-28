package com.frameinterpolator.data.export

import android.content.Context
import com.arthenica.ffmpegkit.FFmpegKit
import com.frameinterpolator.data.model.AppPreferences
import com.frameinterpolator.data.model.ProcessingConfig
import com.frameinterpolator.data.model.ProcessingState
import com.frameinterpolator.data.model.VideoMetadata
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class InProcessVideoExportRepository(
    context: Context,
    private val externalScope: CoroutineScope
) : VideoExportRepository {

    private val pipeline = VideoExportPipeline(context.applicationContext)
    private val currentJob = MutableStateFlow<Job?>(null)

    override val processingState: StateFlow<ProcessingState> = ExportSessionStore.processingState

    override fun startExport(
        metadata: VideoMetadata,
        config: ProcessingConfig,
        preferences: AppPreferences
    ) {
        ExportSessionStore.updatePreferences(preferences)
        ExportSessionStore.resetProcessingState()

        currentJob.value?.cancel()
        currentJob.value = externalScope.launch(Dispatchers.IO) {
            try {
                ExportSessionStore.updateProcessingState(ProcessingState.Preparing)
                val result = pipeline.export(metadata, config) { state ->
                    ExportSessionStore.updateProcessingState(state)
                }
                ExportSessionStore.markCompleted(result.outputUri, result.displayName)
            } catch (_: ExportCancelledException) {
                ExportSessionStore.markCancelled()
            } catch (error: ExportFailedException) {
                ExportSessionStore.markFailed(
                    error.message ?: "Export alınamadı."
                )
            } catch (error: Exception) {
                ExportSessionStore.markFailed(
                    error.message ?: "Export alınamadı."
                )
            }
        }
    }

    override fun cancelExport() {
        FFmpegKit.cancel()
        ExportSessionStore.markCancelled()
        currentJob.value?.cancel()
        currentJob.value = null
    }

    override fun resetState() {
        val state = processingState.value
        if (state != ProcessingState.Preparing && state !is ProcessingState.Running) {
            ExportSessionStore.resetProcessingState()
        }
    }
}
