@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.library.support.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import io.github.raghavsatyadev.diagnostics.ui.DiagnosticsSettingsSection
import io.github.raghavsatyadev.library.support.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import scus.composeapp.generated.resources.Res
import scus.composeapp.generated.resources.diagnostics_and_feedback
import scus.composeapp.generated.resources.diagnostics_close
import scus.composeapp.generated.resources.ic_bug_report

/** Opens the opt-in diagnostics switch and the bug report entry point. */
@Composable
fun DiagnosticsButton(modifier: Modifier = Modifier) {
  var open by remember { mutableStateOf(false) }
  val label = stringResource(Res.string.diagnostics_and_feedback)
  IconTooltip(label, modifier = modifier) {
    IconButton(onClick = { open = true }, shapes = IconButtonDefaults.shapes()) {
      Icon(painter = painterResource(Res.drawable.ic_bug_report), contentDescription = label)
    }
  }
  if (open) {
    AlertDialog(
      onDismissRequest = { open = false },
      confirmButton = {
        TextButton(onClick = { open = false }) {
          Text(stringResource(Res.string.diagnostics_close))
        }
      },
      text = { DiagnosticsSettingsSection() },
    )
  }
}

@LightPreview
@DarkPreview
@Composable
private fun DiagnosticsButtonPreview() {
  AppTheme { DiagnosticsButton() }
}
