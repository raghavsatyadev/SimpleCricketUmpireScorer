package io.github.raghavsatyadev.library.support.preferences

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import kotlinx.serialization.encodeToString
import platform.Foundation.NSUserDefaults
import platform.UIKit.UIApplication

@Composable
internal actual fun rememberUmpirePreferencesStore(): UmpirePreferencesStore = remember {
  object : UmpirePreferencesStore {
    private val defaults = NSUserDefaults.standardUserDefaults

    override fun load(): UmpirePreset {
      val raw = defaults.stringForKey(UMPIRE_PRESET_KEY) ?: return UmpirePreset()
      return runCatching { umpirePrefsJson.decodeFromString<UmpirePreset>(raw) }
        .getOrDefault(UmpirePreset())
    }

    override fun save(preset: UmpirePreset) {
      val encoded = umpirePrefsJson.encodeToString(preset)
      defaults.setObject(encoded, forKey = UMPIRE_PRESET_KEY)
    }
  }
}

@Composable
actual fun KeepScreenOnEffect(enabled: Boolean) {
  DisposableEffect(enabled) {
    val app = UIApplication.sharedApplication
    val previous = app.idleTimerDisabled
    if (enabled) {
      app.idleTimerDisabled = true
    }
    onDispose { app.idleTimerDisabled = previous }
  }
}
