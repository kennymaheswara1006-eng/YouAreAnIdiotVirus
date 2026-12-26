package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

@Composable
fun KenzLockScreen(
  uiState: LockUiState,
  onDigitClick: (Char) -> Unit,
  onBackspaceClick: () -> Unit,
  onClearClick: () -> Unit,
  onRequestPinClick: () -> Unit,
  onRelockClick: () -> Unit,
  onExitAppClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val bgPrimary = MaterialTheme.colorScheme.background
  val bgSurface = MaterialTheme.colorScheme.surface
  val accentColor =
    if (uiState.isLocked) {
      if (uiState.isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    } else {
      MaterialTheme.colorScheme.secondary
    }
  val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f)

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(bgPrimary)
  ) {
    if (uiState.isLocked) {
      LoopingVideoBackground(
        rawResId = R.raw.kenz_lock_bg,
        isPlaying = uiState.isLocked,
        modifier = Modifier.fillMaxSize(),
      )
      Box(
        modifier =
          Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                colors =
                  listOf(
                    bgPrimary.copy(alpha = 0.56f),
                    bgPrimary.copy(alpha = 0.36f),
                    bgPrimary.copy(alpha = 0.62f),
                  )
              )
            )
      )
      IdiotChaosLayer(
        isError = uiState.isError,
        modifier = Modifier.fillMaxSize(),
      )
    } else {
      Box(
        modifier =
          Modifier
            .fillMaxSize()
            .drawBehind {
              drawRect(
                brush =
                  Brush.verticalGradient(
                    colors = listOf(bgSurface, bgPrimary),
                    startY = 0f,
                    endY = size.height,
                  )
              )
              drawCircle(
                brush =
                  Brush.radialGradient(
                    colors = listOf(accentColor.copy(alpha = 0.14f), Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.22f),
                    radius = size.minDimension * 0.7f,
                  ),
                center = Offset(size.width * 0.5f, size.height * 0.22f),
                radius = size.minDimension * 0.7f,
              )
              val step = 44.dp.toPx()
              var x = 0f
              while (x <= size.width) {
                drawLine(
                  color = gridColor,
                  start = Offset(x, 0f),
                  end = Offset(x, size.height),
                  strokeWidth = 1f,
                )
                x += step
              }
              var y = 0f
              while (y <= size.height) {
                drawLine(
                  color = gridColor,
                  start = Offset(0f, y),
                  end = Offset(size.width, y),
                  strokeWidth = 1f,
                )
                y += step
              }
            }
      )
    }

    Box(
      modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
      AnimatedContent(
        targetState = uiState.isLocked,
        transitionSpec = {
          (fadeIn(tween(240)) + scaleIn(initialScale = 0.96f, animationSpec = tween(240)))
            .togetherWith(fadeOut(tween(180)) + scaleOut(targetScale = 1.03f, animationSpec = tween(180)))
        },
        label = "lock_state_transition",
      ) { locked ->
      if (locked) {
        LockedVaultContent(
          uiState = uiState,
          onDigitClick = onDigitClick,
          onBackspaceClick = onBackspaceClick,
          onClearClick = onClearClick,
          onRequestPinClick = onRequestPinClick,
        )
      } else {
        UnlockedVaultContent(
          onRelockClick = onRelockClick,
          onExitAppClick = onExitAppClick,
        )
      }
      }
    }
  }
}

