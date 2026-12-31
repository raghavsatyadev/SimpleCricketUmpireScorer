// Google AI-Era Borealis Emerald pitch palette for SCUS, with Gold boundaries & Coral wickets.
// Pure OLED #000000 dark canvas and pure #FFFFFF light canvas with quiet smoked/frost glass.

package io.github.raghavsatyadev.library.support.theme

import io.github.raghavsatyadev.appkit.energy.EnergyHue
import io.github.raghavsatyadev.appkit.energy.energyDarkColorScheme
import io.github.raghavsatyadev.appkit.energy.energyLightColorScheme

internal val ScusHue = EnergyHue.Emerald

internal val BrandLightScheme =
  energyLightColorScheme(
    hue = ScusHue,
    secondary = EnergyHue.Gold,
    tertiary = EnergyHue.Coral,
  )

internal val BrandDarkScheme =
  energyDarkColorScheme(
    hue = ScusHue,
    secondary = EnergyHue.Gold,
    tertiary = EnergyHue.Coral,
  )
