@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.library.ui.onboarding

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.appkit.components.rememberAppHaptics
import io.github.raghavsatyadev.appkit.motion.animationsEnabled
import io.github.raghavsatyadev.library.support.components.DarkPreview
import io.github.raghavsatyadev.library.support.components.LightPreview
import io.github.raghavsatyadev.library.support.preferences.CricketFormatStyle
import io.github.raghavsatyadev.library.support.theme.AppTheme
import kotlin.math.PI
import kotlin.math.sin

/**
 * Custom animated Canvas cricket pitch, arcing ball delivery, stumps, and 6-ball over strip. Adapts
 * its accent label and cadence to the chosen [style] and [oversLabel].
 */
@Composable
fun CricketPitchOverGraphic(
  style: CricketFormatStyle,
  modifier: Modifier = Modifier,
  oversLabel: String? = null,
  showTag: Boolean = true,
) {
  val colors = MaterialTheme.colorScheme
  val motionOn = animationsEnabled()
  val deliveryPhase =
    if (motionOn) {
      val transition = rememberInfiniteTransition(label = "pitchDelivery")
      val value by
        transition.animateFloat(
          initialValue = 0f,
          targetValue = 1f,
          animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing)),
          label = "ballArc",
        )
      value
    } else {
      0.55f
    }

  val pulse =
    if (motionOn) {
      val transition = rememberInfiniteTransition(label = "pitchPulse")
      val value by
        transition.animateFloat(
          initialValue = 0f,
          targetValue = 1f,
          animationSpec =
            infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Reverse),
          label = "stumpGlow",
        )
      value
    } else {
      0.5f
    }

  val sampleBalls = listOf("1", "4", "•", "6", "W", "2")
  val activeBallIndex =
    ((deliveryPhase * sampleBalls.size).toInt()).coerceIn(0, sampleBalls.lastIndex)

  Box(modifier = modifier.fillMaxSize()) {
    Canvas(modifier = Modifier.fillMaxSize().padding(bottom = 34.dp)) {
      val w = size.width
      val h = size.height
      val cx = w / 2f
      val cy = h * 0.50f

      // Stylized outfield oval
      val ovalW = w * 0.86f
      val ovalH = h * 0.78f
      drawOval(
        brush =
          Brush.radialGradient(
            colors =
              listOf(
                colors.primary.copy(alpha = 0.22f + 0.06f * pulse),
                colors.primaryContainer.copy(alpha = 0.14f),
                Color.Transparent,
              ),
            center = Offset(cx, cy),
            radius = ovalW * 0.55f,
          ),
        topLeft = Offset(cx - ovalW / 2f, cy - ovalH / 2f),
        size = Size(ovalW, ovalH),
      )
      drawOval(
        color = colors.primary.copy(alpha = 0.35f),
        topLeft = Offset(cx - ovalW / 2f, cy - ovalH / 2f),
        size = Size(ovalW, ovalH),
        style = Stroke(width = 2.dp.toPx()),
      )

      // 30-yard inner circle
      val innerW = ovalW * 0.56f
      val innerH = ovalH * 0.56f
      drawOval(
        color = colors.outline.copy(alpha = 0.28f),
        topLeft = Offset(cx - innerW / 2f, cy - innerH / 2f),
        size = Size(innerW, innerH),
        style = Stroke(width = 1.2.dp.toPx()),
      )

      // Central pitch strip
      val pitchW = w * 0.44f
      val pitchH = h * 0.24f
      val pitchLeft = cx - pitchW / 2f
      val pitchTop = cy - pitchH / 2f
      drawRoundRect(
        color = colors.surfaceContainerHighest.copy(alpha = 0.85f),
        topLeft = Offset(pitchLeft, pitchTop),
        size = Size(pitchW, pitchH),
        cornerRadius = CornerRadius(8.dp.toPx()),
      )
      drawRoundRect(
        color = colors.primary.copy(alpha = 0.5f),
        topLeft = Offset(pitchLeft, pitchTop),
        size = Size(pitchW, pitchH),
        cornerRadius = CornerRadius(8.dp.toPx()),
        style = Stroke(width = 1.5.dp.toPx()),
      )

      // Popping creases at both ends
      val creaseInset = pitchW * 0.16f
      drawLine(
        color = colors.onSurface.copy(alpha = 0.65f),
        start = Offset(pitchLeft + creaseInset, pitchTop + 4.dp.toPx()),
        end = Offset(pitchLeft + creaseInset, pitchTop + pitchH - 4.dp.toPx()),
        strokeWidth = 2.dp.toPx(),
        cap = StrokeCap.Round,
      )
      drawLine(
        color = colors.onSurface.copy(alpha = 0.65f),
        start = Offset(pitchLeft + pitchW - creaseInset, pitchTop + 4.dp.toPx()),
        end = Offset(pitchLeft + pitchW - creaseInset, pitchTop + pitchH - 4.dp.toPx()),
        strokeWidth = 2.dp.toPx(),
        cap = StrokeCap.Round,
      )

      // Three stumps at striker's end (right)
      val stumpX = pitchLeft + pitchW - creaseInset * 0.45f
      val stumpTop = cy - 11.dp.toPx()
      val stumpBottom = cy + 11.dp.toPx()
      for (offset in listOf(-4f, 0f, 4f)) {
        drawLine(
          color = colors.tertiary,
          start = Offset(stumpX + offset.dp.toPx(), stumpTop),
          end = Offset(stumpX + offset.dp.toPx(), stumpBottom),
          strokeWidth = 2.2.dp.toPx(),
          cap = StrokeCap.Round,
        )
      }

      // Arcing cricket ball trajectory from bowler's end to striker's end
      val startX = pitchLeft + creaseInset * 0.7f
      val endX = stumpX - 6.dp.toPx()
      val midX = (startX + endX) / 2f
      val arcLift = h * 0.20f
      val arcPath =
        Path().apply {
          moveTo(startX, cy)
          quadraticTo(midX, cy - arcLift, endX, cy)
        }
      drawPath(
        path = arcPath,
        color = colors.tertiary.copy(alpha = 0.35f),
        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
      )

      // Animated ball along trajectory
      val t = deliveryPhase
      val inv = 1f - t
      val bx = inv * inv * startX + 2f * inv * t * midX + t * t * endX
      val by = inv * inv * cy + 2f * inv * t * (cy - arcLift) + t * t * cy
      val ballR = (6.5f + sin(t * PI).toFloat() * 2.5f).dp.toPx()

      drawCircle(
        color = colors.tertiary.copy(alpha = 0.25f),
        radius = ballR * 1.75f,
        center = Offset(bx, by),
      )
      drawCircle(color = colors.tertiary, radius = ballR, center = Offset(bx, by))
      // Crisp white stitch line on the ball
      drawLine(
        color = colors.onTertiary.copy(alpha = 0.9f),
        start = Offset(bx - ballR * 0.45f, by - ballR * 0.35f),
        end = Offset(bx + ballR * 0.45f, by + ballR * 0.35f),
        strokeWidth = 1.5.dp.toPx(),
        cap = StrokeCap.Round,
      )
    }

    // Top-left format pill, off in short stages where it would cover the ball
    if (showTag) {
      Surface(
        modifier = Modifier.align(Alignment.TopStart).padding(10.dp),
        shape = RoundedCornerShape(999.dp),
        color = colors.surface.copy(alpha = 0.88f),
      ) {
        val badgeText =
          if (oversLabel != null) "${style.shortLabel} • $oversLabel" else style.shortLabel
        Text(
          text = badgeText,
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.SemiBold,
          color = colors.primary,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
        )
      }
    }

    // Bottom 6-ball over counter strip
    Row(
      modifier =
        Modifier.align(Alignment.BottomCenter)
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 6.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      sampleBalls.forEachIndexed { index, label ->
        val isActive = index == activeBallIndex
        val bg =
          when {
            label == "W" && isActive -> colors.error
            label == "W" -> colors.errorContainer
            isActive -> colors.primary
            label == "4" || label == "6" -> colors.tertiaryContainer
            else -> colors.surfaceContainerHigh
          }
        val fg =
          when {
            label == "W" && isActive -> colors.onError
            label == "W" -> colors.onErrorContainer
            isActive -> colors.onPrimary
            label == "4" || label == "6" -> colors.onTertiaryContainer
            else -> colors.onSurfaceVariant
          }
        Box(
          modifier = Modifier.size(if (isActive) 30.dp else 26.dp).clip(CircleShape).background(bg),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = fg,
          )
        }
      }
    }
  }
}

