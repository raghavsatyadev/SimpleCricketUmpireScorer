@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.library.ui.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.appkit.components.EcosystemApps
import io.github.raghavsatyadev.appkit.components.RelatedAppsSection
import io.github.raghavsatyadev.appkit.diagnostics.DiagnosticsManager
import io.github.raghavsatyadev.appkit.diagnostics.ui.DiagnosticsSettingsSection
import io.github.raghavsatyadev.appkit.energy.EnergyChip
import io.github.raghavsatyadev.appkit.energy.EnergyDivider
import io.github.raghavsatyadev.appkit.energy.EnergyGhostButton
import io.github.raghavsatyadev.appkit.energy.EnergySecondaryButton
import io.github.raghavsatyadev.appkit.energy.EnergySheet
import io.github.raghavsatyadev.appkit.energy.EnergySwitch
import io.github.raghavsatyadev.appkit.energy.EnergyThemeSwitchRow
import io.github.raghavsatyadev.appkit.energy.GlassPanel
import io.github.raghavsatyadev.appkit.updater.ui.UpdateSettingsRow
import io.github.raghavsatyadev.library.support.Constants
import io.github.raghavsatyadev.library.support.components.DarkPreview
import io.github.raghavsatyadev.library.support.components.LightPreview
import io.github.raghavsatyadev.library.support.components.LocalEntryVisibilityScope
import io.github.raghavsatyadev.library.support.components.LocalSharedTransitionScope
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecord
import io.github.raghavsatyadev.library.support.preferences.UmpirePreset
import io.github.raghavsatyadev.library.support.theme.AppTheme
import io.github.raghavsatyadev.library.support.theme.LocalAppUpdates
import io.github.raghavsatyadev.library.support.theme.LocalAppearance
import io.github.raghavsatyadev.library.support.theme.LocalSelfUpdateEnabled
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import scus.composeapp.generated.resources.Res
import scus.composeapp.generated.resources.appearance
import scus.composeapp.generated.resources.default_overs_per_innings
import scus.composeapp.generated.resources.haptic_feedback_subtitle
import scus.composeapp.generated.resources.haptic_feedback_title
import scus.composeapp.generated.resources.ic_privacy
import scus.composeapp.generated.resources.keep_screen_on_subtitle
import scus.composeapp.generated.resources.keep_screen_on_title
import scus.composeapp.generated.resources.match_history_count
import scus.composeapp.generated.resources.overs_chip
import scus.composeapp.generated.resources.privacy_policy
import scus.composeapp.generated.resources.rerun_setup_guide
import scus.composeapp.generated.resources.switch_rule
import scus.composeapp.generated.resources.switch_wide_no_ball_rule_cd
import scus.composeapp.generated.resources.umpire_presets_and_settings
import scus.composeapp.generated.resources.wide_no_ball_rule

/** Secondary bottom sheet holding the full match archive so Home stays uncluttered. */
@Composable
internal fun MatchHistoryBottomSheet(
  matchRecords: List<MatchRecord>,
  onMatchClick: (MatchRecord) -> Unit,
  onCopyMatchRecord: (MatchRecord) -> Unit,
  onDeleteMatchRecord: (MatchRecord) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val scope = rememberCoroutineScope()
  val properties = MatchRecordProperties.rememberMatchRecordProperties()

  fun dismissThen(action: () -> Unit) {
    scope.launch {
      sheetState.hide()
      onDismiss()
      action()
    }
  }

  EnergySheet(onDismissRequest = onDismiss, sheetState = sheetState) {
    Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
      Text(
        text = stringResource(Res.string.match_history_count, matchRecords.size),
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
      )
      // Items in this modal window must not register duplicate shared keys with the dashboard.
      CompositionLocalProvider(
        LocalSharedTransitionScope provides null,
        LocalEntryVisibilityScope provides null,
      ) {
        LazyColumn(
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          items(matchRecords, key = { it.matchRecordId }) { record ->
            MatchRecordItem(
              modifier = Modifier.fillMaxWidth().wrapContentHeight(),
              matchRecord = record,
              properties = properties,
              onCopyClick = { dismissThen { onCopyMatchRecord(record) } },
              onDeleteClick = { onDeleteMatchRecord(record) },
              onMatchClick = { clicked -> dismissThen { onMatchClick(clicked) } },
            )
          }
        }
      }
    }
  }
}

/**
 * Settings & Match Presets sheet: edit defaults, toggle theme/feel, replay onboarding, diagnostics.
 */