@Composable
private fun LockedVaultContent(
  uiState: LockUiState,
  onDigitClick: (Char) -> Unit,
  onBackspaceClick: () -> Unit,
  onClearClick: () -> Unit,
  onRequestPinClick: () -> Unit,
) {
  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val isLandscapeOrWide = maxWidth > 620.dp && maxHeight < 560.dp
    val keySize =
      when {
        maxHeight < 620.dp -> 58.dp
        maxHeight < 740.dp -> 68.dp
        else -> 76.dp
      }
    val keyGap = if (maxHeight < 660.dp) 12.dp else 16.dp

    if (isLandscapeOrWide) {
      Row(
        modifier =
          Modifier
            .fillMaxSize()
            .padding(horizontal = 28.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(32.dp, Alignment.CenterHorizontally),
      ) {
        Column(
          modifier = Modifier.weight(1f),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          LockHeaderSection(uiState = uiState, onRequestPinClick = onRequestPinClick)
        }
        Box(
          modifier = Modifier.weight(1f),
          contentAlignment = Alignment.Center,
        ) {
          NumericPinPad(
            keySize = keySize,
            keyGap = keyGap,
            onDigitClick = onDigitClick,
            onBackspaceClick = onBackspaceClick,
            onClearClick = onClearClick,
          )
        }
      }
    } else {
      Column(
        modifier =
          Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        PinStatusPill(
          isPinned = uiState.isPinned,
          onClick = onRequestPinClick,
        )

        Spacer(modifier = Modifier.height(12.dp))

        LockHeaderSection(
          uiState = uiState,
          onRequestPinClick = onRequestPinClick,
          showStatusPill = false,
        )

        Spacer(modifier = Modifier.height(16.dp))

        NumericPinPad(
          keySize = keySize,
          keyGap = keyGap,
          onDigitClick = onDigitClick,
          onBackspaceClick = onBackspaceClick,
          onClearClick = onClearClick,
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
          text = stringResource(R.string.label_system_keypad),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
        )
      }
    }
  }
}

@Composable
private fun LockHeaderSection(
  uiState: LockUiState,
  onRequestPinClick: () -> Unit,
  showStatusPill: Boolean = true,
) {
  Column(
    modifier = Modifier.widthIn(max = 420.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    if (showStatusPill) {
      PinStatusPill(isPinned = uiState.isPinned, onClick = onRequestPinClick)
      Spacer(modifier = Modifier.height(16.dp))
    }

    val badgeColor by
      animateColorAsState(
        targetValue =
          if (uiState.isError) MaterialTheme.colorScheme.errorContainer
          else MaterialTheme.colorScheme.primaryContainer,
        label = "shield_bg",
      )
    val iconTint by
      animateColorAsState(
        targetValue =
          if (uiState.isError) MaterialTheme.colorScheme.error
          else MaterialTheme.colorScheme.primary,
        label = "shield_tint",
      )

    Surface(
      modifier = Modifier.size(72.dp),
      shape = RoundedCornerShape(22.dp),
      color = badgeColor,
      border = BorderStroke(1.5.dp, iconTint.copy(alpha = 0.55f)),
      tonalElevation = 6.dp,
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = Icons.Filled.Lock,
          contentDescription = stringResource(R.string.cd_lock_shield),
          tint = iconTint,
          modifier = Modifier.size(34.dp),
        )
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    Surface(
      shape = MaterialTheme.shapes.medium,
      color = MaterialTheme.colorScheme.background.copy(alpha = 0.78f),
      border = BorderStroke(1.dp, iconTint.copy(alpha = 0.45f)),
    ) {
      Column(
        modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Text(
          text = stringResource(R.string.lock_title),
          style = MaterialTheme.typography.displaySmall,
          color = MaterialTheme.colorScheme.onBackground,
          textAlign = TextAlign.Center,
          modifier = Modifier.testTag("kenz_lock_title"),
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
          text = stringResource(R.string.lock_subtitle),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
      }
    }

    Spacer(modifier = Modifier.height(18.dp))

    PinDotsIndicator(
      filledCount = uiState.enteredPin.length,
      totalCount = LockViewModel.PIN_LENGTH,
      isError = uiState.isError,
    )

    Spacer(modifier = Modifier.height(10.dp))

    Box(
      modifier = Modifier.height(22.dp),
      contentAlignment = Alignment.Center,
    ) {
      androidx.compose.animation.AnimatedVisibility(
        visible = uiState.isError,
        enter = fadeIn(tween(120)),
        exit = fadeOut(tween(180)),
      ) {
        Text(
          text = stringResource(R.string.pin_error_wrong),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.error,
          modifier = Modifier.testTag("pin_error_text"),
        )
      }
    }
  }
}

@Composable
private fun PinStatusPill(
  isPinned: Boolean,
  onClick: () -> Unit,
) {
  val pillColor =
    if (isPinned) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f)
    else MaterialTheme.colorScheme.surfaceVariant
  val borderColor =
    if (isPinned) MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
    else MaterialTheme.colorScheme.outline
  val contentTint =
    if (isPinned) MaterialTheme.colorScheme.primary
    else MaterialTheme.colorScheme.onSurfaceVariant

  Surface(
    onClick = onClick,
    shape = CircleShape,
    color = pillColor,
    border = BorderStroke(1.dp, borderColor),
    modifier = Modifier.minimumInteractiveComponentSize().testTag("pin_status_badge"),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Icon(
        imageVector = if (isPinned) Icons.Filled.Shield else Icons.Filled.PushPin,
        contentDescription = null,
        tint = contentTint,
        modifier = Modifier.size(16.dp),
      )
      Text(
        text =
          stringResource(
            if (isPinned) R.string.pin_status_pinned else R.string.pin_status_unpinned
          ),
        style = MaterialTheme.typography.labelMedium,
        color = contentTint,
      )
    }
  }
}

