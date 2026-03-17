package com.wallpaperapp.data.remote

import com.wallpaperapp.domain.model.*

/**
 * Remote data source interface for fetching wallpapers from your backend/database.
 * 
 * IMPLEMENTATION REQUIRED: This interface needs to be implemented by the user
 * to connect to their specific data source (REST API, GraphQL, Firebase, etc.).
 * 
 * Example implementations could include:
 * - REST API calls using Retrofit
 * - GraphQL queries
 * - Firebase Firestore queries
 * - Direct database connections
 * 
 * The implementation should handle:
 * - Network requests and responses
 * - Error handling and retries
 * - Response parsing to domain models
 * - Caching strategies if needed
 */
interface WallpaperRemoteDataSource {
    
    /**
     * Fetch all available categories
     * @return List of categories or empty list if none found
     * @throws Exception if network error occurs
     */
    suspend fun getCategories(): List<Category>
    
    /**
     * Fetch wallpapers for a specific category or all if categoryId is null
     * @param categoryId Category ID to filter by, null for all wallpapers
     * @param page Page number for pagination (0-based)
     * @param limit Number of items per page
     * @return List of wallpapers
     * @throws Exception if network error occurs
     */
    suspend fun getWallpapers(
        categoryId: String? = null,
        page: Int = 0,
        limit: Int = 20
    ): List<Wallpaper>
    
    /**
     * Fetch a specific wallpaper by ID
     * @param id Wallpaper ID
     * @return Wallpaper object or null if not found
     * @throws Exception if network error occurs
     */
    suspend fun getWallpaperById(id: String): Wallpaper?
    
    /**
     * Search wallpapers by query
     * @param query Search parameters
     * @param page Page number for pagination (0-based)
     * @param limit Number of items per page
     * @return List of matching wallpapers
     * @throws Exception if network error occurs
     */
    suspend fun searchWallpapers(
        query: SearchQuery,
        page: Int = 0,
        limit: Int = 20
    ): List<Wallpaper>
    
    /**
     * Fetch live wallpapers for a specific category or all if categoryId is null
     * @param categoryId Category ID to filter by, null for all live wallpapers
     * @param page Page number for pagination (0-based)
     * @param limit Number of items per page
     * @return List of live wallpapers
     * @throws Exception if network error occurs
     */
    suspend fun getLiveWallpapers(
        categoryId: String? = null,
        page: Int = 0,
        limit: Int = 20
    ): List<LiveWallpaper>
    
    /**
     * Fetch a specific live wallpaper by ID
     * @param id Live wallpaper ID
     * @return LiveWallpaper object or null if not found
     * @throws Exception if network error occurs
     */
    suspend fun getLiveWallpaperById(id: String): LiveWallpaper?
    
    /**
     * Search live wallpapers by query
     * @param query Search parameters
     * @param page Page number for pagination (0-based)
     * @param limit Number of items per page
     * @return List of matching live wallpapers
     * @throws Exception if network error occurs
     */
    suspend fun searchLiveWallpapers(
        query: SearchQuery,
        page: Int = 0,
        limit: Int = 20
    ): List<LiveWallpaper>
}

/**
 * Default implementation that returns empty data - replace with your actual implementation
 * This is provided so the app compiles and runs without requiring immediate implementation
 */
class EmptyWallpaperRemoteDataSource : WallpaperRemoteDataSource {
    override suspend fun getCategories(): List<Category> = emptyList()
    
    override suspend fun getWallpapers(categoryId: String?, page: Int, limit: Int): List<Wallpaper> = emptyList()
    
    override suspend fun getWallpaperById(id: String): Wallpaper? = null
    
    override suspend fun searchWallpapers(query: SearchQuery, page: Int, limit: Int): List<Wallpaper> = emptyList()
    
    override suspend fun getLiveWallpapers(categoryId: String?, page: Int, limit: Int): List<LiveWallpaper> = emptyList()
    
    override suspend fun getLiveWallpaperById(id: String): LiveWallpaper? = null
    
    override suspend fun searchLiveWallpapers(query: SearchQuery, page: Int, limit: Int): List<LiveWallpaper> = emptyList()
}