@Composable
internal fun UmpireSettingsBottomSheet(
  preset: UmpirePreset,
  onUpdatePreset: ((UmpirePreset) -> UmpirePreset) -> Unit,
  onReplayOnboarding: () -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  val scope = rememberCoroutineScope()
  EnergySheet(onDismissRequest = onDismiss, sheetState = sheetState) {
    UmpireSettingsSheetContent(
      preset = preset,
      onUpdatePreset = onUpdatePreset,
      onReplayOnboarding = {
        scope.launch {
          sheetState.hide()
          onDismiss()
          onReplayOnboarding()
        }
      },
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun UmpireSettingsSheetContent(
  preset: UmpirePreset,
  onUpdatePreset: ((UmpirePreset) -> UmpirePreset) -> Unit,
  onReplayOnboarding: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val colors = MaterialTheme.colorScheme
  val uriHandler = LocalUriHandler.current
  val oversChoices = listOf(6, 8, 10, 15, 20, 50)

  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .navigationBarsPadding()
        .padding(vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    // The appearance row brings its own 16dp side padding, so the rest is inset around it.
    val inset = Modifier.padding(horizontal = 20.dp)
    Text(
      modifier = inset,
      text = stringResource(Res.string.umpire_presets_and_settings),
      style = MaterialTheme.typography.titleLarge,
      fontWeight = FontWeight.Bold,
    )

    Column(modifier = inset, verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Text(
        text = stringResource(Res.string.default_overs_per_innings),
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
      )
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        oversChoices.forEach { overs ->
          EnergyChip(
            selected = preset.defaultOvers == overs,
            onClick = { onUpdatePreset { it.copy(defaultOvers = overs) } },
          ) {
            Text(stringResource(Res.string.overs_chip, overs))
          }
        }
      }
    }

    val ruleSwitchCd =
      stringResource(Res.string.switch_wide_no_ball_rule_cd, preset.extrasRule.label)
    GlassPanel(
      modifier = inset.fillMaxWidth(),
      shape = RoundedCornerShape(18.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stringResource(Res.string.wide_no_ball_rule),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
          )
          Text(
            text = preset.extrasRule.label,
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
          )
        }
        EnergyGhostButton(
          onClick = { onUpdatePreset { it.copy(extrasRule = it.extrasRule.next()) } },
          modifier = Modifier.semantics { contentDescription = ruleSwitchCd },
        ) {
          Text(stringResource(Res.string.switch_rule))
        }
      }
    }

    SettingsSwitchRow(
      title = stringResource(Res.string.haptic_feedback_title),
      subtitle = stringResource(Res.string.haptic_feedback_subtitle),
      checked = preset.hapticFeedbackEnabled,
      onCheckedChange = { checked -> onUpdatePreset { it.copy(hapticFeedbackEnabled = checked) } },
      modifier = inset,
    )
    SettingsSwitchRow(
      title = stringResource(Res.string.keep_screen_on_title),
      subtitle = stringResource(Res.string.keep_screen_on_subtitle),
      checked = preset.keepScreenOnEnabled,
      onCheckedChange = { checked -> onUpdatePreset { it.copy(keepScreenOnEnabled = checked) } },
      modifier = inset,
    )

    EnergyDivider(modifier = inset)

    LocalAppearance.current?.let { appearance ->
      GlassPanel(shape = RoundedCornerShape(20.dp), modifier = inset.fillMaxWidth()) {
        EnergyThemeSwitchRow(
          mode = appearance.mode,
          onModeChange = { appearance.mode = it },
          title = stringResource(Res.string.appearance),
          lightLabel = "Light",
          darkLabel = "Dark",
        )
      }
    }

    LocalAppUpdates.current
      ?.takeIf { it.isEnabled }
      ?.let { updates ->
        GlassPanel(shape = RoundedCornerShape(20.dp), modifier = inset.fillMaxWidth()) {
          UpdateSettingsRow(updates = updates)
        }
      }

    EnergySecondaryButton(
      onClick = onReplayOnboarding,
      modifier = inset.fillMaxWidth(),
    ) {
      Text(stringResource(Res.string.rerun_setup_guide))
    }

    // The AppKit card carries its own "Diagnostics & Logs" title.
    DiagnosticsSettingsSection(modifier = inset)

    RelatedAppsSection(
      apps = if (LocalSelfUpdateEnabled.current) listOf(EcosystemApps.ReleaseDeck) else emptyList(),
      modifier = inset,
    )

    EnergySecondaryButton(
      onClick = {
        runCatching { uriHandler.openUri(Constants.Links.PRIVACY_POLICY) }
          .onFailure { error ->
            DiagnosticsManager.recordNonFatal(
              "Settings",
              "Failed to open Privacy Policy URI",
              error,
            )
          }
      },
      modifier = inset.fillMaxWidth().padding(bottom = 12.dp),
    ) {
      Icon(
        painter = painterResource(Res.drawable.ic_privacy),
        contentDescription = null,
        modifier = Modifier.size(18.dp),
      )
      Spacer(Modifier.size(8.dp))
      Text(stringResource(Res.string.privacy_policy))
    }
  }
}

@Composable
private fun SettingsSwitchRow(
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
        .padding(vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    EnergySwitch(checked = checked, onCheckedChange = null)
  }
}

@LightPreview
@Composable
private fun UmpireSettingsSheetLightPreview() {
  AppTheme(darkTheme = false) {
    Surface {
      UmpireSettingsSheetContent(
        preset = UmpirePreset(),
        onUpdatePreset = {},
        onReplayOnboarding = {},
      )
    }
  }
}

@DarkPreview
@Composable
private fun UmpireSettingsSheetDarkPreview() {
  AppTheme(darkTheme = true) {
    Surface {
      UmpireSettingsSheetContent(
        preset = UmpirePreset(),
        onUpdatePreset = {},
        onReplayOnboarding = {},
      )
    }
  }
}
