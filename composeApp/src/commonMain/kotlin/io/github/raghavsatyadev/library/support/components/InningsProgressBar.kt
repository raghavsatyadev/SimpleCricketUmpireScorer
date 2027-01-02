package io.github.raghavsatyadev.library.support.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.appkit.energy.EnergyBar
import io.github.raghavsatyadev.appkit.energy.EnergyHue
import io.github.raghavsatyadev.appkit.energy.LocalAppEnergyHue
import io.github.raghavsatyadev.appkit.motion.animationsEnabled
import io.github.raghavsatyadev.library.support.theme.AppMotion
import io.github.raghavsatyadev.library.support.theme.AppTheme

/** Borealis innings progress meter: Emerald on pace, Coral when behind the required run rate. */
@Composable
fun InningsProgressBar(progress: Float, behind: Boolean, modifier: Modifier = Modifier) {
  val target = progress.coerceIn(0f, 1f)
  val animate = animationsEnabled()
  val animated by
    animateFloatAsState(
      targetValue = target,
      animationSpec = AppMotion.dataSpec(),
      label = "innings progress",
    )
  EnergyBar(
    progress = { if (animate) animated else target },
    hue = if (behind) EnergyHue.Coral else LocalAppEnergyHue.current,
    modifier = modifier.fillMaxWidth(),
    thickness = 10.dp,
  )
}

@Composable
private fun InningsProgressBarPreviewContent() {
  Column(modifier = Modifier.padding(16.dp)) {
    InningsProgressBar(progress = 0.4f, behind = false)
    InningsProgressBar(
      progress = 0.7f,
      behind = true,
      modifier = Modifier.padding(top = 16.dp),
    )
  }
}

@LightPreview
@Composable
private fun InningsProgressBarLightPreview() {
  AppTheme(darkTheme = false) { InningsProgressBarPreviewContent() }
}

@DarkPreview
@Composable
private fun InningsProgressBarDarkPreview() {
  AppTheme(darkTheme = true) { InningsProgressBarPreviewContent() }
}
