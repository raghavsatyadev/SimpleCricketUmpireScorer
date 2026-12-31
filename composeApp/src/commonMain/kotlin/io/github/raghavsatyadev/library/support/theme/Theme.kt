@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.library.support.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.appkit.energy.EnergyMotion
import io.github.raghavsatyadev.appkit.energy.LocalAppEnergyHue

private val appShapes =
  Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
  )

@Composable
fun AppTheme(
  darkTheme: Boolean,
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) BrandDarkScheme else BrandLightScheme
  CompositionLocalProvider(LocalAppEnergyHue provides ScusHue) {
    MaterialExpressiveTheme(
      colorScheme = colorScheme,
      typography = getAppTypoGraphy(darkTheme = darkTheme),
      motionScheme = EnergyMotion,
      shapes = appShapes,
      content = content,
    )
  }
}
