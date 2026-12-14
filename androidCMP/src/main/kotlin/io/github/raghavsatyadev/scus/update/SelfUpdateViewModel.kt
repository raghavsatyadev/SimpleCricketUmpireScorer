package io.github.raghavsatyadev.scus.update

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.github.raghavsatyadev.scus.BuildConfig
import java.io.File
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONException

private const val TAG = "SelfUpdate"
private const val PREFERENCES = "self_update"
private const val KEY_LAST_CHECK = "last_check"
private const val CHECK_INTERVAL_MILLIS = 24 * 60 * 60 * 1000L

sealed interface UpdateState {
  data object Hidden : UpdateState

  data class Available(val update: AppUpdate) : UpdateState

  data class Downloading(val update: AppUpdate, val progress: Float) : UpdateState

  data class Downloaded(val update: AppUpdate, val apk: File) : UpdateState

  data class Failed(val update: AppUpdate) : UpdateState
}

/** Holds the update prompt across activity recreation; the download outlives a rotation. */
class SelfUpdateViewModel(application: Application) : AndroidViewModel(application) {
  var state by mutableStateOf<UpdateState>(UpdateState.Hidden)
    private set

  private val preferences = application.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
  private var download: Job? = null
  private var installPending = false

  /** Looks for a newer release, at most once per process and once a day. */
  fun checkOnStartup() {
    // Baseline profile and benchmark build types must not get a dialog in their way.
    if (BuildConfig.BUILD_TYPE != "release" && BuildConfig.BUILD_TYPE != "debug") return
    if (checkedThisSession) return
    checkedThisSession = true
    val elapsed = System.currentTimeMillis() - preferences.getLong(KEY_LAST_CHECK, 0L)
    if (elapsed in 0 until CHECK_INTERVAL_MILLIS) return
    viewModelScope.launch {
      try {
        val latest = fetchLatestRelease()
        if (latest != null && isNewerVersion(latest.version, BuildConfig.VERSION_NAME)) {
          state = UpdateState.Available(latest)
        } else {
          rememberCheck()
        }
      } catch (error: IOException) {
        Log.w(TAG, "Update check failed", error)
      } catch (error: JSONException) {
        Log.w(TAG, "Unreadable release", error)
      }
    }
  }

  fun download(update: AppUpdate) {
    download?.cancel()
    state = UpdateState.Downloading(update, 0f)
    download = viewModelScope.launch {
      val apk = File(getApplication<Application>().cacheDir, "updates/update.apk")
      try {
        downloadApk(update, apk) { progress ->
          withContext(Dispatchers.Main) {
            state = UpdateState.Downloading(update, progress)
          }
        }
        installPending = true
        state = UpdateState.Downloaded(update, apk)
      } catch (error: IOException) {
        Log.w(TAG, "Update download failed", error)
        state = UpdateState.Failed(update)
      }
    }
  }

  /** True once after a download finishes, so the installer opens without another tap. */
  fun consumePendingInstall(): Boolean = installPending.also { installPending = false }

  /** Closes the prompt and waits a day before asking again. */
  fun dismiss() {
    download?.cancel()
    rememberCheck()
    state = UpdateState.Hidden
  }

  private fun rememberCheck() {
    preferences.edit().putLong(KEY_LAST_CHECK, System.currentTimeMillis()).apply()
  }

  private companion object {
    var checkedThisSession = false
  }
}
