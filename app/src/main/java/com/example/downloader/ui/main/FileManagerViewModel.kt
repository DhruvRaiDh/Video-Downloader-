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
            val fileList = mutableListOf<DownloadedFile>()
            val projection = arrayOf(
                android.provider.MediaStore.Files.FileColumns.DATA,
                android.provider.MediaStore.Files.FileColumns.SIZE,
                android.provider.MediaStore.Files.FileColumns.DISPLAY_NAME,
                android.provider.MediaStore.Files.FileColumns.DATE_MODIFIED
            )
            
            val selection = "${android.provider.MediaStore.Files.FileColumns.DATA} LIKE ?"
            val selectionArgs = arrayOf("%Download/DownloaderApp/%")
            
            val cursor = getApplication<Application>().contentResolver.query(
                android.provider.MediaStore.Files.getContentUri("external"),
                projection,
                selection,
                selectionArgs,
                "${android.provider.MediaStore.Files.FileColumns.DATE_MODIFIED} DESC"
            )
            
            cursor?.use {
                val dataIndex = it.getColumnIndexOrThrow(android.provider.MediaStore.Files.FileColumns.DATA)
                val sizeIndex = it.getColumnIndexOrThrow(android.provider.MediaStore.Files.FileColumns.SIZE)
                val nameIndex = it.getColumnIndexOrThrow(android.provider.MediaStore.Files.FileColumns.DISPLAY_NAME)
                
                while (it.moveToNext()) {
                    val path = it.getString(dataIndex)
                    val size = it.getLong(sizeIndex)
                    val name = it.getString(nameIndex)
                    
                    if (size > 0 && File(path).exists()) {
                        val sizeMb = (size / (1024.0 * 1024.0)).roundToInt()
                        fileList.add(
                            DownloadedFile(
                                name = name ?: File(path).name,
                                sizeStr = "$sizeMb MB",
                                path = path
                            )
                        )
                    }
                }
            }
            
            // Fallback to standard File API
            val downloadDir = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                "DownloaderApp"
            )
            if (downloadDir.exists() && downloadDir.isDirectory) {
                downloadDir.listFiles()?.filter { it.isFile }?.forEach { file ->
                    if (fileList.none { it.path == file.absolutePath }) {
                        val sizeMb = (file.length() / (1024.0 * 1024.0)).roundToInt()
                        fileList.add(
                            DownloadedFile(
                                name = file.name,
                                sizeStr = "$sizeMb MB",
                                path = file.absolutePath
                            )
                        )
                    }
                }
            }
            
            _downloads.value = fileList.sortedByDescending { File(it.path).lastModified() }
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
