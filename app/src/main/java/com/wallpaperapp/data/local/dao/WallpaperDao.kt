package com.wallpaperapp.data.local.dao

import androidx.room.*
import com.wallpaperapp.data.local.entity.WallpaperEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WallpaperDao {
    
    @Query("SELECT * FROM wallpapers WHERE categoryId = :categoryId ORDER BY createdAt DESC LIMIT :limit OFFSET :offset")
    suspend fun getWallpapersByCategory(categoryId: String, limit: Int, offset: Int): List<WallpaperEntity>
    
    @Query("SELECT * FROM wallpapers ORDER BY createdAt DESC LIMIT :limit OFFSET :offset")
    suspend fun getAllWallpapers(limit: Int, offset: Int): List<WallpaperEntity>
    
    @Query("SELECT * FROM wallpapers WHERE id = :id")
    suspend fun getWallpaperById(id: String): WallpaperEntity?
    
    @Query("SELECT * FROM wallpapers WHERE isFavorite = 1 ORDER BY createdAt DESC")
    fun getFavoriteWallpapers(): Flow<List<WallpaperEntity>>
    
    @Query("SELECT * FROM wallpapers WHERE title LIKE '%' || :query || '%' OR tags LIKE '%' || :query || '%' ORDER BY createdAt DESC LIMIT :limit OFFSET :offset")
    suspend fun searchWallpapers(query: String, limit: Int, offset: Int): List<WallpaperEntity>
    
    @Query("UPDATE wallpapers SET isFavorite = NOT isFavorite WHERE id = :id")
    suspend fun toggleFavorite(id: String)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWallpapers(wallpapers: List<WallpaperEntity>)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWallpaper(wallpaper: WallpaperEntity)
    
    @Delete
    suspend fun deleteWallpaper(wallpaper: WallpaperEntity)
    
    @Query("DELETE FROM wallpapers WHERE cachedAt < :timestamp")
    suspend fun deleteOldCache(timestamp: Long)
    
    @Query("SELECT COUNT(*) FROM wallpapers WHERE categoryId = :categoryId")
    suspend fun getWallpaperCountByCategory(categoryId: String): Int
}