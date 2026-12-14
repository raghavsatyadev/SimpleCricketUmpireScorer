package io.github.raghavsatyadev.scus

import androidx.compose.ui.window.ComposeUIViewController
import io.github.raghavsatyadev.appkit.diagnostics.DiagnosticsConfig
import io.github.raghavsatyadev.appkit.diagnostics.DiagnosticsManager
import io.github.raghavsatyadev.appkit.diagnostics.IosDiagnosticsPlatform
import io.github.raghavsatyadev.library.support.initKoin
import io.github.raghavsatyadev.library.support.theme.AppRoot
import io.github.raghavsatyadev.library.ui.main.MainScreen
import platform.Foundation.NSBundle
import platform.UIKit.UIViewController

fun MainViewController(): UIViewController {
  val version =
    NSBundle.mainBundle.objectForInfoDictionaryKey("CFBundleShortVersionString") as? String
  // Opt-in only: nothing is written until the user agrees.
  DiagnosticsManager.initialize(
    DiagnosticsConfig(
      appName = "SCUS",
      appVersion = version.orEmpty(),
      githubRepo = "raghavsatyadev/SimpleCricketUmpireScorer",
    ),
    IosDiagnosticsPlatform(),
  )
  return ComposeUIViewController { AppRoot { MainScreen() } }
}

fun InitKoin() = initKoin {}
