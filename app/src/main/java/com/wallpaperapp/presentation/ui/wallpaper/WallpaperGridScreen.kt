package com.wallpaperapp.presentation.ui.wallpaper

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.wallpaperapp.R
import com.wallpaperapp.presentation.navigation.Screen
import com.wallpaperapp.presentation.ui.common.ErrorMessage
import com.wallpaperapp.presentation.ui.common.LoadingIndicator
import com.wallpaperapp.presentation.ui.common.WallpaperItem
import com.wallpaperapp.presentation.ui.common.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WallpaperGridScreen(
    categoryId: String,
    navController: NavController,
    viewModel: WallpaperGridViewModel = hiltViewModel()
) {
    val wallpapersState by viewModel.wallpapersState.collectAsStateWithLifecycle()
    val categoryName by viewModel.categoryName.collectAsStateWithLifecycle()

    LaunchedEffect(categoryId) {
        viewModel.loadWallpapers(categoryId)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(categoryName.ifEmpty { "Wallpapers" }) },
            navigationIcon = {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back_button)
                    )
                }
            }
        )

        when (wallpapersState) {
            is UiState.Loading -> {
                LoadingIndicator(modifier = Modifier.fillMaxSize())
            }
            is UiState.Success -> {
                LazyVerticalStaggeredGrid(
                    columns = StaggeredGridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalItemSpacing = 8.dp
                ) {
                    items(wallpapersState.data) { wallpaper ->
                        WallpaperItem(
                            wallpaper = wallpaper,
                            onClick = {
                                navController.navigate(
                                    Screen.WallpaperPreview.createRoute(wallpaper.id)
                                )
                            }
                        )
                    }
                }
            }
            is UiState.Error -> {
                ErrorMessage(
                    message = wallpapersState.message,
                    onRetry = { viewModel.loadWallpapers(categoryId) },
                    modifier = Modifier.fillMaxSize()
                )
            }
            is UiState.Empty -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = androidx.compose.ui.Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.no_wallpapers),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
}