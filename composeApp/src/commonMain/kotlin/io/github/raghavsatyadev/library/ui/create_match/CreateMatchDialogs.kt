@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.library.ui.create_match

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDialog
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.stringResource
import scus.composeapp.generated.resources.Res
import scus.composeapp.generated.resources.cancel
import scus.composeapp.generated.resources.save
import scus.composeapp.generated.resources.select_time

@Composable
internal fun DateTimePickerDialogUI(
  selectedDateTimeMillis: Long,
  showDatePickerDialog: Boolean,
  hideDatePickerDialog: () -> Unit,
  onDateTimeSelected: (Long) -> Unit,
) {
  var showDatePickerDialogTemp by remember { mutableStateOf(true) }
  var showTimePickerDialogTemp by remember { mutableStateOf(false) }

  val datePickerState = rememberDatePickerState(initialSelectedDateMillis = selectedDateTimeMillis)

  // In CMP we can just use 0, 0 for initial hour and minute for simplicity if we just have
  // millis, or parse it properly, but for migration just assume current time or defaults.
  // Getting Hour and Minute from Millis in Kotlinx Datetime requires converting to LocalDateTime
  val initialHour = 0 // TODO calculate from millis
  val initialMinute = 0 // TODO calculate from millis

  val timePickerState =
    rememberTimePickerState(
      initialHour = initialHour,
      initialMinute = initialMinute,
      is24Hour = false,
    )

  var pickedDateMillis by remember { mutableStateOf<Long?>(null) }

  if (showDatePickerDialog && showDatePickerDialogTemp) {
    val confirmEnabled by remember { derivedStateOf { datePickerState.selectedDateMillis != null } }

    DatePickerDialog(
      onDismissRequest = {
        hideDatePickerDialog()
        showTimePickerDialogTemp = false
        showDatePickerDialogTemp = true
      },
      confirmButton = {
        TextButton(
          shapes = ButtonDefaults.shapes(),
          onClick = {
            pickedDateMillis = datePickerState.selectedDateMillis
            showDatePickerDialogTemp = false
            showTimePickerDialogTemp = true
          },
          enabled = confirmEnabled,
        ) {
          Text(stringResource(Res.string.save))
        }
      },
      dismissButton = {
        TextButton(
          shapes = ButtonDefaults.shapes(),
          onClick = {
            hideDatePickerDialog()
            showTimePickerDialogTemp = false
            showDatePickerDialogTemp = true
          },
        ) {
          Text(stringResource(Res.string.cancel))
        }
      },
    ) {
      DatePicker(state = datePickerState, modifier = Modifier.verticalScroll(rememberScrollState()))
    }
  }
  if (showTimePickerDialogTemp && pickedDateMillis != null) {
    TimePickerDialog(
      title = { Text(stringResource(Res.string.select_time)) },
      onDismissRequest = {
        hideDatePickerDialog()
        showTimePickerDialogTemp = false
        showDatePickerDialogTemp = true
      },
      confirmButton = {
        TextButton(
          shapes = ButtonDefaults.shapes(),
          onClick = {
            // we combine the dates by just adding the millis of the time to the
            // date.
            // timePickerState gives hour and min
            val hourMillis = timePickerState.hour * 60 * 60 * 1000L
            val minuteMillis = timePickerState.minute * 60 * 1000L

            if (pickedDateMillis != null) {
              // roughly
              onDateTimeSelected(pickedDateMillis!! + hourMillis + minuteMillis)
            }
            showTimePickerDialogTemp = false
            showDatePickerDialogTemp = true
          },
        ) {
          Text(stringResource(Res.string.save))
        }
      },
      dismissButton = {
        TextButton(
          shapes = ButtonDefaults.shapes(),
          onClick = {
            hideDatePickerDialog()
            showTimePickerDialogTemp = false
            showDatePickerDialogTemp = true
          },
        ) {
          Text(stringResource(Res.string.cancel))
        }
      },
    ) {
      TimePicker(state = timePickerState)
    }
  }
}
