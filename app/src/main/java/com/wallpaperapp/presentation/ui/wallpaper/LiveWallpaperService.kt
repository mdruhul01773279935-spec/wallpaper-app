package com.wallpaperapp.presentation.ui.wallpaper

import android.content.SharedPreferences
import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.video.VideoProcessor

class LiveWallpaperService : WallpaperService() {

    override fun onCreateEngine(): Engine {
        return LiveWallpaperEngine()
    }

    private inner class LiveWallpaperEngine : Engine() {
        private var exoPlayer: ExoPlayer? = null
        private var isVisible = false
        private var sharedPrefs: SharedPreferences? = null

        override fun onCreate(surfaceHolder: SurfaceHolder?) {
            super.onCreate(surfaceHolder)
            sharedPrefs = getSharedPreferences("live_wallpaper", MODE_PRIVATE)
        }

        override fun onSurfaceCreated(holder: SurfaceHolder?) {
            super.onSurfaceCreated(holder)
            initializePlayer()
        }

        override fun onSurfaceChanged(
            holder: SurfaceHolder?,
            format: Int,
            width: Int,
            height: Int
        ) {
            super.onSurfaceChanged(holder, format, width, height)
            exoPlayer?.setVideoSurfaceHolder(holder)
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder?) {
            super.onSurfaceDestroyed(holder)
            releasePlayer()
        }

        override fun onVisibilityChanged(visible: Boolean) {
            isVisible = visible
            if (visible) {
                exoPlayer?.play()
            } else {
                exoPlayer?.pause()
            }
        }

        override fun onDestroy() {
            super.onDestroy()
            releasePlayer()
        }

        private fun initializePlayer() {
            if (exoPlayer == null) {
                exoPlayer = ExoPlayer.Builder(this@LiveWallpaperService).build().apply {
                    repeatMode = Player.REPEAT_MODE_ONE
                    volume = 0f // Wallpapers should be silent
                    
                    // Get video URL from shared preferences
                    val videoUrl = sharedPrefs?.getString("current_video_url", null)
                    if (!videoUrl.isNullOrEmpty()) {
                        val mediaItem = MediaItem.fromUri(videoUrl)
                        setMediaItem(mediaItem)
                        prepare()
                        
                        if (isVisible) {
                            play()
                        }
                    }
                    
                    addListener(object : Player.Listener {
                        override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                            // Handle playback errors
                            // You might want to fallback to a default video or image
                        }
                        
                        override fun onPlaybackStateChanged(playbackState: Int) {
                            when (playbackState) {
                                Player.STATE_READY -> {
                                    // Video is ready to play
                                    if (isVisible) {
                                        play()
                                    }
                                }
                                Player.STATE_ENDED -> {
                                    // This shouldn't happen with REPEAT_MODE_ONE, but just in case
                                    seekTo(0)
                                    if (isVisible) {
                                        play()
                                    }
                                }
                            }
                        }
                    })
                    
                    // Set video surface
                    setVideoSurfaceHolder(surfaceHolder)
                }
            }
        }

        private fun releasePlayer() {
            exoPlayer?.release()
            exoPlayer = null
        }

        // Handle user interactions
        override fun onTouchEvent(event: android.view.MotionEvent?) {
            super.onTouchEvent(event)
            // You can handle touch events here if needed
            // For example, pause/play on double tap
        }

        // Handle wallpaper settings
        fun updateVideo(videoUrl: String) {
            exoPlayer?.let { player ->
                val mediaItem = MediaItem.fromUri(videoUrl)
                player.setMediaItem(mediaItem)
                player.prepare()
                if (isVisible) {
                    player.play()
                }
            }
        }
    }
}