@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)

package io.github.raghavsatyadev.library.ui.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.appkit.components.StatusTone
import io.github.raghavsatyadev.appkit.energy.AuroraShape
import io.github.raghavsatyadev.appkit.energy.EnergyBadge
import io.github.raghavsatyadev.appkit.energy.EnergyButton
import io.github.raghavsatyadev.appkit.energy.EnergyGhostButton
import io.github.raghavsatyadev.appkit.energy.EnergyHue
import io.github.raghavsatyadev.appkit.energy.EnergySecondaryButton
import io.github.raghavsatyadev.appkit.energy.GlassPanel
import io.github.raghavsatyadev.appkit.energy.LocalAppEnergyHue
import io.github.raghavsatyadev.appkit.energy.aurora
import io.github.raghavsatyadev.appkit.energy.isDarkEnergy
import io.github.raghavsatyadev.appkit.energy.rememberEnergyTime
import io.github.raghavsatyadev.library.support.components.CREATE_MATCH_KEY
import io.github.raghavsatyadev.library.support.components.DarkPreview
import io.github.raghavsatyadev.library.support.components.FAB_CORNER
import io.github.raghavsatyadev.library.support.components.LightPreview
import io.github.raghavsatyadev.library.support.components.MatchCardCorner
import io.github.raghavsatyadev.library.support.components.sampleDashboardRecords
import io.github.raghavsatyadev.library.support.components.sharedContainer
import io.github.raghavsatyadev.library.support.components.sharedMatchContainer
import io.github.raghavsatyadev.library.support.components.toStatusBadge
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecord
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecordExtensions.toBasicMatchUIDetails
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchStatus
import io.github.raghavsatyadev.library.support.preferences.UmpirePreset
import io.github.raghavsatyadev.library.support.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import scus.composeapp.generated.resources.Res
import scus.composeapp.generated.resources.add_match
import scus.composeapp.generated.resources.change_default_preset
import scus.composeapp.generated.resources.hero_chase_note
import scus.composeapp.generated.resources.hero_first_innings_note
import scus.composeapp.generated.resources.ic_add
import scus.composeapp.generated.resources.ic_ball
import scus.composeapp.generated.resources.new_match_short
import scus.composeapp.generated.resources.overs_short
import scus.composeapp.generated.resources.quick_start_subtitle
import scus.composeapp.generated.resources.quick_toss_start
import scus.composeapp.generated.resources.ready_for_toss_prompt
import scus.composeapp.generated.resources.resume_match
import scus.composeapp.generated.resources.start_overs_match
import scus.composeapp.generated.resources.start_scoring

/** Crisp 24dp gear icon for the Home top-right Settings action without external icon packs. */
internal val SettingsGearIcon: ImageVector by lazy {
  ImageVector.Builder(
      name = "SettingsGear",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f,
    )
    .path(
      fill = null,
      stroke = SolidColor(Color.Black),
      strokeLineWidth = 2f,
      strokeLineCap = StrokeCap.Round,
      strokeLineJoin = StrokeJoin.Round,
    ) {
      moveTo(12.22f, 2f)
      horizontalLineToRelative(-0.44f)
      arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = false, -2f, 2f)
      verticalLineToRelative(0.18f)
      arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, -1f, 1.73f)
      lineToRelative(-0.43f, 0.25f)
      arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, -2f, 0f)
      lineToRelative(-0.15f, -0.08f)
      arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = false, -2.73f, 0.73f)
      lineToRelative(-0.22f, 0.38f)
      arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = false, 0.73f, 2.73f)
      lineToRelative(0.15f, 0.1f)
      arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, 1f, 1.72f)
      verticalLineToRelative(0.51f)
      arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, -1f, 1.74f)
      lineToRelative(-0.15f, 0.09f)
      arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = false, -0.73f, 2.73f)
      lineToRelative(0.22f, 0.38f)
      arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = false, 2.73f, 0.73f)
      lineToRelative(0.15f, -0.08f)
      arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, 2f, 0f)
      lineToRelative(0.43f, 0.25f)
      arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, 1f, 1.73f)
      verticalLineTo(20f)
      arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = false, 2f, 2f)
      horizontalLineToRelative(0.44f)
      arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = false, 2f, -2f)
      verticalLineToRelative(-0.18f)
      arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, 1f, -1.73f)
      lineToRelative(0.43f, -0.25f)
      arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, 2f, 0f)
      lineToRelative(0.15f, 0.08f)
      arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = false, 2.73f, -0.73f)
      lineToRelative(0.22f, -0.39f)
      arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = false, -0.73f, -2.73f)
      lineToRelative(-0.15f, -0.08f)
      arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, -1f, -1.74f)
      verticalLineToRelative(-0.5f)
      arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, 1f, -1.74f)
      lineToRelative(0.15f, -0.09f)
      arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = false, 0.73f, -2.73f)
      lineToRelative(-0.22f, -0.38f)
      arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = false, -2.73f, -0.73f)
      lineToRelative(-0.15f, 0.08f)
      arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, -2f, 0f)
      lineToRelative(-0.43f, -0.25f)
      arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, -1f, -1.73f)
      verticalLineTo(4f)
      arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = false, -2f, -2f)
      close()
    }
    .path(
      fill = null,
      stroke = SolidColor(Color.Black),
      strokeLineWidth = 2f,
      strokeLineCap = StrokeCap.Round,
      strokeLineJoin = StrokeJoin.Round,
    ) {
      moveTo(15f, 12f)
      arcToRelative(3f, 3f, 0f, isMoreThanHalf = true, isPositiveArc = true, -6f, 0f)
      arcToRelative(3f, 3f, 0f, isMoreThanHalf = true, isPositiveArc = true, 6f, 0f)
      close()
    }
    .build()
}

