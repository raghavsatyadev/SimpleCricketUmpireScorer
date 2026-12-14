package io.github.raghavsatyadev.library.support.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import io.github.raghavsatyadev.appkit.theme.ui.flexFontFamily
import io.github.raghavsatyadev.appkit.theme.ui.flexGrade

private const val TABULAR = "tnum"

// Google Sans Flex has no 750 instance in AppKit's family; ExtraBold is the closest real weight.
private val ScoreboardWeight = FontWeight.ExtraBold

@Composable
fun getAppTypoGraphy(darkTheme: Boolean = false): Typography {
  val grade = flexGrade(darkTheme)
  val scoreboardFamily = flexFontFamily(opsz = 144f, wdth = 92f, rond = 60f, grad = grade)
  val headlineFamily = flexFontFamily(opsz = 48f, wdth = 96f, rond = 55f, grad = grade)
  val bodyFamily = flexFontFamily(opsz = 16f, wdth = 100f, rond = 20f, grad = grade)

  val baseline = Typography()

  // High-impact scoreboard display (opsz 144, ExtraBold, wdth 92, ROND 60) + tabular figures
  // across all scores, overs, CRR, RRR, and match cards so digits never shift sideways.
  return Typography(
    displayLarge =
      baseline.displayLarge.copy(
        fontFamily = scoreboardFamily,
        fontWeight = ScoreboardWeight,
        letterSpacing = (-0.025).em,
        fontFeatureSettings = TABULAR,
      ),
    displayMedium =
      baseline.displayMedium.copy(
        fontFamily = scoreboardFamily,
        fontWeight = ScoreboardWeight,
        letterSpacing = (-0.02).em,
        fontFeatureSettings = TABULAR,
      ),
    displaySmall =
      baseline.displaySmall.copy(
        fontFamily = scoreboardFamily,
        fontWeight = ScoreboardWeight,
        letterSpacing = (-0.015).em,
        fontFeatureSettings = TABULAR,
      ),
    headlineLarge =
      baseline.headlineLarge.copy(
        fontFamily = headlineFamily,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.02).em,
        fontFeatureSettings = TABULAR,
      ),
    headlineMedium =
      baseline.headlineMedium.copy(
        fontFamily = headlineFamily,
        fontWeight = FontWeight.Bold,
        fontFeatureSettings = TABULAR,
      ),
    headlineSmall =
      baseline.headlineSmall.copy(
        fontFamily = headlineFamily,
        fontWeight = FontWeight.Bold,
        fontFeatureSettings = TABULAR,
      ),
    titleLarge =
      baseline.titleLarge.copy(
        fontFamily = headlineFamily,
        fontWeight = FontWeight.SemiBold,
        fontFeatureSettings = TABULAR,
      ),
    titleMedium =
      baseline.titleMedium.copy(
        fontFamily = bodyFamily,
        fontWeight = FontWeight.SemiBold,
        fontFeatureSettings = TABULAR,
      ),
    titleSmall =
      baseline.titleSmall.copy(
        fontFamily = bodyFamily,
        fontWeight = FontWeight.Medium,
        fontFeatureSettings = TABULAR,
      ),
    bodyLarge = baseline.bodyLarge.copy(fontFamily = bodyFamily),
    bodyMedium =
      baseline.bodyMedium.copy(
        fontFamily = bodyFamily,
        fontFeatureSettings = TABULAR,
      ),
    bodySmall = baseline.bodySmall.copy(fontFamily = bodyFamily),
    labelLarge =
      baseline.labelLarge.copy(
        fontFamily = bodyFamily,
        fontWeight = FontWeight.SemiBold,
        fontFeatureSettings = TABULAR,
      ),
    labelMedium = baseline.labelMedium.copy(fontFamily = bodyFamily),
    labelSmall =
      baseline.labelSmall.copy(
        fontFamily = bodyFamily,
        fontFeatureSettings = TABULAR,
      ),
  )
}
