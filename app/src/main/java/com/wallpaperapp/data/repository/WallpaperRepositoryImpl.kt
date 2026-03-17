package com.wallpaperapp.data.repository

import android.app.WallpaperManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Environment
import coil.ImageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.wallpaperapp.data.local.dao.CategoryDao
import com.wallpaperapp.data.local.dao.LiveWallpaperDao
import com.wallpaperapp.data.local.dao.WallpaperDao
import com.wallpaperapp.data.mapper.*
import com.wallpaperapp.data.remote.WallpaperRemoteDataSource
import com.wallpaperapp.domain.model.*
import com.wallpaperapp.domain.repository.WallpaperRepository
import com.wallpaperapp.presentation.ui.wallpaper.LiveWallpaperService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WallpaperRepositoryImpl @Inject constructor(
    private val context: Context,
    private val remoteDataSource: WallpaperRemoteDataSource,
    private val wallpaperDao: WallpaperDao,
    private val liveWallpaperDao: LiveWallpaperDao,
    private val categoryDao: CategoryDao,
    private val imageLoader: ImageLoader,
    private val wallpaperManager: WallpaperManager
) : WallpaperRepository {

    override suspend fun getCategories(): Result<List<Category>> {
        return try {
            // Try to get from remote first
            val remoteCategories = remoteDataSource.getCategories()
            if (remoteCategories.isNotEmpty()) {
                // Cache in local database
                categoryDao.insertCategories(remoteCategories.map { it.toEntity() })
                Result.success(remoteCategories)
            } else {
                // Fallback to local cache
                val localCategories = categoryDao.getAllCategories().map { it.toDomainModel() }
                Result.success(localCategories)
            }
        } catch (e: Exception) {
            // Return cached data on error
            try {
                val localCategories = categoryDao.getAllCategories().map { it.toDomainModel() }
                Result.success(localCategories)
            } catch (localError: Exception) {
                Result.failure(e)
            }
        }
    }

    override suspend fun getWallpapers(categoryId: String?, page: Int, limit: Int): Result<List<Wallpaper>> {
        return try {
            val offset = page * limit
            
            // Try remote first
            val remoteWallpapers = remoteDataSource.getWallpapers(categoryId, page, limit)
            if (remoteWallpapers.isNotEmpty()) {
                // Cache in local database
                wallpaperDao.insertWallpapers(remoteWallpapers.map { it.toEntity() })
                Result.success(remoteWallpapers)
            } else {
                // Fallback to local cache
                val localWallpapers = if (categoryId != null) {
                    wallpaperDao.getWallpapersByCategory(categoryId, limit, offset)
                } else {
                    wallpaperDao.getAllWallpapers(limit, offset)
                }
                Result.success(localWallpapers.map { it.toDomainModel() })
            }
        } catch (e: Exception) {
            // Return cached data on error
            try {
                val offset = page * limit
                val localWallpapers = if (categoryId != null) {
                    wallpaperDao.getWallpapersByCategory(categoryId, limit, offset)
                } else {
                    wallpaperDao.getAllWallpapers(limit, offset)
                }
                Result.success(localWallpapers.map { it.toDomainModel() })
            } catch (localError: Exception) {
                Result.failure(e)
            }
        }
    }

    override suspend fun getWallpaperById(id: String): Result<Wallpaper> {
        return try {
            // Try remote first
            val remoteWallpaper = remoteDataSource.getWallpaperById(id)
            if (remoteWallpaper != null) {
                wallpaperDao.insertWallpaper(remoteWallpaper.toEntity())
                Result.success(remoteWallpaper)
            } else {
                // Fallback to local
                val localWallpaper = wallpaperDao.getWallpaperById(id)
                if (localWallpaper != null) {
                    Result.success(localWallpaper.toDomainModel())
                } else {
                    Result.failure(Exception("Wallpaper not found"))
                }
            }
        } catch (e: Exception) {
            try {
                val localWallpaper = wallpaperDao.getWallpaperById(id)
                if (localWallpaper != null) {
                    Result.success(localWallpaper.toDomainModel())
                } else {
                    Result.failure(e)
                }
            } catch (localError: Exception) {
                Result.failure(e)
            }
        }
    }

    override suspend fun searchWallpapers(query: SearchQuery, page: Int, limit: Int): Result<List<Wallpaper>> {
        return try {
            val offset = page * limit
            
            // Try remote first
            val remoteWallpapers = remoteDataSource.searchWallpapers(query, page, limit)
            if (remoteWallpapers.isNotEmpty()) {
                Result.success(remoteWallpapers)
            } else {
                // Fallback to local search
                val localWallpapers = wallpaperDao.searchWallpapers(query.query, limit, offset)
                Result.success(localWallpapers.map { it.toDomainModel() })
            }
        } catch (e: Exception) {
            try {
                val offset = page * limit
                val localWallpapers = wallpaperDao.searchWallpapers(query.query, limit, offset)
                Result.success(localWallpapers.map { it.toDomainModel() })
            } catch (localError: Exception) {
                Result.failure(e)
            }
        }
    }

    override suspend fun getLiveWallpapers(categoryId: String?, page: Int, limit: Int): Result<List<LiveWallpaper>> {
        return try {
            val offset = page * limit
            
            val remoteLiveWallpapers = remoteDataSource.getLiveWallpapers(categoryId, page, limit)
            if (remoteLiveWallpapers.isNotEmpty()) {
                liveWallpaperDao.insertLiveWallpapers(remoteLiveWallpapers.map { it.toEntity() })
                Result.success(remoteLiveWallpapers)
            } else {
                val localLiveWallpapers = if (categoryId != null) {
                    liveWallpaperDao.getLiveWallpapersByCategory(categoryId, limit, offset)
                } else {
                    liveWallpaperDao.getAllLiveWallpapers(limit, offset)
                }
                Result.success(localLiveWallpapers.map { it.toDomainModel() })
            }
        } catch (e: Exception) {
            try {
                val offset = page * limit
                val localLiveWallpapers = if (categoryId != null) {
                    liveWallpaperDao.getLiveWallpapersByCategory(categoryId, limit, offset)
                } else {
                    liveWallpaperDao.getAllLiveWallpapers(limit, offset)
                }
                Result.success(localLiveWallpapers.map { it.toDomainModel() })
            } catch (localError: Exception) {
                Result.failure(e)
            }
        }
    }

    override suspend fun getLiveWallpaperById(id: String): Result<LiveWallpaper> {
        return try {
            val remoteLiveWallpaper = remoteDataSource.getLiveWallpaperById(id)
            if (remoteLiveWallpaper != null) {
                liveWallpaperDao.insertLiveWallpaper(remoteLiveWallpaper.toEntity())
                Result.success(remoteLiveWallpaper)
            } else {
                val localLiveWallpaper = liveWallpaperDao.getLiveWallpaperById(id)
                if (localLiveWallpaper != null) {
                    Result.success(localLiveWallpaper.toDomainModel())
                } else {
                    Result.failure(Exception("Live wallpaper not found"))
                }
            }
        } catch (e: Exception) {
            try {
                val localLiveWallpaper = liveWallpaperDao.getLiveWallpaperById(id)
                if (localLiveWallpaper != null) {
                    Result.success(localLiveWallpaper.toDomainModel())
                } else {
                    Result.failure(e)
                }
            } catch (localError: Exception) {
                Result.failure(e)
            }
        }
    }

    override suspend fun searchLiveWallpapers(query: SearchQuery, page: Int, limit: Int): Result<List<LiveWallpaper>> {
        return try {
            val offset = page * limit
            
            val remoteLiveWallpapers = remoteDataSource.searchLiveWallpapers(query, page, limit)
            if (remoteLiveWallpapers.isNotEmpty()) {
                Result.success(remoteLiveWallpapers)
            } else {
                val localLiveWallpapers = liveWallpaperDao.searchLiveWallpapers(query.query, limit, offset)
                Result.success(localLiveWallpapers.map { it.toDomainModel() })
            }
        } catch (e: Exception) {
            try {
                val offset = page * limit
                val localLiveWallpapers = liveWallpaperDao.searchLiveWallpapers(query.query, limit, offset)
                Result.success(localLiveWallpapers.map { it.toDomainModel() })
            } catch (localError: Exception) {
                Result.failure(e)
            }
        }
    }

    override suspend fun getFavoriteWallpapers(): Flow<List<Wallpaper>> {
        return wallpaperDao.getFavoriteWallpapers().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    override suspend fun getFavoriteLiveWallpapers(): Flow<List<LiveWallpaper>> {
        return liveWallpaperDao.getFavoriteLiveWallpapers().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    override suspend fun toggleWallpaperFavorite(id: String): Result<Unit> {
        return try {
            wallpaperDao.toggleFavorite(id)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun toggleLiveWallpaperFavorite(id: String): Result<Unit> {
        return try {
            liveWallpaperDao.toggleFavorite(id)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun downloadWallpaper(wallpaper: Wallpaper, quality: WallpaperQuality): Result<String> {
        return try {
            withContext(Dispatchers.IO) {
                val url = wallpaper.getUrlForQuality(quality)
                val fileName = "${wallpaper.id}_${quality.name.lowercase()}.jpg"
                val directory = File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
                    "WallpaperApp"
                )
                
                if (!directory.exists()) {
                    directory.mkdirs()
                }
                
                val file = File(directory, fileName)
                
                // Download using Coil's image loader for consistency
                val request = ImageRequest.Builder(context)
                    .data(url)
                    .build()
                
                val result = imageLoader.execute(request)
                if (result is SuccessResult) {
                    val bitmap = (result.drawable as? coil.drawable.BitmapDrawable)?.bitmap
                    if (bitmap != null) {
                        FileOutputStream(file).use { out ->
                            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
                        }
                        Result.success(file.absolutePath)
                    } else {
                        Result.failure(Exception("Failed to get bitmap from image"))
                    }
                } else {
                    Result.failure(Exception("Failed to download image"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun downloadLiveWallpaper(liveWallpaper: LiveWallpaper, quality: VideoQuality): Result<String> {
        return try {
            withContext(Dispatchers.IO) {
                val url = liveWallpaper.getUrlForQuality(quality)
                val fileName = "${liveWallpaper.id}_${quality.name.lowercase()}.mp4"
                val directory = File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES),
                    "WallpaperApp"
                )
                
                if (!directory.exists()) {
                    directory.mkdirs()
                }
                
                val file = File(directory, fileName)
                
                // Simple download implementation
                URL(url).openStream().use { input ->
                    FileOutputStream(file).use { output ->
                        input.copyTo(output)
                    }
                }
                
                Result.success(file.absolutePath)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun setWallpaper(wallpaper: Wallpaper, type: WallpaperType, quality: WallpaperQuality): Result<Unit> {
        return try {
            withContext(Dispatchers.IO) {
                val url = wallpaper.getUrlForQuality(quality)
                
                // Load bitmap using Coil
                val request = ImageRequest.Builder(context)
                    .data(url)
                    .build()
                
                val result = imageLoader.execute(request)
                if (result is SuccessResult) {
                    val bitmap = (result.drawable as? coil.drawable.BitmapDrawable)?.bitmap
                    if (bitmap != null) {
                        when (type) {
                            WallpaperType.HOME_SCREEN -> {
                                wallpaperManager.setBitmap(bitmap, null, true, WallpaperManager.FLAG_SYSTEM)
                            }
                            WallpaperType.LOCK_SCREEN -> {
                                wallpaperManager.setBitmap(bitmap, null, true, WallpaperManager.FLAG_LOCK)
                            }
                            WallpaperType.BOTH -> {
                                wallpaperManager.setBitmap(bitmap)
                            }
                        }
                        Result.success(Unit)
                    } else {
                        Result.failure(Exception("Failed to load wallpaper image"))
                    }
                } else {
                    Result.failure(Exception("Failed to load wallpaper image"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun setLiveWallpaper(liveWallpaper: LiveWallpaper): Result<Unit> {
        return try {
            // Store current live wallpaper info for the service
            val sharedPrefs = context.getSharedPreferences("live_wallpaper", Context.MODE_PRIVATE)
            sharedPrefs.edit().apply {
                putString("current_video_url", liveWallpaper.videoUrl)
                putString("current_wallpaper_id", liveWallpaper.id)
                apply()
            }
            
            // Launch live wallpaper picker
            val intent = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
                putExtra(
                    WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                    android.content.ComponentName(context, LiveWallpaperService::class.java)
                )
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            
            context.startActivity(intent)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}