package com.wallpaperapp.domain.usecase

import com.wallpaperapp.domain.model.LiveWallpaper
import com.wallpaperapp.domain.repository.WallpaperRepository
import javax.inject.Inject

class GetLiveWallpapersUseCase @Inject constructor(
    private val repository: WallpaperRepository
) {
    suspend operator fun invoke(
        categoryId: String? = null,
        page: Int = 0,
        limit: Int = 20
    ): Result<List<LiveWallpaper>> {
        return repository.getLiveWallpapers(categoryId, page, limit)
    }
}