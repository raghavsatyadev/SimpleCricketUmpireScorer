package io.github.raghavsatyadev.library.support.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.Foundation.NSUserDefaults

@Composable
internal actual fun rememberThemeModeStore(): ThemeModeStore = remember {
  object : ThemeModeStore {
    private val defaults = NSUserDefaults.standardUserDefaults

    override fun load(): ThemeMode = defaults.stringForKey(THEME_MODE_KEY).toThemeMode()

    override fun save(mode: ThemeMode) = defaults.setObject(mode.name, forKey = THEME_MODE_KEY)
  }
}