private data class DemoBallEvent(
  val label: String,
  val runs: Int,
  val wicket: Int = 0,
  val legalBall: Boolean = true,
)

/**
 * Interactive 1-tap scoring demo embedded in the onboarding walkthrough so users can try runs,
 * extras, wickets, and instant undo before their first match.
 */
@Composable
fun InteractiveScoringPreviewCard(modifier: Modifier = Modifier) {
  val colors = MaterialTheme.colorScheme
  val haptics = rememberAppHaptics()
  val events = remember {
    mutableStateListOf(
      DemoBallEvent("1", runs = 1),
      DemoBallEvent("4", runs = 4),
      DemoBallEvent("•", runs = 0),
    )
  }

  val totalRuns = events.sumOf { it.runs }
  val totalWickets = events.sumOf { it.wicket }
  val legalBalls = events.count { it.legalBall }
  val oversText = "${legalBalls / 6}.${legalBalls % 6}"

  Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column {
        Text(
          text = "Live Demo Scoreboard",
          style = MaterialTheme.typography.labelMedium,
          color = colors.onSurfaceVariant,
        )
        Text(
          text = "$totalRuns-$totalWickets",
          style = MaterialTheme.typography.headlineMedium,
          fontWeight = FontWeight.Bold,
          color = colors.onSurface,
        )
      }
      Surface(shape = RoundedCornerShape(14.dp), color = colors.primaryContainer) {
        Text(
          text = "$oversText ov",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.SemiBold,
          color = colors.onPrimaryContainer,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
      }
    }

    // Recent balls trail
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      val visible = events.takeLast(6)
      if (visible.isEmpty()) {
        Text(
          text = "Tap any scoring button below to log a ball",
          style = MaterialTheme.typography.bodySmall,
          color = colors.onSurfaceVariant,
        )
      } else {
        visible.forEach { ev ->
          val chipBg =
            when {
              ev.wicket > 0 -> colors.errorContainer
              ev.runs >= 4 -> colors.tertiaryContainer
              !ev.legalBall -> colors.secondaryContainer
              else -> colors.surfaceContainerHigh
            }
          val chipFg =
            when {
              ev.wicket > 0 -> colors.onErrorContainer
              ev.runs >= 4 -> colors.onTertiaryContainer
              !ev.legalBall -> colors.onSecondaryContainer
              else -> colors.onSurface
            }
          Box(
            modifier =
              Modifier.clip(RoundedCornerShape(999.dp))
                .background(chipBg)
                .padding(horizontal = 9.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = ev.label,
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.SemiBold,
              color = chipFg,
            )
          }
        }
      }
    }

    // Interactive scoring buttons
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      FilledTonalButton(
        onClick = {
          haptics.tick()
          events.add(DemoBallEvent("1", runs = 1))
        },
        shapes = ButtonDefaults.shapes(),
        modifier = Modifier.weight(1f),
      ) {
        Text("+1")
      }
      FilledTonalButton(
        onClick = {
          haptics.confirm()
          events.add(DemoBallEvent("4", runs = 4))
        },
        shapes = ButtonDefaults.shapes(),
        modifier = Modifier.weight(1f),
      ) {
        Text("+4")
      }
      FilledTonalButton(
        onClick = {
          haptics.confirm()
          events.add(DemoBallEvent("6", runs = 6))
        },
        shapes = ButtonDefaults.shapes(),
        modifier = Modifier.weight(1f),
      ) {
        Text("+6")
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      OutlinedButton(
        onClick = {
          haptics.tick()
          events.add(DemoBallEvent("Wd", runs = 1, legalBall = false))
        },
        shapes = ButtonDefaults.shapes(),
        modifier = Modifier.weight(1f),
      ) {
        Text("Wide")
      }
      OutlinedButton(
        onClick = {
          haptics.confirm()
          events.add(DemoBallEvent("W", runs = 0, wicket = 1))
        },
        shapes = ButtonDefaults.shapes(),
        modifier = Modifier.weight(1f),
      ) {
        Text("Wicket")
      }
      OutlinedButton(
        onClick = {
          haptics.tick()
          if (events.isNotEmpty()) events.removeAt(events.lastIndex)
        },
        enabled = events.isNotEmpty(),
        shapes = ButtonDefaults.shapes(),
        modifier = Modifier.weight(1f),
      ) {
        Text("Undo")
      }
    }
  }
}

@LightPreview
@Composable
private fun CricketPitchOverGraphicLightPreview() {
  AppTheme(darkTheme = false) {
    CricketPitchOverGraphic(
      style = CricketFormatStyle.GULLY_BOX,
      oversLabel = "6 ov",
      modifier = Modifier.fillMaxWidth().height(200.dp),
    )
  }
}

@DarkPreview
@Composable
private fun InteractiveScoringPreviewDarkPreview() {
  AppTheme(darkTheme = true) {
    Surface(modifier = Modifier.padding(16.dp)) {
      InteractiveScoringPreviewCard(modifier = Modifier.fillMaxWidth().padding(14.dp))
    }
  }
}
