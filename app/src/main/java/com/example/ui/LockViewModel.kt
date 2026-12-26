package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LockUiState(
  val enteredPin: String = "",
  val isLocked: Boolean = true,
  val isError: Boolean = false,
  val failedAttempts: Int = 0,
  val isPinned: Boolean = false,
)

sealed interface LockEffect {
  data object RequestPin : LockEffect
  data object ReleasePin : LockEffect
}

class LockViewModel : ViewModel() {

  companion object {
    const val PIN_LENGTH = 4
    private const val UNLOCK_CODE = "1102"
    private const val ERROR_RESET_DELAY_MS = 650L
  }

  private val _uiState = MutableStateFlow(LockUiState())
  val uiState: StateFlow<LockUiState> = _uiState.asStateFlow()

  private val _effects = MutableSharedFlow<LockEffect>(extraBufferCapacity = 4)
  val effects: SharedFlow<LockEffect> = _effects.asSharedFlow()

  private var errorResetJob: Job? = null

  fun onDigitPressed(digit: Char) {
    if (!digit.isDigit()) return
    val current = _uiState.value
    if (!current.isLocked || current.isError || current.enteredPin.length >= PIN_LENGTH) {
      return
    }

    val updatedPin = current.enteredPin + digit
    _uiState.update { it.copy(enteredPin = updatedPin) }

    if (updatedPin.length == PIN_LENGTH) {
      verifyPin(updatedPin)
    }
  }

  fun onBackspacePressed() {
    val current = _uiState.value
    if (!current.isLocked || current.isError || current.enteredPin.isEmpty()) return
    _uiState.update { it.copy(enteredPin = it.enteredPin.dropLast(1)) }
  }

  fun onClearPressed() {
    val current = _uiState.value
    if (!current.isLocked) return
    errorResetJob?.cancel()
    _uiState.update { it.copy(enteredPin = "", isError = false) }
  }

  fun onRelockPressed() {
    errorResetJob?.cancel()
    _uiState.update {
      it.copy(
        enteredPin = "",
        isLocked = true,
        isError = false,
      )
    }
    _effects.tryEmit(LockEffect.RequestPin)
  }

  fun onPinStatusUpdated(pinned: Boolean) {
    _uiState.update { it.copy(isPinned = pinned) }
  }

  fun onRequestPinClick() {
    if (_uiState.value.isLocked) {
      _effects.tryEmit(LockEffect.RequestPin)
    }
  }

  private fun verifyPin(pin: String) {
    if (pin == UNLOCK_CODE) {
      errorResetJob?.cancel()
      _uiState.update {
        it.copy(
          enteredPin = "",
          isLocked = false,
          isError = false,
          failedAttempts = 0,
        )
      }
      _effects.tryEmit(LockEffect.ReleasePin)
    } else {
      _uiState.update {
        it.copy(
          isError = true,
          failedAttempts = it.failedAttempts + 1,
        )
      }
      errorResetJob?.cancel()
      errorResetJob =
        viewModelScope.launch {
          delay(ERROR_RESET_DELAY_MS)
          _uiState.update { state ->
            if (state.isError) state.copy(enteredPin = "", isError = false) else state
          }
        }
    }
  }
}
