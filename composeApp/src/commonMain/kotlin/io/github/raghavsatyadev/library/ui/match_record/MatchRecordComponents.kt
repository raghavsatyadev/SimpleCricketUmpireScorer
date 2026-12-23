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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.appkit.components.IconTooltip
import io.github.raghavsatyadev.appkit.components.StatusPill
import io.github.raghavsatyadev.appkit.components.StatusTone
import io.github.raghavsatyadev.appkit.motion.luminousEnergyBorder
import io.github.raghavsatyadev.library.support.components.InningsProgressBar
import io.github.raghavsatyadev.library.support.components.isScreenClosing
import io.github.raghavsatyadev.library.support.components.matchLocationKey
import io.github.raghavsatyadev.library.support.components.matchStatusKey
import io.github.raghavsatyadev.library.support.components.matchTimingsKey
import io.github.raghavsatyadev.library.support.components.screenChrome
import io.github.raghavsatyadev.library.support.components.sharedContent
import io.github.raghavsatyadev.library.support.components.teamNameKey
import io.github.raghavsatyadev.library.support.components.teamOversKey
import io.github.raghavsatyadev.library.support.components.teamScoreKey
import io.github.raghavsatyadev.library.support.components.toStatusBadge
import io.github.raghavsatyadev.library.support.models.BasicMatchUIDetails
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecordExtensions.oversToBalls
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import scus.composeapp.generated.resources.Res
import scus.composeapp.generated.resources.batting
import scus.composeapp.generated.resources.crr
import scus.composeapp.generated.resources.edit_total_overs
import scus.composeapp.generated.resources.ic_edit
import scus.composeapp.generated.resources.innings_over
import scus.composeapp.generated.resources.overs
import scus.composeapp.generated.resources.required_runs_balls
import scus.composeapp.generated.resources.rrr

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
 * Compact 2- or 3-up flat tonal Bento stat pills for CRR, Required runs/balls, and RRR — replacing
 * thin wireframe dividers with semantic stadium-navy / pitch-emerald / ball-amber containers.
 */
@Composable
internal fun MatchRates(record: BasicMatchUIDetails, modifier: Modifier = Modifier) {
  val scheme = MaterialTheme.colorScheme
  val crrParts = splitLabelValue(stringResource(Res.string.crr, record.currentCRR), ':')

  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    RateBentoPill(
      label = crrParts.first,
      value = crrParts.second,
      container = scheme.secondaryContainer,
      onContainer = scheme.onSecondaryContainer,
      modifier = Modifier.weight(1f),
    )

    if (record.isFirstInningComplete) {
      val reqParts =
        splitLabelValue(
          stringResource(Res.string.required_runs_balls, record.requiredRunsBalls),
          '\n',
        )
      val behind = isBehind(record)
      RateBentoPill(
        label = reqParts.first,
        value = reqParts.second,
        container = if (behind) scheme.tertiaryContainer else scheme.primaryContainer,
        onContainer = if (behind) scheme.onTertiaryContainer else scheme.onPrimaryContainer,
        modifier = Modifier.weight(1.2f),
      )

      val rrrParts = splitLabelValue(stringResource(Res.string.rrr, record.currentRRR), ':')
      RateBentoPill(
        label = rrrParts.first,
        value = rrrParts.second,
        container = scheme.surfaceContainerLow,
        onContainer = scheme.onSurface,
        modifier = Modifier.weight(1f),
      )
    } else {
      RateBentoPill(
        label = stringResource(Res.string.overs),
        value = record.totalOvers,
        container = scheme.surfaceContainerLow,
        onContainer = scheme.onSurface,
        modifier = Modifier.weight(1f),
      )
    }
  }
}

private fun splitLabelValue(formatted: String, delimiter: Char): Pair<String, String> {
  val index = formatted.indexOf(delimiter)
  return if (index >= 0) {
    formatted.substring(0, index).trim() to formatted.substring(index + 1).trim()
  } else {
    "" to formatted.trim()
  }
}

@Composable
private fun RateBentoPill(
  label: String,
  value: String,
  container: Color,
  onContainer: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = MaterialTheme.shapes.large,
    color = container,
    contentColor = onContainer,
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      if (label.isNotEmpty()) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.SemiBold,
          color = onContainer.copy(alpha = 0.78f),
          textAlign = TextAlign.Center,
        )
      }
      Text(
        text = value,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = onContainer,
        textAlign = TextAlign.Center,
      )
    }
  }
}

