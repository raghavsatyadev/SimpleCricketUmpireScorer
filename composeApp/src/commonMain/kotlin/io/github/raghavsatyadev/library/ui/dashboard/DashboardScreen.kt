@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.library.ui.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.raghavsatyadev.appkit.components.IconTooltip
import io.github.raghavsatyadev.appkit.theme.ui.ExpressiveThemeToggleButton
import io.github.raghavsatyadev.library.support.components.AppToolBar
import io.github.raghavsatyadev.library.support.components.DarkRealDevicePreview
import io.github.raghavsatyadev.library.support.components.ENTRANCE_DURATION_MILLIS
import io.github.raghavsatyadev.library.support.components.LightRealDevicePreview
import io.github.raghavsatyadev.library.support.components.ReportDrawn
import io.github.raghavsatyadev.library.support.components.StaggeredEntrance
import io.github.raghavsatyadev.library.support.components.sampleDashboardRecords
import io.github.raghavsatyadev.library.support.components.sharedMatchContainer
import io.github.raghavsatyadev.library.support.components.staggerDelayMillis
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecord
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchStatus
import io.github.raghavsatyadev.library.support.preferences.LocalUmpirePreset
import io.github.raghavsatyadev.library.support.preferences.UmpirePreset
import io.github.raghavsatyadev.library.support.theme.AppTheme
import io.github.raghavsatyadev.library.support.theme.LocalAppearance
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import scus.composeapp.generated.resources.Res
import scus.composeapp.generated.resources.app_name
import scus.composeapp.generated.resources.delete_match_record
import scus.composeapp.generated.resources.delete_match_record_message
import scus.composeapp.generated.resources.ic_delete
import scus.composeapp.generated.resources.no
import scus.composeapp.generated.resources.recent_matches
import scus.composeapp.generated.resources.settings
import scus.composeapp.generated.resources.theme_to_dark
import scus.composeapp.generated.resources.theme_to_light
import scus.composeapp.generated.resources.view_all_count
import scus.composeapp.generated.resources.yes

private const val MAX_INLINE_RECENT_MATCHES = 2

@Composable
fun DashboardScreen(
  viewModel: DashboardScreenViewModel = koinViewModel(),
  onMatchClick: (MatchRecord, Boolean) -> Unit,
  onAddMatchClick: () -> Unit,
  onCopyMatchRecord: (MatchRecord, Boolean) -> Unit,
  onReplayOnboarding: () -> Unit = {},
) {
  // Null until the database answers, so the empty state never flashes before the list.
  val matchRecords by viewModel.matchRecordsFlow.collectAsStateWithLifecycle(initialValue = null)
  val isQuickStarting by viewModel.isQuickStarting.collectAsStateWithLifecycle()
  val presetController = LocalUmpirePreset.current
  val preset = presetController?.preset ?: UmpirePreset()

  DashboardContent(
    matchRecords = matchRecords ?: emptyList(),
    loaded = matchRecords != null,
    isQuickStarting = isQuickStarting,
    preset = preset,
    onAddMatchClick = onAddMatchClick,
    onQuickTossClick = { viewModel.quickStartMatch(preset) { onMatchClick(it, false) } },
    onMatchClick = { onMatchClick(it, false) },
    onSheetMatchClick = { onMatchClick(it, true) },
    onCopyMatchRecord = { onCopyMatchRecord(it, false) },
    onSheetCopyMatchRecord = { onCopyMatchRecord(it, true) },
    onDeleteMatchRecord = { viewModel.deleteMatchRecord(it) },
    onUpdatePreset = { transform -> presetController?.update(transform) },
    onReplayOnboarding = onReplayOnboarding,
  )
}