@Composable
private fun PinDotsIndicator(
  filledCount: Int,
  totalCount: Int,
  isError: Boolean,
) {
  val shakeOffset = remember { Animatable(0f) }
  val haptic = LocalHapticFeedback.current

  LaunchedEffect(isError) {
    if (isError) {
      haptic.performHapticFeedback(HapticFeedbackType.LongPress)
      val offsets = listOf(-20f, 20f, -14f, 14f, -7f, 7f, 0f)
      for (target in offsets) {
        shakeOffset.animateTo(target, animationSpec = tween(42, easing = FastOutSlowInEasing))
      }
    } else {
      shakeOffset.snapTo(0f)
    }
  }

  val pinDotDescription = stringResource(R.string.cd_pin_dot)

  Row(
    modifier =
      Modifier
        .graphicsLayer { translationX = shakeOffset.value }
        .semantics { contentDescription = "$pinDotDescription: $filledCount / $totalCount" }
        .testTag("pin_dots_row"),
    horizontalArrangement = Arrangement.spacedBy(18.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    repeat(totalCount) { index ->
      val isFilled = index < filledCount
      val scale by
        animateFloatAsState(
          targetValue = if (isFilled) 1.18f else 1f,
          animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
          label = "dot_scale_$index",
        )
      val dotColor by
        animateColorAsState(
          targetValue =
            when {
              isError -> MaterialTheme.colorScheme.error
              isFilled -> MaterialTheme.colorScheme.primary
              else -> Color.Transparent
            },
          label = "dot_color_$index",
        )
      val borderColor by
        animateColorAsState(
          targetValue =
            when {
              isError -> MaterialTheme.colorScheme.error
              isFilled -> MaterialTheme.colorScheme.primary
              else -> MaterialTheme.colorScheme.outline
            },
          label = "dot_border_$index",
        )

      Surface(
        modifier = Modifier.size(18.dp).graphicsLayer {
          scaleX = scale
          scaleY = scale
        },
        shape = CircleShape,
        color = dotColor,
        border = BorderStroke(2.dp, borderColor),
      ) {}
    }
  }
}

@Composable
private fun NumericPinPad(
  keySize: Dp,
  keyGap: Dp,
  onDigitClick: (Char) -> Unit,
  onBackspaceClick: () -> Unit,
  onClearClick: () -> Unit,
) {
  val rows =
    listOf(
      listOf('1', '2', '3'),
      listOf('4', '5', '6'),
      listOf('7', '8', '9'),
    )

  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(keyGap),
  ) {
    rows.forEach { rowDigits ->
      Row(horizontalArrangement = Arrangement.spacedBy(keyGap)) {
        rowDigits.forEach { digit ->
          DigitPadButton(
            digit = digit,
            size = keySize,
            onClick = { onDigitClick(digit) },
          )
        }
      }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(keyGap)) {
      ActionPadButton(
        size = keySize,
        testTag = "pin_key_clear",
        contentDescription = stringResource(R.string.cd_clear),
        onClick = onClearClick,
      ) {
        Text(
          text = stringResource(R.string.label_clear),
          style = MaterialTheme.typography.labelMedium.copy(fontSize = 14.sp),
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      DigitPadButton(
        digit = '0',
        size = keySize,
        onClick = { onDigitClick('0') },
      )

      ActionPadButton(
        size = keySize,
        testTag = "pin_key_backspace",
        contentDescription = stringResource(R.string.cd_backspace),
        onClick = onBackspaceClick,
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Filled.Backspace,
          contentDescription = stringResource(R.string.cd_backspace),
          tint = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.size(22.dp),
        )
      }
    }
  }
}

@Composable
private fun DigitPadButton(
  digit: Char,
  size: Dp,
  onClick: () -> Unit,
) {
  val haptic = LocalHapticFeedback.current
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by
    animateFloatAsState(
      targetValue = if (isPressed) 0.92f else 1f,
      animationSpec = spring(stiffness = Spring.StiffnessHigh),
      label = "digit_press_$digit",
    )
  val containerColor by
    animateColorAsState(
      targetValue =
        if (isPressed) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.94f)
        else MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.86f),
      label = "digit_bg_$digit",
    )
  val borderColor by
    animateColorAsState(
      targetValue =
        if (isPressed) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.outline,
      label = "digit_border_$digit",
    )

  Surface(
    modifier =
      Modifier
        .minimumInteractiveComponentSize()
        .size(size)
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
        }
        .clip(CircleShape)
        .clickable(
          interactionSource = interactionSource,
          indication = androidx.compose.material3.ripple(bounded = true),
          onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
          },
        )
        .testTag("pin_key_$digit"),
    shape = CircleShape,
    color = containerColor,
    border = BorderStroke(1.2.dp, borderColor),
    tonalElevation = 4.dp,
  ) {
    Box(contentAlignment = Alignment.Center) {
      Text(
        text = digit.toString(),
        fontSize = 26.sp,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}

@Composable
private fun ActionPadButton(
  size: Dp,
  testTag: String,
  contentDescription: String,
  onClick: () -> Unit,
  content: @Composable () -> Unit,
) {
  val haptic = LocalHapticFeedback.current
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by
    animateFloatAsState(
      targetValue = if (isPressed) 0.92f else 1f,
      animationSpec = spring(stiffness = Spring.StiffnessHigh),
      label = "action_press_$testTag",
    )

  Surface(
    modifier =
      Modifier
        .minimumInteractiveComponentSize()
        .size(size)
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
        }
        .clip(CircleShape)
        .semantics { this.contentDescription = contentDescription }
        .clickable(
          interactionSource = interactionSource,
          indication = androidx.compose.material3.ripple(bounded = true),
          onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
          },
        )
        .testTag(testTag),
    shape = CircleShape,
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.86f),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.85f)),
  ) {
    Box(contentAlignment = Alignment.Center) { content() }
  }
}

