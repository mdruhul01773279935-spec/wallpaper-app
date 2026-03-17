package com.wallpaperapp.presentation.ui.preview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.wallpaperapp.R
import com.wallpaperapp.presentation.ui.common.ErrorMessage
import com.wallpaperapp.presentation.ui.common.LoadingIndicator
import com.wallpaperapp.presentation.ui.common.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveWallpaperPreviewScreen(
    wallpaperId: String,
    navController: NavController,
    viewModel: LiveWallpaperPreviewViewModel = hiltViewModel()
) {
    val wallpaperState by viewModel.wallpaperState.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()
    
    var isPlaying by remember { mutableStateOf(true) }
    val context = LocalContext.current
    
    // Create ExoPlayer
    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            repeatMode = Player.REPEAT_MODE_ONE
            volume = 0f // Muted for wallpaper
        }
    }

    LaunchedEffect(wallpaperId) {
        viewModel.loadWallpaper(wallpaperId)
    }

    // Setup video when wallpaper is loaded
    LaunchedEffect(wallpaperState) {
        if (wallpaperState is UiState.Success) {
            val wallpaper = wallpaperState.data
            val mediaItem = MediaItem.fromUri(wallpaper.previewUrl)
            exoPlayer.setMediaItem(mediaItem)
            exoPlayer.prepare()
            if (isPlaying) {
                exoPlayer.play()
            }
        }
    }

    // Cleanup
    DisposableEffect(Unit) {
        onDispose {
            exoPlayer.release()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (wallpaperState) {
            is UiState.Loading -> {
                LoadingIndicator(modifier = Modifier.fillMaxSize())
            }
            is UiState.Success -> {
                val wallpaper = wallpaperState.data
                
                // Video player
                AndroidView(
                    factory = { context ->
                        PlayerView(context).apply {
                            player = exoPlayer
                            useController = false
                            hideController()
                        }
                    },
                    modifier = Modifier.fillMaxSize()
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
                            // Play/Pause button
                            IconButton(
                                onClick = {
                                    if (isPlaying) {
                                        exoPlayer.pause()
                                    } else {
                                        exoPlayer.play()
                                    }
                                    isPlaying = !isPlaying
                                }
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = if (isPlaying) "Pause" else "Play",
                                    tint = Color.White
                                )
                            }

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

                            // Set wallpaper button
                            ElevatedButton(
                                onClick = { viewModel.setLiveWallpaper() },
                                enabled = !isLoading
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                }
                                Text(stringResource(R.string.action_set_live_wallpaper))
                            }
                        }
                    }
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
                    Text("Live wallpaper not found")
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