package com.wallpaperapp.di

import android.app.WallpaperManager
import android.content.Context
import coil.ImageLoader
import coil.util.DebugLogger
import com.wallpaperapp.data.remote.EmptyWallpaperRemoteDataSource
import com.wallpaperapp.data.remote.WallpaperRemoteDataSource
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideImageLoader(@ApplicationContext context: Context): ImageLoader {
        return ImageLoader.Builder(context)
            .crossfade(true)
            .logger(DebugLogger())
            .build()
    }

    @Provides
    @Singleton
    fun provideWallpaperManager(@ApplicationContext context: Context): WallpaperManager {
        return WallpaperManager.getInstance(context)
    }

    @Provides
    @Singleton
    fun provideWallpaperRemoteDataSource(): WallpaperRemoteDataSource {
        // Replace this with your actual implementation
        // Example: return RetrofitWallpaperRemoteDataSource(apiService)
        return EmptyWallpaperRemoteDataSource()
    }
}