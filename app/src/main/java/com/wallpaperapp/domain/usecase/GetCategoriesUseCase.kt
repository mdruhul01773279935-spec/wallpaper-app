package com.wallpaperapp.domain.usecase

import com.wallpaperapp.domain.model.Category
import com.wallpaperapp.domain.repository.WallpaperRepository
import javax.inject.Inject

class GetCategoriesUseCase @Inject constructor(
    private val repository: WallpaperRepository
) {
    suspend operator fun invoke(): Result<List<Category>> {
        return repository.getCategories()
    }
}