package com.example.ui

import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.view.Surface
import android.view.TextureView
import androidx.annotation.RawRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

@Composable
fun LoopingVideoBackground(
  @RawRes rawResId: Int,
  isPlaying: Boolean,
  modifier: Modifier = Modifier,
) {
  val lifecycleOwner = LocalLifecycleOwner.current
  val currentIsPlaying by rememberUpdatedState(isPlaying)
  var isResumed by remember { mutableStateOf(true) }
  var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
  var isPrepared by remember { mutableStateOf(false) }

  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      when (event) {
        Lifecycle.Event.ON_RESUME -> isResumed = true
        Lifecycle.Event.ON_PAUSE -> isResumed = false
        else -> Unit
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose {
      lifecycleOwner.lifecycle.removeObserver(observer)
    }
  }

  DisposableEffect(isPlaying, isResumed, isPrepared, mediaPlayer) {
    val player = mediaPlayer
    if (player != null && isPrepared) {
      try {
        if (isPlaying && isResumed) {
          if (!player.isPlaying) {
            player.start()
          }
        } else {
          if (player.isPlaying) {
            player.pause()
          }
        }
      } catch (_: IllegalStateException) {
        // Ignore transient state errors
      }
    }
    onDispose {}
  }

  AndroidView(
    modifier = modifier,
    factory = { ctx ->
      TextureView(ctx).apply {
        val textureView = this
        surfaceTextureListener =
          object : TextureView.SurfaceTextureListener {
            private var surface: Surface? = null

            override fun onSurfaceTextureAvailable(
              surfaceTexture: SurfaceTexture,
              width: Int,
              height: Int,
            ) {
              val activeSurface = Surface(surfaceTexture)
              surface = activeSurface
              isPrepared = false

              val player =
                MediaPlayer().apply {
                  setAudioAttributes(
                    AudioAttributes.Builder()
                      .setUsage(AudioAttributes.USAGE_MEDIA)
                      .setContentType(AudioAttributes.CONTENT_TYPE_MOVIE)
                      .build()
                  )
                  isLooping = true
                  setOnPreparedListener { mp ->
                    isPrepared = true
                    mp.isLooping = true
                    applyCenterCropTransform(
                      textureView = textureView,
                      videoWidth = mp.videoWidth,
                      videoHeight = mp.videoHeight,
                    )
                    if (currentIsPlaying && isResumed) {
                      mp.start()
                    }
                  }
                  setOnCompletionListener { mp ->
                    // Fallback loop safeguard if device codec ignores isLooping
                    if (currentIsPlaying && isResumed) {
                      try {
                        mp.seekTo(0)
                        mp.start()
                      } catch (_: IllegalStateException) {
                        // Ignore
                      }
                    }
                  }
                  setOnVideoSizeChangedListener { _, vw, vh ->
                    applyCenterCropTransform(
                      textureView = textureView,
                      videoWidth = vw,
                      videoHeight = vh,
                    )
                  }
                  setSurface(activeSurface)
                }

              try {
                ctx.resources.openRawResourceFd(rawResId)?.use { afd ->
                  player.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                }
                player.prepareAsync()
                mediaPlayer = player
              } catch (_: Exception) {
                player.release()
              }
            }

            override fun onSurfaceTextureSizeChanged(
              surfaceTexture: SurfaceTexture,
              width: Int,
              height: Int,
            ) {
              val mp = mediaPlayer ?: return
              if (isPrepared) {
                applyCenterCropTransform(
                  textureView = textureView,
                  videoWidth = mp.videoWidth,
                  videoHeight = mp.videoHeight,
                )
              }
            }

            override fun onSurfaceTextureDestroyed(surfaceTexture: SurfaceTexture): Boolean {
              isPrepared = false
              val mp = mediaPlayer
              mediaPlayer = null
              try {
                mp?.stop()
              } catch (_: IllegalStateException) {
                // Ignore
              }
              mp?.release()
              surface?.release()
              surface = null
              return true
            }

            override fun onSurfaceTextureUpdated(surfaceTexture: SurfaceTexture) = Unit
          }
      }
    },
  )
}

private fun applyCenterCropTransform(
  textureView: TextureView,
  videoWidth: Int,
  videoHeight: Int,
) {
  val viewWidth = textureView.width.toFloat()
  val viewHeight = textureView.height.toFloat()
  if (viewWidth <= 0f || viewHeight <= 0f || videoWidth <= 0 || videoHeight <= 0) return

  val viewRatio = viewWidth / viewHeight
  val videoRatio = videoWidth.toFloat() / videoHeight.toFloat()

  var scaleX = 1f
  var scaleY = 1f
  if (videoRatio > viewRatio) {
    scaleX = videoRatio / viewRatio
  } else {
    scaleY = viewRatio / videoRatio
  }

  val matrix = Matrix()
  matrix.setScale(scaleX, scaleY, viewWidth / 2f, viewHeight / 2f)
  textureView.setTransform(matrix)
}
