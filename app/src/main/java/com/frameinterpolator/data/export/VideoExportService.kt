package com.frameinterpolator.data.export

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.Uri
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.arthenica.ffmpegkit.FFmpegKit
import com.frameinterpolator.MainActivity
import com.frameinterpolator.R
import com.frameinterpolator.data.model.ProcessingConfig
import com.frameinterpolator.data.model.ProcessingState
import com.frameinterpolator.data.model.VideoMetadata
import com.frameinterpolator.util.Constants
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class VideoExportService : Service() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val pipeline by lazy { VideoExportPipeline(applicationContext) }

    override fun onCreate() {
        super.onCreate()
        ensureNotificationChannel()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_CANCEL -> {
                FFmpegKit.cancel()
                ExportSessionStore.markCancelled()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }

            ACTION_START -> {
                val metadata = intent.getParcelableExtra(EXTRA_METADATA) as? VideoMetadata
                val config = intent.getParcelableExtra(EXTRA_CONFIG) as? ProcessingConfig
                val preferences = ExportSessionStore.preferences()

                if (metadata == null || config == null) {
                    stopSelf()
                    return START_NOT_STICKY
                }

                ExportSessionStore.clearCancelRequest()

                val notification = buildNotification(getString(R.string.notification_preparing))
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    startForeground(
                        Constants.NOTIFICATION_ID,
                        notification,
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
                    )
                } else {
                    startForeground(Constants.NOTIFICATION_ID, notification)
                }

                serviceScope.launch {
                    try {
                        ExportSessionStore.updateProcessingState(ProcessingState.Preparing)
                        val result = pipeline.export(metadata, config) { state ->
                            if (state is ProcessingState.Running) {
                                updateNotification(state.stageLabel, state.progress)
                            }
                            ExportSessionStore.updateProcessingState(state)
                        }
                        ExportSessionStore.markCompleted(result.outputUri, result.displayName)
                        updateNotification(getString(R.string.notification_saved), 1f)
                        if (preferences.notifyOnCompletion) {
                            showCompletionNotification(result.displayName, result.outputUri)
                        }
                        // no-op
                        if (preferences.autoShareOnComplete) {
                            shareOutput(result.outputUri)
                        }
                    } catch (_: ExportCancelledException) {
                        ExportSessionStore.markCancelled()
                    } catch (error: ExportFailedException) {
                        ExportSessionStore.markFailed(error.message ?: getString(R.string.error_export_failed))
                        updateNotification(getString(R.string.notification_failed), null)
                    } catch (error: Exception) {
                        ExportSessionStore.markFailed(error.message ?: getString(R.string.error_export_failed))
                        updateNotification(getString(R.string.notification_failed), null)
                    } finally {
                        stopForeground(STOP_FOREGROUND_REMOVE)
                        stopSelf()
                    }
                }
            }
        }

        return START_NOT_STICKY
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun updateNotification(title: String, progress: Float?) {
        getSystemService(NotificationManager::class.java)
            .notify(Constants.NOTIFICATION_ID, buildNotification(title, progress))
    }

    private fun buildNotification(title: String, progress: Float? = null): Notification {
        val activityIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val cancelIntent = PendingIntent.getService(
            this,
            1,
            createCancelIntent(this),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, Constants.NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(title)
            .setOnlyAlertOnce(true)
            .setOngoing(progress != null)
            .setContentIntent(activityIntent)
            .addAction(0, getString(R.string.cancel), cancelIntent)
            .setProgress(
                100,
                progress?.times(100)?.toInt()?.coerceIn(0, 100) ?: 0,
                progress == null
            )
            .build()
    }

    private fun showCompletionNotification(displayName: String, uri: Uri) {
        val contentIntent = PendingIntent.getActivity(
            this,
            2,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val openPendingIntent = PendingIntent.getActivity(
            this,
            3,
            Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "video/mp4")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, Constants.NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(getString(R.string.notification_saved))
            .setSubText(displayName)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .addAction(0, getString(R.string.open), openPendingIntent)
            .build()

        getSystemService(NotificationManager::class.java)
            .notify(Constants.NOTIFICATION_ID + 1, notification)
    }

    private fun shareOutput(uri: Uri) {
        val shareIntent = Intent.createChooser(
            Intent(Intent.ACTION_SEND).apply {
                type = "video/mp4"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            },
            getString(R.string.share)
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        startActivity(shareIntent)
    }

    private fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = getSystemService(NotificationManager::class.java)
            val channel = NotificationChannel(
                Constants.NOTIFICATION_CHANNEL_ID,
                Constants.NOTIFICATION_CHANNEL_NAME,
                NotificationManager.IMPORTANCE_LOW
            )
            notificationManager.createNotificationChannel(channel)
        }
    }

    companion object {
        private const val ACTION_START = "com.frameforge.action.START_EXPORT"
        private const val ACTION_CANCEL = "com.frameforge.action.CANCEL_EXPORT"
        private const val EXTRA_METADATA = "extra_metadata"
        private const val EXTRA_CONFIG = "extra_config"

        fun createStartIntent(context: Context, metadata: VideoMetadata, config: ProcessingConfig): Intent {
            return Intent(context, VideoExportService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_METADATA, metadata)
                putExtra(EXTRA_CONFIG, config)
            }
        }

        fun createCancelIntent(context: Context): Intent {
            return Intent(context, VideoExportService::class.java).apply {
                action = ACTION_CANCEL
            }
        }
    }
}
