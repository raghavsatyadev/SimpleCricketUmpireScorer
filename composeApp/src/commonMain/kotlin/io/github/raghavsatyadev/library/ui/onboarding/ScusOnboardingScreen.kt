@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.library.ui.onboarding

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.raghavsatyadev.appkit.onboarding.OnboardingFeature
import io.github.raghavsatyadev.appkit.onboarding.OnboardingFlowLabels
import io.github.raghavsatyadev.appkit.onboarding.OnboardingFlowScaffold
import io.github.raghavsatyadev.appkit.onboarding.OnboardingIcons
import io.github.raghavsatyadev.appkit.onboarding.OnboardingStep
import io.github.raghavsatyadev.appkit.onboarding.rememberOnboardingFlowState
import io.github.raghavsatyadev.appkit.theme.ui.ExpressiveThemeToggleButton
import io.github.raghavsatyadev.library.support.components.DarkRealDevicePreview
import io.github.raghavsatyadev.library.support.components.LightRealDevicePreview
import io.github.raghavsatyadev.library.support.preferences.LocalUmpirePreset
import io.github.raghavsatyadev.library.support.preferences.UmpirePreset
import io.github.raghavsatyadev.library.support.theme.AppTheme
import io.github.raghavsatyadev.library.support.theme.LocalAppearance
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import scus.composeapp.generated.resources.Res
import scus.composeapp.generated.resources.ic_ball
import scus.composeapp.generated.resources.ic_copy
import scus.composeapp.generated.resources.ic_edit
import scus.composeapp.generated.resources.ic_privacy
import scus.composeapp.generated.resources.ic_refresh
import scus.composeapp.generated.resources.onboarding_done
import scus.composeapp.generated.resources.onboarding_feature_defaults_desc
import scus.composeapp.generated.resources.onboarding_feature_defaults_title
import scus.composeapp.generated.resources.onboarding_feature_history_desc
import scus.composeapp.generated.resources.onboarding_feature_history_title
import scus.composeapp.generated.resources.onboarding_feature_offline_desc
import scus.composeapp.generated.resources.onboarding_feature_offline_title
import scus.composeapp.generated.resources.onboarding_feature_rates_desc
import scus.composeapp.generated.resources.onboarding_feature_rates_title
import scus.composeapp.generated.resources.onboarding_feature_tally_desc
import scus.composeapp.generated.resources.onboarding_feature_tally_title
import scus.composeapp.generated.resources.onboarding_feature_undo_desc
import scus.composeapp.generated.resources.onboarding_feature_undo_title
import scus.composeapp.generated.resources.onboarding_matches_subtitle
import scus.composeapp.generated.resources.onboarding_matches_title
import scus.composeapp.generated.resources.onboarding_scoring_subtitle
import scus.composeapp.generated.resources.onboarding_scoring_title
import scus.composeapp.generated.resources.theme_to_dark
import scus.composeapp.generated.resources.theme_to_light

/** Marks the guide as seen. It changes no match setting, so a re-run keeps the saved defaults. */
@Composable
fun ScusOnboardingScreen(onFinished: () -> Unit) {
  val controller = LocalUmpirePreset.current
  ScusOnboardingContent(
    defaultOvers = (controller?.preset ?: UmpirePreset()).defaultOvers,
    onFinished = {
      controller?.update { it.copy(onboardingCompleted = true) }
      onFinished()
    },
  )
}

/** Two read-only pages: the app needs no setup, so this only says what it does. */
@Composable
fun ScusOnboardingContent(
  defaultOvers: Int,
  onFinished: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val steps = listOf(scoringStep(), matchesStep(defaultOvers))
  val flowState = rememberOnboardingFlowState(onComplete = { onFinished() }) { steps }

  OnboardingFlowScaffold(
    state = flowState,
    modifier = modifier,
    labels = OnboardingFlowLabels(done = stringResource(Res.string.onboarding_done)),
    onSkip = onFinished,
    topBarTrailing = {
      LocalAppearance.current?.let { appearance ->
        ExpressiveThemeToggleButton(
          mode = appearance.mode,
          onModeChange = { appearance.mode = it },
          toLightLabel = stringResource(Res.string.theme_to_light),
          toDarkLabel = stringResource(Res.string.theme_to_dark),
        )
      }
    },
  )
}

@Composable
private fun scoringStep() =
  OnboardingStep.WalkthroughStep(
    id = "scoring",
    title = stringResource(Res.string.onboarding_scoring_title),
    subtitle = stringResource(Res.string.onboarding_scoring_subtitle),
    features =
      listOf(
        OnboardingFeature(
          title = stringResource(Res.string.onboarding_feature_tally_title),
          description = stringResource(Res.string.onboarding_feature_tally_desc),
          icon = vectorResource(Res.drawable.ic_ball),
        ),
        OnboardingFeature(
          title = stringResource(Res.string.onboarding_feature_undo_title),
          description = stringResource(Res.string.onboarding_feature_undo_desc),
          icon = vectorResource(Res.drawable.ic_refresh),
        ),
        OnboardingFeature(
          title = stringResource(Res.string.onboarding_feature_rates_title),
          description = stringResource(Res.string.onboarding_feature_rates_desc),
          icon = OnboardingIcons.Play,
        ),
      ),
  )

@Composable
private fun matchesStep(defaultOvers: Int) =
  OnboardingStep.WalkthroughStep(
    id = "matches",
    title = stringResource(Res.string.onboarding_matches_title),
    subtitle = stringResource(Res.string.onboarding_matches_subtitle, defaultOvers),
    features =
      listOf(
        OnboardingFeature(
          title = stringResource(Res.string.onboarding_feature_defaults_title),
          description = stringResource(Res.string.onboarding_feature_defaults_desc),
          icon = vectorResource(Res.drawable.ic_edit),
        ),
        OnboardingFeature(
          title = stringResource(Res.string.onboarding_feature_history_title),
          description = stringResource(Res.string.onboarding_feature_history_desc),
          icon = vectorResource(Res.drawable.ic_copy),
        ),
        OnboardingFeature(
          title = stringResource(Res.string.onboarding_feature_offline_title),
          description = stringResource(Res.string.onboarding_feature_offline_desc),
          icon = vectorResource(Res.drawable.ic_privacy),
        ),
      ),
  )

@LightRealDevicePreview
@Composable
private fun ScusOnboardingLightPreview() {
  AppTheme(darkTheme = false) { ScusOnboardingContent(defaultOvers = 6, onFinished = {}) }
}

@DarkRealDevicePreview
@Composable
private fun ScusOnboardingDarkPreview() {
  AppTheme(darkTheme = true) { ScusOnboardingContent(defaultOvers = 6, onFinished = {}) }
}
