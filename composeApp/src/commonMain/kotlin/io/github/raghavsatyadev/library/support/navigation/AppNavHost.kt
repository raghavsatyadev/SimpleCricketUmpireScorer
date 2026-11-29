package io.github.raghavsatyadev.library.support.navigation

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.unit.IntOffset
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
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
import androidx.navigationevent.NavigationEvent
import androidx.navigationevent.NavigationEventTransitionState
import androidx.savedstate.serialization.SavedStateConfiguration
import io.github.raghavsatyadev.library.support.components.LocalPredictiveBackInProgress
import io.github.raghavsatyadev.library.support.components.LocalSharedTransitionScope
import io.github.raghavsatyadev.library.support.theme.animationsEnabled
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import org.koin.compose.navigation3.koinEntryProvider
import org.koin.core.annotation.KoinExperimentalAPI

private val config = SavedStateConfiguration {
  serializersModule = SerializersModule {
    polymorphic(NavKey::class) {
      subclass(AppRoutes.Dashboard::class, AppRoutes.Dashboard.serializer())
      subclass(AppRoutes.CreateMatch::class, AppRoutes.CreateMatch.serializer())
      subclass(AppRoutes.MatchRecord::class, AppRoutes.MatchRecord.serializer())
      subclass(AppRoutes.MatchComplete::class, AppRoutes.MatchComplete.serializer())
    }
  }
}

/** Any screen change that is not a container transform: a quick fade, back and forward alike. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private fun quickFade(motion: MotionScheme, animate: Boolean): ContentTransform =
  if (animate)
    fadeIn(tween(QUICK_FADE_IN_MILLIS)) togetherWith fadeOut(tween(QUICK_FADE_OUT_MILLIS))
  else fadeIn(motion.defaultEffectsSpec()) togetherWith fadeOut(motion.fastEffectsSpec())

@OptIn(ExperimentalMaterial3ExpressiveApi::class, KoinExperimentalAPI::class)
@Composable
fun AppNavHost(vararg elements: AppRoutes) {
  val backStack = rememberNavBackStack(config, *elements)
  val motion = MaterialTheme.motionScheme
  val animate = animationsEnabled()
  // A match screen grows out of its card (a container transform). The list stays on screen behind
  // the growing card until the transform ends: fading it out at the same time leaves the card
  // growing over a blank surface of the same colour, and the transform reads as a cut. With motion
  // reduced there is no transform, so the screens fade.
  val fadeThrough =
    if (animate) {
      // The entering screen draws inside the shared bounds; this fade is only there to keep its
      // transition running as long as the transform (with EnterTransition.None the bounds never
      // animate and snap at the end).
      fadeIn(tween(HOLD_MILLIS + HOLD_FADE_MILLIS), initialAlpha = 0.99f) togetherWith
        fadeOut(tween(durationMillis = HOLD_FADE_MILLIS, delayMillis = HOLD_MILLIS))
    } else {
      fadeIn(motion.defaultEffectsSpec()) togetherWith fadeOut(motion.fastEffectsSpec())
    }
  val quickFade = quickFade(motion, animate)
  // Screens marked CONTAINER_TRANSFORM grow out of a card on the way in and shrink back on the way
  // out.
  fun Scene<NavKey>.grows() = metadata[CONTAINER_TRANSFORM] == true
  val entries = koinEntryProvider<NavKey>()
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
    val navigationEventState = rememberNavigationEventState(sceneState)
    NavigationBackHandler(sceneState, navigationEventState, onBackCompleted = onBack)
    val inPredictiveBack =
      navigationEventState.transitionState is NavigationEventTransitionState.InProgress

    CompositionLocalProvider(
      LocalSharedTransitionScope provides this,
      LocalPredictiveBackInProgress provides inPredictiveBack,
      LocalBackStack provides backStack,
    ) {
      NavDisplay(
        sceneState = sceneState,
        navigationEventState = navigationEventState,
        transitionSpec = { if (targetState.grows()) fadeThrough else quickFade },
        popTransitionSpec = { if (initialState.grows()) fadeThrough else quickFade },
        predictivePopTransitionSpec = { swipeEdge ->
          predictivePopTransition(animate = animate, swipeEdge = swipeEdge)
        },
      )
    }
  }
}

/**
 * Edge-aware linear predictive back: NavDisplay seeks this with the swipe progress (`0f..1f`), so
 * every part uses [LinearEasing] of equal length and the outgoing screen stays solid until the
 * final third. Handles left edge, right edge, and centered `EDGE_NONE` (3-button back).
 */
private fun predictivePopTransition(animate: Boolean, swipeEdge: Int): ContentTransform {
  if (!animate) return EnterTransition.None togetherWith ExitTransition.None
  val slideDir =
    when (swipeEdge) {
      NavigationEvent.EDGE_LEFT -> 1
      NavigationEvent.EDGE_RIGHT -> -1
      else -> 0
    }
  val pivotX =
    when (swipeEdge) {
      NavigationEvent.EDGE_LEFT -> 0.75f
      NavigationEvent.EDGE_RIGHT -> 0.25f
      else -> 0.5f
    }
  val linearFloat = tween<Float>(PREDICTIVE_BACK_MILLIS, easing = LinearEasing)
  val linearOffset = tween<IntOffset>(PREDICTIVE_BACK_MILLIS, easing = LinearEasing)
  val enter =
    scaleIn(linearFloat, initialScale = 0.94f) +
      slideInHorizontally(linearOffset) { -slideDir * (it / 12) } +
      fadeIn(linearFloat, initialAlpha = 0.85f)
  val exit =
    scaleOut(linearFloat, targetScale = 0.88f, transformOrigin = TransformOrigin(pivotX, 0.5f)) +
      slideOutHorizontally(linearOffset) { slideDir * (it / 8) } +
      fadeOut(
        tween(
          durationMillis = PREDICTIVE_BACK_MILLIS / 3,
          delayMillis = PREDICTIVE_BACK_MILLIS * 2 / 3,
          easing = LinearEasing,
        )
      )
  return enter togetherWith exit
}

/** How long the list stays behind a growing card: about as long as the transform takes. */
private const val HOLD_MILLIS = 380

private const val HOLD_FADE_MILLIS = 120

private const val QUICK_FADE_IN_MILLIS = 150

private const val QUICK_FADE_OUT_MILLIS = 90

private const val PREDICTIVE_BACK_MILLIS = 300
