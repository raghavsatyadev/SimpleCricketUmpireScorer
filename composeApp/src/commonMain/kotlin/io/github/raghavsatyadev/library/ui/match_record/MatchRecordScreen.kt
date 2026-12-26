@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.library.ui.match_record

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.raghavsatyadev.appkit.components.CelebrationKind
import io.github.raghavsatyadev.appkit.components.CelebrationOverlay
import io.github.raghavsatyadev.appkit.components.IconTooltip
import io.github.raghavsatyadev.appkit.motion.FlyToTargetHost
import io.github.raghavsatyadev.appkit.motion.animationsEnabled
import io.github.raghavsatyadev.appkit.motion.flySource
import io.github.raghavsatyadev.appkit.motion.rememberFlyToTargetState
import io.github.raghavsatyadev.library.support.components.AppToolBar
import io.github.raghavsatyadev.library.support.components.DarkRealDevicePreview
import io.github.raghavsatyadev.library.support.components.LightRealDevicePreview
import io.github.raghavsatyadev.library.support.components.MatchNotFoundState
import io.github.raghavsatyadev.library.support.components.firstInningSampleDetails
import io.github.raghavsatyadev.library.support.components.screenChrome
import io.github.raghavsatyadev.library.support.components.secondInningChaseSampleDetails
import io.github.raghavsatyadev.library.support.components.sharedMatchContainer
import io.github.raghavsatyadev.library.support.models.BasicMatchUIDetails
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecord
import io.github.raghavsatyadev.library.support.preferences.ExtrasRule
import io.github.raghavsatyadev.library.support.preferences.KeepScreenOnEffect
import io.github.raghavsatyadev.library.support.preferences.LocalUmpirePreset
import io.github.raghavsatyadev.library.support.theme.AppMotion
import io.github.raghavsatyadev.library.support.theme.AppTheme
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import scus.composeapp.generated.resources.Res
import scus.composeapp.generated.resources.celebrate_runs
import scus.composeapp.generated.resources.celebrate_wicket
import scus.composeapp.generated.resources.end_inning
import scus.composeapp.generated.resources.end_match
import scus.composeapp.generated.resources.ic_refresh
import scus.composeapp.generated.resources.match_record_title
import scus.composeapp.generated.resources.reset_match

@Composable
fun MatchRecordScreen(
  matchRecordId: String,
  preview: MatchRecord? = null,
  fromSheet: Boolean = false,
  viewModel: MatchRecordScreenViewModel = koinViewModel(),
  onBack: () -> Unit = {},
  onMatchCompleted: (MatchRecord) -> Unit = {},
) {
  var showResetDialog by rememberSaveable { mutableStateOf(false) }
  var showEditOversDialog by rememberSaveable { mutableStateOf(false) }
  var pendingEndAction by rememberSaveable { mutableStateOf<EndAction?>(null) }

  // Synchronous, before the first frame, so the screen is complete while its card grows into it.
  remember(preview) { viewModel.showPreview(preview) }
  LaunchedEffect(matchRecordId) { viewModel.loadMatchRecord(matchRecordId) }

  val recordState by viewModel.matchRecordEvent.collectAsStateWithLifecycle()
  val hasLoadedFromDb by viewModel.hasLoadedFromDb.collectAsStateWithLifecycle()
  val matchNotFound by viewModel.matchNotFound.collectAsStateWithLifecycle()
  val completedRecord by viewModel.completedRecord.collectAsStateWithLifecycle()

  LaunchedEffect(completedRecord) {
    completedRecord?.let { onMatchCompleted(it) }
  }

  val containerModifier =
    if (fromSheet) Modifier else Modifier.sharedMatchContainer(matchRecordId, fullScreen = true)

  MatchRecordContent(
    record = recordState,
    matchId = matchRecordId,
    hasLoadedFromDb = hasLoadedFromDb,
    matchNotFound = matchNotFound,
    showResetDialog = showResetDialog,
    showEditOversDialog = showEditOversDialog,
    pendingEndAction = pendingEndAction,
    onBack = onBack,
    onRequestEndAction = { action ->
      if (pendingEndAction == null) pendingEndAction = action
    },
    onConfirmEndAction = { action ->
      when (action) {
        EndAction.END_INNING -> viewModel.endInning(matchRecordId)
        EndAction.END_MATCH -> viewModel.endMatch(matchRecordId)
      }
      pendingEndAction = null
    },
    onDismissEndAction = { pendingEndAction = null },
    onSetWicket = { viewModel.setWicket(matchRecordId, it) },
    onSetBall = { balls, isAdd -> viewModel.setBall(matchRecordId, balls, isAdd) },
    onSetRun = { runs, isAdd -> viewModel.setRun(matchRecordId, runs, isAdd) },
    onExtra = { viewModel.addExtra(matchRecordId, it) },
    onShowResetDialog = { showResetDialog = true },
    onDismissResetDialog = { showResetDialog = false },
    onResetMatch = { viewModel.reset(matchRecordId, it) },
    onShowEditOversDialog = { showEditOversDialog = true },
    onDismissEditOversDialog = { showEditOversDialog = false },
    onEditTotalOvers = { viewModel.editTotalOvers(matchRecordId, it) },
    modifier = containerModifier,
  )
}

