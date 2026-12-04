@file:OptIn(ExperimentalTextApi::class)

package io.github.raghavsatyadev.library.support.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import org.jetbrains.compose.resources.Font
import scus.composeapp.generated.resources.Res
import scus.composeapp.generated.resources.gflex_variable

private const val TABULAR = "tnum"
private val ScoreboardWeight = FontWeight(750)

@Composable
private fun googleSansFlexFamily(
  opsz: Float,
  wdth: Float,
  rond: Float,
  grade: Int,
  overrideBoldWeight: Int? = null,
): FontFamily =
  FontFamily(
    listOf(
        FontWeight.Normal,
        FontWeight.Medium,
        FontWeight.SemiBold,
        FontWeight.Bold,
        ScoreboardWeight,
        FontWeight.ExtraBold,
      )
      .map { weight ->
        val axisWeight =
          if (overrideBoldWeight != null && weight >= FontWeight.Bold) overrideBoldWeight
          else weight.weight
        Font(
          resource = Res.font.gflex_variable,
          weight = weight,
          style = FontStyle.Normal,
          variationSettings =
            FontVariation.Settings(
              FontVariation.weight(axisWeight),
              FontVariation.width(wdth),
              FontVariation.grade(grade),
              FontVariation.Setting("opsz", opsz),
              FontVariation.Setting("ROND", rond),
            ),
        )
      }
  )

@Composable
fun getAppFontFamily(darkTheme: Boolean = false): FontFamily =
  googleSansFlexFamily(
    opsz = 16f,
    wdth = 100f,
    rond = 20f,
    grade = if (darkTheme) -25 else 0,
  )

@Composable
fun getAppTypoGraphy(darkTheme: Boolean = false): Typography {
  val grade = if (darkTheme) -25 else 0
  val scoreboardFamily =
    googleSansFlexFamily(
      opsz = 144f,
      wdth = 92f,
      rond = 60f,
      grade = grade,
      overrideBoldWeight = 750,
    )
  val headlineFamily = googleSansFlexFamily(opsz = 48f, wdth = 96f, rond = 55f, grade = grade)
  val bodyFamily = googleSansFlexFamily(opsz = 16f, wdth = 100f, rond = 20f, grade = grade)

  val baseline = Typography()

  // High-impact scoreboard display (opsz 144, wght 750, wdth 92, ROND 60) + tabular figures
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
