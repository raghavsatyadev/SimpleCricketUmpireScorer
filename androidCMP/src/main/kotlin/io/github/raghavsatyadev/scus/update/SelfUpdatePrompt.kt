package io.github.raghavsatyadev.scus.update

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModelProvider
import java.io.File

/** Checks GitHub for a newer APK and offers it. Only call where SELF_UPDATE_ENABLED is true. */
@Composable
fun SelfUpdatePrompt() {
  val activity = LocalActivity.current as? ComponentActivity ?: return
  val context = LocalContext.current
  val viewModel =
    remember(activity) { ViewModelProvider(activity)[SelfUpdateViewModel::class.java] }
  val state = viewModel.state

  val permissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
      val downloaded = viewModel.state as? UpdateState.Downloaded
      if (downloaded != null && context.packageManager.canRequestPackageInstalls()) {
        openInstaller(context, downloaded.apk)
      }
    }

  fun install(apk: File) {
    if (context.packageManager.canRequestPackageInstalls()) {
      openInstaller(context, apk)
      return
    }
    val settings =
      Intent(
        Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
        Uri.parse("package:${context.packageName}"),
      )
    try {
      permissionLauncher.launch(settings)
    } catch (error: ActivityNotFoundException) {
      Log.w("SelfUpdate", "No install permission screen", error)
    }
  }

  LaunchedEffect(viewModel) { viewModel.checkOnStartup() }
  LaunchedEffect(state) {
    if (state is UpdateState.Downloaded && viewModel.consumePendingInstall()) install(state.apk)
  }

  UpdateDialog(
    state = state,
    onDownload = viewModel::download,
    onInstall = ::install,
    onDismiss = viewModel::dismiss,
  )
}

private fun openInstaller(context: Context, apk: File) {
  val uri = FileProvider.getUriForFile(context, "${context.packageName}.updates", apk)
  val intent =
    Intent(Intent.ACTION_VIEW)
      .setDataAndType(uri, "application/vnd.android.package-archive")
      .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
  try {
    context.startActivity(intent)
  } catch (error: ActivityNotFoundException) {
    Log.w("SelfUpdate", "No package installer", error)
  }
}
