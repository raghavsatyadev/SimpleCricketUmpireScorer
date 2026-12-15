@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.library.ui.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import io.github.raghavsatyadev.appkit.components.StatusPill
import io.github.raghavsatyadev.appkit.components.StatusTone
import io.github.raghavsatyadev.appkit.motion.luminousEnergyBorder
import io.github.raghavsatyadev.library.support.components.CREATE_MATCH_KEY
import io.github.raghavsatyadev.library.support.components.DarkPreview
import io.github.raghavsatyadev.library.support.components.DriftingShape
import io.github.raghavsatyadev.library.support.components.FAB_CORNER
import io.github.raghavsatyadev.library.support.components.LightPreview
import io.github.raghavsatyadev.library.support.components.sampleDashboardRecords
import io.github.raghavsatyadev.library.support.components.sharedContainer
import io.github.raghavsatyadev.library.support.components.sharedMatchContainer
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecord
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecordExtensions.toBasicMatchUIDetails
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchStatus
import io.github.raghavsatyadev.library.support.preferences.UmpirePreset
import io.github.raghavsatyadev.library.support.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import scus.composeapp.generated.resources.Res
import scus.composeapp.generated.resources.add_match
import scus.composeapp.generated.resources.ic_add
import scus.composeapp.generated.resources.ic_ball

/** Crisp 24dp sliders icon for the Home Settings action without external icon packs. */
internal val SettingsSlidersIcon: ImageVector by lazy {
  ImageVector.Builder(
      name = "SettingsSliders",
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
      moveTo(4f, 7f)
      horizontalLineTo(10f)
      moveTo(14f, 7f)
      horizontalLineTo(20f)
      moveTo(12f, 5f)
      verticalLineTo(9f)
      moveTo(4f, 17f)
      horizontalLineTo(14f)
      moveTo(18f, 17f)
      horizontalLineTo(20f)
      moveTo(16f, 15f)
      verticalLineTo(19f)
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
  val details = matchRecord.toBasicMatchUIDetails()
  val isLive = matchRecord.status == MatchStatus.IN_PROGRESS
  val cardShape = RoundedCornerShape(28.dp)

  Surface(
    onClick = onResumeClick,
    modifier =
      modifier
        .fillMaxWidth()
        .sharedMatchContainer(matchRecord.matchRecordId)
        .luminousEnergyBorder(active = isLive, shape = cardShape, seed = colors.primary),
    shape = cardShape,
    color = colors.surfaceContainerLow,
  ) {
    Column(
      modifier = Modifier.padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        StatusPill(
          text = if (isLive) "Live Match" else "Ready for Toss",
          tone = if (isLive) StatusTone.Active else StatusTone.Positive,
        )
        Text(
          text = details.location.ifBlank { preset.defaultLocation },
          style = MaterialTheme.typography.labelMedium,
          color = colors.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = "${details.currentTeamName} vs ${details.otherTeamName}",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.SemiBold,
          color = colors.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Bottom,
        ) {
          Text(
            text = details.currentRunsAndWickets,
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.Bold,
            color = colors.onSurface,
          )
          Surface(shape = RoundedCornerShape(14.dp), color = colors.primaryContainer) {
            Text(
              text = "${details.currentFormattedOvers} ov",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.SemiBold,
              color = colors.onPrimaryContainer,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
          }
        }
        val chaseNote =
          if (details.isFirstInningComplete) {
            "Target chase • RRR ${details.currentRRR} • Req ${details.requiredRunsBalls}"
          } else {
            "1st Innings • CRR ${details.currentCRR}"
          }
        Text(
          text = chaseNote,
          style = MaterialTheme.typography.bodySmall,
          color = colors.onSurfaceVariant,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Button(
          onClick = onResumeClick,
          shapes = ButtonDefaults.shapes(),
          modifier = Modifier.weight(1.4f).height(52.dp),
        ) {
          Text(
            text = if (isLive) "Resume Match" else "Start Scoring",
            style = MaterialTheme.typography.titleSmall,
          )
        }
        FilledTonalButton(
          onClick = onNewMatchClick,
          shapes = ButtonDefaults.shapes(),
          modifier =
            Modifier.weight(1f)
              .height(52.dp)
              .sharedContainer(CREATE_MATCH_KEY, corner = FAB_CORNER),
        ) {
          Icon(
            painter = painterResource(Res.drawable.ic_add),
            contentDescription = stringResource(Res.string.add_match),
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.size(6.dp))
          Text(text = "New", style = MaterialTheme.typography.titleSmall)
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
  onOpenSettings: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = MaterialTheme.colorScheme
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(28.dp),
    color = colors.surfaceContainerLow,
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 22.dp, vertical = 26.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        DriftingShape(
          color = colors.primaryContainer,
          shape = MaterialShapes.Cookie12Sided,
          size = 124.dp,
        )
        Icon(
          painter = painterResource(Res.drawable.ic_ball),
          contentDescription = null,
          tint = colors.onPrimaryContainer,
          modifier = Modifier.size(46.dp),
        )
      }

      Surface(shape = RoundedCornerShape(999.dp), color = colors.secondaryContainer) {
        Text(
          text = preset.summaryLine(),
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.SemiBold,
          color = colors.onSecondaryContainer,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
        )
      }

      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = "Ready for the toss?",
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.Bold,
          textAlign = TextAlign.Center,
        )
        Text(
          text = "Start scoring right away with your saved match format.",
          style = MaterialTheme.typography.bodyMedium,
          color = colors.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
      }

      Button(
        onClick = onStartNewMatch,
        shapes = ButtonDefaults.shapes(),
        modifier =
          Modifier.fillMaxWidth()
            .height(54.dp)
            .sharedContainer(CREATE_MATCH_KEY, corner = FAB_CORNER),
      ) {
        Icon(
          painter = painterResource(Res.drawable.ic_add),
          contentDescription = null,
          modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.size(8.dp))
        Text(
          text = "Start ${preset.defaultOvers}-Over Match",
          style = MaterialTheme.typography.titleSmall,
        )
      }

      TextButton(onClick = onOpenSettings, shapes = ButtonDefaults.shapes()) {
        Text("Change default preset")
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
      onOpenSettings = {},
      modifier = Modifier.padding(16.dp),
    )
  }
}
