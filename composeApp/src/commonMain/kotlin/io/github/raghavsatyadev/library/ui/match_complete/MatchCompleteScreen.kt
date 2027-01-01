@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.library.ui.match_complete

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.raghavsatyadev.appkit.components.CelebrationKind
import io.github.raghavsatyadev.appkit.components.CelebrationOverlay
import io.github.raghavsatyadev.appkit.components.IconTooltip
import io.github.raghavsatyadev.appkit.energy.EnergyHue
import io.github.raghavsatyadev.appkit.energy.EnergyIconButton
import io.github.raghavsatyadev.appkit.energy.EnergyScaffold
import io.github.raghavsatyadev.appkit.energy.LocalAppEnergyHue
import io.github.raghavsatyadev.appkit.energy.StageLight
import io.github.raghavsatyadev.appkit.motion.rememberLiquidRippleState
import io.github.raghavsatyadev.library.support.components.AppToolBar
import io.github.raghavsatyadev.library.support.components.CelebrationAnchorHolder
import io.github.raghavsatyadev.library.support.components.DarkRealDevicePreview
import io.github.raghavsatyadev.library.support.components.LightRealDevicePreview
import io.github.raghavsatyadev.library.support.components.MatchNotFoundState
import io.github.raghavsatyadev.library.support.components.matchLocationKey
import io.github.raghavsatyadev.library.support.components.matchTimingsKey
import io.github.raghavsatyadev.library.support.components.sampleCompletedMatch
import io.github.raghavsatyadev.library.support.components.screenChrome
import io.github.raghavsatyadev.library.support.components.sharedContent
import io.github.raghavsatyadev.library.support.components.sharedMatchContainer
import io.github.raghavsatyadev.library.support.models.BasicMatchUIDetails
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecord
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecordExtensions.getMatchTimings
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecordExtensions.toBasicMatchUIDetails
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchStatus
import io.github.raghavsatyadev.library.support.models.db.match_record.toScorecardText
import io.github.raghavsatyadev.library.support.share.rememberTextSharer
import io.github.raghavsatyadev.library.support.theme.AppMotion
import io.github.raghavsatyadev.library.support.theme.AppTheme
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import scus.composeapp.generated.resources.Res
import scus.composeapp.generated.resources.ic_share
import scus.composeapp.generated.resources.match_complete_title
import scus.composeapp.generated.resources.share_scorecard
import scus.composeapp.generated.resources.won

private const val CELEBRATION_DELAY_MILLIS = 260L

@Composable
fun MatchCompleteScreen(
  matchId: String,
  preview: MatchRecord? = null,
  fromSheet: Boolean = false,
  celebrate: Boolean = false,
  viewModel: MatchCompleteScreenViewModel = koinViewModel(),
  onBack: () -> Unit = {},
) {
  // Synchronous, before the first frame, so the screen is complete while its card grows into it.
  remember(preview) { viewModel.showPreview(preview) }
  LaunchedEffect(matchId) { viewModel.loadMatchRecord(matchId) }

  val matchRecord by viewModel.matchRecord.collectAsStateWithLifecycle()
  val matchNotFound by viewModel.matchNotFound.collectAsStateWithLifecycle()

  val team1Details = remember(matchRecord) { matchRecord?.toBasicMatchUIDetails(true) }
  val team2Details = remember(matchRecord) { matchRecord?.toBasicMatchUIDetails(false) }
  val shareText = rememberTextSharer()
  val shareTitle = stringResource(Res.string.share_scorecard)
  val containerModifier =
    if (fromSheet) Modifier else Modifier.sharedMatchContainer(matchId, fullScreen = true)

  MatchCompleteContent(
    matchRecord = matchRecord,
    team1Details = team1Details,
    team2Details = team2Details,
    matchNotFound = matchNotFound,
    onBack = onBack,
    onShare = { matchRecord?.let { shareText(it.toScorecardText(), shareTitle) } },
    modifier = containerModifier,
    celebrate = celebrate,
  )
}

