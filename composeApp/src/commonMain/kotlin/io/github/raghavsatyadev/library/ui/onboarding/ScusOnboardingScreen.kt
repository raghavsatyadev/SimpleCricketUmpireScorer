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
    labels = OnboardingFlowLabels(done = "Start scoring"),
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
    title = "Score a match with one thumb",
    subtitle = "Tap once for each ball. SCUS keeps the count.",
    features =
      listOf(
        OnboardingFeature(
          title = "Runs, balls and wickets",
          description = "Large buttons at the bottom of the screen. Overs add up on their own.",
          icon = vectorResource(Res.drawable.ic_ball),
        ),
        OnboardingFeature(
          title = "Undo",
          description = "Takes back the last ball if you tap the wrong button.",
          icon = vectorResource(Res.drawable.ic_refresh),
        ),
        OnboardingFeature(
          title = "Run rates",
          description = "Current and required rates update after every ball of a chase.",
          icon = OnboardingIcons.Play,
        ),
      ),
  )

@Composable
private fun matchesStep(defaultOvers: Int) =
  OnboardingStep.WalkthroughStep(
    id = "matches",
    title = "Start quickly, keep every match",
    subtitle = "There is nothing to set up. New matches start at $defaultOvers overs.",
    features =
      listOf(
        OnboardingFeature(
          title = "Your usual match",
          description = "Change the overs and the wide and no-ball rule in Settings.",
          icon = vectorResource(Res.drawable.ic_edit),
        ),
        OnboardingFeature(
          title = "Match history",
          description = "Open any past scorecard, share it, or copy it for a rematch.",
          icon = vectorResource(Res.drawable.ic_copy),
        ),
        OnboardingFeature(
          title = "Works offline",
          description = "Matches stay on this device. No account, no ads.",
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
