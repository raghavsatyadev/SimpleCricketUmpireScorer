package io.github.raghavsatyadev.library.support.theme

import androidx.compose.runtime.Composable

/** Keeps the user's [ThemeMode] choice across app restarts. */
interface ThemeModeStore {
  /** The saved mode, or [ThemeMode.System] when nothing (or something unknown) is saved. */
  fun load(): ThemeMode

  fun save(mode: ThemeMode)
}

internal const val THEME_MODE_KEY = "theme_mode"

internal fun String?.toThemeMode(): ThemeMode =
  ThemeMode.entries.firstOrNull { it.name == this } ?: ThemeMode.System

/** The platform's small key-value store for the theme choice. */
@Composable internal expect fun rememberThemeModeStore(): ThemeModeStore
