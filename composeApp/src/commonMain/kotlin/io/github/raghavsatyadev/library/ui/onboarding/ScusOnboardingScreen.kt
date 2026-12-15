@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.library.ui.onboarding

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import io.github.raghavsatyadev.appkit.onboarding.OnboardingAnswers
import io.github.raghavsatyadev.appkit.onboarding.OnboardingFlowLabels
import io.github.raghavsatyadev.appkit.onboarding.OnboardingFlowScaffold
import io.github.raghavsatyadev.appkit.onboarding.OnboardingIcons
import io.github.raghavsatyadev.appkit.onboarding.OnboardingMedia
import io.github.raghavsatyadev.appkit.onboarding.OnboardingOption
import io.github.raghavsatyadev.appkit.onboarding.OnboardingSetupItem
import io.github.raghavsatyadev.appkit.onboarding.OnboardingSetupStatus
import io.github.raghavsatyadev.appkit.onboarding.OnboardingStep
import io.github.raghavsatyadev.appkit.onboarding.OnboardingSummaryHighlight
import io.github.raghavsatyadev.appkit.onboarding.OnboardingVideoSource
import io.github.raghavsatyadev.appkit.onboarding.rememberOnboardingFlowState
import io.github.raghavsatyadev.appkit.theme.ui.ExpressiveThemeToggleButton
import io.github.raghavsatyadev.library.support.components.DarkRealDevicePreview
import io.github.raghavsatyadev.library.support.components.LightRealDevicePreview
import io.github.raghavsatyadev.library.support.preferences.CricketFormatStyle
import io.github.raghavsatyadev.library.support.preferences.ExtrasRule
import io.github.raghavsatyadev.library.support.preferences.LocalUmpirePreset
import io.github.raghavsatyadev.library.support.preferences.UmpirePreset
import io.github.raghavsatyadev.library.support.theme.AppTheme
import io.github.raghavsatyadev.library.support.theme.LocalAppearance
import org.jetbrains.compose.resources.stringResource
import scus.composeapp.generated.resources.Res
import scus.composeapp.generated.resources.theme_to_dark
import scus.composeapp.generated.resources.theme_to_light

private const val STEP_STYLE = "cricket_style"
private const val STEP_OVERS = "default_overs"
private const val STEP_RULES = "rules_setup"
private const val STEP_DEMO = "scoring_demo"
private const val STEP_READY = "ready"

/** Stateful onboarding entry wired to [LocalUmpirePreset] so choices persist immediately. */
@Composable
fun ScusOnboardingScreen(onFinished: () -> Unit) {
  val controller = LocalUmpirePreset.current
  val currentPreset = controller?.preset ?: UmpirePreset()

  ScusOnboardingContent(
    initialPreset = currentPreset,
    onComplete = { finalPreset ->
      controller?.replace(finalPreset.copy(onboardingCompleted = true))
      onFinished()
    },
    onSkip = {
      controller?.update { it.copy(onboardingCompleted = true) }
      onFinished()
    },
  )
}

/**
 * Adaptive branching onboarding journey tailored to cricket umpiring:
 * 1. Choose cricket style (Gully/Box, Club Leather-Ball, or Tournament Series)
 * 2. Branched overs-per-innings selector matching Step 1
 * 3. In-flow setup of extras rule, haptics, keep-screen-on (+ tournament venue preset)
 * 4. Video storyboard + live interactive 1-tap scoring preview
 * 5. Personalized summary & 1-tap "Start Scoring" CTA
 */