@Composable
fun MatchCompleteContent(
  matchRecord: MatchRecord?,
  team1Details: BasicMatchUIDetails?,
  team2Details: BasicMatchUIDetails?,
  onBack: () -> Unit = {},
  modifier: Modifier = Modifier,
  matchNotFound: Boolean = false,
  initialShowTeam1: Boolean? = null,
  onShare: () -> Unit = {},
  celebrate: Boolean = false,
) {
  var userSelectedTeam1 by
    rememberSaveable(matchRecord?.matchRecordId) { mutableStateOf<Boolean?>(null) }
  val defaultShowTeam1 =
    initialShowTeam1
      ?: (matchRecord?.status == MatchStatus.TEAM_1_WON || matchRecord?.status == MatchStatus.DRAW)
  val showTeam1 = userSelectedTeam1 ?: defaultShowTeam1
  val details: BasicMatchUIDetails? = if (showTeam1) team1Details else team2Details
  val matchId = matchRecord?.matchRecordId.orEmpty()
  val ripple = rememberLiquidRippleState()
  // The record arrives a moment after the screen opens; the result fades in rather than popping in
  // while the card is still growing into the screen.
  val contentSpec = AppMotion.effectsSpec<Float>()
  val contentAlpha = remember { Animatable(if (details != null) 1f else 0f) }
  LaunchedEffect(details != null) { if (details != null) contentAlpha.animateTo(1f, contentSpec) }

  // A match just won gets one shower of confetti from the result, once: not on reopening, rotating
  // or switching teams, and never for a draw.
  val won =
    matchRecord?.status == MatchStatus.TEAM_1_WON || matchRecord?.status == MatchStatus.TEAM_2_WON
  var celebrated by rememberSaveable { mutableStateOf(false) }
  var celebrationTrigger by remember { mutableIntStateOf(0) }
  LaunchedEffect(celebrate, won) {
    if (celebrate && won && !celebrated) {
      // The screen is still growing out of the scoring screen.
      delay(CELEBRATION_DELAY_MILLIS)
      celebrated = true
      celebrationTrigger = 1
    }
  }
  val anchor = remember { CelebrationAnchorHolder() }
  val appHue = LocalAppEnergyHue.current
  val shownTeamWon =
    (showTeam1 && matchRecord?.status == MatchStatus.TEAM_1_WON) ||
      (!showTeam1 && matchRecord?.status == MatchStatus.TEAM_2_WON)
  val shownTeamLost =
    (showTeam1 && matchRecord?.status == MatchStatus.TEAM_2_WON) ||
      (!showTeam1 && matchRecord?.status == MatchStatus.TEAM_1_WON)
  val stageHue =
    when {
      shownTeamWon -> appHue
      shownTeamLost -> EnergyHue.Coral
      matchRecord?.status == MatchStatus.DRAW -> EnergyHue.Gold
      else -> appHue
    }

  EnergyScaffold(
    modifier = modifier,
    topBar = {
      AppToolBar(
        modifier = Modifier.screenChrome(),
        title = stringResource(Res.string.match_complete_title),
        onNavigateBack = onBack,
        actions = {
          if (matchRecord != null) {
            val shareLabel = stringResource(Res.string.share_scorecard)
            IconTooltip(shareLabel) {
              EnergyIconButton(onClick = onShare) {
                Icon(
                  painter = painterResource(Res.drawable.ic_share),
                  contentDescription = shareLabel,
                )
              }
            }
          }
        },
      )
    },
  ) { padding ->
    Box(modifier = Modifier.fillMaxSize()) {
      StageLight(hue = { stageHue }, gain = { 0.38f })
      if (matchNotFound) {
        MatchNotFoundState(onBack = onBack, modifier = Modifier.padding(padding))
        return@Box
      }
      BoxWithConstraints(
        modifier =
          Modifier.fillMaxSize().padding(padding).onGloballyPositioned {
            anchor.overlayOrigin = it.positionInRoot()
            anchor.overlaySize = it.size
          },
        contentAlignment = Alignment.TopCenter,
      ) {
        val viewportHeight = maxHeight
        Box(
          modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
          contentAlignment = Alignment.TopCenter,
        ) {
          Column(
            modifier =
              Modifier.widthIn(max = 600.dp)
                .fillMaxWidth()
                .heightIn(min = viewportHeight)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            // Where and when, flown in from the match card.
            matchRecord?.let { record ->
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                  text = record.location,
                  style = MaterialTheme.typography.bodyMedium,
                  fontWeight = FontWeight.ExtraBold,
                  modifier = Modifier.sharedContent(matchLocationKey(matchId)),
                )
                Text(
                  text = record.getMatchTimings(),
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.sharedContent(matchTimingsKey(matchId)),
                )
              }
            }

            MatchCompleteResultBody(
              matchRecord = matchRecord,
              team1Details = team1Details,
              team2Details = team2Details,
              matchId = matchId,
              showTeam1 = showTeam1,
              contentAlpha = contentAlpha.value,
              ripple = ripple,
              modifier =
                Modifier.onGloballyPositioned {
                  anchor.scoreCenter =
                    it.positionInRoot() + Offset(it.size.width / 2f, it.size.height / 2f)
                },
            )

            MatchCompleteTeamToggle(
              matchRecord = matchRecord,
              matchId = matchId,
              showTeam1 = showTeam1,
              onSelectTeam1 = { userSelectedTeam1 = it },
            )
          }
        }
        // Over the result, with no pointer input: back and share keep working.
        CelebrationOverlay(
          trigger = celebrationTrigger,
          kind = CelebrationKind.Shower,
          label = stringResource(Res.string.won),
          origin = remember(celebrationTrigger) { anchor.resolveOrigin() },
          modifier = Modifier.matchParentSize(),
        )
      }
    }
  }
}

