package com.wallpaperapp.di

import android.content.Context
import androidx.room.Room
import com.wallpaperapp.data.local.dao.CategoryDao
import com.wallpaperapp.data.local.dao.LiveWallpaperDao
import com.wallpaperapp.data.local.dao.WallpaperDao
import com.wallpaperapp.data.local.database.WallpaperDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideWallpaperDatabase(@ApplicationContext context: Context): WallpaperDatabase {
        return Room.databaseBuilder(
            context.applicationContext,
            WallpaperDatabase::class.java,
            "wallpaper_database.db"
        ).build()
    }

    @Provides
    fun provideWallpaperDao(database: WallpaperDatabase): WallpaperDao {
        return database.wallpaperDao()
    }

    @Provides
    fun provideLiveWallpaperDao(database: WallpaperDatabase): LiveWallpaperDao {
        return database.liveWallpaperDao()
    }

    @Provides
    fun provideCategoryDao(database: WallpaperDatabase): CategoryDao {
        return database.categoryDao()
    }
}