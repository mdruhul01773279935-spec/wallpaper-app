package com.wallpaperapp.domain.usecase

import com.wallpaperapp.domain.model.Wallpaper
import com.wallpaperapp.domain.repository.WallpaperRepository
import javax.inject.Inject

class GetWallpapersUseCase @Inject constructor(
    private val repository: WallpaperRepository
) {
    suspend operator fun invoke(
        categoryId: String? = null,
        page: Int = 0,
        limit: Int = 20
    ): Result<List<Wallpaper>> {
        return repository.getWallpapers(categoryId, page, limit)
    }
}