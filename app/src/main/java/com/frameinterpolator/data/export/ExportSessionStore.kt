package com.frameinterpolator.data.export

import android.net.Uri
import com.frameinterpolator.data.model.AppPreferences
import com.frameinterpolator.data.model.ProcessingConfig
import com.frameinterpolator.data.model.ProcessingState
import com.frameinterpolator.data.model.VideoMetadata
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object ExportSessionStore {
    private val mutableProcessingState = MutableStateFlow<ProcessingState>(ProcessingState.Idle)
    val processingState: StateFlow<ProcessingState> = mutableProcessingState.asStateFlow()

    private var cancelRequested: Boolean = false
    private var currentPreferences: AppPreferences = AppPreferences()

    fun updatePreferences(preferences: AppPreferences) {
        currentPreferences = preferences
    }

    fun preferences(): AppPreferences = currentPreferences

    fun clearCancelRequest() {
        cancelRequested = false
    }

    fun isCancelRequested(): Boolean = cancelRequested

    fun updateProcessingState(state: ProcessingState) {
        mutableProcessingState.value = state
    }

    fun markCompleted(outputUri: Uri, displayName: String) {
        mutableProcessingState.value = ProcessingState.Success(outputUri, displayName)
    }

    fun markFailed(message: String) {
        mutableProcessingState.value = ProcessingState.Error(message, recoverable = true)
    }

    fun markCancelled() {
        cancelRequested = true
        mutableProcessingState.value = ProcessingState.Cancelled
    }

    fun resetProcessingState() {
        mutableProcessingState.value = ProcessingState.Idle
    }
}
