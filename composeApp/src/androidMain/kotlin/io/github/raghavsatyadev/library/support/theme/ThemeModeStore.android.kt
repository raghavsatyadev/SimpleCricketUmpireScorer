package io.github.raghavsatyadev.library.support.theme

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import io.github.raghavsatyadev.appkit.theme.AppThemeMode

@Composable
internal actual fun rememberThemeModeStore(): ThemeModeStore {
  val context = LocalContext.current.applicationContext
  return remember(context) {
    val prefs = context.getSharedPreferences("appearance", Context.MODE_PRIVATE)
    object : ThemeModeStore {
      override fun load(): AppThemeMode =
        AppThemeMode.fromStorage(prefs.getString(THEME_MODE_KEY, null))

      override fun save(mode: AppThemeMode) {
        prefs.edit().putString(THEME_MODE_KEY, mode.toStorage()).apply()
      }
    }
  }
}
