package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.RetroBlack
import com.example.ui.theme.RetroWhite
import kotlin.math.roundToInt
import kotlin.random.Random

private data class BouncingWindowState(
  val id: Int,
  val xPx: Float,
  val yPx: Float,
  val vxPxPerSec: Float,
  val vyPxPerSec: Float,
  val invertPhase: Int,
)

private const val MAX_BOUNCING_WINDOWS = 7

@Composable
fun IdiotChaosLayer(
  isError: Boolean,
  modifier: Modifier = Modifier,
) {
  val density = LocalDensity.current
  val windowWidthDp = 178.dp
  val windowHeightDp = 112.dp

  val windows = remember { mutableStateListOf<BouncingWindowState>() }
  var strobeTick by remember { mutableLongStateOf(0L) }

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val maxWidthPx = with(density) { maxWidth.toPx() }
    val maxHeightPx = with(density) { maxHeight.toPx() }
    val cardWidthPx = with(density) { windowWidthDp.toPx() }
    val cardHeightPx = with(density) { windowHeightDp.toPx() }

    LaunchedEffect(maxWidthPx, maxHeightPx) {
      if (windows.isEmpty() && maxWidthPx > cardWidthPx && maxHeightPx > cardHeightPx) {
        val usableW = (maxWidthPx - cardWidthPx).coerceAtLeast(1f)
        val usableH = (maxHeightPx - cardHeightPx).coerceAtLeast(1f)
        windows.addAll(
          listOf(
            BouncingWindowState(
              id = 1,
              xPx = usableW * 0.08f,
              yPx = usableH * 0.06f,
              vxPxPerSec = 260f,
              vyPxPerSec = 220f,
              invertPhase = 0,
            ),
            BouncingWindowState(
              id = 2,
              xPx = usableW * 0.72f,
              yPx = usableH * 0.22f,
              vxPxPerSec = -290f,
              vyPxPerSec = 240f,
              invertPhase = 1,
            ),
            BouncingWindowState(
              id = 3,
              xPx = usableW * 0.18f,
              yPx = usableH * 0.78f,
              vxPxPerSec = 240f,
              vyPxPerSec = -270f,
              invertPhase = 0,
            ),
          )
        )
      }
    }

    LaunchedEffect(maxWidthPx, maxHeightPx, isError) {
      var lastNanos = 0L
      var accumMs = 0f
      while (true) {
        withFrameNanos { frameNanos ->
          if (lastNanos == 0L) {
            lastNanos = frameNanos
            return@withFrameNanos
          }
          val dtSec = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
          lastNanos = frameNanos

          accumMs += dtSec * 1000f
          val strobeIntervalMs = if (isError) 120f else 380f
          if (accumMs >= strobeIntervalMs) {
            accumMs = 0f
            strobeTick++
          }

          val boundX = (maxWidthPx - cardWidthPx).coerceAtLeast(0f)
          val boundY = (maxHeightPx - cardHeightPx).coerceAtLeast(0f)

          for (i in windows.indices) {
            val w = windows[i]
            var nextX = w.xPx + w.vxPxPerSec * dtSec
            var nextY = w.yPx + w.vyPxPerSec * dtSec
            var nextVx = w.vxPxPerSec
            var nextVy = w.vyPxPerSec
            var nextPhase = w.invertPhase

            if (nextX <= 0f) {
              nextX = 0f
              nextVx = kotlin.math.abs(nextVx)
              nextPhase = 1 - nextPhase
            } else if (nextX >= boundX) {
              nextX = boundX
              nextVx = -kotlin.math.abs(nextVx)
              nextPhase = 1 - nextPhase
            }

            if (nextY <= 0f) {
              nextY = 0f
              nextVy = kotlin.math.abs(nextVy)
              nextPhase = 1 - nextPhase
            } else if (nextY >= boundY) {
              nextY = boundY
              nextVy = -kotlin.math.abs(nextVy)
              nextPhase = 1 - nextPhase
            }

            windows[i] =
              w.copy(
                xPx = nextX,
                yPx = nextY,
                vxPxPerSec = nextVx,
                vyPxPerSec = nextVy,
                invertPhase = nextPhase,
              )
          }
        }
      }
    }

    // Subtle edge strobe frame to heighten the retro virus look without blinding the keypad
    val isFrameInverted = (strobeTick % 2L) == 1L
    if (isFrameInverted || isError) {
      Box(
        modifier =
          Modifier
            .fillMaxSize()
            .background(
              if (isError) MaterialTheme.colorScheme.error.copy(alpha = 0.14f)
              else RetroWhite.copy(alpha = 0.06f)
            )
      )
    }

    windows.forEach { win ->
      val inverted = ((win.invertPhase + strobeTick.toInt()) % 2) == 1
      RetroIdiotPopupCard(
        inverted = inverted,
        modifier =
          Modifier
            .offset { IntOffset(win.xPx.roundToInt(), win.yPx.roundToInt()) }
            .size(width = windowWidthDp, height = windowHeightDp)
            .alpha(0.86f),
        onTapAttemptClose = {
          val boundX = (maxWidthPx - cardWidthPx).coerceAtLeast(1f)
          val boundY = (maxHeightPx - cardHeightPx).coerceAtLeast(1f)
          // Reverse clicked card speed and spawn another popup up to MAX_BOUNCING_WINDOWS
          val idx = windows.indexOfFirst { it.id == win.id }
          if (idx >= 0) {
            val current = windows[idx]
            windows[idx] =
              current.copy(
                vxPxPerSec = -current.vxPxPerSec * 1.08f,
                vyPxPerSec = -current.vyPxPerSec * 1.08f,
                invertPhase = 1 - current.invertPhase,
              )
          }
          if (windows.size < MAX_BOUNCING_WINDOWS) {
            val nextId = (windows.maxOfOrNull { it.id } ?: 0) + 1
            windows.add(
              BouncingWindowState(
                id = nextId,
                xPx = Random.nextFloat() * boundX,
                yPx = Random.nextFloat() * boundY,
                vxPxPerSec = if (Random.nextBoolean()) 310f else -310f,
                vyPxPerSec = if (Random.nextBoolean()) 275f else -275f,
                invertPhase = nextId % 2,
              )
            )
          }
        },
      )
    }
  }
}

