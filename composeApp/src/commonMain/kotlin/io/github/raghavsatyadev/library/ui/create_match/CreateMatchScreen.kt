@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package io.github.raghavsatyadev.library.ui.create_match

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.raghavsatyadev.library.support.components.AppToolBar
import io.github.raghavsatyadev.library.support.components.CREATE_MATCH_KEY
import io.github.raghavsatyadev.library.support.components.ErrorDialog
import io.github.raghavsatyadev.library.support.components.FAB_CORNER
import io.github.raghavsatyadev.library.support.components.sharedContainer
import io.github.raghavsatyadev.library.support.extensions.DateExtensions.formatMillisToDate
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecord
import io.github.raghavsatyadev.library.support.models.essential.ErrorCode
import io.github.raghavsatyadev.library.support.models.essential.UiState
import kotlin.time.Clock.System
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import scus.composeapp.generated.resources.Res
import scus.composeapp.generated.resources.create_match_title
import scus.composeapp.generated.resources.ic_check
import scus.composeapp.generated.resources.match_date_time
import scus.composeapp.generated.resources.match_location
import scus.composeapp.generated.resources.overs_per_inning
import scus.composeapp.generated.resources.save
import scus.composeapp.generated.resources.team_1
import scus.composeapp.generated.resources.team_1_name
import scus.composeapp.generated.resources.team_2
import scus.composeapp.generated.resources.team_2_name
import scus.composeapp.generated.resources.toss_won_by
import scus.composeapp.generated.resources.which_team_bats_first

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
fun ClickableReadOnlyOutlinedTextField(
  value: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  labelContent: @Composable () -> Unit,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  LaunchedEffect(isPressed) { if (isPressed) onClick() }

  OutlinedTextField(
    value = value,
    onValueChange = {},
    readOnly = true,
    interactionSource = interactionSource,
    label = labelContent,
    modifier = modifier.clickable(interactionSource = interactionSource, indication = null) {},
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
  val scrollState = rememberScrollState()
  val team1Label = stringResource(Res.string.team_1)
  val team2Label = stringResource(Res.string.team_2)
  val options = listOf(team1Label, team2Label)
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
    ConstraintLayout(
      modifier =
        Modifier.fillMaxSize().padding(innerPadding).verticalScroll(scrollState).padding(16.dp)
    ) {
      val (
        dateTimeRef,
        team1Ref,
        team2Ref,
        overRef,
        tossLabelRef,
        tossToggleRef,
        batLabelRef,
        batToggleRef,
        locationRef,
        saveBtnRef) =
        createRefs()

      ClickableReadOnlyOutlinedTextField(
        value = matchDateTime,
        onClick = onMatchDateTimeClick,
        modifier =
          Modifier.constrainAs(dateTimeRef) {
            top.linkTo(parent.top)
            start.linkTo(parent.start)
            end.linkTo(parent.end)
            width = Dimension.fillToConstraints
          },
        labelContent = { Text(text = stringResource(Res.string.match_date_time)) },
      )

      OutlinedTextField(
        value = state.team1Name,
        onValueChange = onTeam1NameChange,
        singleLine = true,
        label = { Text(stringResource(Res.string.team_1_name)) },
        modifier =
          Modifier.constrainAs(team1Ref) {
            top.linkTo(dateTimeRef.bottom, margin = 12.dp)
            start.linkTo(parent.start)
            end.linkTo(parent.end)
            width = Dimension.fillToConstraints
          },
      )

      OutlinedTextField(
        value = state.team2Name,
        onValueChange = onTeam2NameChange,
        singleLine = true,
        label = { Text(stringResource(Res.string.team_2_name)) },
        modifier =
          Modifier.constrainAs(team2Ref) {
            top.linkTo(team1Ref.bottom, margin = 12.dp)
            start.linkTo(parent.start)
            end.linkTo(parent.end)
            width = Dimension.fillToConstraints
          },
      )

      OutlinedTextField(
        keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Number),
        value = state.inningOver,
        onValueChange = onInningOverChange,
        label = { Text(stringResource(Res.string.overs_per_inning)) },
        modifier =
          Modifier.constrainAs(overRef) {
            top.linkTo(team2Ref.bottom, margin = 12.dp)
            start.linkTo(parent.start)
            end.linkTo(parent.end)
            width = Dimension.fillToConstraints
          },
        singleLine = true,
      )

      Text(
        text = stringResource(Res.string.toss_won_by),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        modifier =
          Modifier.constrainAs(tossLabelRef) {
            top.linkTo(overRef.bottom, margin = 20.dp)
            start.linkTo(parent.start)
            end.linkTo(parent.end)
          },
      )

      ToggleButtonGroup(
        options = options,
        isFirstOptionSelected = state.tossWonByTeam1,
        modifier =
          Modifier.constrainAs(tossToggleRef) {
            top.linkTo(tossLabelRef.bottom, margin = 8.dp)
            start.linkTo(parent.start)
            end.linkTo(parent.end)
            width = Dimension.fillToConstraints
          },
        onSelection = onTossWonByTeam1Change,
      )

      Text(
        text = stringResource(Res.string.which_team_bats_first),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        modifier =
          Modifier.constrainAs(batLabelRef) {
            top.linkTo(tossToggleRef.bottom, margin = 20.dp)
            start.linkTo(parent.start)
            end.linkTo(parent.end)
          },
      )

      ToggleButtonGroup(
        options = options,
        isFirstOptionSelected = state.batFirstByTeam1,
        modifier =
          Modifier.constrainAs(batToggleRef) {
            top.linkTo(batLabelRef.bottom, margin = 8.dp)
            start.linkTo(parent.start)
            end.linkTo(parent.end)
            width = Dimension.fillToConstraints
          },
        onSelection = onBatFirstByTeam1Change,
      )

      OutlinedTextField(
        value = state.matchLocation,
        onValueChange = onMatchLocationChange,
        label = { Text(stringResource(Res.string.match_location)) },
        modifier =
          Modifier.constrainAs(locationRef) {
            top.linkTo(batToggleRef.bottom, margin = 20.dp)
            start.linkTo(parent.start)
            end.linkTo(parent.end)
            width = Dimension.fillToConstraints
          },
      )

      val saveHeight = ButtonDefaults.MediumContainerHeight
      Button(
        shapes = ButtonDefaults.shapesFor(saveHeight),
        contentPadding = ButtonDefaults.contentPaddingFor(saveHeight),
        onClick = onSaveClick,
        modifier =
          Modifier.constrainAs(saveBtnRef) {
              top.linkTo(locationRef.bottom, margin = 24.dp)
              start.linkTo(parent.start)
              end.linkTo(parent.end)
              width = Dimension.fillToConstraints
            }
            .heightIn(min = saveHeight),
      ) {
        Text(stringResource(Res.string.save), style = ButtonDefaults.textStyleFor(saveHeight))
      }
    }
  }
}

@Composable
private fun ToggleButtonGroup(
  options: List<String>,
  isFirstOptionSelected: Boolean,
  modifier: Modifier,
  onSelection: (Boolean) -> Unit,
) {
  FlowRow(
    modifier = modifier,
    horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
    verticalArrangement = Arrangement.spacedBy(2.dp),
  ) {
    options.forEachIndexed { index, label ->
      val isSelected = if (index == 0) isFirstOptionSelected else !isFirstOptionSelected
      ToggleButton(
        checked = isSelected,
        onCheckedChange = { if (index == 0) onSelection(true) else onSelection(false) },
        modifier = Modifier.weight(1f),
        shapes =
          when (index) {
            0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
            options.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
            else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
          },
      ) {
        // Selection reads by the check as well as the fill.
        if (isSelected) {
          Icon(
            painter = painterResource(Res.drawable.ic_check),
            contentDescription = null,
            modifier = Modifier.size(ToggleButtonDefaults.IconSize),
          )
          Spacer(Modifier.size(ToggleButtonDefaults.IconSpacing))
        }
        Text(label)
      }
    }
  }
}
