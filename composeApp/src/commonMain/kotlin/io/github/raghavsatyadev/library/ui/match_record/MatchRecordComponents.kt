@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.library.ui.match_record

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.appkit.components.StatusTone
import io.github.raghavsatyadev.appkit.energy.AuroraShape
import io.github.raghavsatyadev.appkit.energy.EnergyBadge
import io.github.raghavsatyadev.appkit.energy.EnergyHue
import io.github.raghavsatyadev.appkit.energy.GlassPanel
import io.github.raghavsatyadev.appkit.energy.LocalAppEnergyHue
import io.github.raghavsatyadev.appkit.energy.aurora
import io.github.raghavsatyadev.appkit.energy.isDarkEnergy
import io.github.raghavsatyadev.appkit.energy.rememberContinuousEnergyTime
import io.github.raghavsatyadev.library.support.components.DarkPreview
import io.github.raghavsatyadev.library.support.components.LightPreview
import io.github.raghavsatyadev.library.support.components.isScreenClosing
import io.github.raghavsatyadev.library.support.components.matchLocationKey
import io.github.raghavsatyadev.library.support.components.matchStatusKey
import io.github.raghavsatyadev.library.support.components.matchTimingsKey
import io.github.raghavsatyadev.library.support.components.screenChrome
import io.github.raghavsatyadev.library.support.components.secondInningChaseSampleDetails
import io.github.raghavsatyadev.library.support.components.sharedContent
import io.github.raghavsatyadev.library.support.components.teamNameKey
import io.github.raghavsatyadev.library.support.components.teamOversKey
import io.github.raghavsatyadev.library.support.components.teamScoreKey
import io.github.raghavsatyadev.library.support.components.toStatusBadge
import io.github.raghavsatyadev.library.support.models.BasicMatchUIDetails
import io.github.raghavsatyadev.library.support.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import scus.composeapp.generated.resources.Res
import scus.composeapp.generated.resources.batting
import scus.composeapp.generated.resources.crr
import scus.composeapp.generated.resources.overs
import scus.composeapp.generated.resources.required_runs_balls
import scus.composeapp.generated.resources.rrr

/** True in a chase whose required rate is above the current rate. */
internal fun isBehind(record: BasicMatchUIDetails): Boolean {
  if (!record.isFirstInningComplete) return false
  val rrr = record.currentRRR.toDoubleOrNull() ?: return false
  val crr = record.currentCRR.toDoubleOrNull() ?: return false
  return rrr > crr
}

/**
 * Compact 2- or 3-up Borealis glass stat pills for CRR, Required runs/balls, and RRR — highlighting
 * live chase pressure in luminous Emerald or Coral.
 */
@Composable
internal fun MatchRates(record: BasicMatchUIDetails, modifier: Modifier = Modifier) {
  val appHue = LocalAppEnergyHue.current
  val crrParts = splitLabelValue(stringResource(Res.string.crr, record.currentCRR), ':')

  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    RateBentoPill(
      label = crrParts.first,
      value = crrParts.second,
      accentHue = EnergyHue.Gold,
      glowing = false,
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
        accentHue = if (behind) EnergyHue.Coral else appHue,
        glowing = true,
        modifier = Modifier.weight(1.2f),
      )

      val rrrParts = splitLabelValue(stringResource(Res.string.rrr, record.currentRRR), ':')
      RateBentoPill(
        label = rrrParts.first,
        value = rrrParts.second,
        accentHue = if (behind) EnergyHue.Coral else null,
        glowing = false,
        modifier = Modifier.weight(1f),
      )
    } else {
      RateBentoPill(
        label = stringResource(Res.string.overs),
        value = record.totalOvers,
        accentHue = null,
        glowing = false,
        modifier = Modifier.weight(1f),
      )
    }
  }
}

@Composable
private fun MatchRatesPreviewContent() {
  Surface { MatchRates(secondInningChaseSampleDetails, Modifier.padding(16.dp)) }
}

@LightPreview
@Composable
private fun MatchRatesLightPreview() {
  AppTheme(darkTheme = false) { MatchRatesPreviewContent() }
}

@DarkPreview
@Composable
private fun MatchRatesDarkPreview() {
  AppTheme(darkTheme = true) { MatchRatesPreviewContent() }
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
  accentHue: EnergyHue?,
  glowing: Boolean,
  modifier: Modifier = Modifier,
) {
  val dark = isDarkEnergy
  val scheme = MaterialTheme.colorScheme
  val valueColor =
    if (accentHue != null) {
      if (dark) accentHue.darkInk else accentHue.ink
    } else {
      scheme.onSurface
    }
  GlassPanel(
    shape = RoundedCornerShape(18.dp),
    hue = accentHue,
    glow = { if (glowing) 0.65f else 0f },
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      if (label.isNotEmpty()) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.SemiBold,
          color = scheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
      }
      Text(
        text = value,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = valueColor,
        textAlign = TextAlign.Center,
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
  val closing = isScreenClosing()
  val appHue = LocalAppEnergyHue.current
  val statusBadge = record.matchStatus.toStatusBadge()
  val isLive = statusBadge.tone == StatusTone.Active
  val statusHue =
    when (statusBadge.tone) {
      StatusTone.Active,
      StatusTone.Positive -> appHue
      StatusTone.Negative -> EnergyHue.Coral
      StatusTone.Neutral,
      StatusTone.Muted -> null
    }
  val time = rememberContinuousEnergyTime(active = !closing && isLive, periodSeconds = 10f)

  GlassPanel(
    shape = RoundedCornerShape(22.dp),
    hue = appHue,
    glow = { if (!closing) 0.65f else 0f },
    modifier = modifier,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .aurora(
            hue = { appHue },
            shape = AuroraShape.HORIZON,
            time = time,
            gain = { if (!closing && isLive) 0.24f else 0f },
          )
          .padding(horizontal = 16.dp, vertical = 12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      EnergyBadge(
        hue = statusHue,
        filled = isLive,
        modifier = Modifier.sharedContent(matchStatusKey(matchId)),
      ) {
        Text(text = stringResource(statusBadge.labelRes))
      }
      Spacer(modifier = Modifier.height(8.dp))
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

@Composable
private fun MatchHeaderPreviewContent() {
  Surface {
    MatchHeader(secondInningChaseSampleDetails, matchId = "preview", Modifier.padding(16.dp))
  }
}

@LightPreview
@Composable
private fun MatchHeaderLightPreview() {
  AppTheme(darkTheme = false) { MatchHeaderPreviewContent() }
}

@DarkPreview
@Composable
private fun MatchHeaderDarkPreview() {
  AppTheme(darkTheme = true) { MatchHeaderPreviewContent() }
}
