package com.example.downloader.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.first

data class HistoryItem(
    val id: String,
    val title: String,
    val timestamp: Long,
    val sizeBytes: Long = 0L,
    val isAudio: Boolean
)

object DownloadHistoryHelper {
    private val gson = Gson()

    suspend fun addHistoryItem(context: Context, item: HistoryItem) {
        val appSettings = AppSettings(context)
        val currentJson = appSettings.downloadHistoryFlow.first()
        
        val type = object : TypeToken<MutableList<HistoryItem>>() {}.type
        val historyList: MutableList<HistoryItem> = try {
            gson.fromJson(currentJson, type) ?: mutableListOf()
        } catch (e: Exception) {
            mutableListOf()
        }
        
        historyList.add(0, item) // Add to top
        
        // Keep only last 100 items
        if (historyList.size > 100) {
            historyList.removeAt(historyList.lastIndex)
        }
        
        appSettings.setDownloadHistory(gson.toJson(historyList))
    }

    suspend fun getHistory(context: Context): List<HistoryItem> {
        val appSettings = AppSettings(context)
        val currentJson = appSettings.downloadHistoryFlow.first()
        
        val type = object : TypeToken<List<HistoryItem>>() {}.type
        return try {
            gson.fromJson(currentJson, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    suspend fun clearHistory(context: Context) {
        val appSettings = AppSettings(context)
        appSettings.setDownloadHistory("[]")
    }
}
