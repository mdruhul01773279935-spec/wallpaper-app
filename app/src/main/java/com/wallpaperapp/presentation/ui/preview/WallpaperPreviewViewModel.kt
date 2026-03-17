package com.wallpaperapp.presentation.ui.preview

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wallpaperapp.domain.model.Wallpaper
import com.wallpaperapp.domain.model.WallpaperQuality
import com.wallpaperapp.domain.model.WallpaperType
import com.wallpaperapp.domain.repository.WallpaperRepository
import com.wallpaperapp.domain.usecase.SetWallpaperUseCase
import com.wallpaperapp.domain.usecase.ToggleFavoriteUseCase
import com.wallpaperapp.presentation.ui.common.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class WallpaperPreviewViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: WallpaperRepository,
    private val setWallpaperUseCase: SetWallpaperUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase
) : ViewModel() {

    private val _wallpaperState = MutableStateFlow<UiState<Wallpaper>>(UiState.Loading)
    val wallpaperState: StateFlow<UiState<Wallpaper>> = _wallpaperState.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun loadWallpaper(wallpaperId: String) {
        viewModelScope.launch {
            _wallpaperState.value = UiState.Loading
            repository.getWallpaperById(wallpaperId).fold(
                onSuccess = { wallpaper ->
                    _wallpaperState.value = UiState.Success(wallpaper)
                },
                onFailure = { exception ->
                    _wallpaperState.value = UiState.Error(
                        exception.message ?: "Failed to load wallpaper"
                    )
                }
            )
        }
    }

    fun toggleFavorite() {
        viewModelScope.launch {
            val currentWallpaper = (_wallpaperState.value as? UiState.Success)?.data ?: return@launch
            
            toggleFavoriteUseCase.toggleWallpaperFavorite(currentWallpaper.id).fold(
                onSuccess = {
                    _wallpaperState.value = UiState.Success(
                        currentWallpaper.copy(isFavorite = !currentWallpaper.isFavorite)
                    )
                },
                onFailure = { exception ->
                    _errorMessage.value = exception.message ?: "Failed to toggle favorite"
                }
            )
        }
    }

    fun downloadWallpaper() {
        viewModelScope.launch {
            val currentWallpaper = (_wallpaperState.value as? UiState.Success)?.data ?: return@launch
            
            _isLoading.value = true
            repository.downloadWallpaper(currentWallpaper, WallpaperQuality.HIGH).fold(
                onSuccess = { filePath ->
                    _errorMessage.value = "Wallpaper downloaded to: $filePath"
                },
                onFailure = { exception ->
                    _errorMessage.value = exception.message ?: "Failed to download wallpaper"
                }
            )
            _isLoading.value = false
        }
    }

    fun setWallpaper(type: WallpaperType) {
        viewModelScope.launch {
            val currentWallpaper = (_wallpaperState.value as? UiState.Success)?.data ?: return@launch
            
            _isLoading.value = true
            setWallpaperUseCase(currentWallpaper, type).fold(
                onSuccess = {
                    _errorMessage.value = "Wallpaper set successfully!"
                },
                onFailure = { exception ->
                    _errorMessage.value = exception.message ?: "Failed to set wallpaper"
                }
            )
            _isLoading.value = false
        }
    }

    fun shareWallpaper() {
        viewModelScope.launch {
            val currentWallpaper = (_wallpaperState.value as? UiState.Success)?.data ?: return@launch
            
            // First download the wallpaper
            _isLoading.value = true
            repository.downloadWallpaper(currentWallpaper, WallpaperQuality.MEDIUM).fold(
                onSuccess = { filePath ->
                    shareFile(filePath, currentWallpaper.title)
                },
                onFailure = { exception ->
                    _errorMessage.value = exception.message ?: "Failed to share wallpaper"
                }
            )
            _isLoading.value = false
        }
    }

    private fun shareFile(filePath: String, title: String) {
        try {
            val file = File(filePath)
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/jpeg"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, title)
                putExtra(Intent.EXTRA_TEXT, "Check out this amazing wallpaper!")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            val chooser = Intent.createChooser(shareIntent, "Share wallpaper").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            
            context.startActivity(chooser)
        } catch (e: Exception) {
            _errorMessage.value = "Failed to share wallpaper"
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}