package com.wallpaperapp.data.mapper

import com.wallpaperapp.data.local.entity.WallpaperEntity
import com.wallpaperapp.data.local.entity.LiveWallpaperEntity
import com.wallpaperapp.data.local.entity.CategoryEntity
import com.wallpaperapp.domain.model.Wallpaper
import com.wallpaperapp.domain.model.LiveWallpaper
import com.wallpaperapp.domain.model.Category

fun WallpaperEntity.toDomainModel(): Wallpaper {
    return Wallpaper(
        id = id,
        title = title,
        categoryId = categoryId,
        thumbnailUrl = thumbnailUrl,
        originalUrl = originalUrl,
        highResUrl = highResUrl,
        mediumResUrl = mediumResUrl,
        lowResUrl = lowResUrl,
        width = width,
        height = height,
        fileSize = fileSize,
        tags = tags,
        isFavorite = isFavorite,
        downloadCount = downloadCount,
        createdAt = createdAt
    )
}

fun Wallpaper.toEntity(): WallpaperEntity {
    return WallpaperEntity(
        id = id,
        title = title,
        categoryId = categoryId,
        thumbnailUrl = thumbnailUrl,
        originalUrl = originalUrl,
        highResUrl = highResUrl,
        mediumResUrl = mediumResUrl,
        lowResUrl = lowResUrl,
        width = width,
        height = height,
        fileSize = fileSize,
        tags = tags,
        isFavorite = isFavorite,
        downloadCount = downloadCount,
        createdAt = createdAt
    )
}

fun LiveWallpaperEntity.toDomainModel(): LiveWallpaper {
    return LiveWallpaper(
        id = id,
        title = title,
        categoryId = categoryId,
        thumbnailUrl = thumbnailUrl,
        videoUrl = videoUrl,
        previewUrl = previewUrl,
        width = width,
        height = height,
        duration = duration,
        fileSize = fileSize,
        tags = tags,
        isFavorite = isFavorite,
        downloadCount = downloadCount,
        createdAt = createdAt
    )
}

fun LiveWallpaper.toEntity(): LiveWallpaperEntity {
    return LiveWallpaperEntity(
        id = id,
        title = title,
        categoryId = categoryId,
        thumbnailUrl = thumbnailUrl,
        videoUrl = videoUrl,
        previewUrl = previewUrl,
        width = width,
        height = height,
        duration = duration,
        fileSize = fileSize,
        tags = tags,
        isFavorite = isFavorite,
        downloadCount = downloadCount,
        createdAt = createdAt
    )
}

fun CategoryEntity.toDomainModel(): Category {
    return Category(
        id = id,
        name = name,
        thumbnailUrl = thumbnailUrl,
        wallpaperCount = wallpaperCount
    )
}

fun Category.toEntity(): CategoryEntity {
    return CategoryEntity(
        id = id,
        name = name,
        thumbnailUrl = thumbnailUrl,
        wallpaperCount = wallpaperCount
    )
}