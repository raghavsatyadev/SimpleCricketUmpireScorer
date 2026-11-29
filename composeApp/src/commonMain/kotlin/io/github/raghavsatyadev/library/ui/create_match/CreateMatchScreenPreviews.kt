package io.github.raghavsatyadev.library.ui.create_match

import androidx.compose.runtime.Composable
import io.github.raghavsatyadev.library.support.components.DarkRealDevicePreview
import io.github.raghavsatyadev.library.support.components.LightRealDevicePreview
import io.github.raghavsatyadev.library.support.models.essential.ErrorCode
import io.github.raghavsatyadev.library.support.theme.AppTheme

private const val SAMPLE_MATCH_START_MILLIS = 1745345640000L

@LightRealDevicePreview
@Composable
private fun CreateMatchEmptyLightPreview() {
  AppTheme(darkTheme = false) {
    CreateMatchContent(
      state = CreateMatchUiState(selectedDateTimeMillis = SAMPLE_MATCH_START_MILLIS),
      onMatchDateTimeClick = {},
      onDateTimeSelected = {},
      onDismissDateTimePicker = {},
      onTeam1NameChange = {},
      onTeam2NameChange = {},
      onInningOverChange = {},
      onMatchLocationChange = {},
      onTossWonByTeam1Change = {},
      onBatFirstByTeam1Change = {},
      onSaveClick = {},
      onDismissError = {},
    )
  }
}

@DarkRealDevicePreview
@Composable
private fun CreateMatchEmptyDarkPreview() {
  AppTheme(darkTheme = true) {
    CreateMatchContent(
      state = CreateMatchUiState(selectedDateTimeMillis = SAMPLE_MATCH_START_MILLIS),
      onMatchDateTimeClick = {},
      onDateTimeSelected = {},
      onDismissDateTimePicker = {},
      onTeam1NameChange = {},
      onTeam2NameChange = {},
      onInningOverChange = {},
      onMatchLocationChange = {},
      onTossWonByTeam1Change = {},
      onBatFirstByTeam1Change = {},
      onSaveClick = {},
      onDismissError = {},
    )
  }
}

@LightRealDevicePreview
@Composable
private fun CreateMatchPopulatedLightPreview() {
  AppTheme(darkTheme = false) {
    CreateMatchContent(
      state =
        CreateMatchUiState(
          selectedDateTimeMillis = SAMPLE_MATCH_START_MILLIS,
          team1Name = "Ahmedabad Royals",
          team2Name = "Mumbai Strikers",
          inningOver = "20",
          matchLocation = "Narendra Modi Stadium, Ahmedabad",
          tossWonByTeam1 = true,
          batFirstByTeam1 = false,
        ),
      onMatchDateTimeClick = {},
      onDateTimeSelected = {},
      onDismissDateTimePicker = {},
      onTeam1NameChange = {},
      onTeam2NameChange = {},
      onInningOverChange = {},
      onMatchLocationChange = {},
      onTossWonByTeam1Change = {},
      onBatFirstByTeam1Change = {},
      onSaveClick = {},
      onDismissError = {},
    )
  }
}

@DarkRealDevicePreview
@Composable
private fun CreateMatchPopulatedDarkPreview() {
  AppTheme(darkTheme = true) {
    CreateMatchContent(
      state =
        CreateMatchUiState(
          selectedDateTimeMillis = SAMPLE_MATCH_START_MILLIS,
          team1Name = "Ahmedabad Royals",
          team2Name = "Mumbai Strikers",
          inningOver = "20",
          matchLocation = "Narendra Modi Stadium, Ahmedabad",
          tossWonByTeam1 = false,
          batFirstByTeam1 = true,
        ),
      onMatchDateTimeClick = {},
      onDateTimeSelected = {},
      onDismissDateTimePicker = {},
      onTeam1NameChange = {},
      onTeam2NameChange = {},
      onInningOverChange = {},
      onMatchLocationChange = {},
      onTossWonByTeam1Change = {},
      onBatFirstByTeam1Change = {},
      onSaveClick = {},
      onDismissError = {},
    )
  }
}

@DarkRealDevicePreview
@Composable
private fun CreateMatchErrorDarkPreview() {
  AppTheme(darkTheme = true) {
    CreateMatchContent(
      state =
        CreateMatchUiState(
          selectedDateTimeMillis = SAMPLE_MATCH_START_MILLIS,
          team1Name = "Ahmedabad Royals",
          team2Name = "Mumbai Strikers",
          inningOver = "20",
          errorCode = ErrorCode.UNKNOWN_ERROR,
          errorMessage = "Please enter match location",
        ),
      onMatchDateTimeClick = {},
      onDateTimeSelected = {},
      onDismissDateTimePicker = {},
      onTeam1NameChange = {},
      onTeam2NameChange = {},
      onInningOverChange = {},
      onMatchLocationChange = {},
      onTossWonByTeam1Change = {},
      onBatFirstByTeam1Change = {},
      onSaveClick = {},
      onDismissError = {},
    )
  }
}
