package com.example.downloader.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Environment
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.downloader.data.DownloadJobState
import com.example.downloader.data.DownloadManager
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLRequest
import kotlinx.coroutines.*
import java.io.File
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.downloader.data.AppSettings
import com.example.downloader.data.DownloadHistoryHelper
import com.example.downloader.data.HistoryItem
import kotlinx.coroutines.flow.first

class DownloadService : Service() {

    private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val activeJobs = mutableSetOf<String>()
    
    companion object {
        const val CHANNEL_ID = "download_channel"
        const val NOTIFICATION_ID = 1001
        
        const val ACTION_START_DOWNLOAD = "ACTION_START_DOWNLOAD"
        const val EXTRA_JOB_ID = "EXTRA_JOB_ID"
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_START_DOWNLOAD) {
            val jobId = intent.getStringExtra(EXTRA_JOB_ID)
            if (jobId != null) {
                activeJobs.add(jobId)
                startForeground(NOTIFICATION_ID, createNotification())
                
                serviceScope.launch {
                    executeDownload(jobId)
                }
            }
        }
        return START_NOT_STICKY
    }

    private suspend fun executeDownload(jobId: String) {
        val job = DownloadManager.jobs.value.find { it.id == jobId } ?: return
        
        try {
            // Check Wi-Fi Only setting
            val appSettings = AppSettings(applicationContext)
            val isWifiOnly = appSettings.isWifiOnlyFlow.first()
            if (isWifiOnly) {
                val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
                val network = cm.activeNetwork
                val capabilities = cm.getNetworkCapabilities(network)
                val hasWifi = capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
                if (!hasWifi) {
                    throw Exception("Download paused: Waiting for Wi-Fi")
                }
            }

            val subFolder = if (job.isAudio) "Audio" else "Video"
            val downloadDir = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                "DownloaderApp/$subFolder"
            )
            if (!downloadDir.exists()) downloadDir.mkdirs()

            val request = YoutubeDLRequest(job.url)
            val outputPath = "${downloadDir.absolutePath}/%(title)s.%(ext)s"
            request.addOption("-o", outputPath)
            request.addOption("--no-mtime")
            
            if (job.isPlaylist) {
                request.addOption("--yes-playlist")
            } else {
                request.addOption("--no-playlist")
            }

            if (job.url.contains("instagram.com")) {
                request.addOption("--add-header", "Referer:https://www.instagram.com/")
            }
            android.webkit.CookieManager.getInstance().getCookie(job.url)?.let { cookie ->
                if (cookie.isNotBlank()) request.addOption("--add-header", "Cookie:$cookie")
            }

            if (job.isAudio) {
                // Try best audio only, fallback to extracting from generic best
                request.addOption("-f", "ba/bestaudio/b/best")
                request.addOption("-x")
                request.addOption("--audio-format", "mp3")
            } else if (job.isPlaylist) {
                // If it's a playlist but not audio, we don't have individual format IDs from --flat-playlist
                // So we just tell yt-dlp to grab the best video and audio automatically
                request.addOption("-f", "bestvideo+bestaudio/best")
            } else {
                request.addOption("-f", job.formatId)
            }

            // Update UI/Notification initially
            DownloadManager.updateProgress(jobId, 0f, "Starting...")
            updateNotification()

            var lastNotifyTime = 0L

            YoutubeDL.getInstance().execute(request, job.url) { progress, _, line ->
                DownloadManager.updateProgress(jobId, progress / 100f, line)
                
                // Throttle notification updates (e.g. every 1 second)
                val currentTime = System.currentTimeMillis()
                if (currentTime - lastNotifyTime > 1000) {
                    updateNotification()
                    lastNotifyTime = currentTime
                }
            }

            DownloadManager.markSuccess(jobId)
            
            // Save to history
            val historyItem = HistoryItem(
                id = jobId,
                title = job.title,
                timestamp = System.currentTimeMillis(),
                isAudio = job.isAudio
            )
            DownloadHistoryHelper.addHistoryItem(applicationContext, historyItem)
            
        } catch (e: Exception) {
            Log.e("DownloadService", "Download failed for ${job.title}", e)
            DownloadManager.markError(jobId, e.message ?: "Unknown error")
        } finally {
            activeJobs.remove(jobId)
            updateNotification()
            
            if (activeJobs.isEmpty()) {
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Downloads"
            val descriptionText = "Shows active download progress"
            val importance = NotificationManager.IMPORTANCE_LOW
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
            }
            val notificationManager: NotificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(): android.app.Notification {
        val jobs = DownloadManager.jobs.value
        val downloadingJobs = jobs.filter { it.state == DownloadJobState.DOWNLOADING || activeJobs.contains(it.id) }
        
        val title = if (downloadingJobs.isNotEmpty()) {
            "Downloading ${downloadingJobs.size} item(s)"
        } else {
            "Downloads complete"
        }
        
        val text = downloadingJobs.firstOrNull()?.let { 
            "${it.title} - ${(it.progress * 100).toInt()}%" 
        } ?: "All downloads finished"

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(text)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .build()
    }
    
    private fun updateNotification() {
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID, createNotification())
    }

    override fun onBind(intent: Intent?): IBinder? = null
    
    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }
}