@Composable
fun MatchRecordContent(
  record: BasicMatchUIDetails?,
  matchId: String = "",
  hasLoadedFromDb: Boolean = true,
  matchNotFound: Boolean = false,
  showResetDialog: Boolean = false,
  showEditOversDialog: Boolean = false,
  pendingEndAction: EndAction? = null,
  onBack: () -> Unit = {},
  onRequestEndAction: (EndAction) -> Unit = {},
  onConfirmEndAction: (EndAction) -> Unit = {},
  onDismissEndAction: () -> Unit = {},
  onSetWicket: (shouldAdd: Boolean) -> Unit = {},
  onSetBall: (balls: Int, shouldAdd: Boolean) -> Unit = { _, _ -> },
  onSetRun: (runs: Int, shouldAdd: Boolean) -> Unit = { _, _ -> },
  onExtra: (ExtrasRule) -> Unit = {},
  onShowResetDialog: () -> Unit = {},
  onDismissResetDialog: () -> Unit = {},
  onResetMatch: (resetFull: Boolean) -> Unit = {},
  onShowEditOversDialog: () -> Unit = {},
  onDismissEditOversDialog: () -> Unit = {},
  onEditTotalOvers: (editedOversInBalls: Int) -> Unit = {},
  modifier: Modifier = Modifier,
) {
  if (record != null && showResetDialog) {
    ResetDialog(
      record = record,
      onReset = {
        onResetMatch(it)
        onDismissResetDialog()
      },
      dismissDialog = onDismissResetDialog,
    )
  }

  if (record != null && showEditOversDialog) {
    EditOversDialog(
      record = record,
      editedOversInBalls = {
        onEditTotalOvers(it)
        onDismissEditOversDialog()
      },
      dismissDialog = onDismissEditOversDialog,
    )
  }

  if (record != null && pendingEndAction != null) {
    ConfirmEndDialog(
      action = pendingEndAction,
      onConfirm = { onConfirmEndAction(pendingEndAction) },
      dismissDialog = onDismissEndAction,
    )
  }

  val slide = AppMotion.tapDataSpec<IntOffset>()
  val fade = AppMotion.tapDataSpec<Float>()
  val animate = animationsEnabled()
  // The record arrives a moment after the screen opens; it fades in rather than popping in while
  // the card is still growing into the screen.
  val contentSpec = AppMotion.effectsSpec<Float>()
  val contentAlpha = remember { Animatable(if (record != null) 1f else 0f) }
  LaunchedEffect(record != null) { if (record != null) contentAlpha.animateTo(1f, contentSpec) }
  val umpirePreset = LocalUmpirePreset.current?.preset
  KeepScreenOnEffect(enabled = umpirePreset?.keepScreenOnEnabled ?: true)
  val hapticsEnabled = umpirePreset?.hapticFeedbackEnabled ?: true
  val haptic = LocalHapticFeedback.current
  // The direction of the last change, read when the score swaps: an undo resolves plainer.
  var lastWasUndo by remember { mutableStateOf(false) }
  // Adding is a light tick; taking back is a reject buzz, so a wrong tap feels different.
  val add = { action: () -> Unit ->
    if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
    lastWasUndo = false
    action()
  }
  val undo = { action: () -> Unit ->
    if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.Reject)
    lastWasUndo = true
    action()
  }
  val flights = rememberFlyToTargetState()
  val motion = rememberScoringMotion(record, hasLoadedFromDb, flights, hapticsEnabled)
  // Which button each run and ball came from, so it flies from the one that was tapped.
  val setRun = { runs: Int, shouldAdd: Boolean ->
    if (shouldAdd) motion.runSource = ScoreFlyKey.RunButton
    onSetRun(runs, shouldAdd)
  }
  val setBall = { balls: Int, shouldAdd: Boolean ->
    if (shouldAdd) motion.ballSource = ScoreFlyKey.BallButton
    onSetBall(balls, shouldAdd)
  }
  val addExtra = { rule: ExtrasRule ->
    motion.runSource = ScoreFlyKey.ExtrasButton
    motion.ballSource = ScoreFlyKey.ExtrasButton
    onExtra(rule)
  }
  // Plain non-snapshot holder so layout updates (including wicket shake) never recompose the
  // scaffold; origin is captured once per celebration event.
  val celebrationAnchor = remember { CelebrationAnchorHolder() }

  val canAddWicket = record != null && record.currentWickets < MAX_WICKETS
  val canAddBall =
    record != null && (record.ballsPerInning <= 0 || record.currentBalls < record.ballsPerInning)

  // The tap already ticks, so a landing stays silent.
  FlyToTargetHost(modifier = modifier, state = flights, hapticsEnabled = false) {
    Scaffold(
      topBar = {
        val title = record?.currentTeamName ?: stringResource(Res.string.match_record_title)
        AppToolBar(
          modifier = Modifier.screenChrome(),
          title = title,
          onNavigateBack = onBack,
          centerTitle = false,
          actions = {
            if (record != null) {
              val resetLabel = stringResource(Res.string.reset_match)
              IconTooltip(resetLabel) {
                IconButton(onClick = onShowResetDialog, shapes = IconButtonDefaults.shapes()) {
                  Icon(
                    painter = painterResource(Res.drawable.ic_refresh),
                    contentDescription = resetLabel,
                  )
                }
              }
              FilledTonalButton(
                shapes = ButtonDefaults.shapes(),
                onClick = {
                  onRequestEndAction(
                    if (record.isFirstInningComplete) EndAction.END_MATCH else EndAction.END_INNING
                  )
                },
                colors =
                  ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                  ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.padding(end = 8.dp),
              ) {
                Text(
                  text =
                    if (record.isFirstInningComplete) {
                      stringResource(Res.string.end_match)
                    } else {
                      stringResource(Res.string.end_inning)
                    },
                  style = MaterialTheme.typography.labelLarge,
                )
              }
            }
          },
        )
      }
    ) { padding ->
      if (matchNotFound) {
        MatchNotFoundState(onBack = onBack, modifier = Modifier.padding(padding))
        return@Scaffold
      }
      if (record == null) {
        // The record loads in a few milliseconds; the indicator only shows when it takes longer, so
        // it never flashes during the card's transform.
        var slow by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) {
          delay(LOADING_INDICATOR_DELAY_MILLIS)
          slow = true
        }
        Box(
          modifier = Modifier.fillMaxSize().padding(padding),
          contentAlignment = Alignment.Center,
        ) {
          if (slow) LoadingIndicator()
        }
        return@Scaffold
      }
      Box(
        modifier =
          Modifier.fillMaxSize().onGloballyPositioned {
            celebrationAnchor.overlayOrigin = it.positionInRoot()
            celebrationAnchor.overlaySize = it.size
          },
        contentAlignment = Alignment.TopCenter,
      ) {
        val extrasRule = umpirePreset?.extrasRule ?: ExtrasRule.REBALL_PLUS_ONE
        BoxWithConstraints(
          modifier =
            Modifier.fillMaxSize()
              .padding(padding)
              .padding(horizontal = 16.dp, vertical = 12.dp)
              .graphicsLayer { alpha = contentAlpha.value },
          contentAlignment = Alignment.TopCenter,
        ) {
          if (maxHeight < COMPACT_LANDSCAPE_HEIGHT && maxWidth > maxHeight) {
            MatchRecordLandscapeLayout(
              record = record,
              matchId = matchId,
              lastWasUndo = lastWasUndo,
              slide = slide,
              fade = fade,
              animate = animate,
              extrasRule = extrasRule,
              canAddWicket = canAddWicket,
              canAddBall = canAddBall,
              add = add,
              undo = undo,
              onShowEditOversDialog = onShowEditOversDialog,
              onScorePositioned = { celebrationAnchor.scoreCenter = it },
              scoreModifier = motion.shakeModifier,
              onExtra = addExtra,
              onSetWicket = onSetWicket,
              onSetBall = setBall,
              onSetRun = setRun,
            )
          } else {
            Column(modifier = Modifier.widthIn(max = 640.dp).fillMaxSize()) {
              // The match header, hero scoreboard, and Bento rate pills share the upper space
              // evenly
              // so the live score and overs own the focal center without dead top whitespace;
              // scoring
              // controls stay pinned at the bottom.
              BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
                Column(
                  modifier =
                    Modifier.fillMaxWidth()
                      .verticalScroll(rememberScrollState())
                      .heightIn(min = maxHeight),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.SpaceEvenly,
                ) {
                  MatchHeader(
                    record = record,
                    matchId = matchId,
                    modifier = Modifier.fillMaxWidth(),
                  )
                  MatchScore(
                    record = record,
                    matchId = matchId,
                    lastWasUndo = lastWasUndo,
                    slide = slide,
                    fade = fade,
                    animate = animate,
                    isInningsOver = !canAddWicket || !canAddBall,
                    showEditOversDialog = onShowEditOversDialog,
                    onScorePositioned = { celebrationAnchor.scoreCenter = it },
                    modifier = motion.shakeModifier.fillMaxWidth().padding(vertical = 8.dp),
                  )
                  MatchRates(record = record, modifier = Modifier.fillMaxWidth().screenChrome())
                }
              }
              ExtrasButton(
                rule = extrasRule,
                canAddBall = canAddBall,
                onClick = { add { addExtra(extrasRule) } },
                modifier =
                  Modifier.fillMaxWidth()
                    .padding(top = 12.dp)
                    .screenChrome()
                    .flySource(ScoreFlyKey.ExtrasButton),
              )
              ScoringButtons(
                add = add,
                undo = undo,
                setWicket = onSetWicket,
                setBall = setBall,
                setRun = setRun,
                canAddWicket = canAddWicket,
                canAddBall = canAddBall,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp).screenChrome(),
              )
            }
          }
        }
        // Over everything, but with no pointer input: taps reach the scoring buttons beneath it.
        CelebrationOverlay(
          trigger = motion.celebrationTrigger,
          kind = motion.celebrationKind,
          label =
            if (motion.celebrationKind == CelebrationKind.Shower) {
              stringResource(Res.string.celebrate_runs, motion.milestoneRuns)
            } else {
              stringResource(Res.string.celebrate_wicket)
            },
          origin = remember(motion.celebrationTrigger) { celebrationAnchor.resolveOrigin() },
          colors =
            listOf(
              MaterialTheme.colorScheme.primary,
              MaterialTheme.colorScheme.tertiary,
              MaterialTheme.colorScheme.secondary,
              MaterialTheme.colorScheme.error,
            ),
          modifier = Modifier.fillMaxSize(),
        )
      }
    }
  }
}