@Composable
fun DashboardContent(
  matchRecords: List<MatchRecord>,
  loaded: Boolean = true,
  onAddMatchClick: () -> Unit,
  onMatchClick: (MatchRecord) -> Unit,
  onCopyMatchRecord: (MatchRecord) -> Unit,
  onDeleteMatchRecord: (MatchRecord) -> Unit,
  modifier: Modifier = Modifier,
  onSheetMatchClick: (MatchRecord) -> Unit = onMatchClick,
  onSheetCopyMatchRecord: (MatchRecord) -> Unit = onCopyMatchRecord,
  isQuickStarting: Boolean = false,
  onQuickTossClick: () -> Unit = {},
  preset: UmpirePreset = UmpirePreset(),
  onUpdatePreset: ((UmpirePreset) -> UmpirePreset) -> Unit = {},
  onReplayOnboarding: () -> Unit = {},
  initialPendingDelete: MatchRecord? = null,
) {
  ReportDrawn(loaded)
  val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
  var pendingDelete by remember(initialPendingDelete) { mutableStateOf(initialPendingDelete) }
  var showHistorySheet by rememberSaveable { mutableStateOf(false) }
  var showSettingsSheet by rememberSaveable { mutableStateOf(false) }

  // Not before the database answers, or rotation would close the restored sheet.
  LaunchedEffect(loaded, matchRecords.isEmpty()) {
    if (loaded && matchRecords.isEmpty()) showHistorySheet = false
  }

  // Prioritize the most recent live or not-started match for the hero slot.
  val activeMatch =
    remember(matchRecords) {
      matchRecords.firstOrNull { it.status == MatchStatus.IN_PROGRESS }
        ?: matchRecords.firstOrNull { it.status == MatchStatus.NOT_STARTED }
    }
  val otherMatches =
    remember(matchRecords, activeMatch) {
      if (activeMatch == null) matchRecords
      else matchRecords.filterNot { it.matchRecordId == activeMatch.matchRecordId }
    }
  val recentInlineMatches = remember(otherMatches) { otherMatches.take(MAX_INLINE_RECENT_MATCHES) }

  pendingDelete?.let { record ->
    DeleteMatchDialog(
      onConfirm = {
        onDeleteMatchRecord(record)
        pendingDelete = null
      },
      onDismiss = { pendingDelete = null },
    )
  }

  if (showHistorySheet && matchRecords.isNotEmpty()) {
    MatchHistoryBottomSheet(
      matchRecords = matchRecords,
      onMatchClick = onSheetMatchClick,
      onCopyMatchRecord = onSheetCopyMatchRecord,
      onDeleteMatchRecord = { pendingDelete = it },
      onDismiss = { showHistorySheet = false },
    )
  }

  if (showSettingsSheet) {
    UmpireSettingsBottomSheet(
      preset = preset,
      onUpdatePreset = onUpdatePreset,
      onReplayOnboarding = onReplayOnboarding,
      onDismiss = { showSettingsSheet = false },
    )
  }

  val properties = MatchRecordProperties.rememberMatchRecordProperties()
  val motion = MaterialTheme.motionScheme
  var entranceDone by rememberSaveable { mutableStateOf(false) }
  LaunchedEffect(recentInlineMatches.isNotEmpty()) {
    if (recentInlineMatches.isNotEmpty() && !entranceDone) {
      delay((ENTRANCE_DURATION_MILLIS + staggerDelayMillis(recentInlineMatches.size)).toLong())
      entranceDone = true
    }
  }

  Scaffold(
    modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
    topBar = {
      val settingsLabel = stringResource(Res.string.settings)
      AppToolBar(
        title = stringResource(Res.string.app_name),
        scrollBehavior = scrollBehavior,
        actions = {
          LocalAppearance.current?.let { appearance ->
            ExpressiveThemeToggleButton(
              mode = appearance.mode,
              onModeChange = { appearance.mode = it },
              toLightLabel = stringResource(Res.string.theme_to_light),
              toDarkLabel = stringResource(Res.string.theme_to_dark),
            )
          }
          IconTooltip(settingsLabel) {
            IconButton(
              onClick = { showSettingsSheet = true },
              modifier = Modifier.padding(end = 8.dp),
              shapes = IconButtonDefaults.shapes(),
            ) {
              Icon(imageVector = SettingsGearIcon, contentDescription = settingsLabel)
            }
          }
        },
      )
    },
  ) { innerPadding ->
    LazyColumn(
      modifier =
        Modifier.fillMaxSize()
          .padding(innerPadding)
          .wrapContentWidth(Alignment.CenterHorizontally)
          .widthIn(max = 680.dp)
          .fillMaxWidth(),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      item(key = "hero_stage") {
        if (activeMatch != null) {
          HeroLiveMatchCard(
            matchRecord = activeMatch,
            preset = preset,
            onResumeClick = { onMatchClick(activeMatch) },
            onNewMatchClick = onAddMatchClick,
          )
        } else if (loaded) {
          HeroQuickStartCard(
            preset = preset,
            isQuickStarting = isQuickStarting,
            onStartNewMatch = onAddMatchClick,
            onQuickToss = onQuickTossClick,
            onOpenSettings = { showSettingsSheet = true },
          )
        }
      }

      if (matchRecords.isNotEmpty()) {
        item(key = "recent_header") {
          Row(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(Res.string.recent_matches),
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurface,
            )
            TextButton(onClick = { showHistorySheet = true }, shapes = ButtonDefaults.shapes()) {
              Text(stringResource(Res.string.view_all_count, matchRecords.size))
            }
          }
        }

        itemsIndexed(items = recentInlineMatches, key = { _, record -> record.matchRecordId }) {
          index,
          record ->
          StaggeredEntrance(
            index = index,
            play = !entranceDone,
            modifier =
              Modifier.animateItem(
                fadeInSpec = if (entranceDone) motion.defaultEffectsSpec() else null,
                placementSpec = motion.defaultSpatialSpec(),
                fadeOutSpec = motion.defaultEffectsSpec(),
              ),
          ) {
            MatchRecordItem(
              modifier =
                Modifier.sharedMatchContainer(record.matchRecordId)
                  .fillMaxWidth()
                  .wrapContentHeight(),
              matchRecord = record,
              properties = properties,
              onCopyClick = { onCopyMatchRecord(record) },
              onDeleteClick = { pendingDelete = record },
              onMatchClick = onMatchClick,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun DeleteMatchDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
  AlertDialog(
    modifier = Modifier.padding(horizontal = 16.dp).widthIn(max = 520.dp).fillMaxWidth(),
    properties = DialogProperties(usePlatformDefaultWidth = false),
    onDismissRequest = onDismiss,
    icon = { Icon(painter = painterResource(Res.drawable.ic_delete), contentDescription = null) },
    title = { Text(stringResource(Res.string.delete_match_record)) },
    text = { Text(stringResource(Res.string.delete_match_record_message)) },
    confirmButton = {
      TextButton(
        onClick = onConfirm,
        shapes = ButtonDefaults.shapes(),
        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
      ) {
        Text(stringResource(Res.string.yes))
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss, shapes = ButtonDefaults.shapes()) {
        Text(stringResource(Res.string.no))
      }
    },
  )
}

@LightRealDevicePreview
@Composable
private fun DashboardPopulatedLightPreview() {
  AppTheme(darkTheme = false) {
    DashboardContent(
      matchRecords = sampleDashboardRecords(),
      loaded = true,
      onAddMatchClick = {},
      onMatchClick = {},
      onCopyMatchRecord = {},
      onDeleteMatchRecord = {},
    )
  }
}

@DarkRealDevicePreview
@Composable
private fun DashboardPopulatedDarkPreview() {
  AppTheme(darkTheme = true) {
    DashboardContent(
      matchRecords = sampleDashboardRecords(),
      loaded = true,
      onAddMatchClick = {},
      onMatchClick = {},
      onCopyMatchRecord = {},
      onDeleteMatchRecord = {},
    )
  }
}

@LightRealDevicePreview
@Composable
private fun DashboardEmptyLightPreview() {
  AppTheme(darkTheme = false) {
    DashboardContent(
      matchRecords = emptyList(),
      loaded = true,
      onAddMatchClick = {},
      onMatchClick = {},
      onCopyMatchRecord = {},
      onDeleteMatchRecord = {},
    )
  }
}

@DarkRealDevicePreview
@Composable
private fun DashboardEmptyDarkPreview() {
  AppTheme(darkTheme = true) {
    DashboardContent(
      matchRecords = emptyList(),
      loaded = true,
      onAddMatchClick = {},
      onMatchClick = {},
      onCopyMatchRecord = {},
      onDeleteMatchRecord = {},
    )
  }
}

@DarkRealDevicePreview
@Composable
private fun DashboardDeleteDialogDarkPreview() {
  val records = sampleDashboardRecords()
  AppTheme(darkTheme = true) {
    DashboardContent(
      matchRecords = records,
      loaded = true,
      onAddMatchClick = {},
      onMatchClick = {},
      onCopyMatchRecord = {},
      onDeleteMatchRecord = {},
      initialPendingDelete = records.first(),
    )
  }
}
