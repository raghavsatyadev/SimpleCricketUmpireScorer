@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.library.ui.match_record

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.library.support.components.DarkPreview
import io.github.raghavsatyadev.library.support.components.LightPreview
import io.github.raghavsatyadev.library.support.preferences.ExtrasRule
import io.github.raghavsatyadev.library.support.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import scus.composeapp.generated.resources.Res
import scus.composeapp.generated.resources.extra_reball_only
import scus.composeapp.generated.resources.extra_reball_plus_one
import scus.composeapp.generated.resources.extra_run_only

/** The wide / no-ball tally, labelled with what the saved [rule] will score. */
@Composable
internal fun ExtrasButton(
  rule: ExtrasRule,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  canAddBall: Boolean = true,
) {
  val label =
    when (rule) {
      ExtrasRule.REBALL_PLUS_ONE -> Res.string.extra_reball_plus_one
      ExtrasRule.REBALL_ONLY -> Res.string.extra_reball_only
      ExtrasRule.RUN_ONLY_NO_REBALL -> Res.string.extra_run_only
    }
  val enabled =
    rule != ExtrasRule.REBALL_ONLY && (rule != ExtrasRule.RUN_ONLY_NO_REBALL || canAddBall)
  FilledTonalButton(
    onClick = onClick,
    shapes = ButtonDefaults.shapes(),
    // A re-bowl with no run changes nothing, and a ball-counting extra stops at the overs limit.
    enabled = enabled,
    modifier = modifier.heightIn(min = 48.dp),
  ) {
    Text(stringResource(label))
  }
}

@LightPreview
@Composable
private fun ExtrasButtonLightPreview() {
  AppTheme(darkTheme = false) {
    Surface {
      Column {
        ExtrasRule.entries.forEach { ExtrasButton(it, {}, Modifier.fillMaxWidth()) }
      }
    }
  }
}

@DarkPreview
@Composable
private fun ExtrasButtonDarkPreview() {
  AppTheme(darkTheme = true) {
    Surface {
      Column {
        ExtrasRule.entries.forEach { ExtrasButton(it, {}, Modifier.fillMaxWidth()) }
      }
    }
  }
}
