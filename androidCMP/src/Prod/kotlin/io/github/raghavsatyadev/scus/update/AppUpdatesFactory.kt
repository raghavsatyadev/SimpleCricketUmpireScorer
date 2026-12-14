package io.github.raghavsatyadev.scus.update

import android.content.Context
import io.github.raghavsatyadev.appkit.updater.AppUpdates
import io.github.raghavsatyadev.appkit.updater.NoOpAppUpdates
import io.github.raghavsatyadev.scus.BuildConfig

/** The Play build never updates itself: Google Play does, and it may not install packages. */
@Suppress("UNUSED_PARAMETER")
fun createAppUpdates(context: Context): AppUpdates = NoOpAppUpdates(BuildConfig.VERSION_NAME)
