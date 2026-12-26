@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)

package io.github.raghavsatyadev.library.ui.match_record

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import io.github.raghavsatyadev.library.support.models.BasicMatchUIDetails
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecordExtensions.oversToBalls
import org.jetbrains.compose.resources.stringResource
import scus.composeapp.generated.resources.Res
import scus.composeapp.generated.resources.cancel
import scus.composeapp.generated.resources.confirm_end_inning_message
import scus.composeapp.generated.resources.confirm_end_inning_title
import scus.composeapp.generated.resources.confirm_end_match_message
import scus.composeapp.generated.resources.confirm_end_match_title
import scus.composeapp.generated.resources.edit_total_overs
import scus.composeapp.generated.resources.end_inning
import scus.composeapp.generated.resources.end_match
import scus.composeapp.generated.resources.reset_full
import scus.composeapp.generated.resources.reset_full_match_message
import scus.composeapp.generated.resources.reset_inning
import scus.composeapp.generated.resources.reset_inning_message
import scus.composeapp.generated.resources.reset_match
import scus.composeapp.generated.resources.save
import scus.composeapp.generated.resources.warning_overs
import scus.composeapp.generated.resources.warning_overs_below_bowled
import scus.composeapp.generated.resources.warning_overs_invalid
import scus.composeapp.generated.resources.warning_overs_range

/** Action captured when the end button is tapped, so confirming never runs the wrong step. */
enum class EndAction {
  END_INNING,
  END_MATCH,
}

@Composable
internal fun ConfirmEndDialog(
  action: EndAction,
  onConfirm: () -> Unit,
  dismissDialog: () -> Unit,
) {
  val title =
    if (action == EndAction.END_INNING) {
      stringResource(Res.string.confirm_end_inning_title)
    } else {
      stringResource(Res.string.confirm_end_match_title)
    }
  val message =
    if (action == EndAction.END_INNING) {
      stringResource(Res.string.confirm_end_inning_message)
    } else {
      stringResource(Res.string.confirm_end_match_message)
    }
  val confirmLabel =
    if (action == EndAction.END_INNING) {
      stringResource(Res.string.end_inning)
    } else {
      stringResource(Res.string.end_match)
    }

  AlertDialog(
    modifier = Modifier.padding(horizontal = 16.dp).widthIn(max = 520.dp).fillMaxWidth(),
    properties = DialogProperties(usePlatformDefaultWidth = false),
    onDismissRequest = dismissDialog,
    title = { Text(title) },
    text = { Text(message) },
    confirmButton = {
      TextButton(
        shapes = ButtonDefaults.shapes(),
        onClick = {
          onConfirm()
          dismissDialog()
        },
      ) {
        Text(confirmLabel)
      }
    },
    dismissButton = {
      TextButton(shapes = ButtonDefaults.shapes(), onClick = dismissDialog) {
        Text(stringResource(Res.string.cancel))
      }
    },
  )
}

@Composable
internal fun ResetDialog(
  record: BasicMatchUIDetails,
  onReset: (Boolean) -> Unit,
  dismissDialog: () -> Unit,
) {
  AlertDialog(
    modifier = Modifier.padding(horizontal = 16.dp).widthIn(max = 520.dp).fillMaxWidth(),
    properties = DialogProperties(usePlatformDefaultWidth = false),
    onDismissRequest = dismissDialog,
    title = { Text(stringResource(Res.string.reset_match)) },
    text = {
      Text(
        if (record.isFirstInningComplete) {
          stringResource(Res.string.reset_full_match_message)
        } else {
          stringResource(Res.string.reset_inning_message)
        }
      )
    },
    confirmButton = {
      val destructive =
        ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
      FlowRow(horizontalArrangement = Arrangement.End) {
        TextButton(
          shapes = ButtonDefaults.shapes(),
          colors = destructive,
          onClick = {
            onReset(false)
            dismissDialog()
          },
        ) {
          Text(stringResource(Res.string.reset_inning))
        }
        if (record.isFirstInningComplete) {
          TextButton(
            shapes = ButtonDefaults.shapes(),
            colors = destructive,
            onClick = {
              onReset(true)
              dismissDialog()
            },
          ) {
            Text(stringResource(Res.string.reset_full))
          }
        }
      }
    },
    dismissButton = {
      TextButton(
        shapes = ButtonDefaults.shapes(),
        onClick = dismissDialog,
      ) {
        Text(stringResource(Res.string.cancel))
      }
    },
  )
}

/**
 * Up to three digits of whole overs, optionally with a ball count of 0 to 5 after a dot ("10",
 * "10.4").
 */
internal val OversInputPattern = Regex("""\d{1,3}(\.[0-5])?""")

internal const val MAX_OVERS_PER_INNING = 100
private const val MAX_BALLS_PER_INNING = MAX_OVERS_PER_INNING * 6

@Composable
internal fun EditOversDialog(
  record: BasicMatchUIDetails,
  editedOversInBalls: (Int) -> Unit,
  dismissDialog: () -> Unit,
) {
  var editedOvers by rememberSaveable(record.totalOvers) { mutableStateOf(record.totalOvers) }
  val trimmed = editedOvers.trim()
  val minBalls =
    maxOf(record.minTotalBalls, runCatching { oversToBalls(record.currentOvers) }.getOrDefault(0))
  val parsedBalls =
    if (OversInputPattern.matches(trimmed)) {
      runCatching { oversToBalls(trimmed) }.getOrNull()
    } else {
      null
    }
  val errorMessage =
    when {
      trimmed.isEmpty() -> stringResource(Res.string.warning_overs)
      parsedBalls == null -> stringResource(Res.string.warning_overs_invalid)
      parsedBalls <= 0 || parsedBalls > MAX_BALLS_PER_INNING ->
        stringResource(Res.string.warning_overs_range, MAX_OVERS_PER_INNING)
      parsedBalls < minBalls -> stringResource(Res.string.warning_overs_below_bowled)
      else -> null
    }

  AlertDialog(
    modifier = Modifier.padding(horizontal = 16.dp).widthIn(max = 520.dp).fillMaxWidth(),
    properties = DialogProperties(usePlatformDefaultWidth = false),
    onDismissRequest = dismissDialog,
    title = { Text(stringResource(Res.string.edit_total_overs)) },
    text = {
      OutlinedTextField(
        value = editedOvers,
        onValueChange = { editedOvers = it },
        singleLine = true,
        isError = errorMessage != null,
        supportingText = errorMessage?.let { msg -> { Text(msg) } },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
      )
    },
    confirmButton = {
      TextButton(
        shapes = ButtonDefaults.shapes(),
        enabled = errorMessage == null && parsedBalls != null,
        onClick = { parsedBalls?.let(editedOversInBalls) },
      ) {
        Text(stringResource(Res.string.save))
      }
    },
    dismissButton = {
      TextButton(
        shapes = ButtonDefaults.shapes(),
        onClick = dismissDialog,
      ) {
        Text(stringResource(Res.string.cancel))
      }
    },
  )
}
