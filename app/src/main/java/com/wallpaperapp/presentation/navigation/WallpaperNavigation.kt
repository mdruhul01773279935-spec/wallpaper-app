package com.wallpaperapp.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.wallpaperapp.presentation.ui.favorites.FavoritesScreen
import com.wallpaperapp.presentation.ui.home.HomeScreen
import com.wallpaperapp.presentation.ui.search.SearchScreen
import com.wallpaperapp.presentation.ui.settings.SettingsScreen
import com.wallpaperapp.presentation.ui.wallpaper.WallpaperGridScreen
import com.wallpaperapp.presentation.ui.preview.WallpaperPreviewScreen
import com.wallpaperapp.presentation.ui.preview.LiveWallpaperPreviewScreen

@Composable
fun WallpaperNavigation(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            HomeScreen(navController = navController)
        }
        
        composable(Screen.WallpaperGrid.route) { backStackEntry ->
            val categoryId = backStackEntry.arguments?.getString("categoryId") ?: ""
            WallpaperGridScreen(
                categoryId = categoryId,
                navController = navController
            )
        }
        
        composable(Screen.WallpaperPreview.route) { backStackEntry ->
            val wallpaperId = backStackEntry.arguments?.getString("wallpaperId") ?: ""
            WallpaperPreviewScreen(
                wallpaperId = wallpaperId,
                navController = navController
            )
        }
        
        composable(Screen.LiveWallpaperPreview.route) { backStackEntry ->
            val wallpaperId = backStackEntry.arguments?.getString("wallpaperId") ?: ""
            LiveWallpaperPreviewScreen(
                wallpaperId = wallpaperId,
                navController = navController
            )
        }
        
        composable(Screen.Favorites.route) {
            FavoritesScreen(navController = navController)
        }
        
        composable(Screen.Search.route) {
            SearchScreen(navController = navController)
        }
        
        composable(Screen.Settings.route) {
            SettingsScreen(navController = navController)
        }
    }
}