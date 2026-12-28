package io.github.raghavsatyadev.scus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import io.github.raghavsatyadev.appkit.updater.ui.UpdateDialog
import io.github.raghavsatyadev.library.support.theme.AppRoot
import io.github.raghavsatyadev.library.ui.main.MainScreen

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    installSplashScreen()
    enableEdgeToEdge()
    super.onCreate(savedInstanceState)
    val updates = (application as CoreApp).appUpdates
    // Baseline profile and benchmark build types must not get a dialog in their way.
    val checkOnStart = BuildConfig.BUILD_TYPE == "release" || BuildConfig.BUILD_TYPE == "debug"
    setContent {
      AppRoot(selfUpdateEnabled = updates.isEnabled) {
        MainScreen()
        if (updates.isEnabled) {
          if (checkOnStart) LaunchedEffect(Unit) { updates.check(manual = false) }
          UpdateDialog(updates)
        }
      }
    }
  }
}
