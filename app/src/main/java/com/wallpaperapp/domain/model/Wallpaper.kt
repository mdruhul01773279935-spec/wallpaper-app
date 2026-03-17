package com.wallpaperapp.domain.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Wallpaper(
    val id: String,
    val title: String,
    val categoryId: String,
    val thumbnailUrl: String,
    val originalUrl: String,
    val highResUrl: String,
    val mediumResUrl: String,
    val lowResUrl: String,
    val width: Int,
    val height: Int,
    val fileSize: Long = 0,
    val tags: List<String> = emptyList(),
    val isFavorite: Boolean = false,
    val downloadCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
) : Parcelable {
    val aspectRatio: Float get() = width.toFloat() / height.toFloat()
    
    fun getUrlForQuality(quality: WallpaperQuality): String {
        return when (quality) {
            WallpaperQuality.LOW -> lowResUrl
            WallpaperQuality.MEDIUM -> mediumResUrl
            WallpaperQuality.HIGH -> highResUrl
            WallpaperQuality.ORIGINAL -> originalUrl
        }
    }
}

enum class WallpaperQuality {
    LOW, MEDIUM, HIGH, ORIGINAL
}