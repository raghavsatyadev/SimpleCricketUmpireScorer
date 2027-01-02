package io.github.raghavsatyadev.library.support.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import io.github.raghavsatyadev.appkit.diagnostics.ui.DiagnosticsHost
import io.github.raghavsatyadev.appkit.theme.AppThemeMode
import io.github.raghavsatyadev.appkit.theme.SystemBarsFollow
import io.github.raghavsatyadev.appkit.theme.ThemeRevealHost
import io.github.raghavsatyadev.appkit.updater.AppUpdates
import io.github.raghavsatyadev.library.support.preferences.LocalUmpirePreset
import io.github.raghavsatyadev.library.support.preferences.UmpirePresetController
import io.github.raghavsatyadev.library.support.preferences.rememberUmpirePreferencesStore

/**
 * The chosen [AppThemeMode] and how to change it. Get it from [LocalAppearance] inside [AppRoot].
 */
@Stable
class Appearance internal constructor(mode: AppThemeMode) {
  var mode: AppThemeMode by mutableStateOf(mode)
}

/** The app's [Appearance], or null outside [AppRoot] (previews). */
@Suppress("CompositionLocalAllowlist")
val LocalAppearance = staticCompositionLocalOf<Appearance?> { null }

/** Whether this build ships self-updating (non-Play flavors). */
@Suppress("CompositionLocalAllowlist")
val LocalSelfUpdateEnabled = staticCompositionLocalOf { false }

/** The app's self-updater handle on Dev/Git Android builds, or null on Play/iOS/previews. */
@Suppress("CompositionLocalAllowlist")
val LocalAppUpdates = staticCompositionLocalOf<AppUpdates?> { null }

/**
 * The app's root: [AppTheme] in the chosen light or dark mode, with AppKit's circular theme reveal
 * around the content. Platform entry points use this instead of [AppTheme]. The mode survives
 * configuration changes and app restarts ([ThemeModeStore]).
 */
@Composable
fun AppRoot(
  appUpdates: AppUpdates? = null,
  selfUpdateEnabled: Boolean = appUpdates?.isEnabled == true,
  content: @Composable () -> Unit,
) {
  val store = rememberThemeModeStore()
  val appearance = remember(store) { Appearance(store.load()) }
  LaunchedEffect(appearance, store) { snapshotFlow { appearance.mode }.collect(store::save) }

  val umpireStore = rememberUmpirePreferencesStore()
  val umpireController = remember(umpireStore) { UmpirePresetController(umpireStore.load()) }
  LaunchedEffect(umpireController, umpireStore) {
    snapshotFlow { umpireController.preset }.collect(umpireStore::save)
  }

  val mode = appearance.mode
  SystemBarsFollow(mode.isDark)
  AppTheme(darkTheme = mode.isDark) {
    ThemeRevealHost(themeKey = mode) {
      CompositionLocalProvider(
        LocalAppearance provides appearance,
        LocalAppUpdates provides appUpdates,
        LocalSelfUpdateEnabled provides selfUpdateEnabled,
        LocalUmpirePreset provides umpireController,
        content = content,
      )
      DiagnosticsHost()
    }
  }
}
