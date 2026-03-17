package com.wallpaperapp.data.local.dao

import androidx.room.*
import com.wallpaperapp.data.local.entity.LiveWallpaperEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LiveWallpaperDao {
    
    @Query("SELECT * FROM live_wallpapers WHERE categoryId = :categoryId ORDER BY createdAt DESC LIMIT :limit OFFSET :offset")
    suspend fun getLiveWallpapersByCategory(categoryId: String, limit: Int, offset: Int): List<LiveWallpaperEntity>
    
    @Query("SELECT * FROM live_wallpapers ORDER BY createdAt DESC LIMIT :limit OFFSET :offset")
    suspend fun getAllLiveWallpapers(limit: Int, offset: Int): List<LiveWallpaperEntity>
    
    @Query("SELECT * FROM live_wallpapers WHERE id = :id")
    suspend fun getLiveWallpaperById(id: String): LiveWallpaperEntity?
    
    @Query("SELECT * FROM live_wallpapers WHERE isFavorite = 1 ORDER BY createdAt DESC")
    fun getFavoriteLiveWallpapers(): Flow<List<LiveWallpaperEntity>>
    
    @Query("SELECT * FROM live_wallpapers WHERE title LIKE '%' || :query || '%' OR tags LIKE '%' || :query || '%' ORDER BY createdAt DESC LIMIT :limit OFFSET :offset")
    suspend fun searchLiveWallpapers(query: String, limit: Int, offset: Int): List<LiveWallpaperEntity>
    
    @Query("UPDATE live_wallpapers SET isFavorite = NOT isFavorite WHERE id = :id")
    suspend fun toggleFavorite(id: String)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLiveWallpapers(wallpapers: List<LiveWallpaperEntity>)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLiveWallpaper(wallpaper: LiveWallpaperEntity)
    
    @Delete
    suspend fun deleteLiveWallpaper(wallpaper: LiveWallpaperEntity)
    
    @Query("DELETE FROM live_wallpapers WHERE cachedAt < :timestamp")
    suspend fun deleteOldCache(timestamp: Long)
}