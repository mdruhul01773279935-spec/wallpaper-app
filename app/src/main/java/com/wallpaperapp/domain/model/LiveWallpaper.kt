package com.wallpaperapp.domain.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class LiveWallpaper(
    val id: String,
    val title: String,
    val categoryId: String,
    val thumbnailUrl: String,
    val videoUrl: String,
    val previewUrl: String, // Lower quality for preview
    val width: Int,
    val height: Int,
    val duration: Long, // in milliseconds
    val fileSize: Long = 0,
    val tags: List<String> = emptyList(),
    val isFavorite: Boolean = false,
    val downloadCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
) : Parcelable {
    val aspectRatio: Float get() = width.toFloat() / height.toFloat()
    
    fun getUrlForQuality(quality: VideoQuality): String {
        return when (quality) {
            VideoQuality.PREVIEW -> previewUrl
            VideoQuality.HIGH -> videoUrl
        }
    }
}

enum class VideoQuality {
    PREVIEW, HIGH
}