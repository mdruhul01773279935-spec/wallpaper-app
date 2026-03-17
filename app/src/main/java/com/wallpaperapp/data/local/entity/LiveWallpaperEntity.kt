package com.wallpaperapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.wallpaperapp.data.local.converter.StringListConverter

@Entity(tableName = "live_wallpapers")
@TypeConverters(StringListConverter::class)
data class LiveWallpaperEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val categoryId: String,
    val thumbnailUrl: String,
    val videoUrl: String,
    val previewUrl: String,
    val width: Int,
    val height: Int,
    val duration: Long,
    val fileSize: Long,
    val tags: List<String>,
    val isFavorite: Boolean,
    val downloadCount: Int,
    val createdAt: Long,
    val cachedAt: Long = System.currentTimeMillis()
)