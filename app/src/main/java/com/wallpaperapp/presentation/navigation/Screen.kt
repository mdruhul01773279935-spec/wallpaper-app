package com.wallpaperapp.presentation.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object CategoryGrid : Screen("category_grid/{categoryId}") {
        fun createRoute(categoryId: String) = "category_grid/$categoryId"
    }
    object WallpaperGrid : Screen("wallpaper_grid/{categoryId}") {
        fun createRoute(categoryId: String) = "wallpaper_grid/$categoryId"
    }
    object WallpaperPreview : Screen("wallpaper_preview/{wallpaperId}") {
        fun createRoute(wallpaperId: String) = "wallpaper_preview/$wallpaperId"
    }
    object LiveWallpaperPreview : Screen("live_wallpaper_preview/{wallpaperId}") {
        fun createRoute(wallpaperId: String) = "live_wallpaper_preview/$wallpaperId"
    }
    object Favorites : Screen("favorites")
    object Search : Screen("search")
    object Settings : Screen("settings")
}