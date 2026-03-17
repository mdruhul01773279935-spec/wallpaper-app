package com.wallpaperapp.presentation.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wallpaperapp.domain.model.LiveWallpaper
import com.wallpaperapp.domain.model.Wallpaper
import com.wallpaperapp.domain.repository.WallpaperRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val repository: WallpaperRepository
) : ViewModel() {

    private val _favoriteWallpapers = MutableStateFlow<List<Wallpaper>>(emptyList())
    val favoriteWallpapers: StateFlow<List<Wallpaper>> = _favoriteWallpapers.asStateFlow()

    private val _favoriteLiveWallpapers = MutableStateFlow<List<LiveWallpaper>>(emptyList())
    val favoriteLiveWallpapers: StateFlow<List<LiveWallpaper>> = _favoriteLiveWallpapers.asStateFlow()

    private val _selectedTabIndex = MutableStateFlow(0)
    val selectedTabIndex: StateFlow<Int> = _selectedTabIndex.asStateFlow()

    init {
        loadFavorites()
    }

    fun onTabSelected(index: Int) {
        _selectedTabIndex.value = index
    }

    private fun loadFavorites() {
        viewModelScope.launch {
            // Load favorite wallpapers
            repository.getFavoriteWallpapers().collect { wallpapers ->
                _favoriteWallpapers.value = wallpapers
            }
        }

        viewModelScope.launch {
            // Load favorite live wallpapers
            repository.getFavoriteLiveWallpapers().collect { liveWallpapers ->
                _favoriteLiveWallpapers.value = liveWallpapers
            }
        }
    }
}