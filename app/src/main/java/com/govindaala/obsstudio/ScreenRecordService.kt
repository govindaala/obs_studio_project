package com.govindaala.obsstudio

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.ContentValues
import android.content.Intent
import android.content.pm.ServiceInfo
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.MediaRecorder
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.provider.MediaStore
import android.util.DisplayMetrics
import android.view.WindowManager

class ScreenRecordService : Service() {
    private var projection: MediaProjection? = null
    private var virtualDisplay: VirtualDisplay? = null
    private var recorder: MediaRecorder? = null
    private var outputUri: Uri? = null
    private var stopping = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) { stopRecording(); return START_NOT_STICKY }
        startForeground(NOTIFICATION_ID, notification(), ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION)
        val resultCode = intent?.getIntExtra(EXTRA_RESULT_CODE, 0) ?: 0
        val data = intent?.getParcelableExtra<Intent>(EXTRA_DATA) ?: run { stopSelf(); return START_NOT_STICKY }
        try {
            val manager = getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
            projection = manager.getMediaProjection(resultCode, data)
            projection?.registerCallback(object : MediaProjection.Callback() {
                override fun onStop() { stopRecording() }
            }, null)
            startCapture()
        } catch (_: Exception) { stopRecording() }
        return START_NOT_STICKY
    }

    private fun startCapture() {
        val metrics = DisplayMetrics()
        @Suppress("DEPRECATION")
        (getSystemService(WINDOW_SERVICE) as WindowManager).defaultDisplay.getRealMetrics(metrics)
        val width = metrics.widthPixels / 2 * 2
        val height = metrics.heightPixels / 2 * 2
        val values = ContentValues().apply {
            put(MediaStore.Video.Media.DISPLAY_NAME, "OBS_Recording_${System.currentTimeMillis()}.mp4")
            put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
            put(MediaStore.Video.Media.RELATIVE_PATH, "Movies/OBS Studio")
        }
        outputUri = contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
            ?: throw IllegalStateException("Could not create recording file")
        val pfd = contentResolver.openFileDescriptor(outputUri!!, "w")
            ?: throw IllegalStateException("Could not open recording file")
        val videoRecorder = if (Build.VERSION.SDK_INT >= 31) MediaRecorder(this) else {
            @Suppress("DEPRECATION") MediaRecorder()
        }
        recorder = videoRecorder
        videoRecorder.setVideoSource(MediaRecorder.VideoSource.SURFACE)
        videoRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
        videoRecorder.setVideoEncoder(MediaRecorder.VideoEncoder.H264)
        videoRecorder.setVideoSize(width.coerceAtMost(1920), height.coerceAtMost(1920))
        videoRecorder.setVideoFrameRate(30)
        videoRecorder.setVideoEncodingBitRate(4_000_000)
        videoRecorder.setOutputFile(pfd.fileDescriptor)
        videoRecorder.prepare()
        virtualDisplay = projection?.createVirtualDisplay(
            "OBS Studio Screen Capture", width, height, metrics.densityDpi,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR, videoRecorder.surface, null, null
        )
        videoRecorder.start()
    }

    private fun stopRecording() {
        if (stopping) return
        stopping = true
        try { recorder?.stop() } catch (_: Exception) { outputUri?.let { contentResolver.delete(it, null, null) } }
        try { recorder?.reset(); recorder?.release() } catch (_: Exception) {}
        recorder = null
        virtualDisplay?.release(); virtualDisplay = null
        try { projection?.stop() } catch (_: Exception) {}
        projection = null
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun notification(): Notification {
        val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(NotificationChannel(CHANNEL_ID, "OBS recording", NotificationManager.IMPORTANCE_LOW))
        return Notification.Builder(this, CHANNEL_ID)
            .setContentTitle("OBS Studio is recording")
            .setContentText("Screen recording is running")
            .setSmallIcon(android.R.drawable.presence_video_online)
            .setOngoing(true).build()
    }

    override fun onDestroy() {
        if (!stopping) stopRecording()
        super.onDestroy()
    }

    companion object {
        const val ACTION_STOP = "com.govindaala.obsstudio.STOP_RECORDING"
        const val EXTRA_RESULT_CODE = "result_code"
        const val EXTRA_DATA = "result_data"
        const val NOTIFICATION_ID = 701
        const val CHANNEL_ID = "obs_recording"
    }
}
