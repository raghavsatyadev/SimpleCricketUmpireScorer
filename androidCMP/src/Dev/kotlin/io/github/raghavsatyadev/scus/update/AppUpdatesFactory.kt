package io.github.raghavsatyadev.scus.update

import android.content.Context
import io.github.raghavsatyadev.appkit.updater.AppUpdates
import io.github.raghavsatyadev.appkit.updater.GitHubReleasesClient
import io.github.raghavsatyadev.appkit.updater.android.AndroidGitHubUpdater
import io.github.raghavsatyadev.scus.BuildConfig

/** GitHub-release builds update themselves from the repo's releases (AppKit installer). */
fun createAppUpdates(context: Context): AppUpdates =
  AndroidGitHubUpdater(
    context = context,
    client =
      GitHubReleasesClient(
        owner = "raghavsatyadev",
        repo = "SimpleCricketUmpireScorer",
        userAgent = "SCUS/${BuildConfig.VERSION_NAME}",
      ),
    currentVersion = BuildConfig.VERSION_NAME,
    apkPrefix = "SCUS-update",
  )
