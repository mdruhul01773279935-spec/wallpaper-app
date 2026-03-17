package com.wallpaperapp.presentation.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wallpaperapp.domain.model.Category
import com.wallpaperapp.domain.model.LiveWallpaper
import com.wallpaperapp.domain.model.Wallpaper
import com.wallpaperapp.domain.usecase.GetCategoriesUseCase
import com.wallpaperapp.domain.usecase.GetLiveWallpapersUseCase
import com.wallpaperapp.domain.usecase.GetWallpapersUseCase
import com.wallpaperapp.presentation.ui.common.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getCategoriesUseCase: GetCategoriesUseCase,
    private val getWallpapersUseCase: GetWallpapersUseCase,
    private val getLiveWallpapersUseCase: GetLiveWallpapersUseCase
) : ViewModel() {

    private val _categoriesState = MutableStateFlow<UiState<List<Category>>>(UiState.Loading)
    val categoriesState: StateFlow<UiState<List<Category>>> = _categoriesState.asStateFlow()

    private val _wallpapersState = MutableStateFlow<UiState<List<Wallpaper>>>(UiState.Loading)
    val wallpapersState: StateFlow<UiState<List<Wallpaper>>> = _wallpapersState.asStateFlow()

    private val _liveWallpapersState = MutableStateFlow<UiState<List<LiveWallpaper>>>(UiState.Loading)
    val liveWallpapersState: StateFlow<UiState<List<LiveWallpaper>>> = _liveWallpapersState.asStateFlow()

    private val _selectedTabIndex = MutableStateFlow(0)
    val selectedTabIndex: StateFlow<Int> = _selectedTabIndex.asStateFlow()

    init {
        loadData()
    }

    fun onTabSelected(index: Int) {
        _selectedTabIndex.value = index
    }

    fun loadData() {
        loadCategories()
        loadWallpapers()
        loadLiveWallpapers()
    }

    fun refresh() {
        loadData()
    }

    private fun loadCategories() {
        viewModelScope.launch {
            _categoriesState.value = UiState.Loading
            getCategoriesUseCase().fold(
                onSuccess = { categories ->
                    _categoriesState.value = if (categories.isEmpty()) {
                        UiState.Empty
                    } else {
                        UiState.Success(categories)
                    }
                },
                onFailure = { exception ->
                    _categoriesState.value = UiState.Error(
                        exception.message ?: "Failed to load categories"
                    )
                }
            )
        }
    }

    private fun loadWallpapers() {
        viewModelScope.launch {
            _wallpapersState.value = UiState.Loading
            getWallpapersUseCase().fold(
                onSuccess = { wallpapers ->
                    _wallpapersState.value = if (wallpapers.isEmpty()) {
                        UiState.Empty
                    } else {
                        UiState.Success(wallpapers)
                    }
                },
                onFailure = { exception ->
                    _wallpapersState.value = UiState.Error(
                        exception.message ?: "Failed to load wallpapers"
                    )
                }
            )
        }
    }

    private fun loadLiveWallpapers() {
        viewModelScope.launch {
            _liveWallpapersState.value = UiState.Loading
            getLiveWallpapersUseCase().fold(
                onSuccess = { liveWallpapers ->
                    _liveWallpapersState.value = if (liveWallpapers.isEmpty()) {
                        UiState.Empty
                    } else {
                        UiState.Success(liveWallpapers)
                    }
                },
                onFailure = { exception ->
                    _liveWallpapersState.value = UiState.Error(
                        exception.message ?: "Failed to load live wallpapers"
                    )
                }
            )
        }
    }
}