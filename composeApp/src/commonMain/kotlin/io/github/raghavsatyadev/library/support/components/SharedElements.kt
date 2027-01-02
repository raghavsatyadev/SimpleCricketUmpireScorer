package io.github.raghavsatyadev.library.support.components

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.appkit.motion.animationsEnabled
import io.github.raghavsatyadev.appkit.nav.LocalNavAnimatedVisibilityScope
import io.github.raghavsatyadev.appkit.nav.LocalSharedTransitionScope as AppKitSharedTransitionScope
import io.github.raghavsatyadev.appkit.nav.sharedContainer as appKitSharedContainer
import io.github.raghavsatyadev.library.support.theme.AppMotion

/** The [SharedTransitionScope] around the nav host, or null outside it (previews / sheets). */
val LocalSharedTransitionScope: ProvidableCompositionLocal<SharedTransitionScope?> =
  AppKitSharedTransitionScope

/** The visibility scope of the nav entry this content is in, or null outside the nav host. */
val LocalEntryVisibilityScope: ProvidableCompositionLocal<AnimatedVisibilityScope?> =
  LocalNavAnimatedVisibilityScope

/** The shared key of the create-match screen opened from the dashboard's add button. */
const val CREATE_MATCH_KEY = "create-match"

/** The corner radius of the add-match button, which the create screen grows from. */
val FAB_CORNER: Dp = 24.dp

/** The corner radius of a match card's copy button, which the create screen grows from. */
val COPY_BUTTON_CORNER: Dp = 20.dp

/** The shared key of the create-match screen opened by copying match [matchId]. */
fun copyMatchKey(matchId: String): String = "copy-$matchId"

/**
 * The pieces of a match card that fly on their own into the screen it opens, inside the container
 * transform: each team's name, score, overs and result pill. [team1] picks the team.
 */
fun teamNameKey(matchId: String, team1: Boolean): String = "match-$matchId-name-${team(team1)}"

fun teamScoreKey(matchId: String, team1: Boolean): String = "match-$matchId-score-${team(team1)}"

fun teamOversKey(matchId: String, team1: Boolean): String = "match-$matchId-overs-${team(team1)}"

fun teamStatusKey(matchId: String, team1: Boolean): String = "match-$matchId-status-${team(team1)}"

/** A match card's single status pill ("In Progress"), which the scoring screen keeps. */
fun matchStatusKey(matchId: String): String = "match-$matchId-status"

/** Where and when a match was played, as the card shows it. */
fun matchLocationKey(matchId: String): String = "match-$matchId-location"

fun matchTimingsKey(matchId: String): String = "match-$matchId-timings"

private fun team(team1: Boolean) = if (team1) 1 else 2

/** The corner radius of a match card, which the transform starts from and ends on. */
val MatchCardCorner: Dp = 24.dp

/**
 * The container transform between a match card and the match screen it opens: both mark their
 * container with the same [matchId], and the screen grows out of the card. See [sharedContainer].
 */
@Composable
fun Modifier.sharedMatchContainer(matchId: String, fullScreen: Boolean = false): Modifier =
  sharedContainer(key = "match-$matchId", fullScreen = fullScreen)

/**
 * Pure Compose container transform paired with `NavHost`'s `SeekableTransitionState`.
 *
 * Delegates directly to AppKit `:ui-nav` with zero `SeekToTarget` or `0.99f` alpha workarounds.
 */
@Composable
fun Modifier.sharedContainer(
  key: String,
  fullScreen: Boolean = false,
  corner: Dp = MatchCardCorner,
): Modifier =
  appKitSharedContainer(
    key = key,
    animatedVisibilityScope = LocalEntryVisibilityScope.current,
    fullScreen = fullScreen,
    cardCorner = corner,
    backdrop = MaterialTheme.colorScheme.surface,
    durationMillis = AppMotion.SCREEN_TRANSFORM_MILLIS,
  )

/**
 * Screen chrome that has no twin on the card a screen shrinks into (the top bar, rate pills,
 * scoring buttons). It fades out fast as the screen starts to close into a card, so the shrinking
 * container reads as a clean surface carrying only the shared pieces back into the card.
 *
 * When [LocalSharedTransitionScope] is null (screens opened from the history sheet), the whole
 * screen slides as one piece without pre-fading its inner chrome.
 */
@Composable
fun Modifier.screenChrome(): Modifier {
  if (LocalSharedTransitionScope.current == null) return this
  val visibility = LocalEntryVisibilityScope.current ?: return this
  if (!animationsEnabled()) return this
  return with(visibility) {
    this@screenChrome.animateEnterExit(
      enter = EnterTransition.None,
      exit = fadeOut(tween(CHROME_FADE_MILLIS)),
    )
  }
}

/**
 * True while the screen this is in is leaving (a back swipe, key or button): chrome drawn by a
 * modifier rather than its own node, such as a glowing outline, drops out with [screenChrome].
 */
@Composable
fun isScreenClosing(): Boolean =
  LocalEntryVisibilityScope.current?.transition?.targetState == EnterExitState.PostExit

/** How quickly non-shared chrome leaves a closing screen. */
private const val CHROME_FADE_MILLIS = 70

/**
 * A piece of content, such as a score, that moves from where it sits on one screen to where it sits
 * on the next, on top of the container transform around it. Both sides use the same [key]; the two
 * versions crossfade (a card's "167-6 (10.0)" becomes the screen's "167-6") and are scaled, never
 * reflowed, while they move. Does nothing outside the nav host or with motion reduced.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.sharedContent(key: String): Modifier {
  val transition = LocalSharedTransitionScope.current ?: return this
  val visibility = LocalEntryVisibilityScope.current ?: return this
  if (!animationsEnabled()) return this
  val spec = AppMotion.screenTransformSpec<Rect>()
  return with(transition) {
    this@sharedContent.sharedBounds(
      sharedContentState = rememberSharedContentState(key = key),
      animatedVisibilityScope = visibility,
      boundsTransform = BoundsTransform { _, _ -> spec },
      resizeMode =
        SharedTransitionScope.ResizeMode.scaleToBounds(ContentScale.Fit, Alignment.Center),
    )
  }
}
