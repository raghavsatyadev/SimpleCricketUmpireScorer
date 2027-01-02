package io.github.raghavsatyadev.library.ui.create_match

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import io.github.raghavsatyadev.appkit.energy.EnergyButton
import io.github.raghavsatyadev.appkit.energy.EnergyHue
import io.github.raghavsatyadev.appkit.energy.EnergyMotionSpecs
import io.github.raghavsatyadev.appkit.energy.EnergyTextField
import io.github.raghavsatyadev.appkit.energy.GlassPanel
import io.github.raghavsatyadev.appkit.energy.LocalAppEnergyHue
import io.github.raghavsatyadev.appkit.energy.OnEnergy
import io.github.raghavsatyadev.appkit.energy.fill
import org.jetbrains.compose.resources.stringResource
import scus.composeapp.generated.resources.Res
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
  Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(5.dp)) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      fontWeight = FontWeight.Medium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    GlassPanel(
      shape = RoundedCornerShape(16.dp),
      onClick = onClick,
      modifier =
        Modifier.fillMaxWidth().semantics(mergeDescendants = true) {
          contentDescription = "$label, $value"
          role = Role.Button
        },
    ) {
      Text(
        text = value,
        style = MaterialTheme.typography.bodyLarge,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
      )
    }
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

    EnergyTextField(
      value = state.team1Name,
      onValueChange = onTeam1NameChange,
      singleLine = true,
      keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
      keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
      isError = state.fieldError == MatchField.TEAM_1,
      supportingText = state.fieldMessageText(MatchField.TEAM_1),
      label = stringResource(Res.string.team_1_name),
      modifier =
        Modifier.constrainAs(team1Ref) {
            top.linkTo(dateTimeRef.bottom, margin = 14.dp)
            start.linkTo(parent.start)
            end.linkTo(parent.end)
            width = Dimension.fillToConstraints
          }
          .bringIntoViewRequester(fieldRequesters.getValue(MatchField.TEAM_1)),
    )

    EnergyTextField(
      value = state.team2Name,
      onValueChange = onTeam2NameChange,
      singleLine = true,
      keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
      keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
      isError = state.fieldError == MatchField.TEAM_2,
      supportingText = state.fieldMessageText(MatchField.TEAM_2),
      label = stringResource(Res.string.team_2_name),
      modifier =
        Modifier.constrainAs(team2Ref) {
            top.linkTo(team1Ref.bottom, margin = 14.dp)
            start.linkTo(parent.start)
            end.linkTo(parent.end)
            width = Dimension.fillToConstraints
          }
          .bringIntoViewRequester(fieldRequesters.getValue(MatchField.TEAM_2)),
    )

    EnergyTextField(
      keyboardOptions =
        KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
      keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
      value = state.inningOver,
      onValueChange = onInningOverChange,
      isError = state.fieldError == MatchField.OVERS,
      supportingText = state.fieldMessageText(MatchField.OVERS),
      label = stringResource(Res.string.overs_per_inning),
      modifier =
        Modifier.constrainAs(overRef) {
            top.linkTo(team2Ref.bottom, margin = 14.dp)
            start.linkTo(parent.start)
            end.linkTo(parent.end)
            width = Dimension.fillToConstraints
          }
          .bringIntoViewRequester(fieldRequesters.getValue(MatchField.OVERS)),
      singleLine = true,
    )

    val tossLabel = stringResource(Res.string.toss_won_by)
    Text(
      text = tossLabel,
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.SemiBold,
      modifier =
        Modifier.constrainAs(tossLabelRef) {
          top.linkTo(overRef.bottom, margin = 20.dp)
          start.linkTo(parent.start)
          end.linkTo(parent.end)
        },
    )

    LabeledSegmentedRow(
      groupLabel = tossLabel,
      options = options,
      selectedIndex = if (state.tossWonByTeam1) 0 else 1,
      onSelect = { onTossWonByTeam1Change(it == 0) },
      modifier =
        Modifier.constrainAs(tossToggleRef) {
          top.linkTo(tossLabelRef.bottom, margin = 8.dp)
          start.linkTo(parent.start)
          end.linkTo(parent.end)
          width = Dimension.fillToConstraints
        },
    )

    val batLabel = stringResource(Res.string.which_team_bats_first)
    Text(
      text = batLabel,
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.SemiBold,
      modifier =
        Modifier.constrainAs(batLabelRef) {
          top.linkTo(tossToggleRef.bottom, margin = 20.dp)
          start.linkTo(parent.start)
          end.linkTo(parent.end)
        },
    )

    LabeledSegmentedRow(
      groupLabel = batLabel,
      options = options,
      selectedIndex = if (state.batFirstByTeam1) 0 else 1,
      onSelect = { onBatFirstByTeam1Change(it == 0) },
      modifier =
        Modifier.constrainAs(batToggleRef) {
          top.linkTo(batLabelRef.bottom, margin = 8.dp)
          start.linkTo(parent.start)
          end.linkTo(parent.end)
          width = Dimension.fillToConstraints
        },
    )

    EnergyTextField(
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
      supportingText = state.fieldMessageText(MatchField.LOCATION),
      label = stringResource(Res.string.match_location),
      modifier =
        Modifier.constrainAs(locationRef) {
            top.linkTo(batToggleRef.bottom, margin = 20.dp)
            start.linkTo(parent.start)
            end.linkTo(parent.end)
            width = Dimension.fillToConstraints
          }
          .bringIntoViewRequester(fieldRequesters.getValue(MatchField.LOCATION)),
    )

    EnergyButton(
      enabled = !state.isSaving,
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
          .heightIn(min = 54.dp),
    ) {
      Text(
        text = stringResource(Res.string.save),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
      )
    }
  }
}

