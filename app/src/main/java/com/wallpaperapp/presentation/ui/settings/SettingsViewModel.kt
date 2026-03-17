package com.wallpaperapp.presentation.ui.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wallpaperapp.domain.model.AutoChangeInterval
import com.wallpaperapp.domain.model.WallpaperQuality
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val darkMode: Boolean = false,
    val downloadQuality: WallpaperQuality = WallpaperQuality.HIGH,
    val autoChangeInterval: AutoChangeInterval = AutoChangeInterval.NEVER,
    val downloadOverWifiOnly: Boolean = true,
    val showNotifications: Boolean = true,
    val cacheSize: String = "0 MB"
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val prefs = context.getSharedPreferences("wallpaper_settings", Context.MODE_PRIVATE)

    private val _uiState = MutableStateFlow(loadSettings())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            calculateCacheSize()
        }
    }

    private fun loadSettings(): SettingsUiState {
        return SettingsUiState(
            darkMode = prefs.getBoolean("dark_mode", false),
            downloadQuality = WallpaperQuality.entries.getOrElse(
                prefs.getInt("download_quality", WallpaperQuality.HIGH.ordinal)
            ) { WallpaperQuality.HIGH },
            autoChangeInterval = AutoChangeInterval.entries.getOrElse(
                prefs.getInt("auto_change_interval", AutoChangeInterval.NEVER.ordinal)
            ) { AutoChangeInterval.NEVER },
            downloadOverWifiOnly = prefs.getBoolean("wifi_only", true),
            showNotifications = prefs.getBoolean("notifications", true)
        )
    }

    fun setDarkMode(enabled: Boolean) {
        prefs.edit().putBoolean("dark_mode", enabled).apply()
        _uiState.update { it.copy(darkMode = enabled) }
    }

    fun setDownloadQuality(quality: WallpaperQuality) {
        prefs.edit().putInt("download_quality", quality.ordinal).apply()
        _uiState.update { it.copy(downloadQuality = quality) }
    }

    fun setAutoChangeInterval(interval: AutoChangeInterval) {
        prefs.edit().putInt("auto_change_interval", interval.ordinal).apply()
        _uiState.update { it.copy(autoChangeInterval = interval) }
    }

    fun setDownloadOverWifiOnly(enabled: Boolean) {
        prefs.edit().putBoolean("wifi_only", enabled).apply()
        _uiState.update { it.copy(downloadOverWifiOnly = enabled) }
    }

    fun setShowNotifications(enabled: Boolean) {
        prefs.edit().putBoolean("notifications", enabled).apply()
        _uiState.update { it.copy(showNotifications = enabled) }
    }

    fun clearCache() {
        viewModelScope.launch {
            try {
                context.cacheDir.deleteRecursively()
                context.cacheDir.mkdirs()
                calculateCacheSize()
            } catch (_: Exception) {}
        }
    }

    private fun calculateCacheSize() {
        val size = context.cacheDir.walkTopDown().sumOf { it.length() }
        val formatted = when {
            size < 1024 -> "$size B"
            size < 1024 * 1024 -> "${size / 1024} KB"
            size < 1024 * 1024 * 1024 -> "${size / (1024 * 1024)} MB"
            else -> "${"%.1f".format(size / (1024.0 * 1024 * 1024))} GB"
        }
        _uiState.update { it.copy(cacheSize = formatted) }
    }
}
