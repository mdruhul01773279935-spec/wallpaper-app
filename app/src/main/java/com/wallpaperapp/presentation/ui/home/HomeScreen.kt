package com.wallpaperapp.presentation.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.wallpaperapp.R
import com.wallpaperapp.presentation.navigation.Screen
import com.wallpaperapp.presentation.ui.common.UiState
import com.wallpaperapp.presentation.ui.common.CategoryGrid
import com.wallpaperapp.presentation.ui.common.ErrorMessage
import com.wallpaperapp.presentation.ui.common.LoadingIndicator
import com.wallpaperapp.presentation.ui.common.WallpaperGrid
import com.wallpaperapp.presentation.ui.common.LiveWallpaperGrid

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val categoriesState by viewModel.categoriesState.collectAsStateWithLifecycle()
    val wallpapersState by viewModel.wallpapersState.collectAsStateWithLifecycle()
    val liveWallpapersState by viewModel.liveWallpapersState.collectAsStateWithLifecycle()
    val selectedTabIndex by viewModel.selectedTabIndex.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        // Top App Bar
        TopAppBar(
            title = { Text(stringResource(R.string.app_name)) },
            actions = {
                IconButton(onClick = { navController.navigate(Screen.Search.route) }) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = stringResource(R.string.action_search)
                    )
                }
                IconButton(onClick = { navController.navigate(Screen.Favorites.route) }) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = stringResource(R.string.nav_favorites)
                    )
                }
                IconButton(onClick = { navController.navigate(Screen.Settings.route) }) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = stringResource(R.string.nav_settings)
                    )
                }
            }
        )

        // Tab Row
        TabRow(
            selectedTabIndex = selectedTabIndex,
            modifier = Modifier.fillMaxWidth()
        ) {
            Tab(
                selected = selectedTabIndex == 0,
                onClick = { viewModel.onTabSelected(0) },
                text = { Text(stringResource(R.string.nav_wallpapers)) }
            )
            Tab(
                selected = selectedTabIndex == 1,
                onClick = { viewModel.onTabSelected(1) },
                text = { Text(stringResource(R.string.nav_live_wallpapers)) }
            )
        }

        // Content
        when (selectedTabIndex) {
            0 -> WallpaperTab(
                categoriesState = categoriesState,
                wallpapersState = wallpapersState,
                onCategoryClick = { categoryId ->
                    navController.navigate(Screen.WallpaperGrid.createRoute(categoryId))
                },
                onWallpaperClick = { wallpaperId ->
                    navController.navigate(Screen.WallpaperPreview.createRoute(wallpaperId))
                },
                onRefresh = { viewModel.refresh() }
            )
            1 -> LiveWallpaperTab(
                categoriesState = categoriesState,
                liveWallpapersState = liveWallpapersState,
                onCategoryClick = { categoryId ->
                    navController.navigate(Screen.WallpaperGrid.createRoute(categoryId))
                },
                onLiveWallpaperClick = { wallpaperId ->
                    navController.navigate(Screen.LiveWallpaperPreview.createRoute(wallpaperId))
                },
                onRefresh = { viewModel.refresh() }
            )
        }
    }
}

@Composable
private fun WallpaperTab(
    categoriesState: UiState<*>,
    wallpapersState: UiState<*>,
    onCategoryClick: (String) -> Unit,
    onWallpaperClick: (String) -> Unit,
    onRefresh: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Categories section
        item {
            Text(
                text = stringResource(R.string.all_categories),
                style = MaterialTheme.typography.headlineSmall
            )
        }

        item {
            when (categoriesState) {
                is UiState.Loading -> LoadingIndicator()
                is UiState.Success -> CategoryGrid(
                    categories = categoriesState.data,
                    onCategoryClick = onCategoryClick
                )
                is UiState.Error -> ErrorMessage(
                    message = categoriesState.message,
                    onRetry = onRefresh
                )
                is UiState.Empty -> Text("No categories found")
            }
        }

        // Recent wallpapers section
        item {
            Text(
                text = "Recent Wallpapers",
                style = MaterialTheme.typography.headlineSmall
            )
        }

        item {
            when (wallpapersState) {
                is UiState.Loading -> LoadingIndicator()
                is UiState.Success -> WallpaperGrid(
                    wallpapers = wallpapersState.data.take(10), // Show only first 10
                    onWallpaperClick = onWallpaperClick
                )
                is UiState.Error -> ErrorMessage(
                    message = wallpapersState.message,
                    onRetry = onRefresh
                )
                is UiState.Empty -> Text("No wallpapers found")
            }
        }
    }
}

@Composable
private fun LiveWallpaperTab(
    categoriesState: UiState<*>,
    liveWallpapersState: UiState<*>,
    onCategoryClick: (String) -> Unit,
    onLiveWallpaperClick: (String) -> Unit,
    onRefresh: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Categories section
        item {
            Text(
                text = stringResource(R.string.all_categories),
                style = MaterialTheme.typography.headlineSmall
            )
        }

        item {
            when (categoriesState) {
                is UiState.Loading -> LoadingIndicator()
                is UiState.Success -> CategoryGrid(
                    categories = categoriesState.data,
                    onCategoryClick = onCategoryClick
                )
                is UiState.Error -> ErrorMessage(
                    message = categoriesState.message,
                    onRetry = onRefresh
                )
                is UiState.Empty -> Text("No categories found")
            }
        }

        // Recent live wallpapers section
        item {
            Text(
                text = "Recent Live Wallpapers",
                style = MaterialTheme.typography.headlineSmall
            )
        }

        item {
            when (liveWallpapersState) {
                is UiState.Loading -> LoadingIndicator()
                is UiState.Success -> LiveWallpaperGrid(
                    liveWallpapers = liveWallpapersState.data.take(10), // Show only first 10
                    onLiveWallpaperClick = onLiveWallpaperClick
                )
                is UiState.Error -> ErrorMessage(
                    message = liveWallpapersState.message,
                    onRetry = onRefresh
                )
                is UiState.Empty -> Text("No live wallpapers found")
            }
        }
    }
}