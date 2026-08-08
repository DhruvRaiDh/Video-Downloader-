package com.example.downloader.ui.main

import android.app.Application
import android.os.Environment
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File
import com.example.downloader.data.DownloadManager
import com.example.downloader.data.AppSettings
import kotlinx.coroutines.flow.first

data class VideoInfoData(
    val title: String,
    val thumbnail: String?,
    val duration: String?,
    val formats: List<FormatOption>
)

data class PlaylistItem(
    val id: String,
    val title: String,
    val url: String,
    val thumbnail: String?
)

data class FormatOption(
    val formatId: String,
    val label: String,   // e.g. "1080p", "720p", "best"
    val ext: String,
    val filesize: String?
)

sealed class DownloadState {
    object Idle : DownloadState()
    object FetchingInfo : DownloadState()
    data class InfoReady(val info: VideoInfoData) : DownloadState()
    data class PlaylistReady(val items: List<PlaylistItem>, val isStillLoading: Boolean = false) : DownloadState()
    object Downloading : DownloadState()
    object Success : DownloadState()
    data class Error(val message: String) : DownloadState()
}

class DownloaderViewModel(application: Application) : AndroidViewModel(application) {

    private val _state = MutableStateFlow<DownloadState>(DownloadState.Idle)
    val state: StateFlow<DownloadState> = _state

    private val _progress = MutableStateFlow(0f)
    val progress: StateFlow<Float> = _progress

    private val _statusMessage = MutableStateFlow("")
    val statusMessage: StateFlow<String> = _statusMessage

    private var currentUrl: String = ""

    // Step 1: Fetch video info
    fun fetchInfo(url: String, isPlaylist: Boolean = false) {
        val trimmed = url.trim()
        if (trimmed.isBlank()) {
            _state.value = DownloadState.Error("URL cannot be empty")
            return
        }
        if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) {
            _state.value = DownloadState.Error("Invalid URL. Must start with http:// or https://")
            return
        }
        if (!trimmed.contains(".")) {
            _state.value = DownloadState.Error("That doesn't look like a valid URL")
            return
        }

        currentUrl = trimmed
        _state.value = DownloadState.FetchingInfo
        _statusMessage.value = "Fetching video info..."

        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Read playlist limit from settings
                val appSettings = AppSettings(getApplication())
                val limit = appSettings.playlistLimitFlow.first()

                val request = YoutubeDLRequest(trimmed)
                request.addOption("--dump-json")
                request.addOption("--no-download")
                
                if (trimmed.contains("instagram.com")) {
                    request.addOption("--add-header", "Referer:https://www.instagram.com/")
                }
                android.webkit.CookieManager.getInstance().getCookie(trimmed)?.let { cookie ->
                    if (cookie.isNotBlank()) request.addOption("--add-header", "Cookie:$cookie")
                }
                
                if (isPlaylist) {
                    val isMix = trimmed.contains("list=RD") || trimmed.contains("start_radio=")
                    
                    if (!isMix) {
                        // Normal playlist: use fast --flat-playlist
                        val items = fetchPlaylistFlat(trimmed, limit)
                        if (items == null || items.isEmpty()) {
                            _state.value = DownloadState.Error("No videos found in playlist")
                        } else {
                            _state.value = DownloadState.PlaylistReady(items)
                        }
                    } else {
                        // Mix: progressive one-by-one loading
                        fetchMixProgressive(trimmed, limit)
                    }
                    return@launch
                }
                
                val response = YoutubeDL.getInstance().execute(request, null, null)
                val output = response.out

                // Parse JSON manually for the fields we need
                val title = extractJsonString(output, "title") ?: "Unknown Title"
                val thumbnail = extractJsonString(output, "thumbnail")
                val durationSec = extractJsonNumber(output, "duration")
                val durationStr = if (durationSec != null) {
                    val mins = (durationSec / 60).toInt()
                    val secs = (durationSec % 60).toInt()
                    "${mins}m ${secs}s"
                } else null

                // Parse formats
                val formats = mutableListOf<FormatOption>()
                
                // Try to extract specific resolutions from the JSON
                val heightPattern = Regex("\"height\":\\s*(\\d+)")
                val heights = heightPattern.findAll(output).map { it.groupValues[1].toInt() }.toSet().sortedDescending()
                
