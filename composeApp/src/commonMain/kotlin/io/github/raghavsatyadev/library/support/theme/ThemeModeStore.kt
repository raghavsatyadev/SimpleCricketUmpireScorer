package io.github.raghavsatyadev.library.support.theme

import androidx.compose.runtime.Composable
import io.github.raghavsatyadev.appkit.theme.AppThemeMode

/** Keeps the user's light/dark choice across app restarts. */
interface ThemeModeStore {
  /** The saved mode; an old "System" choice or nothing saved reads as dark. */
  fun load(): AppThemeMode

  fun save(mode: AppThemeMode)
}

internal const val THEME_MODE_KEY = "theme_mode"

/** The platform's small key-value store for the theme choice. */
@Composable internal expect fun rememberThemeModeStore(): ThemeModeStore
