package io.github.raghavsatyadev.library.support.preferences

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import kotlinx.serialization.encodeToString

@Composable
internal actual fun rememberUmpirePreferencesStore(): UmpirePreferencesStore {
  val context = LocalContext.current.applicationContext
  return remember(context) {
    val prefs = context.getSharedPreferences("umpire_prefs", Context.MODE_PRIVATE)
    object : UmpirePreferencesStore {
      override fun load(): UmpirePreset {
        val raw = prefs.getString(UMPIRE_PRESET_KEY, null) ?: return UmpirePreset()
        return runCatching { umpirePrefsJson.decodeFromString<UmpirePreset>(raw) }
          .getOrDefault(UmpirePreset())
      }

      override fun save(preset: UmpirePreset) {
        val encoded = umpirePrefsJson.encodeToString(preset)
        prefs.edit().putString(UMPIRE_PRESET_KEY, encoded).apply()
      }
    }
  }
}

@Composable
actual fun KeepScreenOnEffect(enabled: Boolean) {
  val view = LocalView.current
  DisposableEffect(view, enabled) {
    val previous = view.keepScreenOn
    if (enabled) {
      view.keepScreenOn = true
    }
    onDispose { view.keepScreenOn = previous }
  }
}
