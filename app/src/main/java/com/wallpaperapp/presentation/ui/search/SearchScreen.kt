package com.wallpaperapp.presentation.ui.search

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.wallpaperapp.R
import com.wallpaperapp.presentation.navigation.Screen
import com.wallpaperapp.presentation.ui.common.ErrorMessage
import com.wallpaperapp.presentation.ui.common.LoadingIndicator
import com.wallpaperapp.presentation.ui.common.UiState
import com.wallpaperapp.presentation.ui.common.WallpaperItem
import com.wallpaperapp.presentation.ui.common.LiveWallpaperItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    navController: NavController,
    viewModel: SearchViewModel = hiltViewModel()
) {
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val wallpapersState by viewModel.wallpapersState.collectAsStateWithLifecycle()
    val liveWallpapersState by viewModel.liveWallpapersState.collectAsStateWithLifecycle()
    val selectedTabIndex by viewModel.selectedTabIndex.collectAsStateWithLifecycle()

    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = viewModel::onSearchQueryChanged,
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester),
                    placeholder = { Text(stringResource(R.string.search_hint)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = stringResource(R.string.action_search)
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.clearSearch() }) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Clear search"
                                )
                            }
                        }
                    },
                    singleLine = true
                )
            },
            navigationIcon = {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back_button)
                    )
                }
            }
        )

        if (searchQuery.isNotEmpty()) {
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

            // Search results
            when (selectedTabIndex) {
                0 -> {
                    when (wallpapersState) {
                        is UiState.Loading -> {
                            LoadingIndicator(modifier = Modifier.fillMaxSize())
                        }
                        is UiState.Success -> {
                            if (wallpapersState.data.isEmpty()) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "No wallpapers found for \"$searchQuery\"",
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                }
                            } else {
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
                        }
                        is UiState.Error -> {
                            ErrorMessage(
                                message = wallpapersState.message,
                                onRetry = { viewModel.searchWallpapers() },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        is UiState.Empty -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No wallpapers found for \"$searchQuery\"",
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                        }
                    }
                }
                1 -> {
                    when (liveWallpapersState) {
                        is UiState.Loading -> {
                            LoadingIndicator(modifier = Modifier.fillMaxSize())
                        }
                        is UiState.Success -> {
                            if (liveWallpapersState.data.isEmpty()) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "No live wallpapers found for \"$searchQuery\"",
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                }
                            } else {
                                LazyVerticalStaggeredGrid(
                                    columns = StaggeredGridCells.Fixed(2),
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalItemSpacing = 8.dp
                                ) {
                                    items(liveWallpapersState.data) { liveWallpaper ->
                                        LiveWallpaperItem(
                                            liveWallpaper = liveWallpaper,
                                            onClick = {
                                                navController.navigate(
                                                    Screen.LiveWallpaperPreview.createRoute(liveWallpaper.id)
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                        }
                        is UiState.Error -> {
                            ErrorMessage(
                                message = liveWallpapersState.message,
                                onRetry = { viewModel.searchLiveWallpapers() },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        is UiState.Empty -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No live wallpapers found for \"$searchQuery\"",
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Show empty state
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Search for wallpapers",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Enter keywords to find amazing wallpapers",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}