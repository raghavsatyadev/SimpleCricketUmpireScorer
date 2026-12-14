package io.github.raghavsatyadev.library.support.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import io.github.raghavsatyadev.appkit.theme.AppThemeMode
import platform.Foundation.NSUserDefaults

@Composable
internal actual fun rememberThemeModeStore(): ThemeModeStore = remember {
  object : ThemeModeStore {
    private val defaults = NSUserDefaults.standardUserDefaults

    override fun load(): AppThemeMode =
      AppThemeMode.fromStorage(defaults.stringForKey(THEME_MODE_KEY))

    override fun save(mode: AppThemeMode) =
      defaults.setObject(mode.toStorage(), forKey = THEME_MODE_KEY)
  }
}
