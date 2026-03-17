package com.wallpaperapp.domain.usecase

import com.wallpaperapp.domain.repository.WallpaperRepository
import javax.inject.Inject

class ToggleFavoriteUseCase @Inject constructor(
    private val repository: WallpaperRepository
) {
    suspend fun toggleWallpaperFavorite(id: String): Result<Unit> {
        return repository.toggleWallpaperFavorite(id)
    }
    
    suspend fun toggleLiveWallpaperFavorite(id: String): Result<Unit> {
        return repository.toggleLiveWallpaperFavorite(id)
    }
}