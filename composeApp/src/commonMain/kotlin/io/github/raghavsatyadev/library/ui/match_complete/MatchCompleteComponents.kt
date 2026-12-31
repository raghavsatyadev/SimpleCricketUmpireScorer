@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.library.ui.match_complete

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
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.appkit.energy.AuroraShape
import io.github.raghavsatyadev.appkit.energy.EnergyBadge
import io.github.raghavsatyadev.appkit.energy.EnergyDivider
import io.github.raghavsatyadev.appkit.energy.EnergyHue
import io.github.raghavsatyadev.appkit.energy.GlassPanel
import io.github.raghavsatyadev.appkit.energy.LocalAppEnergyHue
import io.github.raghavsatyadev.appkit.energy.OnEnergy
import io.github.raghavsatyadev.appkit.energy.aurora
import io.github.raghavsatyadev.appkit.energy.fill
import io.github.raghavsatyadev.appkit.energy.rememberContinuousEnergyTime
import io.github.raghavsatyadev.appkit.motion.LiquidRippleState
import io.github.raghavsatyadev.appkit.motion.animationsEnabled
import io.github.raghavsatyadev.appkit.motion.liquidRipple
import io.github.raghavsatyadev.library.support.components.DriftingShape
import io.github.raghavsatyadev.library.support.components.sharedContent
import io.github.raghavsatyadev.library.support.components.teamNameKey
import io.github.raghavsatyadev.library.support.components.teamOversKey
import io.github.raghavsatyadev.library.support.components.teamScoreKey
import io.github.raghavsatyadev.library.support.components.teamStatusKey
import io.github.raghavsatyadev.library.support.models.BasicMatchUIDetails
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecord
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchStatus
import io.github.raghavsatyadev.library.support.theme.AppMotion
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import scus.composeapp.generated.resources.Res
import scus.composeapp.generated.resources.crr
import scus.composeapp.generated.resources.draw
import scus.composeapp.generated.resources.ic_check
import scus.composeapp.generated.resources.lost
import scus.composeapp.generated.resources.required_runs_balls_at_end
import scus.composeapp.generated.resources.rrr_at_start
import scus.composeapp.generated.resources.team_1
import scus.composeapp.generated.resources.team_2
import scus.composeapp.generated.resources.won

private fun <T> AnimatedContentTransitionScope<T>.verticalSwap(
  motion: MotionScheme
): ContentTransform =
  (slideInVertically(motion.fastSpatialSpec()) { it / 2 } +
    fadeIn(motion.fastEffectsSpec())) togetherWith
    (slideOutVertically(motion.fastSpatialSpec()) { -it / 2 } +
      fadeOut(motion.fastEffectsSpec())) using
    SizeTransform(clip = false)

/** For a value read as data, such as the score: the same swap, but it never overshoots. */
private fun <T> AnimatedContentTransitionScope<T>.dataSwap(
  slide: FiniteAnimationSpec<IntOffset>,
  fade: FiniteAnimationSpec<Float>,
): ContentTransform =
  (slideInVertically(slide) { it / 2 } + fadeIn(fade)) togetherWith
    (slideOutVertically(slide) { -it / 2 } + fadeOut(fade)) using
    SizeTransform(clip = false)

