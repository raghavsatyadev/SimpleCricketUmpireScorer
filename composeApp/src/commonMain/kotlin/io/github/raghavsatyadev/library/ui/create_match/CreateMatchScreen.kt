@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package io.github.raghavsatyadev.library.ui.create_match

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.raghavsatyadev.appkit.energy.EnergyScaffold
import io.github.raghavsatyadev.appkit.energy.LocalAppEnergyHue
import io.github.raghavsatyadev.appkit.energy.StageLight
import io.github.raghavsatyadev.library.support.components.AppToolBar
import io.github.raghavsatyadev.library.support.components.COPY_BUTTON_CORNER
import io.github.raghavsatyadev.library.support.components.CREATE_MATCH_KEY
import io.github.raghavsatyadev.library.support.components.DarkRealDevicePreview
import io.github.raghavsatyadev.library.support.components.ErrorDialog
import io.github.raghavsatyadev.library.support.components.FAB_CORNER
import io.github.raghavsatyadev.library.support.components.LightRealDevicePreview
import io.github.raghavsatyadev.library.support.components.SAMPLE_MATCH_START_MILLIS
import io.github.raghavsatyadev.library.support.components.screenChrome
import io.github.raghavsatyadev.library.support.components.sharedContainer
import io.github.raghavsatyadev.library.support.extensions.DateExtensions.formatMillisToDate
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecord
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecordExtensions.getOvers
import io.github.raghavsatyadev.library.support.models.essential.ErrorCode
import io.github.raghavsatyadev.library.support.models.essential.UiState
import io.github.raghavsatyadev.library.support.preferences.LocalUmpirePreset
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
  val isSaving: Boolean = false,
  val errorCode: ErrorCode? = null,
  val errorMessage: String? = null,
  /** The field a validation message sits under; such messages skip the error dialog. */
  val fieldError: MatchField? = null,
  val fieldErrorMessage: String? = null,
)

/** Keeps the typed form across a rotation, which recreates the activity (no configChanges). */
private val CreateMatchFormSaver: Saver<CreateMatchUiState, Any> =
  listSaver<CreateMatchUiState, Any>(
    save = {
      listOf(
        it.selectedDateTimeMillis,
        it.team1Name,
        it.team2Name,
        it.inningOver,
        it.matchLocation,
        it.tossWonByTeam1,
        it.batFirstByTeam1,
        it.showDateTimePicker,
      )
    },
    restore = {
      CreateMatchUiState(
        selectedDateTimeMillis = it[0] as Long,
        team1Name = it[1] as String,
        team2Name = it[2] as String,
        inningOver = it[3] as String,
        matchLocation = it[4] as String,
        tossWonByTeam1 = it[5] as Boolean,
        batFirstByTeam1 = it[6] as Boolean,
        showDateTimePicker = it[7] as Boolean,
      )
    },
  )