/**
 * Borealis smoked-glass segmented pill matching `EnergySegmentedRow`, adding distinct group
 * [stateDescription] and per-option [contentDescription] so two team pickers on the same screen
 * never collide in TalkBack or duplicate-label accessibility audits.
 */
@Composable
private fun LabeledSegmentedRow(
  groupLabel: String,
  options: List<String>,
  selectedIndex: Int,
  onSelect: (Int) -> Unit,
  modifier: Modifier = Modifier,
  hue: EnergyHue = LocalAppEnergyHue.current,
) {
  if (options.isEmpty()) return
  val scheme = MaterialTheme.colorScheme
  val safeIndex = selectedIndex.coerceIn(0, options.lastIndex)
  val lead =
    animateFloatAsState(
      safeIndex.toFloat(),
      EnergyMotionSpecs.spatial(fast = true),
      label = "seg-lead",
    )
  val follow =
    animateFloatAsState(safeIndex.toFloat(), EnergyMotionSpecs.spatial(), label = "seg-follow")
  val fill = remember(hue) { hue.fill() }

  Row(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(CircleShape)
        .drawBehind { drawRect(scheme.surfaceContainerLow) }
        .border(1.dp, scheme.outline.copy(alpha = 0.80f), CircleShape)
        .padding(4.dp)
        .selectableGroup()
        .semantics { stateDescription = "$groupLabel ${options[safeIndex]}" }
        .drawBehind {
          val step = size.width / options.size.toFloat()
          val rtl = layoutDirection == LayoutDirection.Rtl
          fun x(i: Float) = (if (rtl) options.size - 1 - i else i) * step
          val left = minOf(x(lead.value), x(follow.value))
          val right = maxOf(x(lead.value), x(follow.value)) + step
          drawRoundRect(
            brush = Brush.linearGradient(fill, Offset(left, 0f), Offset(right, size.height)),
            topLeft = Offset(left, 0f),
            size = Size((right - left).coerceAtLeast(1f), size.height),
            cornerRadius = CornerRadius(size.height / 2f),
          )
        },
    verticalAlignment = Alignment.CenterVertically,
  ) {
    options.forEachIndexed { index, text ->
      val selected = index == safeIndex
      val fg by
        animateColorAsState(
          if (selected) OnEnergy else scheme.onSurfaceVariant,
          EnergyMotionSpecs.effects(fast = true),
          label = "seg-fg-$index",
        )
      Box(
        modifier =
          Modifier.weight(1f)
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = { onSelect(index) })
            .semantics(mergeDescendants = true) { contentDescription = "$groupLabel $text" }
            .defaultMinSize(minHeight = 48.dp)
            .padding(horizontal = 6.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = text,
          style =
            MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp, letterSpacing = (-0.1).sp),
          fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
          color = fg,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.clearAndSetSemantics {},
        )
      }
    }
  }
}

/** The validation message under [field], if the last save failed on it. */
private fun CreateMatchUiState.fieldMessageText(field: MatchField): String? =
  fieldErrorMessage?.takeIf {
    fieldError == field
  }
