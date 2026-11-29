@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.library.ui.match_record

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LargeFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import io.github.raghavsatyadev.library.support.components.InningsProgressBar
import io.github.raghavsatyadev.library.support.components.StatusPill
import io.github.raghavsatyadev.library.support.components.StatusTone
import io.github.raghavsatyadev.library.support.components.matchLocationKey
import io.github.raghavsatyadev.library.support.components.matchStatusKey
import io.github.raghavsatyadev.library.support.components.matchTimingsKey
import io.github.raghavsatyadev.library.support.components.sharedContent
import io.github.raghavsatyadev.library.support.components.teamNameKey
import io.github.raghavsatyadev.library.support.components.teamOversKey
import io.github.raghavsatyadev.library.support.components.teamScoreKey
import io.github.raghavsatyadev.library.support.models.BasicMatchUIDetails
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecordExtensions.oversToBalls
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import scus.composeapp.generated.resources.Res
import scus.composeapp.generated.resources.add_ball
import scus.composeapp.generated.resources.add_run
import scus.composeapp.generated.resources.add_wicket
import scus.composeapp.generated.resources.batting
import scus.composeapp.generated.resources.crr
import scus.composeapp.generated.resources.edit_total_overs
import scus.composeapp.generated.resources.end_inning
import scus.composeapp.generated.resources.end_match
import scus.composeapp.generated.resources.ic_add
import scus.composeapp.generated.resources.ic_edit
import scus.composeapp.generated.resources.ic_minus
import scus.composeapp.generated.resources.in_progress
import scus.composeapp.generated.resources.minus_ball
import scus.composeapp.generated.resources.minus_run
import scus.composeapp.generated.resources.minus_wicket
import scus.composeapp.generated.resources.overs
import scus.composeapp.generated.resources.required_runs_balls
import scus.composeapp.generated.resources.rrr
import scus.composeapp.generated.resources.runs
import scus.composeapp.generated.resources.wickets

/**
 * A score or overs value swapping in: it slides a little and fades on the quick effects spring, so
 * a number read as data never overshoots. An undo ([retract]) only fades: taking a ball back is a
 * correction, not progress, so it moves less than the add. With motion reduced it only fades.
 */
private fun <T> AnimatedContentTransitionScope<T>.dataSwap(
  slide: FiniteAnimationSpec<IntOffset>,
  fade: FiniteAnimationSpec<Float>,
  animate: Boolean,
  retract: Boolean,
): ContentTransform =
  if (animate && !retract) {
    (slideInVertically(slide) { it / 2 } + fadeIn(fade)) togetherWith
      (slideOutVertically(slide) { -it / 2 } + fadeOut(fade)) using
      SizeTransform(clip = false)
  } else {
    fadeIn(fade) togetherWith fadeOut(fade)
  }

/** How much of the innings is bowled, 0 to 1; 0 when the overs cannot be read. */
private fun inningsProgress(record: BasicMatchUIDetails): Float = runCatching {
  val total = oversToBalls(record.totalOvers)
  if (total <= 0) 0f else oversToBalls(record.currentOvers).toFloat() / total
}
  .getOrDefault(0f)

/** True in a chase whose required rate is above the current rate. */
private fun isBehind(record: BasicMatchUIDetails): Boolean {
  if (!record.isFirstInningComplete) return false
  val rrr = record.currentRRR.toDoubleOrNull() ?: return false
  val crr = record.currentCRR.toDoubleOrNull() ?: return false
  return rrr > crr
}

/**
 * The end-innings action and the rates: the current rate, and in a chase the target and the rate it
 * needs, side by side to keep the score and the buttons below them in view.
 */
@Composable
internal fun MatchRates(
  record: BasicMatchUIDetails,
  endInning: () -> Unit,
  endMatch: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val isFirstInningComplete = record.isFirstInningComplete
  Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
    Button(
      shapes = ButtonDefaults.shapes(),
      onClick = if (isFirstInningComplete) endMatch else endInning,
    ) {
      Text(
        text =
          if (isFirstInningComplete) {
            stringResource(Res.string.end_match)
          } else {
            stringResource(Res.string.end_inning)
          }
      )
    }
    Spacer(modifier = Modifier.height(8.dp))
    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
    Spacer(modifier = Modifier.height(8.dp))
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      val rateModifier = if (isFirstInningComplete) Modifier.weight(1f) else Modifier
      Text(
        text = stringResource(Res.string.crr, record.currentCRR),
        style = MaterialTheme.typography.titleMedium,
        modifier = rateModifier,
      )
      if (isFirstInningComplete) {
        Text(
          text = stringResource(Res.string.required_runs_balls, record.requiredRunsBalls),
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          textAlign = TextAlign.Center,
          modifier = Modifier.weight(1f),
        )
        Text(
          text = stringResource(Res.string.rrr, record.currentRRR),
          style = MaterialTheme.typography.titleMedium,
          textAlign = TextAlign.End,
          modifier = Modifier.weight(1f),
        )
      }
    }
    Spacer(modifier = Modifier.height(8.dp))
    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
  }
}

