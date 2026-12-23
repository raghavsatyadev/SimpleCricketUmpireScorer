package io.github.raghavsatyadev.library.support.navigation

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.IntOffset
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.scene.NavigationBackHandler
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SinglePaneSceneStrategy
import androidx.navigation3.scene.rememberNavigationEventState
import androidx.navigation3.scene.rememberSceneState
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import io.github.raghavsatyadev.appkit.motion.animationsEnabled
import io.github.raghavsatyadev.library.support.components.LocalSharedTransitionScope
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import org.koin.compose.navigation3.koinEntryProvider
import org.koin.core.annotation.KoinExperimentalAPI

private val config = SavedStateConfiguration {
  serializersModule = SerializersModule {
    polymorphic(NavKey::class) {
      subclass(AppRoutes.Onboarding::class, AppRoutes.Onboarding.serializer())
      subclass(AppRoutes.Dashboard::class, AppRoutes.Dashboard.serializer())
      subclass(AppRoutes.CreateMatch::class, AppRoutes.CreateMatch.serializer())
      subclass(AppRoutes.MatchRecord::class, AppRoutes.MatchRecord.serializer())
      subclass(AppRoutes.MatchComplete::class, AppRoutes.MatchComplete.serializer())
    }
  }
}

private val Emphasized = CubicBezierEasing(0.2f, 0f, 0f, 1f)

private fun noMotion(): ContentTransform = EnterTransition.None togetherWith ExitTransition.None

@OptIn(ExperimentalMaterial3ExpressiveApi::class, KoinExperimentalAPI::class)
@Composable
fun AppNavHost(vararg elements: AppRoutes) {
  val backStack = rememberNavBackStack(config, *elements)
  val animate = animationsEnabled()
  // A match screen grows out of its card (a container transform). The list stays on screen behind
  // the growing card until the transform ends: fading it out at the same time leaves the card
  // growing over a blank surface of the same colour, and the transform reads as a cut. With motion
  // reduced there is no transform or fade.
  val fadeThrough =
    remember(animate) {
      if (animate) {
        // The entering screen draws inside the shared bounds; this fade is only there to keep its
        // transition running as long as the transform (with EnterTransition.None the bounds never
        // animate and snap at the end).
        fadeIn(tween(HOLD_MILLIS + HOLD_FADE_MILLIS), initialAlpha = 0.99f) togetherWith
          fadeOut(tween(durationMillis = HOLD_FADE_MILLIS, delayMillis = HOLD_MILLIS))
      } else {
        noMotion()
      }
    }
  val quickFade =
    remember(animate) {
      if (animate) {
        fadeIn(tween(QUICK_FADE_IN_MILLIS)) togetherWith fadeOut(tween(QUICK_FADE_OUT_MILLIS))
      } else {
        noMotion()
      }
    }
  // Screens opened from the history sheet have no card on the dashboard, so they slide+fade from
  // the first frame instead of waiting on a container hold.
  val sheetPush =
    remember(animate) {
      if (animate) {
        val slide = tween<IntOffset>(SHEET_SLIDE_MILLIS, easing = Emphasized)
        val fade = tween<Float>(SHEET_SLIDE_MILLIS, easing = Emphasized)
        (slideInHorizontally(slide) { it / 3 } + fadeIn(fade)) togetherWith
          (slideOutHorizontally(slide) { -it / 6 } + fadeOut(fade))
      } else {
        noMotion()
      }
    }
  val sheetPop =
    remember(animate) {
      if (animate) {
        val slide = tween<IntOffset>(SHEET_SLIDE_MILLIS, easing = Emphasized)
        val fade = tween<Float>(SHEET_SLIDE_MILLIS, easing = Emphasized)
        (slideInHorizontally(slide) { -it / 6 } + fadeIn(fade)) togetherWith
          (slideOutHorizontally(slide) { it / 3 } + fadeOut(fade))
      } else {
        noMotion()
      }
    }
  // Screens marked CONTAINER_TRANSFORM grow out of a card on the way in.
  fun Scene<NavKey>.grows() = metadata[CONTAINER_TRANSFORM] == true
  fun Scene<NavKey>.fromSheet() = metadata[FROM_SHEET] == true

  val baseEntries = koinEntryProvider<NavKey>()
  val entries: (NavKey) -> NavEntry<NavKey> =
    remember(baseEntries) {
      { key ->
        val entry = baseEntries(key)
        if ((key as? AppRoutes)?.openedFromSheet == true) {
          NavEntry(
            key = key,
            contentKey = entry.contentKey,
            metadata = entry.metadata - CONTAINER_TRANSFORM + (FROM_SHEET to true),
            content = { entry.Content() },
          )
        } else {
          entry
        }
      }
    }
  val onBack: () -> Unit = { if (backStack.size > 1) backStack.removeAt(backStack.size - 1) }

  SharedTransitionLayout {
    val decoratedEntries =
      rememberDecoratedNavEntries(
        backStack = backStack,
        entryDecorators =
          listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
          ),
        entryProvider = entries,
      )
    val sceneState =
      rememberSceneState(
        entries = decoratedEntries,
        sceneStrategies = listOf(SinglePaneSceneStrategy()),
        sharedTransitionScope = this,
        onBack = onBack,
      )
    val backEventState = rememberNavigationEventState(sceneState)
    NavigationBackHandler(sceneState, backEventState, onBackCompleted = onBack)
    // NavDisplay always gets this one state object (swapping it mid-swipe stops the screen
    // following the finger). Every back, whether the edge swipe, the back key or the in-app button,
    // plays the same transform as the way in, in reverse: the screen shrinks back into its card,
    // or slides away immediately when opened from the history sheet.
    val popTransform: Scene<NavKey>.() -> ContentTransform = {
      when {
        fromSheet() -> sheetPop
        grows() -> fadeThrough
        else -> quickFade
      }
    }

    CompositionLocalProvider(
      LocalSharedTransitionScope provides this,
      LocalBackStack provides backStack,
    ) {
      NavDisplay(
        sceneState = sceneState,
        navigationEventState = backEventState,
        transitionSpec = {
          when {
            targetState.fromSheet() -> sheetPush
            targetState.grows() -> fadeThrough
            else -> quickFade
          }
        },
        popTransitionSpec = { initialState.popTransform() },
        predictivePopTransitionSpec = { initialState.popTransform() },
      )
    }
  }
}

/** How long the list stays behind a growing card: about as long as the transform takes. */
private const val HOLD_MILLIS = 180

private const val HOLD_FADE_MILLIS = 80

private const val QUICK_FADE_IN_MILLIS = 150

private const val QUICK_FADE_OUT_MILLIS = 90

private const val SHEET_SLIDE_MILLIS = 300