/**
 * Hero scoreboard: high-impact `Google Sans Flex` scoreboard numerals (`opsz 144, wght 750, wdth
 * 92, ROND 60, "tnum"`) + overs + innings progress bar.
 */
@Composable
internal fun MatchScore(
  record: BasicMatchUIDetails,
  matchId: String,
  lastWasUndo: Boolean,
  slide: FiniteAnimationSpec<IntOffset>,
  fade: FiniteAnimationSpec<Float>,
  animate: Boolean,
  isInningsOver: Boolean,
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
          .sharedContent(teamScoreKey(matchId, record.isTeam1))
          // One text for both the leaving and the coming score, so TalkBack reads it once.
          .clearAndSetSemantics {
            contentDescription = record.currentRunsAndWickets
            liveRegion = LiveRegionMode.Polite
          },
      transitionSpec = { dataSwap(slide, fade, animate, retract = lastWasUndo) },
      label = "runs",
    ) {
      Text(text = it, style = MaterialTheme.typography.displayLarge, fontWeight = FontWeight.Bold)
    }
    Spacer(modifier = Modifier.height(2.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
      // Balances the edit button, so the overs stay centred under the score.
      if (!isFirstInningComplete) Spacer(modifier = Modifier.size(EDIT_BUTTON_SIZE))
      AnimatedContent(
        targetState = record.currentFormattedOvers,
        modifier = Modifier.sharedContent(teamOversKey(matchId, record.isTeam1)),
        transitionSpec = { dataSwap(slide, fade, animate, retract = lastWasUndo) },
        label = "overs",
      ) {
        Text(
          text = it,
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          fontWeight = FontWeight.Bold,
        )
      }
      if (!isFirstInningComplete) {
        val editOversLabel = stringResource(Res.string.edit_total_overs)
        IconTooltip(editOversLabel) {
          IconButton(
            onClick = showEditOversDialog,
            shapes = IconButtonDefaults.shapes(),
            modifier = Modifier.size(EDIT_BUTTON_SIZE).screenChrome(),
          ) {
            Icon(
              tint = MaterialTheme.colorScheme.primary,
              painter = painterResource(Res.drawable.ic_edit),
              contentDescription = editOversLabel,
            )
          }
        }
      }
    }
    Spacer(modifier = Modifier.height(14.dp))
    InningsProgressBar(
      progress = inningsProgress(record),
      behind = isBehind(record),
      modifier = Modifier.fillMaxWidth().screenChrome(),
    )
    if (isInningsOver) {
      Spacer(modifier = Modifier.height(10.dp))
      StatusPill(
        text = stringResource(Res.string.innings_over),
        tone = StatusTone.Neutral,
        modifier = Modifier.screenChrome(),
      )
    }
  }
}

/**
 * The match summary header at the top of the scoring screen: its status, both teams, and where and
 * when the match is played. Each piece shares a key with its twin on the dashboard card.
 */
@Composable
internal fun MatchHeader(
  record: BasicMatchUIDetails,
  matchId: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    modifier =
      // The glowing outline has no twin on the card, so it drops as the screen closes.
      modifier.luminousEnergyBorder(
        active = !isScreenClosing(),
        shape = MaterialTheme.shapes.large,
        seed = MaterialTheme.colorScheme.primary,
      ),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      val statusBadge = record.matchStatus.toStatusBadge()
      StatusPill(
        text = stringResource(statusBadge.labelRes),
        tone = statusBadge.tone,
        modifier =
          Modifier.sharedContent(matchStatusKey(matchId))
            .luminousEnergyBorder(
              active = statusBadge.tone == StatusTone.Active,
              shape = MaterialTheme.shapes.small,
              seed = MaterialTheme.colorScheme.primary,
              strokeWidth = 1.25.dp,
            ),
      )
      Spacer(modifier = Modifier.height(6.dp))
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
                modifier = Modifier.screenChrome(),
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
      Spacer(modifier = Modifier.height(6.dp))
      FlowRow(
        horizontalArrangement = Arrangement.Center,
        itemVerticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = record.location,
          style = MaterialTheme.typography.bodyMedium,
          fontWeight = FontWeight.Bold,
          modifier = Modifier.sharedContent(matchLocationKey(matchId)),
        )
        if (record.location.isNotBlank()) {
          Text(
            text = " · ",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.screenChrome(),
          )
        }
        Text(
          text = record.matchTimings,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.sharedContent(matchTimingsKey(matchId)),
        )
      }
    }
  }
}

/** The edit-overs button beside the overs, and the space balancing it on the other side. */
private val EDIT_BUTTON_SIZE = 48.dp
