package com.example.downloader.ui.main

import android.app.Application
import android.os.Environment
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.roundToInt

data class DownloadedFile(
    val name: String,
    val sizeStr: String,
    val path: String
)

class FileManagerViewModel(application: Application) : AndroidViewModel(application) {
    private val _downloads = MutableStateFlow<List<DownloadedFile>>(emptyList())
    val downloads: StateFlow<List<DownloadedFile>> = _downloads

    init {
        loadFiles()
    }

    fun loadFiles() {
        viewModelScope.launch(Dispatchers.IO) {
            val downloadDir = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                "DownloaderApp"
            )
            
            if (downloadDir.exists() && downloadDir.isDirectory) {
                val files = downloadDir.listFiles()?.filter { it.isFile }?.map { file ->
                    val sizeMb = (file.length() / (1024.0 * 1024.0)).roundToInt()
                    DownloadedFile(
                        name = file.name,
                        sizeStr = "$sizeMb MB",
                        path = file.absolutePath
                    )
                } ?: emptyList()
                
                _downloads.value = files.sortedByDescending { File(it.path).lastModified() }
            } else {
                _downloads.value = emptyList()
            }
        }
    }

    fun deleteDownload(path: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val file = File(path)
            if (file.exists()) {
                file.delete()
                loadFiles() // Refresh list
            }
        }
    }

    fun renameFile(oldPath: String, newName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val oldFile = File(oldPath)
            if (oldFile.exists()) {
                val newFile = File(oldFile.parent, newName)
                if (oldFile.renameTo(newFile)) {
                    loadFiles()
                }
            }
        }
    }
}
