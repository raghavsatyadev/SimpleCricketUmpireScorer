package io.github.raghavsatyadev.library.support.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.appkit.energy.EnergySecondaryButton
import io.github.raghavsatyadev.appkit.energy.GlassPanel
import io.github.raghavsatyadev.library.support.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import scus.composeapp.generated.resources.Res
import scus.composeapp.generated.resources.back
import scus.composeapp.generated.resources.match_not_found
import scus.composeapp.generated.resources.match_not_found_message

/** Fallback shown when a match ID no longer exists in the database. */
@Composable
fun MatchNotFoundState(onBack: () -> Unit, modifier: Modifier = Modifier) {
  Box(modifier = modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
    GlassPanel(shape = RoundedCornerShape(24.dp), modifier = Modifier.widthIn(max = 420.dp)) {
      Column(
        modifier = Modifier.padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Text(
          text = stringResource(Res.string.match_not_found),
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.Bold,
          textAlign = TextAlign.Center,
        )
        Text(
          text = stringResource(Res.string.match_not_found_message),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
        EnergySecondaryButton(onClick = onBack) { Text(stringResource(Res.string.back)) }
      }
    }
  }
}

@LightPreview
@Composable
private fun MatchNotFoundLightPreview() {
  AppTheme(darkTheme = false) { Surface { MatchNotFoundState(onBack = {}) } }
}

@DarkPreview
@Composable
private fun MatchNotFoundDarkPreview() {
  AppTheme(darkTheme = true) { Surface { MatchNotFoundState(onBack = {}) } }
}
