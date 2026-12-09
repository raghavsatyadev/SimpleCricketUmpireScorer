package io.github.raghavsatyadev.library.support.components

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.runtime.Composable

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
internal actual fun SharedTransitionScope.rememberSeekableSharedContentState(
  key: Any
): SharedTransitionScope.SharedContentState =
  rememberSharedContentState(
    key = key,
    config = SharedContentConfig(SharedTransitionScope.DeferredTransitionBehavior.SeekToTarget),
  )