@Composable
fun ScusOnboardingContent(
  initialPreset: UmpirePreset,
  onComplete: (UmpirePreset) -> Unit,
  onSkip: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var extrasRule by remember { mutableStateOf(initialPreset.extrasRule) }
  var extrasConfirmed by remember { mutableStateOf(false) }
  var hapticsEnabled by remember { mutableStateOf(initialPreset.hapticFeedbackEnabled) }
  var hapticsConfirmed by remember { mutableStateOf(false) }
  var keepScreenOn by remember { mutableStateOf(initialPreset.keepScreenOnEnabled) }
  var screenOnConfirmed by remember { mutableStateOf(false) }
  var tournamentVenueReady by remember { mutableStateOf(false) }

  val initialAnswers =
    remember(initialPreset) {
      OnboardingAnswers()
        .withOption(STEP_STYLE, initialPreset.cricketStyle.id)
        .withOption(oversStepIdFor(CricketFormatStyle.GULLY_BOX), "6")
        .withOption(oversStepIdFor(CricketFormatStyle.CLUB_WEEKEND), "20")
        .withOption(oversStepIdFor(CricketFormatStyle.TOURNAMENT_SERIES), "20")
        .withOption(
          oversStepIdFor(initialPreset.cricketStyle),
          initialPreset.defaultOvers.toString(),
        )
    }

  val flowState =
    rememberOnboardingFlowState(
      initialAnswers = initialAnswers,
      onComplete = { answers ->
        val style = CricketFormatStyle.fromId(answers.selectedOption(STEP_STYLE))
        val overs =
          answers.selectedOption(oversStepIdFor(style))?.toIntOrNull() ?: style.defaultOvers
        val location =
          if (style == CricketFormatStyle.TOURNAMENT_SERIES && tournamentVenueReady) {
            "Tournament Pitch"
          } else {
            style.defaultLocation
          }
        onComplete(
          initialPreset.copy(
            onboardingCompleted = true,
            cricketStyle = style,
            defaultOvers = overs,
            ballsPerOver = 6,
            extrasRule = extrasRule,
            hapticFeedbackEnabled = hapticsEnabled,
            keepScreenOnEnabled = keepScreenOn,
            defaultLocation = location,
          )
        )
      },
    ) { answers ->
      val style = CricketFormatStyle.fromId(answers.selectedOption(STEP_STYLE))
      val oversStepId = oversStepIdFor(style)
      val oversOptions = oversOptionsFor(style)
      val selectedOvers =
        answers.selectedOption(oversStepId)?.toIntOrNull()?.takeIf { chosen ->
          oversOptions.any { it.id == chosen.toString() }
        } ?: style.defaultOvers

      val recommendedExtras =
        if (style == CricketFormatStyle.GULLY_BOX) {
          ExtrasRule.REBALL_PLUS_ONE
        } else {
          ExtrasRule.REBALL_PLUS_ONE
        }

      buildList {
        // Step 1: Cricket style
        add(
          OnboardingStep.ChoiceStep(
            id = STEP_STYLE,
            eyebrow = "Welcome to SCUS",
            title = "What kind of cricket do you umpire?",
            subtitle = "We'll tailor your default overs, extras rules, and 1-tap match start.",
            media =
              OnboardingMedia.Graphic { CricketPitchOverGraphic(style = style, modifier = it) },
            options =
              listOf(
                OnboardingOption(
                  id = CricketFormatStyle.GULLY_BOX.id,
                  title = "Quick Gully / Box Cricket",
                  subtitle = "Fast 6–10 over turf & street games with instant scoring",
                  icon = OnboardingIcons.Sparkle,
                  badge = "Fastest",
                ),
                OnboardingOption(
                  id = CricketFormatStyle.CLUB_WEEKEND.id,
                  title = "Club / Weekend Leather-Ball",
                  subtitle = "20 or 50 over matches with run-rate & chase tracking",
                  icon = OnboardingIcons.Shield,
                  badge = "Classic",
                ),
                OnboardingOption(
                  id = CricketFormatStyle.TOURNAMENT_SERIES.id,
                  title = "Tournament / Multi-Match Series",
                  subtitle = "Back-to-back fixtures with quick match cloning & archives",
                  icon = OnboardingIcons.Play,
                ),
              ),
          )
        )

        // Step 2: Branched overs format based on Step 1
        add(
          OnboardingStep.ChoiceStep(
            id = oversStepId,
            eyebrow = style.shortLabel,
            title = oversPromptTitleFor(style),
            subtitle = "Pre-filled whenever you tap Start Match — still editable per game.",
            media =
              OnboardingMedia.Graphic {
                CricketPitchOverGraphic(
                  style = style,
                  oversLabel = "$selectedOvers ov",
                  modifier = it,
                )
              },
            options = oversOptions,
          )
        )

        // Step 3: In-flow main setup (extras, haptics, keep screen on, + tournament preset)
        val setupItems = buildList {
          add(
            OnboardingSetupItem(
              id = "extras_rule",
              title = "Wide & No-Ball Rule",
              subtitle = "${extrasRule.label} — ${extrasRule.summary}",
              actionLabel = if (extrasConfirmed) "Saved" else "Confirm ${recommendedExtras.label}",
              status =
                if (extrasConfirmed) OnboardingSetupStatus.Completed
                else OnboardingSetupStatus.Pending,
              required = false,
              helperHint =
                "You can switch between Re-ball +1, Re-ball only, or +1 no re-ball anytime in Settings.",
              icon = OnboardingIcons.Sparkle,
              onAction = {
                extrasRule = recommendedExtras
                extrasConfirmed = true
              },
            )
          )
          add(
            OnboardingSetupItem(
              id = "haptics",
              title = "Tactile Umpire Haptics",
              subtitle = "Crisp pulse on every run, ball, wicket, and undo tap.",
              actionLabel = "Enable Haptics",
              status =
                if (hapticsConfirmed) OnboardingSetupStatus.Completed
                else OnboardingSetupStatus.Pending,
              required = false,
              icon = OnboardingIcons.Shield,
              onAction = {
                hapticsEnabled = true
                hapticsConfirmed = true
              },
            )
          )
          add(
            OnboardingSetupItem(
              id = "keep_screen_on",
              title = "Keep Screen On at the Crease",
              subtitle = "Prevents your phone from locking mid-over while umpiring.",
              actionLabel = "Keep Screen Awake",
              status =
                if (screenOnConfirmed) OnboardingSetupStatus.Completed
                else OnboardingSetupStatus.Pending,
              required = false,
              icon = OnboardingIcons.Play,
              onAction = {
                keepScreenOn = true
                screenOnConfirmed = true
              },
            )
          )
          if (style == CricketFormatStyle.TOURNAMENT_SERIES) {
            add(
              OnboardingSetupItem(
                id = "tournament_venue",
                title = "Series Venue & Quick Rematch",
                subtitle = "Pre-fill Tournament Pitch and enable 1-tap fixture cloning.",
                actionLabel = "Apply Series Preset",
                status =
                  if (tournamentVenueReady) OnboardingSetupStatus.Completed
                  else OnboardingSetupStatus.Pending,
                required = false,
                icon = OnboardingIcons.Sparkle,
                onAction = { tournamentVenueReady = true },
              )
            )
          }
        }

        add(
          OnboardingStep.SetupStep(
            id = STEP_RULES,
            eyebrow = "Match Setup",
            title = "Set up your umpire defaults",
            subtitle = "Confirm the essentials right here so you're pitch-ready immediately.",
            media =
              OnboardingMedia.Video(
                source =
                  OnboardingVideoSource(
                    uri = "",
                    title = "1-Tap Pitch Essentials",
                    subtitle =
                      "Tailored for ${style.shortLabel} ($selectedOvers overs per inning).",
                    durationLabel = "0:12",
                  ),
                fallbackGraphic = {
                  CricketPitchOverGraphic(
                    style = style,
                    oversLabel = "$selectedOvers ov",
                    modifier = it,
                  )
                },
              ),
            items = setupItems,
          )
        )

        // Step 4: Video + interactive ball-by-ball demo
        add(
          OnboardingStep.WalkthroughStep(
            id = STEP_DEMO,
            eyebrow = "Try It Live",
            title = "Score every ball with one thumb",
            subtitle = "Tap runs, wides, wickets, or undo below to feel the umpire deck.",
            media =
              OnboardingMedia.Video(
                source =
                  OnboardingVideoSource(
                    uri = "",
                    title = "Ball-by-Ball & Instant Undo",
                    subtitle = "Auto-calculates overs, CRR, required run rate & innings switch.",
                    durationLabel = "0:10",
                  ),
                caption = "Try the live demo below",
                fallbackGraphic = {
                  CricketPitchOverGraphic(
                    style = style,
                    oversLabel = "$selectedOvers ov",
                    modifier = it,
                  )
                },
              ),
            highlights = walkthroughHighlightsFor(style, selectedOvers),
            interactiveDemo = { InteractiveScoringPreviewCard(modifier = it) },
          )
        )

        // Step 5: Personalized Ready recap
        add(
          OnboardingStep.ReadyStep(
            id = STEP_READY,
            eyebrow = "Pitch Ready",
            title = "Your umpire deck is ready",
            subtitle =
              "Start a $selectedOvers-over match in one tap, or adjust presets anytime in Settings.",
            media =
              OnboardingMedia.Graphic {
                CricketPitchOverGraphic(
                  style = style,
                  oversLabel = "$selectedOvers ov",
                  modifier = it,
                )
              },
            summaryItems =
              listOf(
                OnboardingSummaryHighlight(
                  label = "Cricket Style",
                  value = style.displayName,
                  icon = OnboardingIcons.Sparkle,
                ),
                OnboardingSummaryHighlight(
                  label = "Default Format",
                  value = "$selectedOvers overs • 6 balls per over",
                  icon = OnboardingIcons.Play,
                ),
                OnboardingSummaryHighlight(
                  label = "Extras & Feel",
                  value =
                    buildString {
                      append(extrasRule.label)
                      if (hapticsEnabled) append(" • Haptics")
                      if (keepScreenOn) append(" • Screen Awake")
                    },
                  icon = OnboardingIcons.Shield,
                ),
              ),
            primaryActionLabel = "Start Scoring",
          )
        )
      }
    }

  OnboardingFlowScaffold(
    state = flowState,
    modifier = modifier,
    labels = OnboardingFlowLabels(done = "Start Scoring"),
    onSkip = onSkip,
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

private fun oversStepIdFor(style: CricketFormatStyle): String = "${STEP_OVERS}_${style.id}"

private fun oversPromptTitleFor(style: CricketFormatStyle): String =
  when (style) {
    CricketFormatStyle.GULLY_BOX -> "How many overs per box game?"
    CricketFormatStyle.CLUB_WEEKEND -> "Pick your standard club format"
    CricketFormatStyle.TOURNAMENT_SERIES -> "Pick your tournament format"
  }

private fun oversOptionsFor(style: CricketFormatStyle): List<OnboardingOption> =
  when (style) {
    CricketFormatStyle.GULLY_BOX ->
      listOf(
        OnboardingOption("6", "6 Overs", "Classic box / turf sprint", badge = "Popular"),
        OnboardingOption("8", "8 Overs", "Balanced gully & park games"),
        OnboardingOption("10", "10 Overs", "Extended T10 street match"),
      )
    CricketFormatStyle.CLUB_WEEKEND ->
      listOf(
        OnboardingOption("20", "20 Overs (T20)", "Standard weekend T20 fixture", badge = "Popular"),
        OnboardingOption("25", "25 Overs", "Half-day club league format"),
        OnboardingOption("50", "50 Overs (ODI)", "Full one-day club match"),
      )
    CricketFormatStyle.TOURNAMENT_SERIES ->
      listOf(
        OnboardingOption("10", "10 Overs (T10 Cup)", "Fast multi-match knockout rounds"),
        OnboardingOption("15", "15 Overs", "Evening league & corporate cup"),
        OnboardingOption(
          "20",
          "20 Overs (League T20)",
          "Full tournament series",
          badge = "Popular",
        ),
      )
  }

private fun walkthroughHighlightsFor(style: CricketFormatStyle, overs: Int): List<String> =
  when (style) {
    CricketFormatStyle.GULLY_BOX ->
      listOf(
        "Start a $overs-over match in 1 tap from the focused home screen.",
        "Large thumb-friendly +Runs, +Balls, +Wickets & instant Undo buttons.",
        "Past games stay tucked cleanly in Match History.",
      )
    CricketFormatStyle.CLUB_WEEKEND ->
      listOf(
        "Live CRR, Required Run Rate, and runs-needed-off-balls during chases.",
        "Adjust total overs mid-match anytime for rain or light delays.",
        "Share full scorecard summaries right after the final ball.",
      )
    CricketFormatStyle.TOURNAMENT_SERIES ->
      listOf(
        "Clone any completed fixture in 1 tap for instant rematches.",
        "Keep every tournament scorecard archived in Match History.",
        "Live match always stays pinned at the top of Home.",
      )
  }

@LightRealDevicePreview
@Composable
private fun ScusOnboardingLightPreview() {
  AppTheme(darkTheme = false) {
    ScusOnboardingContent(initialPreset = UmpirePreset(), onComplete = {}, onSkip = {})
  }
}

@DarkRealDevicePreview
@Composable
private fun ScusOnboardingDarkPreview() {
  AppTheme(darkTheme = true) {
    ScusOnboardingContent(initialPreset = UmpirePreset(), onComplete = {}, onSkip = {})
  }
}
