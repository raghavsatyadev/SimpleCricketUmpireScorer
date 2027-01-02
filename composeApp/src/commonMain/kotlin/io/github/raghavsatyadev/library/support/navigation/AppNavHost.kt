package io.github.raghavsatyadev.library.support.navigation

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import io.github.raghavsatyadev.appkit.nav.AppNavTransitions
import io.github.raghavsatyadev.appkit.nav.ProvideNavVisibility
import io.github.raghavsatyadev.library.support.components.CREATE_MATCH_KEY
import io.github.raghavsatyadev.library.support.components.LocalSharedTransitionScope
import io.github.raghavsatyadev.library.support.components.copyMatchKey
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecord
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchStatus
import io.github.raghavsatyadev.library.support.theme.AppMotion
import io.github.raghavsatyadev.library.ui.create_match.CreateMatchScreen
import io.github.raghavsatyadev.library.ui.dashboard.DashboardScreen
import io.github.raghavsatyadev.library.ui.match_complete.MatchCompleteScreen
import io.github.raghavsatyadev.library.ui.match_record.MatchRecordScreen

/**
 * Platform `NavHost` entry point:
 * - `androidMain`: pure Google `androidx.navigation:navigation-compose:2.10.2`
 *   (`SeekableTransitionState`)
 * - `iosMain`: JetBrains `org.jetbrains.androidx.navigation:navigation-compose:2.10.0`
 */
@Composable expect fun AppNavHost(startRoute: AppRoutes)

/**
 * Provides the destination's [AnimatedVisibilityScope] for shared container transforms. When
 * [fromSheet] is true, [LocalSharedTransitionScope] is cleared so a screen opened from the history
 * sheet slides as one piece instead of morphing into a dashboard card behind the sheet.
 */
@Composable
internal fun SharedEntry(
  scope: AnimatedVisibilityScope,
  fromSheet: Boolean = false,
  content: @Composable () -> Unit,
) {
  ProvideNavVisibility(scope) {
    if (fromSheet) {
      CompositionLocalProvider(LocalSharedTransitionScope provides null, content = content)
    } else {
      content()
    }
  }
}

internal fun routeEnterTransition(
  fromSheet: Boolean,
  containerTransform: Boolean,
  animate: Boolean,
): EnterTransition =
  when {
    fromSheet -> AppNavTransitions.pushEnter(animate)
    containerTransform -> AppNavTransitions.containerEnter(animate)
    else -> AppNavTransitions.tabEnter(animate)
  }

internal fun routeExitTransition(
  fromSheet: Boolean,
  containerTransform: Boolean,
  animate: Boolean,
): ExitTransition =
  when {
    fromSheet -> AppNavTransitions.pushExit(animate)
    containerTransform ->
      AppNavTransitions.containerExit(AppMotion.SCREEN_TRANSFORM_MILLIS, animate)
    else -> AppNavTransitions.tabExit(animate)
  }

internal fun routePopEnterTransition(
  fromSheet: Boolean,
  containerTransform: Boolean,
  animate: Boolean,
): EnterTransition =
  when {
    fromSheet -> AppNavTransitions.popEnter(animate)
    containerTransform -> AppNavTransitions.containerPopEnter
    else -> AppNavTransitions.tabEnter(animate)
  }

internal fun routePopExitTransition(
  fromSheet: Boolean,
  containerTransform: Boolean,
  animate: Boolean,
): ExitTransition =
  when {
    fromSheet -> AppNavTransitions.popExit(animate)
    containerTransform ->
      AppNavTransitions.containerPopExit(AppMotion.SCREEN_TRANSFORM_MILLIS, animate)
    else -> AppNavTransitions.tabExit(animate)
  }

@Composable
internal fun DashboardRouteContent(
  scope: AnimatedVisibilityScope,
  onNavigate: (AppRoutes) -> Unit,
) {
  SharedEntry(scope) {
    DashboardScreen(
      onAddMatchClick = { onNavigate(AppRoutes.CreateMatch()) },
      onMatchClick = { matchRecord, fromSheet ->
        onNavigate(matchRecord.toDetailRoute(openedFromSheet = fromSheet))
      },
      onCopyMatchRecord = { record, fromSheet ->
        onNavigate(AppRoutes.CreateMatch(matchRecord = record, openedFromSheet = fromSheet))
      },
      onReplayOnboarding = { onNavigate(AppRoutes.Onboarding) },
    )
  }
}

@Composable
internal fun CreateMatchRouteContent(
  scope: AnimatedVisibilityScope,
  route: AppRoutes.CreateMatch,
  onReplaceWithMatchRecord: (AppRoutes.MatchRecord) -> Unit,
  onBack: () -> Unit,
) {
  SharedEntry(scope, fromSheet = route.openedFromSheet) {
    CreateMatchScreen(
      matchRecord = route.matchRecord,
      sharedKey = route.matchRecord?.let { r -> copyMatchKey(r.matchRecordId) } ?: CREATE_MATCH_KEY,
      fromSheet = route.openedFromSheet,
      onMatchCreated = { created ->
        onReplaceWithMatchRecord(
          AppRoutes.MatchRecord(
            matchId = created.matchRecordId,
            preview = created,
            openedFromSheet = route.openedFromSheet,
          )
        )
      },
      onBack = onBack,
    )
  }
}

@Composable
internal fun MatchRecordRouteContent(
  scope: AnimatedVisibilityScope,
  route: AppRoutes.MatchRecord,
  onReplaceWithMatchComplete: (AppRoutes.MatchComplete) -> Unit,
  onBack: () -> Unit,
) {
  SharedEntry(scope, fromSheet = route.openedFromSheet) {
    MatchRecordScreen(
      matchRecordId = route.matchId,
      preview = route.preview,
      fromSheet = route.openedFromSheet,
      onBack = onBack,
      onMatchCompleted = { completed ->
        onReplaceWithMatchComplete(
          AppRoutes.MatchComplete(
            matchId = route.matchId,
            preview = completed,
            openedFromSheet = route.openedFromSheet,
            justCompleted = true,
          )
        )
      },
    )
  }
}

@Composable
internal fun MatchCompleteRouteContent(
  scope: AnimatedVisibilityScope,
  route: AppRoutes.MatchComplete,
  onBack: () -> Unit,
) {
  SharedEntry(scope, fromSheet = route.openedFromSheet) {
    MatchCompleteScreen(
      matchId = route.matchId,
      preview = route.preview,
      fromSheet = route.openedFromSheet,
      celebrate = route.justCompleted,
      onBack = onBack,
    )
  }
}

private fun MatchRecord.toDetailRoute(openedFromSheet: Boolean): AppRoutes =
  when (status) {
    MatchStatus.NOT_STARTED,
    MatchStatus.IN_PROGRESS ->
      AppRoutes.MatchRecord(
        matchId = matchRecordId,
        preview = this,
        openedFromSheet = openedFromSheet,
      )
    else ->
      AppRoutes.MatchComplete(
        matchId = matchRecordId,
        preview = this,
        openedFromSheet = openedFromSheet,
      )
  }
