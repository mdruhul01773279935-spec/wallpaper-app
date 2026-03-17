package com.wallpaperapp.domain.usecase

import com.wallpaperapp.domain.model.Wallpaper
import com.wallpaperapp.domain.model.WallpaperQuality
import com.wallpaperapp.domain.model.WallpaperType
import com.wallpaperapp.domain.repository.WallpaperRepository
import javax.inject.Inject

class SetWallpaperUseCase @Inject constructor(
    private val repository: WallpaperRepository
) {
    suspend operator fun invoke(
        wallpaper: Wallpaper,
        type: WallpaperType,
        quality: WallpaperQuality = WallpaperQuality.HIGH
    ): Result<Unit> {
        return repository.setWallpaper(wallpaper, type, quality)
    }
}