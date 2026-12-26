@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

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
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.appkit.components.IconTooltip
import io.github.raghavsatyadev.appkit.components.StatusPill
import io.github.raghavsatyadev.appkit.components.StatusTone
import io.github.raghavsatyadev.appkit.motion.flyTarget
import io.github.raghavsatyadev.library.support.components.DarkPreview
import io.github.raghavsatyadev.library.support.components.InningsProgressBar
import io.github.raghavsatyadev.library.support.components.LightPreview
import io.github.raghavsatyadev.library.support.components.firstInningSampleDetails
import io.github.raghavsatyadev.library.support.components.screenChrome
import io.github.raghavsatyadev.library.support.components.sharedContent
import io.github.raghavsatyadev.library.support.components.teamOversKey
import io.github.raghavsatyadev.library.support.components.teamScoreKey
import io.github.raghavsatyadev.library.support.models.BasicMatchUIDetails
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecordExtensions.oversToBalls
import io.github.raghavsatyadev.library.support.theme.AppMotion
import io.github.raghavsatyadev.library.support.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import scus.composeapp.generated.resources.Res
import scus.composeapp.generated.resources.edit_total_overs
import scus.composeapp.generated.resources.ic_edit
import scus.composeapp.generated.resources.innings_over

/**
 * A digit swapping in: it rolls up a little and fades on the quick effects spring, so a number read
 * as data never overshoots. An undo ([retract]) only fades: taking a ball back is a correction, not
 * progress, so it moves less than the add. With motion reduced it only fades.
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

/** The edit-overs button beside the overs, and the space balancing it on the other side. */
private val EDIT_BUTTON_SIZE = 48.dp

private val WRAP_AFTER = Regex("(?<=[ -])")

/**
 * A key per character that stays put while the number around it grows: which number of the text it
 * belongs to, and its place counted from that number's right. So 9 to 10, or a tenth wicket, never
 * makes an unchanged digit roll.
 */
private fun placeKeys(word: String): List<Pair<Int, Int>> {
  var number = 0
  return word.indices.map { index ->
    if (!word[index].isDigit()) {
      number++
      -number to 0
    } else {
      var end = index
      while (end + 1 < word.length && word[end + 1].isDigit()) end++
      number to end - index
    }
  }
}

/**
 * [value] drawn one character at a time, so only the digits that changed roll. The caller gives it
 * one accessibility node with the whole text; long text wraps between words, never inside a number.
 */
@Composable
private fun RollingNumber(
  value: String,
  style: TextStyle,
  slide: FiniteAnimationSpec<IntOffset>,
  fade: FiniteAnimationSpec<Float>,
  animate: Boolean,
  retract: Boolean,
  modifier: Modifier = Modifier,
  color: Color = Color.Unspecified,
) {
  // Scores read left to right in every language.
  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
    FlowRow(modifier = modifier, horizontalArrangement = Arrangement.Center) {
      // Each piece keeps its trailing space or dash, and the row wraps only between pieces.
      value.split(WRAP_AFTER).forEachIndexed { wordIndex, word ->
        key(wordIndex) {
          Row {
            val keys = placeKeys(word)
            word.forEachIndexed { index, char ->
              key(keys[index]) {
                AnimatedContent(
                  targetState = char,
                  transitionSpec = { dataSwap(slide, fade, animate, retract) },
                  label = "digit",
                ) {
                  Text(text = it.toString(), style = style, color = color)
                }
              }
            }
          }
        }
      }
    }
  }
}

/** How much of the innings is bowled, 0 to 1; 0 when the overs cannot be read. */
private fun inningsProgress(record: BasicMatchUIDetails): Float = runCatching {
  val total = oversToBalls(record.totalOvers)
  if (total <= 0) 0f else oversToBalls(record.currentOvers).toFloat() / total
}
  .getOrDefault(0f)

/**
 * Hero scoreboard: high-impact `Google Sans Flex` scoreboard numerals (`opsz 144, wght 750, wdth
 * 92, ROND 60, "tnum"`) + overs + innings progress bar. The score and overs are where a scored run
 * or ball lands.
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
    RollingNumber(
      value = record.currentRunsAndWickets,
      style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.Bold),
      slide = slide,
      fade = fade,
      animate = animate,
      retract = lastWasUndo,
      modifier =
        Modifier.onGloballyPositioned {
            onScorePositioned(it.positionInRoot() + Offset(it.size.width / 2f, it.size.height / 2f))
          }
          // The number is data: it does not pulse when the run lands.
          .flyTarget(ScoreFlyKey.Score, pulseScale = 0f)
          .sharedContent(teamScoreKey(matchId, record.isTeam1))
          .clearAndSetSemantics {
            contentDescription = record.currentRunsAndWickets
            liveRegion = LiveRegionMode.Polite
          },
    )
    Spacer(modifier = Modifier.height(2.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
      // Balances the edit button, so the overs stay centred under the score.
      if (!isFirstInningComplete) Spacer(modifier = Modifier.size(EDIT_BUTTON_SIZE))
      RollingNumber(
        value = record.currentFormattedOvers,
        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        slide = slide,
        fade = fade,
        animate = animate,
        retract = lastWasUndo,
        modifier =
          Modifier.weight(1f, fill = false)
            .flyTarget(ScoreFlyKey.Overs, pulseScale = 0f)
            .sharedContent(teamOversKey(matchId, record.isTeam1))
            .clearAndSetSemantics { text = AnnotatedString(record.currentFormattedOvers) },
      )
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

@Composable
private fun MatchScorePreviewContent(record: BasicMatchUIDetails = firstInningSampleDetails) {
  Surface {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      MatchScore(
        record = record,
        matchId = "preview",
        lastWasUndo = false,
        slide = AppMotion.tapDataSpec(),
        fade = AppMotion.tapDataSpec(),
        animate = false,
        isInningsOver = false,
        showEditOversDialog = {},
        onScorePositioned = {},
        modifier = Modifier.fillMaxWidth(),
      )
    }
  }
}

@LightPreview
@Composable
private fun MatchScoreLightPreview() {
  AppTheme(darkTheme = false) { MatchScorePreviewContent() }
}

@DarkPreview
@Composable
private fun MatchScoreDarkPreview() {
  AppTheme(darkTheme = true) { MatchScorePreviewContent() }
}

@Preview(name = "Large text", showBackground = true, widthDp = 320, fontScale = 2f)
@Composable
private fun MatchScoreLargeTextPreview() {
  AppTheme(darkTheme = false) {
    MatchScorePreviewContent(firstInningSampleDetails.copy(currentRunsAndWickets = "250-10"))
  }
}
