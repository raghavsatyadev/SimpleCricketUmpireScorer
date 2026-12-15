@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.library.ui.dashboard

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.appkit.diagnostics.ui.DiagnosticsSettingsSection
import io.github.raghavsatyadev.appkit.theme.ui.ExpressiveThemeSwitchRow
import io.github.raghavsatyadev.library.support.Constants
import io.github.raghavsatyadev.library.support.components.DarkPreview
import io.github.raghavsatyadev.library.support.components.LightPreview
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecord
import io.github.raghavsatyadev.library.support.preferences.UmpirePreset
import io.github.raghavsatyadev.library.support.theme.AppTheme
import io.github.raghavsatyadev.library.support.theme.LocalAppearance
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import scus.composeapp.generated.resources.Res
import scus.composeapp.generated.resources.ic_privacy
import scus.composeapp.generated.resources.privacy_policy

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
  val properties = MatchRecordProperties.rememberMatchRecordProperties()

  ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
    Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding()) {
      Text(
        text = "Match History (${matchRecords.size})",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
      )
      LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        items(matchRecords, key = { it.matchRecordId }) { record ->
          MatchRecordItem(
            modifier = Modifier.fillMaxWidth().wrapContentHeight(),
            matchRecord = record,
            properties = properties,
            onCopyClick = {
              onDismiss()
              onCopyMatchRecord(record)
            },
            onDeleteClick = { onDeleteMatchRecord(record) },
            onMatchClick = {
              onDismiss()
              onMatchClick(it)
            },
          )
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
  ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
    UmpireSettingsSheetContent(
      preset = preset,
      onUpdatePreset = onUpdatePreset,
      onReplayOnboarding = {
        onDismiss()
        onReplayOnboarding()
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
        .padding(horizontal = 20.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
  ) {
    Text(
      text = "Umpire Presets & Settings",
      style = MaterialTheme.typography.titleLarge,
      fontWeight = FontWeight.Bold,
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Text(
        text = "Default Overs per Inning",
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
      )
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        oversChoices.forEach { overs ->
          FilterChip(
            selected = preset.defaultOvers == overs,
            onClick = { onUpdatePreset { it.copy(defaultOvers = overs) } },
            label = { Text("$overs ov") },
          )
        }
      }
    }

    Row(
      modifier =
        Modifier.fillMaxWidth()
          .clip(RoundedCornerShape(18.dp))
          .background(colors.surfaceContainerHigh)
          .padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "Wide & No-Ball Rule",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.SemiBold,
        )
        Text(
          text = preset.extrasRule.label,
          style = MaterialTheme.typography.bodySmall,
          color = colors.onSurfaceVariant,
        )
      }
      TextButton(
        onClick = { onUpdatePreset { it.copy(extrasRule = it.extrasRule.next()) } },
        shapes = ButtonDefaults.shapes(),
      ) {
        Text("Switch")
      }
    }

    SettingsSwitchRow(
      title = "Haptic Feedback",
      subtitle = "Tactile confirmation on runs, balls, and wickets",
      checked = preset.hapticFeedbackEnabled,
      onCheckedChange = { checked -> onUpdatePreset { it.copy(hapticFeedbackEnabled = checked) } },
    )
    SettingsSwitchRow(
      title = "Keep Screen On",
      subtitle = "Prevent sleep while scoring a live match",
      checked = preset.keepScreenOnEnabled,
      onCheckedChange = { checked -> onUpdatePreset { it.copy(keepScreenOnEnabled = checked) } },
    )

    HorizontalDivider()

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Text(
        text = "Appearance",
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = colors.primary,
      )
      LocalAppearance.current?.let { appearance ->
        Surface(shape = RoundedCornerShape(18.dp), color = colors.surfaceContainerHigh) {
          ExpressiveThemeSwitchRow(mode = appearance.mode, onModeChange = { appearance.mode = it })
        }
      }
    }

    FilledTonalButton(
      onClick = onReplayOnboarding,
      shapes = ButtonDefaults.shapes(),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Text("Re-run Setup Guide")
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Text(
        text = "Diagnostics & Logs",
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = colors.primary,
      )
      DiagnosticsSettingsSection()
    }

    OutlinedButton(
      onClick = { runCatching { uriHandler.openUri(Constants.Links.PRIVACY_POLICY) } },
      shapes = ButtonDefaults.shapes(),
      modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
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
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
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
    Switch(checked = checked, onCheckedChange = onCheckedChange)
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
