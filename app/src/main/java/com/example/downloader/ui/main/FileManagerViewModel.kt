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

import android.content.ContentUris
import android.net.Uri
import android.provider.MediaStore
import kotlinx.coroutines.flow.asStateFlow

data class FileItem(
    val name: String,
    val sizeStr: String,
    val path: String,
    val isDirectory: Boolean
)

data class MediaItemInfo(
    val id: Long,
    val title: String,
    val artist: String?,
    val duration: Long,
    val path: String,
    val uri: Uri,
    val isAudio: Boolean
)

class FileManagerViewModel(application: Application) : AndroidViewModel(application) {
    val rootDir = Environment.getExternalStorageDirectory()
    
    private val _currentPath = MutableStateFlow(rootDir.absolutePath)
    val currentPath: StateFlow<String> = _currentPath.asStateFlow()

    private val _mediaItems = MutableStateFlow<List<MediaItemInfo>>(emptyList())
    val mediaItems: StateFlow<List<MediaItemInfo>> = _mediaItems.asStateFlow()

    private val _files = MutableStateFlow<List<FileItem>>(emptyList())
    val files: StateFlow<List<FileItem>> = _files

    init {
        loadFiles()
        loadAllMedia()
    }

    fun loadFiles() {
        viewModelScope.launch(Dispatchers.IO) {
            val dir = File(_currentPath.value)
            if (!dir.exists() || !dir.isDirectory) return@launch

            val fileList = mutableListOf<FileItem>()
            dir.listFiles()?.forEach { file ->
                val sizeMb = if (file.isDirectory) "" else "${(file.length() / (1024.0 * 1024.0)).roundToInt()} MB"
                fileList.add(
                    FileItem(
                        name = file.name,
                        sizeStr = sizeMb,
                        path = file.absolutePath,
                        isDirectory = file.isDirectory
                    )
                )
            }
            
            // Sort: folders first, then alphabetically
            _files.value = fileList.sortedWith(compareBy({ !it.isDirectory }, { it.name.lowercase() }))
        }
    }

    fun navigateTo(path: String) {
        val file = File(path)
        if (file.exists() && file.isDirectory) {
            _currentPath.value = path
            loadFiles()
        }
    }

    fun navigateUp(): Boolean {
        val currentFile = File(_currentPath.value)
        if (currentFile.absolutePath != rootDir.absolutePath && currentFile.parentFile != null) {
            _currentPath.value = currentFile.parentFile!!.absolutePath
            loadFiles()
            return true
        }
        return false
    }

    fun deleteFile(path: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val file = File(path)
            if (file.exists()) {
                if (file.isDirectory) {
                    file.deleteRecursively()
                } else {
                    file.delete()
                }
                loadFiles()
                loadAllMedia()
            }
        }
    }

    fun loadAllMedia() {
        viewModelScope.launch(Dispatchers.IO) {
            val mediaList = mutableListOf<MediaItemInfo>()
            val context = getApplication<Application>().applicationContext
            val contentResolver = context.contentResolver

            // Fetch Videos
            val videoUri = MediaStore.Video.Media.EXTERNAL_CONTENT_URI
            val videoProjection = arrayOf(
                MediaStore.Video.Media._ID,
                MediaStore.Video.Media.DISPLAY_NAME,
                MediaStore.Video.Media.DURATION,
                MediaStore.Video.Media.DATA
            )
            contentResolver.query(videoUri, videoProjection, null, null, MediaStore.Video.Media.DATE_ADDED + " DESC")?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
                val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
                val durCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)
                val dataCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATA)
                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idCol)
                    val title = cursor.getString(nameCol) ?: "Unknown"
                    val duration = cursor.getLong(durCol)
                    val data = cursor.getString(dataCol)
                    val uri = ContentUris.withAppendedId(videoUri, id)
                    mediaList.add(MediaItemInfo(id, title, null, duration, data, uri, false))
                }
            }

            // Fetch Audio
            val audioUri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
            val audioProjection = arrayOf(
                MediaStore.Audio.Media._ID,
                MediaStore.Audio.Media.TITLE,
                MediaStore.Audio.Media.ARTIST,
                MediaStore.Audio.Media.DURATION,
                MediaStore.Audio.Media.DATA
            )
            val audioSelection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
            contentResolver.query(audioUri, audioProjection, audioSelection, null, MediaStore.Audio.Media.DATE_ADDED + " DESC")?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
                val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
                val durCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
                val dataCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idCol)
                    val title = cursor.getString(titleCol) ?: "Unknown"
                    val artist = cursor.getString(artistCol) ?: "Unknown"
                    val duration = cursor.getLong(durCol)
                    val data = cursor.getString(dataCol)
                    val uri = ContentUris.withAppendedId(audioUri, id)
                    mediaList.add(MediaItemInfo(id, title, artist, duration, data, uri, true))
                }
            }

            _mediaItems.value = mediaList.sortedByDescending { File(it.path).lastModified() }
        }
    }
}
