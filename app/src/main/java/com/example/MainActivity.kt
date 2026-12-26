package com.example

import android.app.ActivityManager
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.KenzLockScreen
import com.example.ui.LockEffect
import com.example.ui.LockViewModel
import com.example.ui.theme.KenzLockTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

  private val viewModel: LockViewModel by viewModels()
  private var lastPinRequestMs = 0L

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    setContent {
      val uiState by viewModel.uiState.collectAsStateWithLifecycle()

      // Prevent back navigation while KENZ LOCK is active.
      BackHandler(enabled = uiState.isLocked) {}

      // Keep screen awake & hide system bars softly while locked.
      LaunchedEffect(uiState.isLocked) {
        updateLockWindowFlags(uiState.isLocked)
      }

      // Listen for explicit pin/unpin commands from ViewModel.
      LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
          when (effect) {
            LockEffect.RequestPin -> triggerLockTask(force = true)
            LockEffect.ReleasePin -> releaseLockTask()
          }
        }
      }

      // Poll lock task mode while locked so the status badge stays accurate if user unpins externally.
      LaunchedEffect(uiState.isLocked) {
        while (uiState.isLocked) {
          viewModel.onPinStatusUpdated(isInLockTaskMode())
          delay(600L)
        }
        viewModel.onPinStatusUpdated(false)
      }

      KenzLockTheme {
        KenzLockScreen(
          uiState = uiState,
          onDigitClick = viewModel::onDigitPressed,
          onBackspaceClick = viewModel::onBackspacePressed,
          onClearClick = viewModel::onClearPressed,
          onRequestPinClick = { triggerLockTask(force = true) },
          onRelockClick = viewModel::onRelockPressed,
          onExitAppClick = {
            releaseLockTask()
            finishAndRemoveTask()
          },
        )
      }
    }
  }

  override fun onStart() {
    super.onStart()
    if (viewModel.uiState.value.isLocked) {
      triggerLockTask(force = false)
    }
  }

  override fun onResume() {
    super.onResume()
    viewModel.onPinStatusUpdated(isInLockTaskMode())
  }

  private fun triggerLockTask(force: Boolean) {
    if (isInLockTaskMode()) {
      viewModel.onPinStatusUpdated(true)
      return
    }
    val now = System.currentTimeMillis()
    if (!force && now - lastPinRequestMs < 3000L) return
    lastPinRequestMs = now
    try {
      startLockTask()
    } catch (_: IllegalStateException) {
      // Ignored if system temporarily disallows lock task
    } catch (_: SecurityException) {
      // Ignored if restricted
    }
    viewModel.onPinStatusUpdated(isInLockTaskMode())
  }

  private fun releaseLockTask() {
    try {
      if (isInLockTaskMode()) {
        stopLockTask()
      }
    } catch (_: IllegalStateException) {
      // Ignored
    }
    viewModel.onPinStatusUpdated(false)
  }

  private fun isInLockTaskMode(): Boolean {
    val am = getSystemService(ActivityManager::class.java) ?: return false
    return am.lockTaskModeState != ActivityManager.LOCK_TASK_MODE_NONE
  }

  override fun onWindowFocusChanged(hasFocus: Boolean) {
    super.onWindowFocusChanged(hasFocus)
    if (hasFocus && viewModel.uiState.value.isLocked) {
      updateLockWindowFlags(true)
    }
  }

  private fun updateLockWindowFlags(locked: Boolean) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
      setShowWhenLocked(locked)
    } else {
      @Suppress("DEPRECATION")
      if (locked) {
        window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED)
      } else {
        window.clearFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED)
      }
    }

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
      val lp = window.attributes
      lp.layoutInDisplayCutoutMode =
        if (locked) WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        else WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_DEFAULT
      window.attributes = lp
    }

    val controller = WindowCompat.getInsetsController(window, window.decorView)
    controller.systemBarsBehavior =
      WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    if (locked) {
      window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
      controller.hide(WindowInsetsCompat.Type.systemBars())
    } else {
      window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
      controller.show(WindowInsetsCompat.Type.systemBars())
    }
  }
}
