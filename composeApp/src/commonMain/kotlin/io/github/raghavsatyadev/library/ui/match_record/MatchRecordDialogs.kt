@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.library.ui.match_record

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.KeyboardType
import io.github.raghavsatyadev.library.support.models.BasicMatchUIDetails
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecordExtensions.oversToBalls
import org.jetbrains.compose.resources.stringResource
import scus.composeapp.generated.resources.Res
import scus.composeapp.generated.resources.cancel
import scus.composeapp.generated.resources.edit_total_overs
import scus.composeapp.generated.resources.reset_full
import scus.composeapp.generated.resources.reset_full_match_message
import scus.composeapp.generated.resources.reset_inning
import scus.composeapp.generated.resources.reset_inning_message
import scus.composeapp.generated.resources.reset_match
import scus.composeapp.generated.resources.save
import scus.composeapp.generated.resources.warning_overs_below_bowled

@Composable
internal fun ResetDialog(
  record: BasicMatchUIDetails,
  onReset: (Boolean) -> Unit,
  dismissDialog: () -> Unit,
) {
  AlertDialog(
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
      Row {
        TextButton(
          shapes = ButtonDefaults.shapes(),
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

@Composable
internal fun EditOversDialog(
  record: BasicMatchUIDetails,
  editedOversInBalls: (Int) -> Unit,
  dismissDialog: () -> Unit,
) {
  var editedOvers by remember { mutableStateOf(record.totalOvers) }
  var belowBowled by remember { mutableStateOf(false) }
  AlertDialog(
    onDismissRequest = dismissDialog,
    title = { Text(stringResource(Res.string.edit_total_overs)) },
    text = {
      OutlinedTextField(
        value = editedOvers,
        onValueChange = {
          editedOvers = it
          belowBowled = false
        },
        singleLine = true,
        isError = belowBowled,
        supportingText =
          if (belowBowled) {
            { Text(stringResource(Res.string.warning_overs_below_bowled)) }
          } else {
            null
          },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
      )
    },
    confirmButton = {
      TextButton(
        shapes = ButtonDefaults.shapes(),
        onClick = {
          try {
            val editedBalls = oversToBalls(editedOvers)
            if (editedBalls < oversToBalls(record.currentFormattedOvers)) {
              belowBowled = true
              return@TextButton
            }
            editedOversInBalls(editedBalls)
          } catch (_: Exception) {}
        },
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
