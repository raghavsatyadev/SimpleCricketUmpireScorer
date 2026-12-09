package io.github.raghavsatyadev.library.support.components

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.runtime.Composable

/**
 * Remembers the [SharedTransitionScope.SharedContentState] for [key] that every shared element and
 * shared bounds in the app uses. Android asks for `SeekToTarget` so a predictive back swipe seeks
 * the shared pieces with the screen instead of freezing them while Nav3 defers the transition;
 * other platforms use the default config.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
internal expect fun SharedTransitionScope.rememberSeekableSharedContentState(
  key: Any
): SharedTransitionScope.SharedContentState
