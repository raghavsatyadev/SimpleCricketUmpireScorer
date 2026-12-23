package io.github.raghavsatyadev.scus

import android.app.Application
import io.github.raghavsatyadev.appkit.diagnostics.AndroidDiagnosticsPlatform
import io.github.raghavsatyadev.appkit.diagnostics.DiagnosticsConfig
import io.github.raghavsatyadev.appkit.diagnostics.DiagnosticsManager
import io.github.raghavsatyadev.appkit.updater.AppUpdates
import io.github.raghavsatyadev.library.support.initKoin
import io.github.raghavsatyadev.scus.update.createAppUpdates
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.androidx.workmanager.koin.workManagerFactory

class CoreApp : Application() {
  private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  /** Self-updates from GitHub releases in Dev/Git builds; a no-op in the Play build. */
  val appUpdates: AppUpdates by lazy { createAppUpdates(this) }

  override fun onCreate() {
    super.onCreate()
    // Opt-in only: nothing is written until the user agrees.
    DiagnosticsManager.initialize(
      DiagnosticsConfig(
        appName = "SCUS",
        appVersion = BuildConfig.VERSION_NAME,
        githubRepo = "raghavsatyadev/SimpleCricketUmpireScorer",
      ),
      AndroidDiagnosticsPlatform(this),
    )
    initKoin {
      androidLogger()
      androidContext(this@CoreApp)
      workManagerFactory()
    }
    appScope.launch { ScusBackupRestore.importPendingIfPresent(this@CoreApp) }
  }
}
