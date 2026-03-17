package com.wallpaperapp.presentation.ui.preview

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.wallpaperapp.R
import com.wallpaperapp.domain.model.WallpaperType
import com.wallpaperapp.presentation.ui.common.ErrorMessage
import com.wallpaperapp.presentation.ui.common.LoadingIndicator
import com.wallpaperapp.presentation.ui.common.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WallpaperPreviewScreen(
    wallpaperId: String,
    navController: NavController,
    viewModel: WallpaperPreviewViewModel = hiltViewModel()
) {
    val wallpaperState by viewModel.wallpaperState.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()
    
    var showSetWallpaperDialog by remember { mutableStateOf(false) }
    var scale by remember { mutableFloatStateOf(1f) }
    var rotation by remember { mutableFloatStateOf(0f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    LaunchedEffect(wallpaperId) {
        viewModel.loadWallpaper(wallpaperId)
    }

    val transformableState = rememberTransformableState { zoomChange, offsetChange, rotationChange ->
        scale = (scale * zoomChange).coerceIn(1f, 5f)
        rotation += rotationChange
        offset += offsetChange
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (wallpaperState) {
            is UiState.Loading -> {
                LoadingIndicator(modifier = Modifier.fillMaxSize())
            }
            is UiState.Success -> {
                val wallpaper = wallpaperState.data
                
                // Background image
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(wallpaper.originalUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = wallpaper.title,
                    modifier = Modifier
                        .fillMaxSize()
                        .transformable(state = transformableState)
                        .graphicsLayer(
                            scaleX = scale,
                            scaleY = scale,
                            rotationZ = rotation,
                            translationX = offset.x,
                            translationY = offset.y
                        ),
                    contentScale = ContentScale.Crop
                )

                // Overlay UI
                Column {
                    // Top bar
                    TopAppBar(
                        title = { Text(wallpaper.title) },
                        navigationIcon = {
                            IconButton(
                                onClick = { navController.popBackStack() },
                                colors = IconButtonDefaults.iconButtonColors(
                                    containerColor = Color.Black.copy(alpha = 0.5f)
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ArrowBack,
                                    contentDescription = stringResource(R.string.cd_back_button),
                                    tint = Color.White
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent
                        )
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    // Bottom action bar
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = Color.Black.copy(alpha = 0.7f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Favorite button
                            IconButton(
                                onClick = { viewModel.toggleFavorite() }
                            ) {
                                Icon(
                                    imageVector = if (wallpaper.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = stringResource(R.string.action_favorite),
                                    tint = if (wallpaper.isFavorite) Color.Red else Color.White
                                )
                            }

                            // Download button
                            IconButton(
                                onClick = { viewModel.downloadWallpaper() },
                                enabled = !isLoading
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(24.dp),
                                        color = Color.White,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Download,
                                        contentDescription = stringResource(R.string.action_download),
                                        tint = Color.White
                                    )
                                }
                            }

                            // Set wallpaper button
                            ElevatedButton(
                                onClick = { showSetWallpaperDialog = true },
                                enabled = !isLoading
                            ) {
                                Text(stringResource(R.string.action_set_wallpaper))
                            }

                            // Share button
                            IconButton(
                                onClick = { viewModel.shareWallpaper() }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = stringResource(R.string.action_share),
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }

                // Set wallpaper dialog
                if (showSetWallpaperDialog) {
                    SetWallpaperDialog(
                        onDismiss = { showSetWallpaperDialog = false },
                        onSetWallpaper = { type ->
                            viewModel.setWallpaper(type)
                            showSetWallpaperDialog = false
                        }
                    )
                }
            }
            is UiState.Error -> {
                ErrorMessage(
                    message = wallpaperState.message,
                    onRetry = { viewModel.loadWallpaper(wallpaperId) },
                    modifier = Modifier.fillMaxSize()
                )
            }
            is UiState.Empty -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Wallpaper not found")
                }
            }
        }

        // Error snackbar
        errorMessage?.let { message ->
            LaunchedEffect(message) {
                // Show snackbar
                viewModel.clearError()
            }
        }
    }
}

@Composable
private fun SetWallpaperDialog(
    onDismiss: () -> Unit,
    onSetWallpaper: (WallpaperType) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.action_set_wallpaper)) },
        text = { Text("Choose where to set this wallpaper") },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        },
        confirmButton = {
            Column {
                TextButton(
                    onClick = { onSetWallpaper(WallpaperType.HOME_SCREEN) }
                ) {
                    Text(stringResource(R.string.set_wallpaper_home))
                }
                TextButton(
                    onClick = { onSetWallpaper(WallpaperType.LOCK_SCREEN) }
                ) {
                    Text(stringResource(R.string.set_wallpaper_lock))
                }
                TextButton(
                    onClick = { onSetWallpaper(WallpaperType.BOTH) }
                ) {
                    Text(stringResource(R.string.set_wallpaper_both))
                }
            }
        }
    )
}