@Composable
internal fun MatchCompleteResultBody(
  matchRecord: MatchRecord?,
  details: BasicMatchUIDetails?,
  matchId: String,
  showTeam1: Boolean,
  contentAlpha: Float,
  ripple: LiquidRippleState,
  modifier: Modifier = Modifier,
) {
  val motion = MaterialTheme.motionScheme
  val dataSlide = AppMotion.dataSpec<IntOffset>()
  val dataFade = AppMotion.dataSpec<Float>()
  val appHue = LocalAppEnergyHue.current
  val shownTeamWon =
    (showTeam1 && matchRecord?.status == MatchStatus.TEAM_1_WON) ||
      (!showTeam1 && matchRecord?.status == MatchStatus.TEAM_2_WON)
  val shownTeamLost =
    (showTeam1 && matchRecord?.status == MatchStatus.TEAM_2_WON) ||
      (!showTeam1 && matchRecord?.status == MatchStatus.TEAM_1_WON)
  val resultHue =
    when {
      shownTeamWon -> appHue
      shownTeamLost -> EnergyHue.Coral
      matchRecord?.status == MatchStatus.DRAW -> EnergyHue.Gold
      else -> appHue
    }
  val time = rememberContinuousEnergyTime(active = true, periodSeconds = 11f)

  GlassPanel(
    shape = RoundedCornerShape(28.dp),
    hue = resultHue,
    glow = { if (shownTeamWon || matchRecord?.status == MatchStatus.DRAW) 0.85f else 0.45f },
    modifier =
      modifier
        .fillMaxWidth()
        .graphicsLayer { alpha = contentAlpha }
        .liquidRipple(
          ripple,
          enabled = animationsEnabled(),
          highlight = resultHue.mid.copy(alpha = 0.25f),
        ),
  ) {
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .aurora(
            hue = { resultHue },
            shape = AuroraShape.HALO,
            time = time,
            gain = { if (shownTeamWon) 0.36f else 0.20f },
          )
          .padding(horizontal = 20.dp, vertical = 24.dp),
      contentAlignment = Alignment.Center,
    ) {
      // Every result gets its hero shape, told apart by shape as well as colour: a sunny cookie
      // for a win, a soft puffy cloud for a loss, a clover for a draw.
      val hero =
        when {
          shownTeamWon -> MaterialShapes.Cookie9Sided to resultHue.mid.copy(alpha = 0.14f)
          shownTeamLost ->
            MaterialShapes.Puffy to MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)
          matchRecord?.status == MatchStatus.DRAW ->
            MaterialShapes.Clover8Leaf to EnergyHue.Gold.mid.copy(alpha = 0.14f)
          else -> null
        }
      val heroFade = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
      AnimatedContent(
        targetState = hero,
        transitionSpec = { fadeIn(heroFade) togetherWith fadeOut(heroFade) },
        label = "hero",
      ) { shown ->
        if (shown != null) {
          DriftingShape(color = shown.second, shape = shown.first, size = 280.dp)
        }
      }
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        details?.let { d ->
          ResultStatusPill(
            status = matchRecord?.status,
            matchId = matchId,
            showTeam1 = showTeam1,
          )

          // Team Name
          AnimatedContent(
            targetState = d.currentTeamName,
            modifier = Modifier.sharedContent(teamNameKey(matchId, showTeam1)),
            transitionSpec = { verticalSwap(motion) },
            label = "teamName",
          ) { teamName ->
            Text(
              text = teamName,
              style = MaterialTheme.typography.displayMedium,
              fontWeight = FontWeight.Bold,
              textAlign = TextAlign.Center,
            )
          }

          Spacer(modifier = Modifier.height(16.dp))

          matchRecord?.let { record ->
            val isBattingFirst = record.isTeam1BattingFirst
            val showRequired = (showTeam1 && !isBattingFirst) || (!showTeam1 && isBattingFirst)

            if (showRequired) {
              Text(
                text = stringResource(Res.string.required_runs_balls_at_end, d.requiredRunsBalls),
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
              )
            }
          }

          Spacer(modifier = Modifier.height(16.dp))
          EnergyDivider(modifier = Modifier.fillMaxWidth(0.8f), hue = resultHue)
          Spacer(modifier = Modifier.height(16.dp))

          matchRecord?.let { record ->
            val isBattingFirst = record.isTeam1BattingFirst
            val showRequired = (showTeam1 && !isBattingFirst) || (!showTeam1 && isBattingFirst)

            if (showRequired) {
              Text(
                text = stringResource(Res.string.rrr_at_start, record.rrrAtSecondInningStart),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
              )
              Spacer(modifier = Modifier.height(4.dp))
            }
            Text(
              text = stringResource(Res.string.crr, d.currentCRR),
              style = MaterialTheme.typography.titleMedium,
              textAlign = TextAlign.Center,
            )
          }

          Spacer(modifier = Modifier.height(16.dp))
          EnergyDivider(modifier = Modifier.fillMaxWidth(0.8f), hue = resultHue)
          Spacer(modifier = Modifier.height(16.dp))

          // Score
          AnimatedContent(
            targetState = d.currentRunsAndWickets,
            modifier = Modifier.sharedContent(teamScoreKey(matchId, showTeam1)),
            transitionSpec = { dataSwap(dataSlide, dataFade) },
            label = "score",
          ) { score ->
            Text(
              text = score,
              style = MaterialTheme.typography.displayLarge,
              fontWeight = FontWeight.Bold,
              textAlign = TextAlign.Center,
            )
          }

          Spacer(modifier = Modifier.height(8.dp))

          // Overs
          Text(
            text = d.currentFormattedOvers,
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Normal,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.sharedContent(teamOversKey(matchId, showTeam1)),
          )
        }
      }
    }
  }
}

