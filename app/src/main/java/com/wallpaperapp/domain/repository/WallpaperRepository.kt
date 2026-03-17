package com.wallpaperapp.domain.repository

import com.wallpaperapp.domain.model.*
import kotlinx.coroutines.flow.Flow

interface WallpaperRepository {
    
    // Categories
    suspend fun getCategories(): Result<List<Category>>
    
    // Static Wallpapers
    suspend fun getWallpapers(categoryId: String? = null, page: Int = 0, limit: Int = 20): Result<List<Wallpaper>>
    suspend fun getWallpaperById(id: String): Result<Wallpaper>
    suspend fun searchWallpapers(query: SearchQuery, page: Int = 0, limit: Int = 20): Result<List<Wallpaper>>
    
    // Live Wallpapers
    suspend fun getLiveWallpapers(categoryId: String? = null, page: Int = 0, limit: Int = 20): Result<List<LiveWallpaper>>
    suspend fun getLiveWallpaperById(id: String): Result<LiveWallpaper>
    suspend fun searchLiveWallpapers(query: SearchQuery, page: Int = 0, limit: Int = 20): Result<List<LiveWallpaper>>
    
    // Favorites
    suspend fun getFavoriteWallpapers(): Flow<List<Wallpaper>>
    suspend fun getFavoriteLiveWallpapers(): Flow<List<LiveWallpaper>>
    suspend fun toggleWallpaperFavorite(id: String): Result<Unit>
    suspend fun toggleLiveWallpaperFavorite(id: String): Result<Unit>
    
    // Downloads
    suspend fun downloadWallpaper(wallpaper: Wallpaper, quality: WallpaperQuality): Result<String>
    suspend fun downloadLiveWallpaper(liveWallpaper: LiveWallpaper, quality: VideoQuality): Result<String>
    
    // Settings
    suspend fun setWallpaper(wallpaper: Wallpaper, type: WallpaperType, quality: WallpaperQuality): Result<Unit>
    suspend fun setLiveWallpaper(liveWallpaper: LiveWallpaper): Result<Unit>
}