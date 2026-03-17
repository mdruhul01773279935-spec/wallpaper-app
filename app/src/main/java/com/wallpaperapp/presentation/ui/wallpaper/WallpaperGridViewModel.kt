package com.wallpaperapp.presentation.ui.wallpaper

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wallpaperapp.domain.model.Wallpaper
import com.wallpaperapp.domain.usecase.GetCategoriesUseCase
import com.wallpaperapp.domain.usecase.GetWallpapersUseCase
import com.wallpaperapp.presentation.ui.common.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WallpaperGridViewModel @Inject constructor(
    private val getWallpapersUseCase: GetWallpapersUseCase,
    private val getCategoriesUseCase: GetCategoriesUseCase
) : ViewModel() {

    private val _wallpapersState = MutableStateFlow<UiState<List<Wallpaper>>>(UiState.Loading)
    val wallpapersState: StateFlow<UiState<List<Wallpaper>>> = _wallpapersState.asStateFlow()

    private val _categoryName = MutableStateFlow("")
    val categoryName: StateFlow<String> = _categoryName.asStateFlow()

    fun loadWallpapers(categoryId: String) {
        viewModelScope.launch {
            _wallpapersState.value = UiState.Loading
            
            // Load category name
            if (categoryId.isNotEmpty()) {
                getCategoriesUseCase().fold(
                    onSuccess = { categories ->
                        val category = categories.find { it.id == categoryId }
                        _categoryName.value = category?.name ?: "Unknown Category"
                    },
                    onFailure = {
                        _categoryName.value = "Unknown Category"
                    }
                )
            }
            
            // Load wallpapers
            getWallpapersUseCase(categoryId.takeIf { it.isNotEmpty() }).fold(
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
}