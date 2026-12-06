package io.github.raghavsatyadev.library.support.theme

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

@Composable
internal actual fun rememberThemeModeStore(): ThemeModeStore {
  val context = LocalContext.current.applicationContext
  return remember(context) {
    val prefs = context.getSharedPreferences("appearance", Context.MODE_PRIVATE)
    object : ThemeModeStore {
      override fun load(): ThemeMode = prefs.getString(THEME_MODE_KEY, null).toThemeMode()

      override fun save(mode: ThemeMode) {
        prefs.edit().putString(THEME_MODE_KEY, mode.name).apply()
      }
    }
  }
}
