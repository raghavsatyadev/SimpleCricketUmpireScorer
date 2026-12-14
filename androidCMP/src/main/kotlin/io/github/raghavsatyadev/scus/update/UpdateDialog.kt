@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.scus.update

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import io.github.raghavsatyadev.library.support.theme.AppTheme
import io.github.raghavsatyadev.scus.BuildConfig
import io.github.raghavsatyadev.scus.R
import java.io.File

@Composable
fun UpdateDialog(
  state: UpdateState,
  onDownload: (AppUpdate) -> Unit,
  onInstall: (File) -> Unit,
  onDismiss: () -> Unit,
) {
  val update =
    when (state) {
      UpdateState.Hidden -> return
      is UpdateState.Available -> state.update
      is UpdateState.Downloading -> state.update
      is UpdateState.Downloaded -> state.update
      is UpdateState.Failed -> state.update
    }
  val downloading = state is UpdateState.Downloading

  AlertDialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(dismissOnClickOutside = false),
    title = { Text(stringResource(R.string.update_title)) },
    text = { UpdateDialogText(state, update) },
    confirmButton = {
      val action: Pair<Int, () -> Unit>? =
        when (state) {
          is UpdateState.Available -> R.string.update_action to { onDownload(update) }
          is UpdateState.Downloaded -> R.string.update_install to { onInstall(state.apk) }
          is UpdateState.Failed -> R.string.update_retry to { onDownload(update) }
          else -> null
        }
      if (action != null) {
        TextButton(onClick = action.second, shapes = ButtonDefaults.shapes()) {
          Text(stringResource(action.first))
        }
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss, shapes = ButtonDefaults.shapes()) {
        Text(stringResource(if (downloading) R.string.update_cancel else R.string.update_later))
      }
    },
  )
}

@Composable
private fun UpdateDialogText(state: UpdateState, update: AppUpdate) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Text(
      when (state) {
        is UpdateState.Downloading -> stringResource(R.string.update_downloading, update.version)
        is UpdateState.Downloaded -> stringResource(R.string.update_downloaded, update.version)
        is UpdateState.Failed -> stringResource(R.string.update_failed)
        else -> stringResource(R.string.update_message, update.version, BuildConfig.VERSION_NAME)
      }
    )
    if (state is UpdateState.Downloading) {
      LinearProgressIndicator(progress = { state.progress }, modifier = Modifier.fillMaxWidth())
    } else if (state is UpdateState.Available && update.notes.isNotEmpty()) {
      Text(
        text = update.notes,
        style = MaterialTheme.typography.bodySmall,
        modifier = Modifier.heightIn(max = 160.dp).verticalScroll(rememberScrollState()),
      )
    }
  }
}

private val previewUpdate =
  AppUpdate(
    version = "1.2.0",
    notes = "- Faster scoring\n- Fixes for the match summary",
    apkUrl = "",
    apkSize = 0,
  )

@Preview
@Composable
private fun UpdateDialogAvailableLightPreview() {
  AppTheme(darkTheme = false) {
    UpdateDialog(UpdateState.Available(previewUpdate), {}, {}, {})
  }
}

@Preview
@Composable
private fun UpdateDialogDownloadingDarkPreview() {
  AppTheme(darkTheme = true) {
    UpdateDialog(UpdateState.Downloading(previewUpdate, 0.6f), {}, {}, {})
  }
}
