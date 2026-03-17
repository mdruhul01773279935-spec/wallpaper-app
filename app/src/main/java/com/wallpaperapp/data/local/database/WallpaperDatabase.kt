package com.wallpaperapp.data.local.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import android.content.Context
import com.wallpaperapp.data.local.converter.StringListConverter
import com.wallpaperapp.data.local.dao.CategoryDao
import com.wallpaperapp.data.local.dao.LiveWallpaperDao
import com.wallpaperapp.data.local.dao.WallpaperDao
import com.wallpaperapp.data.local.entity.CategoryEntity
import com.wallpaperapp.data.local.entity.LiveWallpaperEntity
import com.wallpaperapp.data.local.entity.WallpaperEntity

@Database(
    entities = [
        WallpaperEntity::class,
        LiveWallpaperEntity::class,
        CategoryEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(StringListConverter::class)
abstract class WallpaperDatabase : RoomDatabase() {
    
    abstract fun wallpaperDao(): WallpaperDao
    abstract fun liveWallpaperDao(): LiveWallpaperDao
    abstract fun categoryDao(): CategoryDao
    
    companion object {
        private const val DATABASE_NAME = "wallpaper_database.db"
        
        @Volatile
        private var INSTANCE: WallpaperDatabase? = null
        
        fun getDatabase(context: Context): WallpaperDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    WallpaperDatabase::class.java,
                    DATABASE_NAME
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}