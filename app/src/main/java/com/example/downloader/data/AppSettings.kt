package com.example.downloader.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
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
    }

    val isAppLockEnabledFlow: Flow<Boolean> = context.dataStore.data.map { it[APP_LOCK_ENABLED] ?: false }
    val appLockPasswordFlow: Flow<String?> = context.dataStore.data.map { it[APP_LOCK_PASSWORD] }
    val themeColorFlow: Flow<String> = context.dataStore.data.map { it[THEME_COLOR] ?: "Cyan" }
    val isBiometricEnabledFlow: Flow<Boolean> = context.dataStore.data.map { it[BIOMETRIC_ENABLED] ?: false }
    val isWifiOnlyFlow: Flow<Boolean> = context.dataStore.data.map { it[WIFI_ONLY] ?: false }
    val downloadHistoryFlow: Flow<String> = context.dataStore.data.map { it[DOWNLOAD_HISTORY] ?: "[]" }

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
    suspend fun setDownloadHistory(jsonArray: String) {
        context.dataStore.edit { it[DOWNLOAD_HISTORY] = jsonArray }
    }
}