@Composable
private fun UnlockedVaultContent(
  onRelockClick: () -> Unit,
  onExitAppClick: () -> Unit,
) {
  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .padding(24.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      modifier = Modifier.fillMaxWidth().widthIn(max = 420.dp),
      shape = MaterialTheme.shapes.large,
      color = MaterialTheme.colorScheme.surfaceVariant,
      border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)),
      tonalElevation = 8.dp,
    ) {
      Column(
        modifier = Modifier.padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Surface(
          modifier = Modifier.size(76.dp),
          shape = CircleShape,
          color = MaterialTheme.colorScheme.secondaryContainer,
          border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Filled.LockOpen,
              contentDescription = stringResource(R.string.cd_unlocked_shield),
              tint = MaterialTheme.colorScheme.secondary,
              modifier = Modifier.size(36.dp),
            )
          }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
          text = stringResource(R.string.pin_unlocked_title),
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.secondary,
          textAlign = TextAlign.Center,
          modifier = Modifier.testTag("unlocked_title"),
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
          text = stringResource(R.string.pin_unlocked_subtitle),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(28.dp))

        Button(
          onClick = onRelockClick,
          modifier = Modifier.fillMaxWidth().height(54.dp).testTag("relock_button"),
          shape = MaterialTheme.shapes.medium,
          colors =
            ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
        ) {
          Icon(
            imageVector = Icons.Filled.Lock,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = stringResource(R.string.action_relock),
            style = MaterialTheme.typography.titleMedium,
          )
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
          onClick = onExitAppClick,
          modifier = Modifier.fillMaxWidth().height(54.dp).testTag("exit_app_button"),
          shape = MaterialTheme.shapes.medium,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = stringResource(R.string.action_exit_app),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }
    }
  }
}
