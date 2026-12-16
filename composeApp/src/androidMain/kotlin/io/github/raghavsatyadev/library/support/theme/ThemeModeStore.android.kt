package io.github.raghavsatyadev.library.support.theme

import android.app.UiModeManager
import android.content.Context
import android.os.Build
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
        // The system splash screen is drawn before the app runs; this makes it match the choice.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
          context
            .getSystemService(UiModeManager::class.java)
            ?.setApplicationNightMode(
              if (mode.isDark) UiModeManager.MODE_NIGHT_YES else UiModeManager.MODE_NIGHT_NO
            )
        }
      }
    }
  }
}