@LightRealDevicePreview
@Composable
private fun MatchCompleteWonLightPreview() {
  val record = sampleCompletedMatch(MatchStatus.TEAM_2_WON)
  AppTheme(darkTheme = false) {
    MatchCompleteContent(
      matchRecord = record,
      team1Details = record.toBasicMatchUIDetails(true),
      team2Details = record.toBasicMatchUIDetails(false),
    )
  }
}

@DarkRealDevicePreview
@Composable
private fun MatchCompleteWonDarkPreview() {
  val record = sampleCompletedMatch(MatchStatus.TEAM_2_WON)
  AppTheme(darkTheme = true) {
    MatchCompleteContent(
      matchRecord = record,
      team1Details = record.toBasicMatchUIDetails(true),
      team2Details = record.toBasicMatchUIDetails(false),
    )
  }
}

@LightRealDevicePreview
@Composable
private fun MatchCompleteLostLightPreview() {
  val record = sampleCompletedMatch(MatchStatus.TEAM_2_WON)
  AppTheme(darkTheme = false) {
    MatchCompleteContent(
      matchRecord = record,
      team1Details = record.toBasicMatchUIDetails(true),
      team2Details = record.toBasicMatchUIDetails(false),
      initialShowTeam1 = true,
    )
  }
}

@DarkRealDevicePreview
@Composable
private fun MatchCompleteTeam1WonDarkPreview() {
  val record = sampleCompletedMatch(MatchStatus.TEAM_1_WON)
  AppTheme(darkTheme = true) {
    MatchCompleteContent(
      matchRecord = record,
      team1Details = record.toBasicMatchUIDetails(true),
      team2Details = record.toBasicMatchUIDetails(false),
    )
  }
}

@LightRealDevicePreview
@Composable
private fun MatchCompleteDrawLightPreview() {
  val record = sampleCompletedMatch(MatchStatus.DRAW)
  AppTheme(darkTheme = false) {
    MatchCompleteContent(
      matchRecord = record,
      team1Details = record.toBasicMatchUIDetails(true),
      team2Details = record.toBasicMatchUIDetails(false),
    )
  }
}