@LightRealDevicePreview
@Composable
private fun MatchRecordFirstInningLightPreview() {
  AppTheme(darkTheme = false) { MatchRecordContent(record = firstInningSampleDetails) }
}

@DarkRealDevicePreview
@Composable
private fun MatchRecordFirstInningDarkPreview() {
  AppTheme(darkTheme = true) { MatchRecordContent(record = firstInningSampleDetails) }
}

@LightRealDevicePreview
@Composable
private fun MatchRecordChaseLightPreview() {
  AppTheme(darkTheme = false) { MatchRecordContent(record = secondInningChaseSampleDetails) }
}

@DarkRealDevicePreview
@Composable
private fun MatchRecordChaseDarkPreview() {
  AppTheme(darkTheme = true) { MatchRecordContent(record = secondInningChaseSampleDetails) }
}

@DarkRealDevicePreview
@Composable
private fun MatchRecordResetDialogDarkPreview() {
  AppTheme(darkTheme = true) {
    MatchRecordContent(record = secondInningChaseSampleDetails, showResetDialog = true)
  }
}

private const val LOADING_INDICATOR_DELAY_MILLIS = 400L

/** Compact height threshold below which the two-pane landscape layout is used. */
private val COMPACT_LANDSCAPE_HEIGHT = 480.dp

/** Non-snapshot coordinates for [CelebrationOverlay], with top-center fallback if outside. */
private class CelebrationAnchorHolder {
  var scoreCenter: Offset = Offset.Unspecified
  var overlayOrigin: Offset = Offset.Zero
  var overlaySize: IntSize = IntSize.Zero

  fun resolveOrigin(): Offset {
    val fallback = Offset(overlaySize.width / 2f, overlaySize.height * 0.25f)
    if (scoreCenter == Offset.Unspecified || overlaySize == IntSize.Zero) return fallback
    val relative = scoreCenter - overlayOrigin
    val inside =
      relative.x in 0f..overlaySize.width.toFloat() &&
        relative.y in 0f..overlaySize.height.toFloat()
    return if (inside) relative else fallback
  }
}