                if (heights.isNotEmpty()) {
                    // Always offer "Best" as default if video is present
                    formats.add(FormatOption("best", "Best Quality", "mp4", null))
                    
                    for (h in heights) {
                        if (h >= 360) {
                            val label = "${h}p"
                            formats.add(FormatOption("bestvideo[height<=$h]+bestaudio/best[height<=$h]", label, "mp4", null))
                        }
                    }
                }
                
                // Audio only option (always available, and defaults to this if no video streams exist)
                formats.add(FormatOption("ba/b", "Audio Only (MP3)", "mp3", null))

                _state.value = DownloadState.InfoReady(
                    VideoInfoData(
                        title = title,
                        thumbnail = thumbnail,
                        duration = durationStr,
                        formats = formats.distinctBy { it.label }
                    )
                )
            } catch (e: Exception) {
                Log.e("DownloaderVM", "Failed to fetch info", e)
                val msg = when {
                    e.message?.contains("not initialized") == true ||
                    e.message?.contains("getInstance") == true ->
                        "yt-dlp is still initializing. Please wait a moment and try again."
                    e.message?.contains("Unable to extract") == true ->
                        "Could not extract video info. URL may not be supported."
                    e.message?.contains("HTTP Error 403") == true ->
                        "Access denied. This video may be private or geo-blocked."
                    else -> e.message ?: "Failed to fetch video info"
                }
                _state.value = DownloadState.Error(msg)
            }
        }
    }

    // Step 2: Queue download
    fun download(formatId: String, isAudio: Boolean, isPlaylist: Boolean) {
        if (currentUrl.isBlank()) {
            _state.value = DownloadState.Error("No URL set")
            return
        }

        try {
            val jobId = DownloadManager.addJob(
                url = currentUrl,
                title = (_state.value as? DownloadState.InfoReady)?.info?.title ?: "Unknown Video",
                formatId = formatId,
                isAudio = isAudio,
                isPlaylist = isPlaylist
            )
            
            val intent = android.content.Intent(getApplication(), com.example.downloader.service.DownloadService::class.java).apply {
                action = com.example.downloader.service.DownloadService.ACTION_START_DOWNLOAD
                putExtra(com.example.downloader.service.DownloadService.EXTRA_JOB_ID, jobId)
            }
            androidx.core.content.ContextCompat.startForegroundService(getApplication(), intent)
            
            // Reset state so user can add another URL
            reset()
            _statusMessage.value = "Download Queued!"
        } catch (e: Exception) {
            Log.e("DownloaderVM", "Failed to queue download", e)
            _state.value = DownloadState.Error(e.message ?: "Failed to queue download")
        }
    }

    fun downloadMultiple(items: List<PlaylistItem>, isAudio: Boolean) {
        try {
            items.forEach { item ->
                val jobId = DownloadManager.addJob(
                    url = item.url,
                    title = item.title,
                    formatId = "best",
                    isAudio = isAudio,
                    isPlaylist = false
                )
                
                val intent = android.content.Intent(getApplication(), com.example.downloader.service.DownloadService::class.java).apply {
                    action = com.example.downloader.service.DownloadService.ACTION_START_DOWNLOAD
                    putExtra(com.example.downloader.service.DownloadService.EXTRA_JOB_ID, jobId)
                }
                androidx.core.content.ContextCompat.startForegroundService(getApplication(), intent)
            }
            
            reset()
            _statusMessage.value = "${items.size} downloads queued!"
        } catch (e: Exception) {
            Log.e("DownloaderVM", "Failed to queue multiple downloads", e)
            _state.value = DownloadState.Error(e.message ?: "Failed to queue downloads")
        }
    }

    fun reset() {
        _state.value = DownloadState.Idle
        _progress.value = 0f
        _statusMessage.value = ""
        currentUrl = ""
    }

    /**
     * Fast playlist fetch using --flat-playlist. Returns null if it times out.
     */
    private suspend fun fetchPlaylistFlat(url: String, limit: Int): List<PlaylistItem>? {
        return try {
            kotlinx.coroutines.withTimeoutOrNull(30_000L) {
                val request = YoutubeDLRequest(url)
                request.addOption("--dump-json")
                request.addOption("--no-download")
                
                if (url.contains("instagram.com")) {
                    request.addOption("--add-header", "Referer:https://www.instagram.com/")
                }
                android.webkit.CookieManager.getInstance().getCookie(url)?.let { cookie ->
                    if (cookie.isNotBlank()) request.addOption("--add-header", "Cookie:$cookie")
                }
                request.addOption("--flat-playlist")
                request.addOption("--playlist-end", limit.toString())

                val response = YoutubeDL.getInstance().execute(request, null, null)
                parsePlaylistOutput(response.out)
            }
        } catch (e: Exception) {
            Log.e("DownloaderVM", "Flat playlist fetch failed", e)
            null
        }
    }

    /**
     * Progressive Mix fetching: fetches each video one-by-one and updates the UI in real-time.
     */
    private suspend fun fetchMixProgressive(url: String, limit: Int) {
        val collectedItems = mutableListOf<PlaylistItem>()
        // Show empty list with loading indicator immediately
        _state.value = DownloadState.PlaylistReady(emptyList(), isStillLoading = true)
        _statusMessage.value = "Loading mix videos..."

        try {
            val request = YoutubeDLRequest(url)
            request.addOption("--dump-json")
            request.addOption("--no-download")
            
            if (url.contains("instagram.com")) {
                request.addOption("--add-header", "Referer:https://www.instagram.com/")
            }
            android.webkit.CookieManager.getInstance().getCookie(url)?.let { cookie ->
                if (cookie.isNotBlank()) request.addOption("--add-header", "Cookie:$cookie")
            }
            request.addOption("--no-download")
            request.addOption("--playlist-end", limit.toString())
            request.addOption("--no-warnings")
            request.addOption("--ignore-errors")

            val response = YoutubeDL.getInstance().execute(request, null, null)
            val output = response.out

            output.lines().forEach { line ->
                if (line.isNotBlank() && line.startsWith("{")) {
                    val id = extractJsonString(line, "id") ?: ""
                    val title = extractJsonString(line, "title") ?: "Unknown Title"
                    val entryUrl = extractJsonString(line, "url")
                        ?: extractJsonString(line, "webpage_url")
                        ?: (if (id.isNotBlank()) "https://youtube.com/watch?v=$id" else "")
                    val thumbnail = extractJsonString(line, "thumbnail")
                    if (entryUrl.isNotBlank()) {
                        collectedItems.add(PlaylistItem(id, title, entryUrl, thumbnail))
                        // Update UI with each new item
                        _state.value = DownloadState.PlaylistReady(
                            items = collectedItems.toList(),
                            isStillLoading = true
                        )
                        _statusMessage.value = "Loaded ${collectedItems.size} videos..."
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("DownloaderVM", "Progressive mix fetch failed", e)
        }

        if (collectedItems.isEmpty()) {
            _state.value = DownloadState.Error("No videos found in mix")
        } else {
            _state.value = DownloadState.PlaylistReady(collectedItems.toList(), isStillLoading = false)
            _statusMessage.value = "${collectedItems.size} videos loaded"
        }
    }

    private fun parsePlaylistOutput(output: String): List<PlaylistItem> {
        val items = mutableListOf<PlaylistItem>()
        output.lines().forEach { line ->
            if (line.isNotBlank() && line.startsWith("{")) {
                val id = extractJsonString(line, "id") ?: ""
                val title = extractJsonString(line, "title") ?: "Unknown Title"
                val entryUrl = extractJsonString(line, "url")
                    ?: extractJsonString(line, "webpage_url")
                    ?: (if (id.isNotBlank()) "https://youtube.com/watch?v=$id" else "")
                val thumbnail = extractJsonString(line, "thumbnail")
                if (entryUrl.isNotBlank()) {
                    items.add(PlaylistItem(id, title, entryUrl, thumbnail))
                }
            }
        }
        return items
    }

    // Simple JSON string extractor (no library needed)
    private fun extractJsonString(json: String, key: String): String? {
        val pattern = Regex("\"$key\":\\s*\"([^\"]*?)\"")
        return pattern.find(json)?.groupValues?.get(1)
    }

    private fun extractJsonNumber(json: String, key: String): Double? {
        val pattern = Regex("\"$key\":\\s*([\\d.]+)")
        return pattern.find(json)?.groupValues?.get(1)?.toDoubleOrNull()
    }
}