/**
 * The score, the overs and how much of the innings is bowled, kept in view above the scoring
 * buttons. The score and overs share keys with the dashboard card, so they fly into place as the
 * screen grows out of it.
 */
@Composable
internal fun MatchScore(
  record: BasicMatchUIDetails,
  matchId: String,
  lastWasUndo: Boolean,
  slide: FiniteAnimationSpec<IntOffset>,
  fade: FiniteAnimationSpec<Float>,
  animate: Boolean,
  showEditOversDialog: () -> Unit,
  onScorePositioned: (Offset) -> Unit,
  modifier: Modifier = Modifier,
) {
  val isFirstInningComplete = record.isFirstInningComplete
  Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
    AnimatedContent(
      targetState = record.currentRunsAndWickets,
      modifier =
        Modifier.onGloballyPositioned { onScorePositioned(it.boundsInRoot().center) }
          .sharedContent(teamScoreKey(matchId, record.isTeam1)),
      transitionSpec = { dataSwap(slide, fade, animate, retract = lastWasUndo) },
      label = "runs",
    ) {
      Text(text = it, style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Bold)
    }
    Spacer(modifier = Modifier.height(4.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
      // Balances the edit button, so the overs stay centred under the score.
      if (!isFirstInningComplete) Spacer(modifier = Modifier.size(EDIT_BUTTON_SIZE))
      AnimatedContent(
        targetState = record.currentFormattedOvers,
        modifier = Modifier.sharedContent(teamOversKey(matchId, record.isTeam1)),
        transitionSpec = { dataSwap(slide, fade, animate, retract = lastWasUndo) },
        label = "overs",
      ) {
        Text(text = it, style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
      }
      if (!isFirstInningComplete) {
        IconButton(
          onClick = showEditOversDialog,
          shapes = IconButtonDefaults.shapes(),
          modifier = Modifier.size(EDIT_BUTTON_SIZE),
        ) {
          Icon(
            tint = MaterialTheme.colorScheme.primary,
            painter = painterResource(Res.drawable.ic_edit),
            contentDescription = stringResource(Res.string.edit_total_overs),
          )
        }
      }
    }
    Spacer(modifier = Modifier.height(12.dp))
    InningsProgressBar(
      progress = inningsProgress(record),
      behind = isBehind(record),
      modifier = Modifier.fillMaxWidth(),
    )
  }
}

/**
 * The scoring buttons, pinned to the bottom of the screen so the umpire can always reach them:
 * wickets on top, then the undo row, then the two big add buttons for balls and runs.
 */
@Composable
internal fun ScoringButtons(
  add: (() -> Unit) -> Unit,
  undo: (() -> Unit) -> Unit,
  setWicket: (shouldAdd: Boolean) -> Unit,
  setBall: (balls: Int, shouldAdd: Boolean) -> Unit,
  setRun: (runs: Int, shouldAdd: Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  ConstraintLayout(modifier = modifier) {
    val (labelOvers, labelRuns, labelWickets, spaceMinusTop) = createRefs()
    val (btnMinusBall, btnAddBall, btnMinusRun, btnAddRun, btnMinusWicket, btnAddWicket) =
      createRefs()

    createHorizontalChain(btnAddBall, btnAddRun)

    FloatingActionButton(
      onClick = { add { setWicket(true) } },
      containerColor = MaterialTheme.colorScheme.tertiaryContainer,
      modifier =
        Modifier.constrainAs(btnAddWicket) {
          centerHorizontallyTo(btnAddRun)
          top.linkTo(parent.top)
          bottom.linkTo(spaceMinusTop.top, 12.dp)
        },
    ) {
      Icon(
        painter = painterResource(Res.drawable.ic_add),
        contentDescription = stringResource(Res.string.add_wicket),
      )
    }
    Text(
      modifier =
        Modifier.constrainAs(labelWickets) {
          centerHorizontallyTo(parent)
          centerVerticallyTo(btnAddWicket)
        },
      textAlign = TextAlign.Center,
      text = stringResource(Res.string.wickets),
      style = MaterialTheme.typography.titleLarge,
    )
    FloatingActionButton(
      onClick = { undo { setWicket(false) } },
      containerColor = MaterialTheme.colorScheme.secondaryContainer,
      modifier =
        Modifier.constrainAs(btnMinusWicket) {
          centerHorizontallyTo(btnAddBall)
          top.linkTo(parent.top)
          bottom.linkTo(spaceMinusTop.top, 12.dp)
        },
    ) {
      Icon(
        painter = painterResource(Res.drawable.ic_minus),
        contentDescription = stringResource(Res.string.minus_wicket),
      )
    }

    HorizontalDivider(
      modifier =
        Modifier.constrainAs(spaceMinusTop) {
          centerHorizontallyTo(parent)
          bottom.linkTo(btnMinusRun.top, 12.dp)
        },
      thickness = 1.dp,
      color = MaterialTheme.colorScheme.outlineVariant,
    )

    FloatingActionButton(
      onClick = { undo { setRun(1, false) } },
      containerColor = MaterialTheme.colorScheme.secondaryContainer,
      modifier =
        Modifier.constrainAs(btnMinusRun) {
          centerHorizontallyTo(btnAddRun)
          bottom.linkTo(labelRuns.top, 12.dp)
        },
    ) {
      Icon(
        painter = painterResource(Res.drawable.ic_minus),
        contentDescription = stringResource(Res.string.minus_run),
      )
    }
    FloatingActionButton(
      onClick = { undo { setBall(1, false) } },
      containerColor = MaterialTheme.colorScheme.secondaryContainer,
      modifier =
        Modifier.constrainAs(btnMinusBall) {
          centerHorizontallyTo(btnAddBall)
          bottom.linkTo(labelOvers.top, 12.dp)
        },
    ) {
      Icon(
        painter = painterResource(Res.drawable.ic_minus),
        contentDescription = stringResource(Res.string.minus_ball),
      )
    }
    Text(
      modifier =
        Modifier.constrainAs(labelRuns) {
          centerHorizontallyTo(btnAddRun)
          bottom.linkTo(btnAddRun.top)
        },
      textAlign = TextAlign.Center,
      text = stringResource(Res.string.runs),
      style = MaterialTheme.typography.titleLarge,
    )
    Text(
      modifier =
        Modifier.constrainAs(labelOvers) {
          centerHorizontallyTo(btnAddBall)
          bottom.linkTo(btnAddBall.top)
        },
      textAlign = TextAlign.Center,
      text = stringResource(Res.string.overs),
      style = MaterialTheme.typography.titleLarge,
    )

    LargeFloatingActionButton(
      onClick = { add { setRun(1, true) } },
      modifier = Modifier.constrainAs(btnAddRun) { bottom.linkTo(parent.bottom) },
    ) {
      Icon(
        modifier = Modifier.size(FloatingActionButtonDefaults.LargeIconSize),
        painter = painterResource(Res.drawable.ic_add),
        contentDescription = stringResource(Res.string.add_run),
      )
    }
    LargeFloatingActionButton(
      onClick = { add { setBall(1, true) } },
      modifier = Modifier.constrainAs(btnAddBall) { bottom.linkTo(parent.bottom) },
    ) {
      Icon(
        modifier = Modifier.size(FloatingActionButtonDefaults.LargeIconSize),
        painter = painterResource(Res.drawable.ic_add),
        contentDescription = stringResource(Res.string.add_ball),
      )
    }
  }
}

/**
 * The match card, kept at the top of the scoring screen: its status, both teams, and where and when
 * the match is played. Each piece shares a key with its twin on the dashboard card, so the card's
 * pieces fly into place as the screen grows out of it. Team 1 stays on the left, as on the card;
 * the batting team, whose score is the big one below, is marked instead of scored here.
 */
@Composable
internal fun MatchHeader(
  record: BasicMatchUIDetails,
  matchId: String,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
    StatusPill(
      text = stringResource(Res.string.in_progress),
      tone = StatusTone.Active,
      modifier = Modifier.sharedContent(matchStatusKey(matchId)),
    )
    Spacer(modifier = Modifier.height(4.dp))
    Row(modifier = Modifier.fillMaxWidth()) {
      listOf(true, false).forEach { team1 ->
        val batting = team1 == record.isTeam1
        Column(
          modifier = Modifier.weight(1f),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text(
            text = if (batting) record.currentTeamName else record.otherTeamName,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color =
              if (batting) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.sharedContent(teamNameKey(matchId, team1)),
          )
          if (batting) {
            Text(
              text = stringResource(Res.string.batting),
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.primary,
            )
          } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = record.otherTeamRunsAndWickets,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.sharedContent(teamScoreKey(matchId, team1)),
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = record.otherTeamOvers,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.sharedContent(teamOversKey(matchId, team1)),
              )
            }
          }
        }
      }
    }
    Spacer(modifier = Modifier.height(4.dp))
    // On one line when it fits; the timings wrap whole onto a second line when it does not.
    FlowRow(
      horizontalArrangement = Arrangement.Center,
      itemVerticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = record.location,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.ExtraBold,
        modifier = Modifier.sharedContent(matchLocationKey(matchId)),
      )
      if (record.location.isNotBlank()) {
        Text(text = " · ", style = MaterialTheme.typography.bodyMedium)
      }
      Text(
        text = record.matchTimings,
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.sharedContent(matchTimingsKey(matchId)),
      )
    }
  }
}

/** The edit-overs button beside the overs, and the space balancing it on the other side. */
private val EDIT_BUTTON_SIZE = 40.dp
