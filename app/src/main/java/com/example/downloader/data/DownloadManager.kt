package com.example.downloader.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

enum class DownloadJobState {
    QUEUED, DOWNLOADING, SUCCESS, ERROR
}

data class DownloadJob(
    val id: String = UUID.randomUUID().toString(),
    val url: String,
    val title: String,
    val formatId: String,
    val isAudio: Boolean,
    val isPlaylist: Boolean,
    val progress: Float = 0f,
    val statusMessage: String = "Queued",
    val state: DownloadJobState = DownloadJobState.QUEUED,
    val error: String? = null
)

object DownloadManager {
    private val _jobs = MutableStateFlow<List<DownloadJob>>(emptyList())
    val jobs: StateFlow<List<DownloadJob>> = _jobs

    fun addJob(url: String, title: String, formatId: String, isAudio: Boolean, isPlaylist: Boolean): String {
        val job = DownloadJob(
            url = url,
            title = title,
            formatId = formatId,
            isAudio = isAudio,
            isPlaylist = isPlaylist
        )
        _jobs.update { it + job }
        return job.id
    }

    fun updateProgress(id: String, progress: Float, message: String) {
        _jobs.update { list ->
            list.map {
                if (it.id == id) {
                    it.copy(
                        progress = progress, 
                        statusMessage = message, 
                        state = DownloadJobState.DOWNLOADING
                    )
                } else it
            }
        }
    }

    fun markSuccess(id: String) {
        _jobs.update { list ->
            list.map {
                if (it.id == id) {
                    it.copy(progress = 1f, statusMessage = "Completed", state = DownloadJobState.SUCCESS)
                } else it
            }
        }
    }

    fun markError(id: String, errorMsg: String) {
        _jobs.update { list ->
            list.map {
                if (it.id == id) {
                    it.copy(statusMessage = "Failed", state = DownloadJobState.ERROR, error = errorMsg)
                } else it
            }
        }
    }
    
    fun removeJob(id: String) {
        _jobs.update { list ->
            list.filter { it.id != id }
        }
    }
    
    fun clearCompleted() {
        _jobs.update { list ->
            list.filter { it.state != DownloadJobState.SUCCESS && it.state != DownloadJobState.ERROR }
        }
    }
}
