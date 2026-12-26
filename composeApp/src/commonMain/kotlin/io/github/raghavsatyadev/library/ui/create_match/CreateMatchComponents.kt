@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.library.ui.create_match

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import scus.composeapp.generated.resources.Res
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

@Composable
fun ClickableReadOnlyOutlinedTextField(
  label: String,
  value: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .semantics(mergeDescendants = true) {
          contentDescription = "$label, $value"
          role = Role.Button
        }
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          role = Role.Button,
          onClick = onClick,
        )
  ) {
    OutlinedTextField(
      value = value,
      onValueChange = {},
      readOnly = true,
      enabled = true,
      label = { Text(text = label) },
      modifier = Modifier.fillMaxWidth().clearAndSetSemantics {},
    )
    Spacer(
      modifier =
        // Takes taps from the text field; the box above is the one button for TalkBack.
        Modifier.matchParentSize().pointerInput(onClick) { detectTapGestures { onClick() } }
    )
  }
}

@Composable
internal fun CreateMatchForm(
  state: CreateMatchUiState,
  matchDateTime: String,
  scaffoldPadding: PaddingValues,
  onMatchDateTimeClick: () -> Unit,
  onTeam1NameChange: (String) -> Unit,
  onTeam2NameChange: (String) -> Unit,
  onInningOverChange: (String) -> Unit,
  onMatchLocationChange: (String) -> Unit,
  onTossWonByTeam1Change: (Boolean) -> Unit,
  onBatFirstByTeam1Change: (Boolean) -> Unit,
  onSaveClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val scrollState = rememberScrollState()
  val focusManager = LocalFocusManager.current
  val keyboardController = LocalSoftwareKeyboardController.current
  // A failed save can land on a field scrolled off the top (Save sits at the bottom), so the
  // failing field is brought back into view. Every tap re-runs it, even with the same error.
  val fieldRequesters = remember { MatchField.entries.associateWith { BringIntoViewRequester() } }
  var saveTaps by remember { mutableIntStateOf(0) }
  LaunchedEffect(state.fieldError, saveTaps) {
    state.fieldError?.let { fieldRequesters.getValue(it).bringIntoView() }
  }
  // The choices read as the teams the user typed, falling back to "Team 1" / "Team 2".
  val team1Fallback = stringResource(Res.string.team_1)
  val team2Fallback = stringResource(Res.string.team_2)
  val options =
    listOf(
      state.team1Name.trim().ifEmpty { team1Fallback },
      state.team2Name.trim().ifEmpty { team2Fallback },
    )

  ConstraintLayout(
    modifier =
      modifier
        .fillMaxSize()
        .padding(scaffoldPadding)
        .consumeWindowInsets(scaffoldPadding)
        .imePadding()
        .verticalScroll(scrollState)
        .wrapContentWidth(Alignment.CenterHorizontally)
        .widthIn(max = 640.dp)
        .fillMaxWidth()
        .padding(16.dp)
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
      label = stringResource(Res.string.match_date_time),
      value = matchDateTime,
      onClick = {
        focusManager.clearFocus(force = true)
        keyboardController?.hide()
        onMatchDateTimeClick()
      },
      modifier =
        Modifier.constrainAs(dateTimeRef) {
          top.linkTo(parent.top)
          start.linkTo(parent.start)
          end.linkTo(parent.end)
          width = Dimension.fillToConstraints
        },
    )

    OutlinedTextField(
      value = state.team1Name,
      onValueChange = onTeam1NameChange,
      singleLine = true,
      keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
      keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
      isError = state.fieldError == MatchField.TEAM_1,
      supportingText = state.fieldMessage(MatchField.TEAM_1),
      label = { Text(stringResource(Res.string.team_1_name)) },
      modifier =
        Modifier.constrainAs(team1Ref) {
            top.linkTo(dateTimeRef.bottom, margin = 12.dp)
            start.linkTo(parent.start)
            end.linkTo(parent.end)
            width = Dimension.fillToConstraints
          }
          .bringIntoViewRequester(fieldRequesters.getValue(MatchField.TEAM_1)),
    )

    OutlinedTextField(
      value = state.team2Name,
      onValueChange = onTeam2NameChange,
      singleLine = true,
      keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
      keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
      isError = state.fieldError == MatchField.TEAM_2,
      supportingText = state.fieldMessage(MatchField.TEAM_2),
      label = { Text(stringResource(Res.string.team_2_name)) },
      modifier =
        Modifier.constrainAs(team2Ref) {
            top.linkTo(team1Ref.bottom, margin = 12.dp)
            start.linkTo(parent.start)
            end.linkTo(parent.end)
            width = Dimension.fillToConstraints
          }
          .bringIntoViewRequester(fieldRequesters.getValue(MatchField.TEAM_2)),
    )

    OutlinedTextField(
      keyboardOptions =
        KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
      keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
      value = state.inningOver,
      onValueChange = onInningOverChange,
      isError = state.fieldError == MatchField.OVERS,
      supportingText = state.fieldMessage(MatchField.OVERS),
      label = { Text(stringResource(Res.string.overs_per_inning)) },
      modifier =
        Modifier.constrainAs(overRef) {
            top.linkTo(team2Ref.bottom, margin = 12.dp)
            start.linkTo(parent.start)
            end.linkTo(parent.end)
            width = Dimension.fillToConstraints
          }
          .bringIntoViewRequester(fieldRequesters.getValue(MatchField.OVERS)),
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
      singleLine = true,
      keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
      keyboardActions =
        KeyboardActions(
          onDone = {
            focusManager.clearFocus(force = true)
            keyboardController?.hide()
            if (!state.isSaving) {
              saveTaps++
              onSaveClick()
            }
          }
        ),
      isError = state.fieldError == MatchField.LOCATION,
      supportingText = state.fieldMessage(MatchField.LOCATION),
      label = { Text(stringResource(Res.string.match_location)) },
      modifier =
        Modifier.constrainAs(locationRef) {
            top.linkTo(batToggleRef.bottom, margin = 20.dp)
            start.linkTo(parent.start)
            end.linkTo(parent.end)
            width = Dimension.fillToConstraints
          }
          .bringIntoViewRequester(fieldRequesters.getValue(MatchField.LOCATION)),
    )

    val saveHeight = ButtonDefaults.MediumContainerHeight
    Button(
      shapes = ButtonDefaults.shapesFor(saveHeight),
      contentPadding = ButtonDefaults.contentPaddingFor(saveHeight),
      onClick = {
        focusManager.clearFocus(force = true)
        keyboardController?.hide()
        if (!state.isSaving) {
          saveTaps++
          onSaveClick()
        }
      },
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

/** The validation message under [field], if the last save failed on it. */
private fun CreateMatchUiState.fieldMessage(field: MatchField): (@Composable () -> Unit)? =
  fieldErrorMessage?.takeIf { fieldError == field }?.let { message -> { Text(message) } }

@Composable
private fun ToggleButtonGroup(
  options: List<String>,
  isFirstOptionSelected: Boolean,
  modifier: Modifier,
  onSelection: (Boolean) -> Unit,
) {
  FlowRow(
    modifier = modifier.selectableGroup(),
    horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
    verticalArrangement = Arrangement.spacedBy(2.dp),
  ) {
    options.forEachIndexed { index, label ->
      val isSelected = if (index == 0) isFirstOptionSelected else !isFirstOptionSelected
      ToggleButton(
        checked = isSelected,
        onCheckedChange = { if (index == 0) onSelection(true) else onSelection(false) },
        modifier = Modifier.weight(1f).semantics { role = Role.RadioButton },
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
        Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
      }
    }
  }
}
