package com.example.downloader.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Extension property to get DataStore instance
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class AppSettings(private val context: Context) {
    companion object {
        private val APP_LOCK_ENABLED = booleanPreferencesKey("app_lock_enabled")
        private val APP_LOCK_PASSWORD = stringPreferencesKey("app_lock_password")
        private val THEME_COLOR = stringPreferencesKey("theme_color")
        private val BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
        private val WIFI_ONLY = booleanPreferencesKey("wifi_only")
        private val DOWNLOAD_HISTORY = stringPreferencesKey("download_history")
        private val PLAYLIST_LIMIT = intPreferencesKey("playlist_limit")
        private val CUSTOM_BOOKMARKS = stringSetPreferencesKey("custom_bookmarks")
        private val THEME_MODE = stringPreferencesKey("theme_mode")
        private val MASCOT_AVATAR = stringPreferencesKey("mascot_avatar")
    }

    val isAppLockEnabledFlow: Flow<Boolean> = context.dataStore.data.map { it[APP_LOCK_ENABLED] ?: false }
    val appLockPasswordFlow: Flow<String?> = context.dataStore.data.map { it[APP_LOCK_PASSWORD] }
    val themeColorFlow: Flow<String> = context.dataStore.data.map { it[THEME_COLOR] ?: "Cyan" }
    val isBiometricEnabledFlow: Flow<Boolean> = context.dataStore.data.map { it[BIOMETRIC_ENABLED] ?: false }
    val isWifiOnlyFlow: Flow<Boolean> = context.dataStore.data.map { it[WIFI_ONLY] ?: false }
    val downloadHistoryFlow: Flow<String> = context.dataStore.data.map { it[DOWNLOAD_HISTORY] ?: "[]" }
    val playlistLimitFlow: Flow<Int> = context.dataStore.data.map { it[PLAYLIST_LIMIT] ?: 25 }
    val customBookmarksFlow: Flow<Set<String>> = context.dataStore.data.map { it[CUSTOM_BOOKMARKS] ?: emptySet() }
    val themeModeFlow: Flow<String> = context.dataStore.data.map { it[THEME_MODE] ?: "Dark" } // "Dark", "Light", "System"
    val mascotAvatarFlow: Flow<String> = context.dataStore.data.map { it[MASCOT_AVATAR] ?: "sidebar_mascot" }

    suspend fun setAppLockEnabled(enabled: Boolean) {
        context.dataStore.edit { it[APP_LOCK_ENABLED] = enabled }
    }
    suspend fun setAppLockPassword(password: String) {
        context.dataStore.edit { it[APP_LOCK_PASSWORD] = password }
    }
    suspend fun setThemeColor(color: String) {
        context.dataStore.edit { it[THEME_COLOR] = color }
    }
    suspend fun setBiometricEnabled(enabled: Boolean) {
        context.dataStore.edit { it[BIOMETRIC_ENABLED] = enabled }
    }
    suspend fun setWifiOnly(enabled: Boolean) {
        context.dataStore.edit { it[WIFI_ONLY] = enabled }
    }
    suspend fun setDownloadHistory(historyJson: String) {
        context.dataStore.edit { it[DOWNLOAD_HISTORY] = historyJson }
    }
    suspend fun setPlaylistLimit(limit: Int) {
        context.dataStore.edit { it[PLAYLIST_LIMIT] = limit }
    }
    suspend fun addCustomBookmark(bookmark: String) {
        context.dataStore.edit { preferences ->
            val current = preferences[CUSTOM_BOOKMARKS] ?: emptySet()
            preferences[CUSTOM_BOOKMARKS] = current + bookmark
        }
    }
    suspend fun setThemeMode(mode: String) {
        context.dataStore.edit { it[THEME_MODE] = mode }
    }
    suspend fun setMascotAvatar(mascotId: String) {
        context.dataStore.edit { it[MASCOT_AVATAR] = mascotId }
    }
    suspend fun removeCustomBookmark(bookmark: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[CUSTOM_BOOKMARKS] ?: emptySet()
            prefs[CUSTOM_BOOKMARKS] = current - bookmark
        }
    }
}
