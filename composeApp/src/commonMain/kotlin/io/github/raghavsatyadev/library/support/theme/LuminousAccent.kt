package io.github.raghavsatyadev.library.support.theme

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * Pure multiplatform HSV hue-shift + lightness lift so bright highlights shift ±10–20° into a
 * neighboring spectrum instead of turning into a flat chalky tint.
 */
fun Color.hueShiftedLuminance(hueDeltaDegrees: Float = 16f, lightnessLift: Float = 0.10f): Color {
  val r = red
  val g = green
  val b = blue
  val maxC = max(r, max(g, b))
  val minC = min(r, min(g, b))
  val delta = maxC - minC

  var h =
    when {
      delta == 0f -> 0f
      maxC == r -> 60f * (((g - b) / delta) % 6f)
      maxC == g -> 60f * (((b - r) / delta) + 2f)
      else -> 60f * (((r - g) / delta) + 4f)
    }
  if (h < 0f) h += 360f
  val s = if (maxC == 0f) 0f else (delta / maxC)
  val v = maxC

  val nh = (h + hueDeltaDegrees + 360f) % 360f
  val ns = (s * 0.90f).coerceIn(0f, 1f)
  val nv = (v + lightnessLift).coerceIn(0f, 1f)

  val c = nv * ns
  val x = c * (1f - kotlin.math.abs((nh / 60f) % 2f - 1f))
  val m = nv - c
  val (nr, ng, nb) =
    when {
      nh < 60f -> Triple(c, x, 0f)
      nh < 120f -> Triple(x, c, 0f)
      nh < 180f -> Triple(0f, c, x)
      nh < 240f -> Triple(0f, x, c)
      nh < 300f -> Triple(x, 0f, c)
      else -> Triple(c, 0f, x)
    }
  return Color(
    red = (nr + m).coerceIn(0f, 1f),
    green = (ng + m).coerceIn(0f, 1f),
    blue = (nb + m).coerceIn(0f, 1f),
    alpha = alpha,
  )
}

/**
 * Calm hue-shifted luminous accent for live/in-progress innings surfaces. Uses SCUS's own domain
 * seed hue (pitch emerald -> warm sunlit neighbor) and is strictly gated by [animationsEnabled].
 */
fun Modifier.luminousLiveAccent(
  active: Boolean,
  seedColor: Color,
  cornerRadius: Dp = 24.dp,
  strokeWidth: Dp = 1.5.dp,
): Modifier = composed {
  if (!active) return@composed this
  val animate = animationsEnabled()
  val warmNeighbor = remember(seedColor) { seedColor.hueShiftedLuminance(16f, 0.12f) }
  val deepNeighbor = remember(seedColor) { seedColor.hueShiftedLuminance(-14f, 0.04f) }

  val phase =
    if (animate) {
      val transition = rememberInfiniteTransition(label = "scus_live_accent")
      val value by
        transition.animateFloat(
          initialValue = 0f,
          targetValue = (2.0 * PI).toFloat(),
          animationSpec =
            infiniteRepeatable(
              animation = tween(durationMillis = 4200, easing = LinearEasing),
              repeatMode = RepeatMode.Restart,
            ),
          label = "scus_live_phase",
        )
      value
    } else {
      0.7f
    }

  drawWithCache {
    val strokePx = strokeWidth.toPx()
    val halfStroke = strokePx * 0.5f
    val cornerPx = cornerRadius.toPx()
    val fillCorner = CornerRadius(cornerPx, cornerPx)
    val strokeCorner =
      CornerRadius(
        (cornerPx - halfStroke).coerceAtLeast(0f),
        (cornerPx - halfStroke).coerceAtLeast(0f),
      )
    val stroke = Stroke(width = strokePx)
    val strokeTopLeft = Offset(halfStroke, halfStroke)
    val strokeSize =
      Size(
        (size.width - strokePx).coerceAtLeast(0f),
        (size.height - strokePx).coerceAtLeast(0f),
      )

    onDrawWithContent {
      val dx = cos(phase) * size.width * 0.42f
      val dy = sin(phase) * size.height * 0.42f
      val center = Offset(size.width * 0.5f, size.height * 0.5f)
      val start = Offset(center.x - dx, center.y - dy)
      val end = Offset(center.x + dx, center.y + dy)

      drawRoundRect(
        brush =
          Brush.linearGradient(
            colors =
              listOf(
                seedColor.copy(alpha = 0.09f),
                warmNeighbor.copy(alpha = 0.06f),
                Color.Transparent,
              ),
            start = start,
            end = end,
          ),
        cornerRadius = fillCorner,
      )

      drawContent()

      drawRoundRect(
        brush =
          Brush.linearGradient(
            colors =
              listOf(
                warmNeighbor.copy(alpha = 0.72f),
                seedColor.copy(alpha = 0.55f),
                deepNeighbor.copy(alpha = 0.28f),
              ),
            start = start,
            end = end,
          ),
        topLeft = strokeTopLeft,
        size = strokeSize,
        cornerRadius = strokeCorner,
        style = stroke,
      )
    }
  }
}