@Composable
private fun ResultStatusPill(status: MatchStatus?, matchId: String, showTeam1: Boolean) {
  status ?: return
  val isWin =
    (showTeam1 && status == MatchStatus.TEAM_1_WON) ||
      (!showTeam1 && status == MatchStatus.TEAM_2_WON)
  val isLoss =
    (showTeam1 && status == MatchStatus.TEAM_2_WON) ||
      (!showTeam1 && status == MatchStatus.TEAM_1_WON)
  val isDraw = status == MatchStatus.DRAW

  val textRes =
    when {
      isWin -> Res.string.won
      isLoss -> Res.string.lost
      isDraw -> Res.string.draw
      else -> null
    }
  val hue =
    when {
      isWin -> LocalAppEnergyHue.current
      isLoss -> EnergyHue.Coral
      isDraw -> EnergyHue.Gold
      else -> null
    }

  if (textRes != null && hue != null) {
    EnergyBadge(
      hue = hue,
      filled = isWin,
      modifier = Modifier.sharedContent(teamStatusKey(matchId, showTeam1)),
    ) {
      Text(text = stringResource(textRes).uppercase())
    }
    Spacer(modifier = Modifier.height(10.dp))
  }
}

@Composable
internal fun MatchCompleteTeamToggle(
  matchRecord: MatchRecord?,
  matchId: String,
  showTeam1: Boolean,
  onSelectTeam1: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  val appHue = LocalAppEnergyHue.current
  val activeFill = remember(appHue) { appHue.fill() }
  val scheme = MaterialTheme.colorScheme

  GlassPanel(
    shape = CircleShape,
    modifier = modifier.fillMaxWidth().selectableGroup(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(4.dp),
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      listOf(true, false).forEach { isTeam1Option ->
        val isSelected = showTeam1 == isTeam1Option
        val teamName =
          if (isTeam1Option) matchRecord?.team1Detail?.teamName
          else matchRecord?.team2Detail?.teamName
        val fallback = stringResource(if (isTeam1Option) Res.string.team_1 else Res.string.team_2)
        val labelModifier =
          if (isSelected) Modifier else Modifier.sharedContent(teamNameKey(matchId, isTeam1Option))

        Box(
          modifier =
            Modifier.weight(1f)
              .clip(CircleShape)
              .then(
                if (isSelected) Modifier.background(Brush.linearGradient(activeFill))
                else Modifier.background(Color.Transparent)
              )
              .clickable(role = Role.RadioButton) { onSelectTeam1(isTeam1Option) }
              .semantics {
                role = Role.RadioButton
                selected = isSelected
              }
              .padding(horizontal = 12.dp, vertical = 12.dp),
          contentAlignment = Alignment.Center,
        ) {
          Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            if (isSelected) {
              Icon(
                painter = painterResource(Res.drawable.ic_check),
                contentDescription = null,
                tint = OnEnergy,
                modifier = Modifier.size(16.dp),
              )
            }
            TeamToggleLabel(
              name = teamName,
              fallback = fallback,
              color = if (isSelected) OnEnergy else scheme.onSurfaceVariant,
              modifier = labelModifier,
            )
          }
        }
      }
    }
  }
}

/** A team toggle's label: the team's name, or "Team 1" while there is none. */
@Composable
private fun TeamToggleLabel(
  name: String?,
  fallback: String,
  color: Color,
  modifier: Modifier = Modifier,
) {
  Text(
    text = name?.takeIf { it.isNotBlank() } ?: fallback,
    style = MaterialTheme.typography.labelLarge,
    fontWeight = FontWeight.SemiBold,
    color = color,
    maxLines = 1,
    overflow = TextOverflow.Ellipsis,
    modifier = modifier,
  )
}
