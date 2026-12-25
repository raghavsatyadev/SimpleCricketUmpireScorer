@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.library.ui.match_record

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.appkit.components.CelebrationKind
import io.github.raghavsatyadev.appkit.motion.FlyToTargetState
import io.github.raghavsatyadev.appkit.motion.animationsEnabled
import io.github.raghavsatyadev.library.support.components.DarkPreview
import io.github.raghavsatyadev.library.support.components.LightPreview
import io.github.raghavsatyadev.library.support.models.BasicMatchUIDetails
import io.github.raghavsatyadev.library.support.theme.AppTheme
import kotlinx.coroutines.launch

private const val RUNS = 0
private const val WICKETS = 1
private const val BALLS = 2
private const val SIDE = 3

/** Short enough to be over before the next ball; taps are never held back by it. */
private const val FLIGHT_MILLIS = 220

private const val SHAKE_MILLIS = 260

/** A run milestone worth a bigger celebration: 50, 100, 150... */
private const val RUN_MILESTONE = 50

/** Where a scored run or ball flies from (a button) and to (the number it adds to). */
internal enum class ScoreFlyKey {
  RunButton,
  BallButton,
  ExtrasButton,
  Score,
  Overs,
}

/**
 * What the scoring screen plays when the saved score changes. Nothing here runs on a tap alone: the
 * flights, the shake and the celebration all wait for the database to report the new number, so a
 * refused tap (all out, overs done) plays nothing.
 */
@Stable
internal class ScoringMotion {
  /** The button behind the latest run and ball, so each flies from the one that was tapped. */
  var runSource = ScoreFlyKey.RunButton
  var ballSource = ScoreFlyKey.BallButton

  var celebrationTrigger by mutableIntStateOf(0)
  var celebrationKind by mutableStateOf(CelebrationKind.Burst)
  var milestoneRuns by mutableIntStateOf(0)

  private val shake = Animatable(0f)

  /** Moves the score side to side; read in the layer, so a shake never recomposes. */
  val shakeModifier: Modifier = Modifier.graphicsLayer { translationX = shake.value.dp.toPx() }

  /** One short damped shake, starting from wherever the score is now. */
  suspend fun shakeOnce() {
    shake.animateTo(
      targetValue = 0f,
      animationSpec =
        keyframes {
          durationMillis = SHAKE_MILLIS
          -10f at 40
          8f at 95
          -5f at 150
          3f at 205
        },
    )
  }
}

/** Watches the saved score and plays [ScoringMotion] for what was added to it. */
@Composable
internal fun rememberScoringMotion(
  record: BasicMatchUIDetails?,
  hasLoadedFromDb: Boolean,
  flights: FlyToTargetState,
  hapticsEnabled: Boolean,
): ScoringMotion {
  val motion = remember { ScoringMotion() }
  val scope = rememberCoroutineScope()
  val haptic = LocalHapticFeedback.current
  val animate = animationsEnabled()
  val snapshot = record?.let { snapshotOf(it) }
  // Seeded from the first database value and kept across rotation, so reopening or rotating the
  // screen never plays anything.
  var previous by rememberSaveable { mutableStateOf<ArrayList<Int>?>(null) }
  LaunchedEffect(snapshot, hasLoadedFromDb) {
    if (!hasLoadedFromDb || snapshot == null) return@LaunchedEffect
    val before = previous
    previous = snapshot
    // The other side coming in to bat is not a change to anyone's score.
    if (before == null || before[SIDE] != snapshot[SIDE]) return@LaunchedEffect
    val runs = snapshot[RUNS] - before[RUNS]
    val balls = snapshot[BALLS] - before[BALLS]
    val wicket = snapshot[WICKETS] > before[WICKETS]

    if (runs > 0) {
      flights.launch(
        sourceKey = motion.runSource,
        targetKey = ScoreFlyKey.Score,
        maxDurationMillis = FLIGHT_MILLIS,
      ) {
        RunToken(runs)
      }
    }
    if (balls > 0) {
      flights.launch(
        sourceKey = motion.ballSource,
        targetKey = ScoreFlyKey.Overs,
        maxDurationMillis = FLIGHT_MILLIS,
      ) {
        BallToken()
      }
    }
    // Its own job: the next tap restarts this effect and must not freeze the score off centre.
    if (wicket && animate) scope.launch { motion.shakeOnce() }

    // Celebrate events, not taps: a wicket gets a burst, every 50 runs a confetti shower.
    val milestone = snapshot[RUNS] / RUN_MILESTONE > before[RUNS] / RUN_MILESTONE
    if (milestone || wicket) {
      // A milestone outranks a wicket that lands on the same change.
      motion.celebrationKind = if (milestone) CelebrationKind.Shower else CelebrationKind.Burst
      motion.milestoneRuns = snapshot[RUNS] / RUN_MILESTONE * RUN_MILESTONE
      motion.celebrationTrigger++
      if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.Confirm)
    }
  }
  return motion
}

/** Runs, wickets, balls and batting side, or null when the score cannot be read. */
private fun snapshotOf(record: BasicMatchUIDetails): ArrayList<Int>? {
  val runs = record.currentRunsAndWickets.substringBefore('-').trim().toIntOrNull() ?: return null
  return arrayListOf(
    runs,
    record.currentWickets,
    record.currentBalls,
    if (record.isTeam1) 1 else 2,
  )
}

@Composable
private fun RunToken(runs: Int) {
  Box(
    Modifier.background(MaterialTheme.colorScheme.primary, CircleShape)
      .padding(horizontal = 14.dp, vertical = 6.dp)
  ) {
    Text(
      text = "+$runs",
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.ExtraBold,
      color = MaterialTheme.colorScheme.onPrimary,
    )
  }
}

@Composable
private fun BallToken() {
  Box(Modifier.size(18.dp).background(MaterialTheme.colorScheme.tertiary, CircleShape))
}

@Composable
private fun ScoreTokensPreviewContent() {
  Surface {
    Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
      RunToken(1)
      BallToken()
    }
  }
}

@LightPreview
@Composable
private fun ScoreTokensLightPreview() {
  AppTheme(darkTheme = false) { ScoreTokensPreviewContent() }
}

@DarkPreview
@Composable
private fun ScoreTokensDarkPreview() {
  AppTheme(darkTheme = true) { ScoreTokensPreviewContent() }
}