/**
 * Primary hero card when a match is live or ready to start: puts "Resume Match" front and center
 * while keeping "+ New Match" one tap away.
 */
@Composable
internal fun HeroLiveMatchCard(
  matchRecord: MatchRecord,
  preset: UmpirePreset,
  onResumeClick: () -> Unit,
  onNewMatchClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = MaterialTheme.colorScheme
  val appHue = LocalAppEnergyHue.current
  val details = matchRecord.toBasicMatchUIDetails()
  val isLive = matchRecord.status == MatchStatus.IN_PROGRESS
  val statusBadge = matchRecord.status.toStatusBadge()
  val cardShape = RoundedCornerShape(MatchCardCorner)
  val cardTime = rememberEnergyTime(matchRecord.matchRecordId)

  GlassPanel(
    onClick = onResumeClick,
    modifier = modifier.fillMaxWidth().sharedMatchContainer(matchRecord.matchRecordId),
    shape = cardShape,
    hue = appHue,
    glow = { if (isLive) 0.95f else 0.65f },
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .aurora(
            hue = { appHue },
            shape = AuroraShape.HORIZON,
            time = cardTime,
            gain = { if (isLive) 0.56f else 0.36f },
          )
          .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        val badgeHue =
          when (statusBadge.tone) {
            StatusTone.Active,
            StatusTone.Positive -> appHue
            StatusTone.Negative -> EnergyHue.Coral
            StatusTone.Neutral,
            StatusTone.Muted -> null
          }
        EnergyBadge(hue = badgeHue, filled = statusBadge.tone == StatusTone.Active) {
          Text(text = stringResource(statusBadge.labelRes))
        }
        Text(
          modifier = Modifier.weight(1f),
          textAlign = TextAlign.End,
          text = details.location.ifBlank { preset.defaultLocation },
          style = MaterialTheme.typography.labelMedium,
          color = colors.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = "${matchRecord.team1Detail.teamName} vs ${matchRecord.team2Detail.teamName}",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.SemiBold,
          color = colors.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        FlowRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalArrangement = Arrangement.spacedBy(8.dp),
          itemVerticalAlignment = Alignment.Bottom,
        ) {
          Text(
            text = details.currentRunsAndWickets,
            style = MaterialTheme.typography.displaySmall.copy(fontFeatureSettings = "tnum"),
            fontWeight = FontWeight.Bold,
            color = colors.onSurface,
          )
          EnergyBadge(hue = appHue) {
            Text(
              text = stringResource(Res.string.overs_short, details.currentFormattedOvers),
              style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
              fontWeight = FontWeight.SemiBold,
            )
          }
        }
        val chaseNote =
          if (details.isFirstInningComplete) {
            stringResource(
              Res.string.hero_chase_note,
              details.currentRRR,
              details.requiredRunsBalls,
            )
          } else {
            stringResource(Res.string.hero_first_innings_note, details.currentCRR)
          }
        Text(
          text = chaseNote,
          style = MaterialTheme.typography.bodySmall,
          color = colors.onSurfaceVariant,
        )
      }

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        EnergyButton(
          onClick = onResumeClick,
          modifier = Modifier.weight(1.4f).heightIn(min = 52.dp),
        ) {
          Text(
            text =
              if (isLive) stringResource(Res.string.resume_match)
              else stringResource(Res.string.start_scoring),
            style = MaterialTheme.typography.titleSmall,
          )
        }
        EnergySecondaryButton(
          onClick = onNewMatchClick,
          modifier =
            Modifier.weight(1f)
              .heightIn(min = 52.dp)
              .sharedContainer(CREATE_MATCH_KEY, corner = FAB_CORNER),
        ) {
          Icon(
            painter = painterResource(Res.drawable.ic_add),
            contentDescription = stringResource(Res.string.add_match),
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.size(6.dp))
          Text(
            text = stringResource(Res.string.new_match_short),
            style = MaterialTheme.typography.titleSmall,
          )
        }
      }
    }
  }
}