@Composable
fun CreateMatchScreen(
  matchRecord: MatchRecord? = null,
  sharedKey: String = CREATE_MATCH_KEY,
  fromSheet: Boolean = false,
  viewModel: CreateMatchScreenViewModel = koinViewModel(),
  onMatchCreated: (MatchRecord) -> Unit = {},
  onBack: () -> Unit = {},
) {
  val focusManager = LocalFocusManager.current
  val keyboardController = LocalSoftwareKeyboardController.current
  val createMatchState by viewModel.createMatchRecordEvent.collectAsStateWithLifecycle()
  val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()
  val createdRecord = (createMatchState as? UiState.Success)?.data
  LaunchedEffect(createdRecord) {
    createdRecord?.let {
      focusManager.clearFocus(force = true)
      keyboardController?.hide()
      onMatchCreated(it)
      viewModel.createMatchEventConsumed()
    }
  }

  val savedPreset = LocalUmpirePreset.current?.preset
  var uiState by
    rememberSaveable(matchRecord, stateSaver = CreateMatchFormSaver) {
      mutableStateOf(
        CreateMatchUiState(
          selectedDateTimeMillis = System.now().toEpochMilliseconds(),
          team1Name = matchRecord?.team1Detail?.teamName.orEmpty(),
          team2Name = matchRecord?.team2Detail?.teamName.orEmpty(),
          inningOver = matchRecord?.getOvers() ?: savedPreset?.defaultOvers?.toString().orEmpty(),
          matchLocation = matchRecord?.location ?: savedPreset?.defaultLocation.orEmpty(),
          tossWonByTeam1 = matchRecord?.didTeam1WonToss ?: true,
          batFirstByTeam1 = matchRecord?.isTeam1BattingFirst ?: true,
        )
      )
    }

  val error = (createMatchState as? UiState.Error)?.error
  val fieldError = error?.exception as? MatchFieldError
  val dialogError = error?.takeIf { fieldError == null }
  val fieldErrorText = fieldError?.let { fe ->
    if (fe.formatArg != null) stringResource(fe.messageRes, fe.formatArg)
    else stringResource(fe.messageRes)
  }
  val renderedState =
    uiState.copy(
      isSaving = isSaving,
      errorCode = dialogError?.errorCode,
      errorMessage = dialogError?.let { it.exception?.message ?: it.errorCode.warning },
      fieldError = fieldError?.field,
      fieldErrorMessage = fieldErrorText,
    )
  // Typing into the field that failed clears its message; a duplicate team name shown under
  // Team 2 also clears when Team 1 changes (see MatchFieldError.clearedBy).
  val clearFieldError = { field: MatchField ->
    if (fieldError != null && field in fieldError.clearedBy) viewModel.createMatchEventConsumed()
  }

  CreateMatchContent(
    state = renderedState,
    sharedKey = sharedKey,
    fromSheet = fromSheet,
    onMatchDateTimeClick = { uiState = uiState.copy(showDateTimePicker = true) },
    onDateTimeSelected = { millis ->
      uiState = uiState.copy(selectedDateTimeMillis = millis, showDateTimePicker = false)
    },
    onDismissDateTimePicker = { uiState = uiState.copy(showDateTimePicker = false) },
    onTeam1NameChange = {
      uiState = uiState.copy(team1Name = it)
      clearFieldError(MatchField.TEAM_1)
    },
    onTeam2NameChange = {
      uiState = uiState.copy(team2Name = it)
      clearFieldError(MatchField.TEAM_2)
    },
    onInningOverChange = { newText ->
      val filtered = filterOversInput(newText)
      uiState = uiState.copy(inningOver = filtered)
      clearFieldError(MatchField.OVERS)
    },
    onMatchLocationChange = {
      uiState = uiState.copy(matchLocation = it)
      clearFieldError(MatchField.LOCATION)
    },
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
    onBack = {
      focusManager.clearFocus(force = true)
      keyboardController?.hide()
      onBack()
    },
  )
}

/** Keeps digits and at most one decimal point for overs input like "20" or "5.3". */
private fun filterOversInput(raw: String): String {
  var seenDot = false
  return buildString {
    for (ch in raw) {
      when {
        ch.isDigit() -> append(ch)
        ch == '.' && !seenDot -> {
          seenDot = true
          append(ch)
        }
      }
    }
  }
}

@Composable
fun CreateMatchContent(
  state: CreateMatchUiState,
  sharedKey: String = CREATE_MATCH_KEY,
  fromSheet: Boolean = false,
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
  onBack: () -> Unit = {},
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
  // The screen grows out of the dashboard's add button, or out of a match card's copy button.
  val corner = if (sharedKey == CREATE_MATCH_KEY) FAB_CORNER else COPY_BUTTON_CORNER
  val containerModifier =
    if (fromSheet) modifier
    else modifier.sharedContainer(sharedKey, fullScreen = true, corner = corner)

  val appHue = LocalAppEnergyHue.current

  EnergyScaffold(
    modifier = containerModifier.nestedScroll(scrollBehavior.nestedScrollConnection),
    topBar = {
      // Nothing on this screen has a twin on the button it shrinks into, so the bar and the form
      // (Save included) fade out as it closes and the button never fills with squeezed controls.
      AppToolBar(
        modifier = Modifier.screenChrome(),
        title = stringResource(Res.string.create_match_title),
        onNavigateBack = onBack,
        scrollBehavior = scrollBehavior,
      )
    },
  ) { innerPadding ->
    Box(modifier = Modifier.fillMaxSize()) {
      StageLight(hue = { appHue }, gain = { 0.30f })
      CreateMatchForm(
        state = state,
        matchDateTime = matchDateTime,
        scaffoldPadding = innerPadding,
        onMatchDateTimeClick = onMatchDateTimeClick,
        onTeam1NameChange = onTeam1NameChange,
        onTeam2NameChange = onTeam2NameChange,
        onInningOverChange = onInningOverChange,
        onMatchLocationChange = onMatchLocationChange,
        onTossWonByTeam1Change = onTossWonByTeam1Change,
        onBatFirstByTeam1Change = onBatFirstByTeam1Change,
        onSaveClick = onSaveClick,
        modifier = Modifier.screenChrome(),
      )
    }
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
          fieldError = MatchField.LOCATION,
          fieldErrorMessage = "Please enter match location",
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
