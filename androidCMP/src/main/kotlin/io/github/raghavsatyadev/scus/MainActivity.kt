package io.github.raghavsatyadev.scus

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import io.github.raghavsatyadev.library.support.theme.AppRoot
import io.github.raghavsatyadev.library.ui.main.MainScreen
import io.github.raghavsatyadev.scus.update.SelfUpdatePrompt

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    installSplashScreen()
    enableEdgeToEdge()
    super.onCreate(savedInstanceState)
    setContent {
      AppRoot {
        MainScreen()
        // Read the constant directly: R8 then drops the whole updater from ProdRelease.
        if (BuildConfig.SELF_UPDATE_ENABLED) SelfUpdatePrompt()
      }
    }
  }
}
