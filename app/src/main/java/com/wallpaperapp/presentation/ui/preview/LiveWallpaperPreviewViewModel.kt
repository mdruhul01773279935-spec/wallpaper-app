package com.wallpaperapp.presentation.ui.preview

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wallpaperapp.domain.model.LiveWallpaper
import com.wallpaperapp.domain.repository.WallpaperRepository
import com.wallpaperapp.domain.usecase.ToggleFavoriteUseCase
import com.wallpaperapp.presentation.ui.common.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LiveWallpaperPreviewViewModel @Inject constructor(
    private val repository: WallpaperRepository,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase
) : ViewModel() {

    private val _wallpaperState = MutableStateFlow<UiState<LiveWallpaper>>(UiState.Loading)
    val wallpaperState: StateFlow<UiState<LiveWallpaper>> = _wallpaperState.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun loadWallpaper(wallpaperId: String) {
        viewModelScope.launch {
            _wallpaperState.value = UiState.Loading
            repository.getLiveWallpaperById(wallpaperId).fold(
                onSuccess = { wallpaper ->
                    _wallpaperState.value = UiState.Success(wallpaper)
                },
                onFailure = { exception ->
                    _wallpaperState.value = UiState.Error(
                        exception.message ?: "Failed to load live wallpaper"
                    )
                }
            )
        }
    }

    fun toggleFavorite() {
        viewModelScope.launch {
            val currentWallpaper = (_wallpaperState.value as? UiState.Success)?.data ?: return@launch
            
            toggleFavoriteUseCase.toggleLiveWallpaperFavorite(currentWallpaper.id).fold(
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

    fun setLiveWallpaper() {
        viewModelScope.launch {
            val currentWallpaper = (_wallpaperState.value as? UiState.Success)?.data ?: return@launch
            
            _isLoading.value = true
            repository.setLiveWallpaper(currentWallpaper).fold(
                onSuccess = {
                    _errorMessage.value = "Live wallpaper set successfully!"
                },
                onFailure = { exception ->
                    _errorMessage.value = exception.message ?: "Failed to set live wallpaper"
                }
            )
            _isLoading.value = false
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}