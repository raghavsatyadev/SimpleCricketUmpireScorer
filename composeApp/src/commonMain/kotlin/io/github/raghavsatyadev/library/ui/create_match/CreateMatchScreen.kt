@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package io.github.raghavsatyadev.library.ui.create_match

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.raghavsatyadev.library.support.components.AppToolBar
import io.github.raghavsatyadev.library.support.components.CREATE_MATCH_KEY
import io.github.raghavsatyadev.library.support.components.DarkRealDevicePreview
import io.github.raghavsatyadev.library.support.components.ErrorDialog
import io.github.raghavsatyadev.library.support.components.FAB_CORNER
import io.github.raghavsatyadev.library.support.components.LightRealDevicePreview
import io.github.raghavsatyadev.library.support.components.SAMPLE_MATCH_START_MILLIS
import io.github.raghavsatyadev.library.support.components.sharedContainer
import io.github.raghavsatyadev.library.support.extensions.DateExtensions.formatMillisToDate
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecord
import io.github.raghavsatyadev.library.support.models.essential.ErrorCode
import io.github.raghavsatyadev.library.support.models.essential.UiState
import io.github.raghavsatyadev.library.support.theme.AppTheme
import kotlin.time.Clock.System
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import scus.composeapp.generated.resources.Res
import scus.composeapp.generated.resources.create_match_title

data class CreateMatchUiState(
  val selectedDateTimeMillis: Long,
  val team1Name: String = "",
  val team2Name: String = "",
  val inningOver: String = "",
  val matchLocation: String = "",
  val tossWonByTeam1: Boolean = true,
  val batFirstByTeam1: Boolean = true,
  val showDateTimePicker: Boolean = false,
  val errorCode: ErrorCode? = null,
  val errorMessage: String? = null,
)

@Composable
fun CreateMatchScreen(
  matchRecord: MatchRecord? = null,
  sharedKey: String = CREATE_MATCH_KEY,
  viewModel: CreateMatchScreenViewModel = koinViewModel(),
  onMatchCreated: (MatchRecord) -> Unit = {},
) {
  LaunchedEffect(matchRecord) {
    if (matchRecord != null) {
      viewModel.setMatchRecord(matchRecord)
    } else {
      viewModel.resetMatchRecord()
    }
  }

  val createMatchState by viewModel.createMatchRecordEvent.collectAsStateWithLifecycle()
  val createdRecord = (createMatchState as? UiState.Success)?.data
  LaunchedEffect(createdRecord) {
    createdRecord?.let {
      onMatchCreated(it)
      viewModel.createMatchEventConsumed()
    }
  }

  var uiState by
    remember(matchRecord) {
      mutableStateOf(
        CreateMatchUiState(
          selectedDateTimeMillis = matchRecord?.startDateTime ?: System.now().toEpochMilliseconds(),
          team1Name = matchRecord?.team1Detail?.teamName.orEmpty(),
          team2Name = matchRecord?.team2Detail?.teamName.orEmpty(),
          inningOver = matchRecord?.ballsPerInning?.div(6)?.toString().orEmpty(),
          matchLocation = matchRecord?.location.orEmpty(),
          tossWonByTeam1 = matchRecord?.didTeam1WonToss ?: true,
          batFirstByTeam1 = matchRecord?.isTeam1BattingFirst ?: true,
        )
      )
    }

  val error = (createMatchState as? UiState.Error)?.error
  val renderedState =
    uiState.copy(
      errorCode = error?.errorCode,
      errorMessage = error?.let { it.exception?.message ?: it.errorCode.warning },
    )

  CreateMatchContent(
    state = renderedState,
    sharedKey = sharedKey,
    onMatchDateTimeClick = { uiState = uiState.copy(showDateTimePicker = true) },
    onDateTimeSelected = { millis ->
      uiState = uiState.copy(selectedDateTimeMillis = millis, showDateTimePicker = false)
    },
    onDismissDateTimePicker = { uiState = uiState.copy(showDateTimePicker = false) },
    onTeam1NameChange = { uiState = uiState.copy(team1Name = it) },
    onTeam2NameChange = { uiState = uiState.copy(team2Name = it) },
    onInningOverChange = { newText ->
      uiState = uiState.copy(inningOver = newText.filter { it.isDigit() })
    },
    onMatchLocationChange = { uiState = uiState.copy(matchLocation = it) },
    onTossWonByTeam1Change = { uiState = uiState.copy(tossWonByTeam1 = it) },
    onBatFirstByTeam1Change = { uiState = uiState.copy(batFirstByTeam1 = it) },
    onSaveClick = {
      viewModel.saveMatchRecord(
        uiState.selectedDateTimeMillis,
        uiState.team1Name,
        uiState.team2Name,
        uiState.inningOver,
        uiState.tossWonByTeam1,
        uiState.batFirstByTeam1,
        uiState.matchLocation,
      )
    },
    onDismissError = { viewModel.createMatchEventConsumed() },
  )
}

@Composable
fun CreateMatchContent(
  state: CreateMatchUiState,
  sharedKey: String = CREATE_MATCH_KEY,
  onMatchDateTimeClick: () -> Unit,
  onDateTimeSelected: (Long) -> Unit,
  onDismissDateTimePicker: () -> Unit,
  onTeam1NameChange: (String) -> Unit,
  onTeam2NameChange: (String) -> Unit,
  onInningOverChange: (String) -> Unit,
  onMatchLocationChange: (String) -> Unit,
  onTossWonByTeam1Change: (Boolean) -> Unit,
  onBatFirstByTeam1Change: (Boolean) -> Unit,
  onSaveClick: () -> Unit,
  onDismissError: () -> Unit,
  modifier: Modifier = Modifier,
) {
  state.errorCode?.let { errorCode ->
    ErrorDialog(
      errorCode = errorCode,
      errorMessage = state.errorMessage,
      onDismiss = onDismissError,
    )
  }

  DateTimePickerDialogUI(
    selectedDateTimeMillis = state.selectedDateTimeMillis,
    showDatePickerDialog = state.showDateTimePicker,
    hideDatePickerDialog = onDismissDateTimePicker,
    onDateTimeSelected = onDateTimeSelected,
  )

  val matchDateTime =
    remember(state.selectedDateTimeMillis) { state.selectedDateTimeMillis.formatMillisToDate() }
  val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

  Scaffold(
    modifier =
      modifier
        .sharedContainer(sharedKey, fullScreen = true, corner = FAB_CORNER)
        .windowInsetsPadding(WindowInsets.systemBars)
        .nestedScroll(scrollBehavior.nestedScrollConnection),
    topBar = {
      AppToolBar(
        title = stringResource(Res.string.create_match_title),
        scrollBehavior = scrollBehavior,
      )
    },
  ) { innerPadding ->
    CreateMatchForm(
      state = state,
      matchDateTime = matchDateTime,
      onMatchDateTimeClick = onMatchDateTimeClick,
      onTeam1NameChange = onTeam1NameChange,
      onTeam2NameChange = onTeam2NameChange,
      onInningOverChange = onInningOverChange,
      onMatchLocationChange = onMatchLocationChange,
      onTossWonByTeam1Change = onTossWonByTeam1Change,
      onBatFirstByTeam1Change = onBatFirstByTeam1Change,
      onSaveClick = onSaveClick,
      modifier = Modifier.padding(innerPadding),
    )
  }
}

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