@Composable
private fun RetroIdiotPopupCard(
  inverted: Boolean,
  onTapAttemptClose: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val bg = if (inverted) RetroBlack else RetroWhite
  val fg = if (inverted) RetroWhite else RetroBlack
  val chromeBg = if (inverted) RetroWhite else RetroBlack
  val chromeFg = if (inverted) RetroBlack else RetroWhite
  val popupDesc = stringResource(R.string.cd_idiot_popup)

  Surface(
    modifier =
      modifier
        .minimumInteractiveComponentSize()
        .semantics { contentDescription = popupDesc }
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = onTapAttemptClose,
        )
        .testTag("idiot_popup_card"),
    shape = RoundedCornerShape(6.dp),
    color = bg,
    border = BorderStroke(2.dp, fg),
    shadowElevation = 6.dp,
  ) {
    Column(modifier = Modifier.fillMaxSize()) {
      // Classic retro title bar
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(22.dp)
            .background(chromeBg)
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = stringResource(R.string.idiot_window_title),
          color = chromeFg,
          fontFamily = FontFamily.Monospace,
          fontSize = 10.sp,
          fontWeight = FontWeight.Bold,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = "_",
            color = chromeFg,
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "×",
            color = chromeFg,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
          )
        }
      }

      Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
      ) {
        Text(
          text = stringResource(R.string.idiot_banner_text),
          color = fg,
          fontFamily = FontFamily.Monospace,
          fontSize = 13.sp,
          fontWeight = FontWeight.ExtraBold,
          textAlign = TextAlign.Center,
          maxLines = 1,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          repeat(3) {
            RetroSmileyFace(color = fg, modifier = Modifier.size(26.dp))
          }
        }
      }
    }
  }
}

@Composable
private fun RetroSmileyFace(
  color: Color,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val stroke = 2.2.dp.toPx()
    val radius = size.minDimension / 2f - stroke
    val center = Offset(size.width / 2f, size.height / 2f)

    // Outer circle
    drawCircle(
      color = color,
      radius = radius,
      center = center,
      style = Stroke(width = stroke),
    )

    // Left & right eyes
    val eyeRadius = (size.minDimension * 0.08f).coerceAtLeast(1.5f)
    drawCircle(
      color = color,
      radius = eyeRadius,
      center = Offset(center.x - radius * 0.36f, center.y - radius * 0.22f),
    )
    drawCircle(
      color = color,
      radius = eyeRadius,
      center = Offset(center.x + radius * 0.36f, center.y - radius * 0.22f),
    )

    // Smile arc
    val arcSize = Size(radius * 1.15f, radius * 0.9f)
    drawArc(
      color = color,
      startAngle = 15f,
      sweepAngle = 150f,
      useCenter = false,
      topLeft = Offset(center.x - arcSize.width / 2f, center.y - arcSize.height * 0.28f),
      size = arcSize,
      style = Stroke(width = stroke, cap = StrokeCap.Round),
    )
  }
}
