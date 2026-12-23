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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import kotlin.time.Instant
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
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
  if (!showDatePickerDialog) return

  val systemZone = TimeZone.currentSystemDefault()
  val initialLocal =
    remember(selectedDateTimeMillis) {
      Instant.fromEpochMilliseconds(selectedDateTimeMillis).toLocalDateTime(systemZone)
    }
  val initialUtcDateMillis =
    remember(initialLocal) {
      initialLocal.date.atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()
    }

  var showTimePicker by rememberSaveable { mutableStateOf(false) }
  var pickedDateMillis by rememberSaveable { mutableStateOf<Long?>(null) }

  val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialUtcDateMillis)
  val timePickerState =
    rememberTimePickerState(
      initialHour = initialLocal.hour,
      initialMinute = initialLocal.minute,
      is24Hour = false,
    )

  if (!showTimePicker) {
    val confirmEnabled by remember { derivedStateOf { datePickerState.selectedDateMillis != null } }

    DatePickerDialog(
      onDismissRequest = hideDatePickerDialog,
      confirmButton = {
        TextButton(
          shapes = ButtonDefaults.shapes(),
          onClick = {
            pickedDateMillis = datePickerState.selectedDateMillis
            showTimePicker = true
          },
          enabled = confirmEnabled,
        ) {
          Text(stringResource(Res.string.save))
        }
      },
      dismissButton = {
        TextButton(shapes = ButtonDefaults.shapes(), onClick = hideDatePickerDialog) {
          Text(stringResource(Res.string.cancel))
        }
      },
    ) {
      DatePicker(state = datePickerState, modifier = Modifier.verticalScroll(rememberScrollState()))
    }
  } else {
    val dateMillis = pickedDateMillis ?: initialUtcDateMillis
    TimePickerDialog(
      title = { Text(stringResource(Res.string.select_time)) },
      onDismissRequest = hideDatePickerDialog,
      confirmButton = {
        TextButton(
          shapes = ButtonDefaults.shapes(),
          onClick = {
            val pickedDate =
              Instant.fromEpochMilliseconds(dateMillis).toLocalDateTime(TimeZone.UTC).date
            val localDateTime =
              LocalDateTime(
                year = pickedDate.year,
                month = pickedDate.month,
                day = pickedDate.day,
                hour = timePickerState.hour,
                minute = timePickerState.minute,
              )
            onDateTimeSelected(localDateTime.toInstant(systemZone).toEpochMilliseconds())
          },
        ) {
          Text(stringResource(Res.string.save))
        }
      },
      dismissButton = {
        TextButton(shapes = ButtonDefaults.shapes(), onClick = hideDatePickerDialog) {
          Text(stringResource(Res.string.cancel))
        }
      },
    ) {
      TimePicker(state = timePickerState)
    }
  }
}
