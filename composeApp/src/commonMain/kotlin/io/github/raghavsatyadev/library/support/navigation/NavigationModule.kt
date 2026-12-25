package io.github.raghavsatyadev.library.support.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import io.github.raghavsatyadev.library.support.components.CREATE_MATCH_KEY
import io.github.raghavsatyadev.library.support.components.LocalEntryVisibilityScope
import io.github.raghavsatyadev.library.support.components.LocalSharedTransitionScope
import io.github.raghavsatyadev.library.support.components.copyMatchKey
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchStatus
import io.github.raghavsatyadev.library.ui.create_match.CreateMatchScreen
import io.github.raghavsatyadev.library.ui.dashboard.DashboardScreen
import io.github.raghavsatyadev.library.ui.match_complete.MatchCompleteScreen
import io.github.raghavsatyadev.library.ui.match_record.MatchRecordScreen
import io.github.raghavsatyadev.library.ui.onboarding.ScusOnboardingScreen
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.dsl.module
import org.koin.dsl.navigation3.navigation

/** The app's back stack, for screens declared in [navigationModule]; [AppNavHost] provides it. */
val LocalBackStack = staticCompositionLocalOf<NavBackStack<NavKey>> { error("No back stack") }

/** Metadata key: the screen grows out of a card (a container transform) instead of fading. */
internal const val CONTAINER_TRANSFORM = "containerTransform"

/** Metadata key: the screen was opened from the history sheet (no card on the dashboard). */
internal const val FROM_SHEET = "fromSheet"

private val grows = mapOf<String, Any>(CONTAINER_TRANSFORM to true)

private fun NavBackStack<NavKey>.popIfTop(expected: NavKey) {
  if (size > 1 && lastOrNull() == expected) removeAt(size - 1)
}

private fun NavBackStack<NavKey>.pushIfTop(expected: NavKey, next: NavKey) {
  if (lastOrNull() == expected) add(next)
}

private fun NavBackStack<NavKey>.replaceTop(expected: NavKey, replacement: NavKey) {
  if (lastOrNull() == expected) {
    removeAt(size - 1)
    add(replacement)
  }
}

/**
 * Gives [content] the visibility scope of its nav entry, so a card and the screen it opens can
 * share bounds (see sharedMatchContainer). A screen opened [fromSheet] slides as one piece and
 * shares nothing: the same match may also be a card behind the sheet.
 */
@Composable
private fun SharedEntry(fromSheet: Boolean = false, content: @Composable () -> Unit) {
  CompositionLocalProvider(
    LocalSharedTransitionScope provides LocalSharedTransitionScope.current.takeUnless { fromSheet },
    LocalEntryVisibilityScope provides LocalNavAnimatedContentScope.current,
    content = content,
  )
}

/** Every screen, one Koin `navigation` entry per route; [AppNavHost] shows them. */
@OptIn(KoinExperimentalAPI::class)
val navigationModule = module {
  navigation<AppRoutes.Onboarding> {
    val backStack = LocalBackStack.current
    ScusOnboardingScreen(
      onFinished = {
        if (backStack.lastOrNull() == AppRoutes.Onboarding) {
          if (backStack.size > 1) {
            backStack.removeAt(backStack.size - 1)
          } else {
            backStack.add(AppRoutes.Dashboard)
            if (backStack.size > 1 && backStack.first() is AppRoutes.Onboarding) {
              backStack.removeAt(0)
            }
          }
        }
      }
    )
  }
  navigation<AppRoutes.Dashboard> {
    val backStack = LocalBackStack.current
    SharedEntry {
      DashboardScreen(
        onAddMatchClick = { backStack.pushIfTop(AppRoutes.Dashboard, AppRoutes.CreateMatch()) },
        onMatchClick = { matchRecord, fromSheet ->
          val route =
            when (matchRecord.status) {
              MatchStatus.NOT_STARTED,
              MatchStatus.IN_PROGRESS ->
                AppRoutes.MatchRecord(
                  matchId = matchRecord.matchRecordId,
                  preview = matchRecord,
                  openedFromSheet = fromSheet,
                )
              else ->
                AppRoutes.MatchComplete(
                  matchId = matchRecord.matchRecordId,
                  preview = matchRecord,
                  openedFromSheet = fromSheet,
                )
            }
          backStack.pushIfTop(AppRoutes.Dashboard, route)
        },
        onCopyMatchRecord = { record, fromSheet ->
          backStack.pushIfTop(
            AppRoutes.Dashboard,
            AppRoutes.CreateMatch(matchRecord = record, openedFromSheet = fromSheet),
          )
        },
        onReplayOnboarding = { backStack.pushIfTop(AppRoutes.Dashboard, AppRoutes.Onboarding) },
      )
    }
  }
  navigation<AppRoutes.CreateMatch>(metadata = grows) { key ->
    val backStack = LocalBackStack.current
    SharedEntry(key.openedFromSheet) {
      CreateMatchScreen(
        matchRecord = key.matchRecord,
        sharedKey = key.matchRecord?.let { r -> copyMatchKey(r.matchRecordId) } ?: CREATE_MATCH_KEY,
        fromSheet = key.openedFromSheet,
        onMatchCreated = { matchRecord ->
          backStack.replaceTop(
            expected = key,
            replacement =
              AppRoutes.MatchRecord(
                matchId = matchRecord.matchRecordId,
                preview = matchRecord,
                openedFromSheet = key.openedFromSheet,
              ),
          )
        },
        onBack = { backStack.popIfTop(key) },
      )
    }
  }
  navigation<AppRoutes.MatchRecord>(metadata = grows) { key ->
    val backStack = LocalBackStack.current
    SharedEntry(key.openedFromSheet) {
      MatchRecordScreen(
        matchRecordId = key.matchId,
        preview = key.preview,
        fromSheet = key.openedFromSheet,
        onBack = { backStack.popIfTop(key) },
        onMatchCompleted = { completed ->
          backStack.replaceTop(
            expected = key,
            replacement =
              AppRoutes.MatchComplete(
                matchId = key.matchId,
                preview = completed,
                openedFromSheet = key.openedFromSheet,
                justCompleted = true,
              ),
          )
        },
      )
    }
  }
  navigation<AppRoutes.MatchComplete>(metadata = grows) { key ->
    val backStack = LocalBackStack.current
    SharedEntry(key.openedFromSheet) {
      MatchCompleteScreen(
        matchId = key.matchId,
        preview = key.preview,
        fromSheet = key.openedFromSheet,
        celebrate = key.justCompleted,
        onBack = { backStack.popIfTop(key) },
      )
    }
  }
}
