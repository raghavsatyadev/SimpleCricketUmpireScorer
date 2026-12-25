@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.library.ui.match_record

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.appkit.motion.flySource
import io.github.raghavsatyadev.library.support.components.DarkPreview
import io.github.raghavsatyadev.library.support.components.LightPreview
import io.github.raghavsatyadev.library.support.components.firstInningSampleDetails
import io.github.raghavsatyadev.library.support.components.screenChrome
import io.github.raghavsatyadev.library.support.models.BasicMatchUIDetails
import io.github.raghavsatyadev.library.support.preferences.ExtrasRule
import io.github.raghavsatyadev.library.support.theme.AppMotion
import io.github.raghavsatyadev.library.support.theme.AppTheme

/**
 * Two-pane scoring layout for compact-height (landscape) screens: live scoreboard on the left and
 * extras + tally deck on the right, each independently scrollable so controls are never clipped.
 */
@Composable
internal fun MatchRecordLandscapeLayout(
  record: BasicMatchUIDetails,
  matchId: String,
  lastWasUndo: Boolean,
  slide: FiniteAnimationSpec<IntOffset>,
  fade: FiniteAnimationSpec<Float>,
  animate: Boolean,
  extrasRule: ExtrasRule,
  canAddWicket: Boolean,
  canAddBall: Boolean,
  add: (() -> Unit) -> Unit,
  undo: (() -> Unit) -> Unit,
  onShowEditOversDialog: () -> Unit,
  onScorePositioned: (Offset) -> Unit,
  onExtra: (ExtrasRule) -> Unit,
  onSetWicket: (shouldAdd: Boolean) -> Unit,
  onSetBall: (balls: Int, shouldAdd: Boolean) -> Unit,
  onSetRun: (runs: Int, shouldAdd: Boolean) -> Unit,
  modifier: Modifier = Modifier,
  scoreModifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxSize(),
    horizontalArrangement = Arrangement.spacedBy(16.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(
      modifier =
        Modifier.weight(1f)
          .fillMaxHeight()
          .verticalScroll(rememberScrollState())
          .padding(vertical = 4.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
    ) {
      MatchHeader(record = record, matchId = matchId, modifier = Modifier.fillMaxWidth())
      MatchScore(
        record = record,
        matchId = matchId,
        lastWasUndo = lastWasUndo,
        slide = slide,
        fade = fade,
        animate = animate,
        isInningsOver = !canAddWicket || !canAddBall,
        showEditOversDialog = onShowEditOversDialog,
        onScorePositioned = onScorePositioned,
        modifier = scoreModifier.fillMaxWidth(),
      )
      MatchRates(record = record, modifier = Modifier.fillMaxWidth().screenChrome())
    }

    Column(
      modifier =
        Modifier.weight(1f)
          .fillMaxHeight()
          .verticalScroll(rememberScrollState())
          .padding(vertical = 4.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
    ) {
      ExtrasButton(
        rule = extrasRule,
        canAddBall = canAddBall,
        onClick = { add { onExtra(extrasRule) } },
        modifier = Modifier.fillMaxWidth().screenChrome().flySource(ScoreFlyKey.ExtrasButton),
      )
      ScoringButtons(
        add = add,
        undo = undo,
        setWicket = onSetWicket,
        setBall = onSetBall,
        setRun = onSetRun,
        canAddWicket = canAddWicket,
        canAddBall = canAddBall,
        modifier = Modifier.fillMaxWidth().screenChrome(),
      )
    }
  }
}

@LightPreview
@Composable
private fun MatchRecordLandscapeLightPreview() {
  AppTheme(darkTheme = false) {
    Surface {
      MatchRecordLandscapeLayout(
        record = firstInningSampleDetails,
        matchId = "preview",
        lastWasUndo = false,
        slide = AppMotion.tapDataSpec(),
        fade = AppMotion.tapDataSpec(),
        animate = false,
        extrasRule = ExtrasRule.REBALL_PLUS_ONE,
        canAddWicket = true,
        canAddBall = true,
        add = { it() },
        undo = { it() },
        onShowEditOversDialog = {},
        onScorePositioned = {},
        onExtra = {},
        onSetWicket = {},
        onSetBall = { _, _ -> },
        onSetRun = { _, _ -> },
        modifier = Modifier.padding(16.dp),
      )
    }
  }
}

@DarkPreview
@Composable
private fun MatchRecordLandscapeDarkPreview() {
  AppTheme(darkTheme = true) {
    Surface {
      MatchRecordLandscapeLayout(
        record = firstInningSampleDetails,
        matchId = "preview",
        lastWasUndo = false,
        slide = AppMotion.tapDataSpec(),
        fade = AppMotion.tapDataSpec(),
        animate = false,
        extrasRule = ExtrasRule.REBALL_PLUS_ONE,
        canAddWicket = false,
        canAddBall = false,
        add = { it() },
        undo = { it() },
        onShowEditOversDialog = {},
        onScorePositioned = {},
        onExtra = {},
        onSetWicket = {},
        onSetBall = { _, _ -> },
        onSetRun = { _, _ -> },
        modifier = Modifier.padding(16.dp),
      )
    }
  }
}