/**
 * Primary hero card when no match is active: focuses purely on launching a new match in 1 tap using
 * the user's saved onboarding preset.
 */
@Composable
internal fun HeroQuickStartCard(
  preset: UmpirePreset,
  onStartNewMatch: () -> Unit,
  onQuickToss: () -> Unit,
  onOpenSettings: () -> Unit,
  modifier: Modifier = Modifier,
  isQuickStarting: Boolean = false,
) {
  val colors = MaterialTheme.colorScheme
  val appHue = LocalAppEnergyHue.current
  val dark = isDarkEnergy
  val time = rememberEnergyTime(preset.defaultOvers)
  GlassPanel(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(MatchCardCorner),
    hue = appHue,
    glow = { 0.8f },
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .aurora(hue = { appHue }, shape = AuroraShape.HORIZON, time = time, gain = { 0.45f })
          .padding(horizontal = 22.dp, vertical = 26.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      GlassPanel(
        shape = androidx.compose.foundation.shape.CircleShape,
        hue = appHue,
        glow = { 0.85f },
      ) {
        Box(modifier = Modifier.size(104.dp), contentAlignment = Alignment.Center) {
          Icon(
            painter = painterResource(Res.drawable.ic_ball),
            contentDescription = null,
            tint = if (dark) appHue.darkInk else appHue.ink,
            modifier = Modifier.size(44.dp),
          )
        }
      }

      EnergyBadge(hue = EnergyHue.Gold) {
        Text(
          text = preset.summaryLine(),
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.SemiBold,
        )
      }

      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = stringResource(Res.string.ready_for_toss_prompt),
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.Bold,
          textAlign = TextAlign.Center,
        )
        Text(
          text = stringResource(Res.string.quick_start_subtitle),
          style = MaterialTheme.typography.bodyMedium,
          color = colors.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
      }

      EnergyButton(
        onClick = onStartNewMatch,
        modifier =
          Modifier.fillMaxWidth()
            .heightIn(min = 54.dp)
            .sharedContainer(CREATE_MATCH_KEY, corner = FAB_CORNER),
      ) {
        Icon(
          painter = painterResource(Res.drawable.ic_add),
          contentDescription = null,
          modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.size(8.dp))
        Text(
          text = stringResource(Res.string.start_overs_match, preset.defaultOvers),
          style = MaterialTheme.typography.titleSmall,
        )
      }

      EnergySecondaryButton(
        onClick = onQuickToss,
        enabled = !isQuickStarting,
        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
      ) {
        Icon(
          painter = painterResource(Res.drawable.ic_ball),
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.size(8.dp))
        Text(
          text = stringResource(Res.string.quick_toss_start),
          style = MaterialTheme.typography.titleSmall,
        )
      }

      EnergyGhostButton(onClick = onOpenSettings) {
        Text(stringResource(Res.string.change_default_preset))
      }
    }
  }
}

@LightPreview
@Composable
private fun HeroLiveMatchCardLightPreview() {
  AppTheme(darkTheme = false) {
    HeroLiveMatchCard(
      matchRecord = sampleDashboardRecords().first(),
      preset = UmpirePreset(),
      onResumeClick = {},
      onNewMatchClick = {},
      modifier = Modifier.padding(16.dp),
    )
  }
}

@DarkPreview
@Composable
private fun HeroQuickStartCardDarkPreview() {
  AppTheme(darkTheme = true) {
    HeroQuickStartCard(
      preset = UmpirePreset(),
      onStartNewMatch = {},
      onQuickToss = {},
      onOpenSettings = {},
      modifier = Modifier.padding(16.dp),
    )
  }
}
