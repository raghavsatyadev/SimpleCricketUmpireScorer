@file:OptIn(ExperimentalSharedTransitionApi::class)

package io.github.raghavsatyadev.library.support.navigation

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import androidx.savedstate.read
import io.github.raghavsatyadev.appkit.motion.animationsEnabled
import io.github.raghavsatyadev.appkit.nav.serializableNavType
import io.github.raghavsatyadev.library.support.components.LocalSharedTransitionScope
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecord
import io.github.raghavsatyadev.library.ui.onboarding.ScusOnboardingScreen
import kotlin.reflect.typeOf

@Composable
actual fun AppNavHost(startRoute: AppRoutes) {
  val navController = rememberNavController()
  val animate = animationsEnabled()
  val matchRecordTypeMap = remember {
    mapOf(typeOf<MatchRecord?>() to serializableNavType<MatchRecord?>())
  }

  SharedTransitionLayout {
    CompositionLocalProvider(LocalSharedTransitionScope provides this) {
      NavHost(
        navController = navController,
        startDestination = startRoute,
        enterTransition = {
          routeEnterTransition(
            fromSheet = targetState.isFromSheet(),
            containerTransform = targetState.isContainerTransform(),
            animate = animate,
          )
        },
        exitTransition = {
          routeExitTransition(
            fromSheet = targetState.isFromSheet(),
            containerTransform = targetState.isContainerTransform(),
            animate = animate,
          )
        },
        popEnterTransition = {
          routePopEnterTransition(
            fromSheet = initialState.isFromSheet(),
            containerTransform = initialState.isContainerTransform(),
            animate = animate,
          )
        },
        popExitTransition = {
          routePopExitTransition(
            fromSheet = initialState.isFromSheet(),
            containerTransform = initialState.isContainerTransform(),
            animate = animate,
          )
        },
        predictivePopEnterTransition = { _ ->
          routePopEnterTransition(
            fromSheet = initialState.isFromSheet(),
            containerTransform = initialState.isContainerTransform(),
            animate = animate,
          )
        },
        predictivePopExitTransition = { _ ->
          routePopExitTransition(
            fromSheet = initialState.isFromSheet(),
            containerTransform = initialState.isContainerTransform(),
            animate = animate,
          )
        },
      ) {
        composable<AppRoutes.Onboarding> {
          ScusOnboardingScreen(
            onFinished = {
              if (!navController.popBackStack()) {
                navController.navigate(AppRoutes.Dashboard) {
                  popUpTo<AppRoutes.Onboarding> { inclusive = true }
                  launchSingleTop = true
                }
              }
            }
          )
        }
        composable<AppRoutes.Dashboard> { entry ->
          DashboardRouteContent(
            scope = this,
            onNavigate = { target ->
              if (entry.isResumed()) {
                navController.navigate(target) { launchSingleTop = true }
              }
            },
          )
        }
        composable<AppRoutes.CreateMatch>(typeMap = matchRecordTypeMap) { entry ->
          val route = entry.toRoute<AppRoutes.CreateMatch>()
          CreateMatchRouteContent(
            scope = this,
            route = route,
            onReplaceWithMatchRecord = { next ->
              navController.navigate(next) {
                popUpTo<AppRoutes.CreateMatch> { inclusive = true }
                launchSingleTop = true
              }
            },
            onBack = { if (entry.isResumed()) navController.popBackStack() },
          )
        }
        composable<AppRoutes.MatchRecord>(typeMap = matchRecordTypeMap) { entry ->
          val route = entry.toRoute<AppRoutes.MatchRecord>()
          MatchRecordRouteContent(
            scope = this,
            route = route,
            onReplaceWithMatchComplete = { next ->
              navController.navigate(next) {
                popUpTo<AppRoutes.MatchRecord> { inclusive = true }
                launchSingleTop = true
              }
            },
            onBack = { if (entry.isResumed()) navController.popBackStack() },
          )
        }
        composable<AppRoutes.MatchComplete>(typeMap = matchRecordTypeMap) { entry ->
          val route = entry.toRoute<AppRoutes.MatchComplete>()
          MatchCompleteRouteContent(
            scope = this,
            route = route,
            onBack = { if (entry.isResumed()) navController.popBackStack() },
          )
        }
      }
    }
  }
}

private fun NavBackStackEntry.isResumed(): Boolean =
  lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)

private fun NavBackStackEntry.isFromSheet(): Boolean =
  arguments?.read { getBooleanOrNull("openedFromSheet") } == true

private fun NavBackStackEntry.isContainerTransform(): Boolean {
  val grows =
    destination.hasRoute<AppRoutes.CreateMatch>() ||
      destination.hasRoute<AppRoutes.MatchRecord>() ||
      destination.hasRoute<AppRoutes.MatchComplete>()
  return grows && !isFromSheet()
}
