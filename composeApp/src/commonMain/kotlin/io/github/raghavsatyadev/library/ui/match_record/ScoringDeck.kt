@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.library.ui.match_record

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import io.github.raghavsatyadev.appkit.components.IconTooltip
import io.github.raghavsatyadev.appkit.motion.flySource
import io.github.raghavsatyadev.library.support.components.DarkPreview
import io.github.raghavsatyadev.library.support.components.LightPreview
import io.github.raghavsatyadev.library.support.theme.AppTheme
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import scus.composeapp.generated.resources.Res
import scus.composeapp.generated.resources.add_ball
import scus.composeapp.generated.resources.add_run
import scus.composeapp.generated.resources.add_wicket
import scus.composeapp.generated.resources.ic_add
import scus.composeapp.generated.resources.ic_minus
import scus.composeapp.generated.resources.minus_ball
import scus.composeapp.generated.resources.minus_run
import scus.composeapp.generated.resources.minus_wicket
import scus.composeapp.generated.resources.overs
import scus.composeapp.generated.resources.runs
import scus.composeapp.generated.resources.wickets

/**
 * Pinned umpire tally deck: crisp zero-shadow tonal fills (`primaryContainer` for dominant `+`
 * runs/overs, `tertiaryContainer` for `+` wicket, `surfaceContainerHigh` for `-` undo) with M3E
 * press shape morph, free of muddy drop shadows and wireframe dividers.
 */
@Composable
internal fun ScoringButtons(
  add: (() -> Unit) -> Unit,
  undo: (() -> Unit) -> Unit,
  setWicket: (shouldAdd: Boolean) -> Unit,
  setBall: (balls: Int, shouldAdd: Boolean) -> Unit,
  setRun: (runs: Int, shouldAdd: Boolean) -> Unit,
  modifier: Modifier = Modifier,
  canAddWicket: Boolean = true,
  canAddBall: Boolean = true,
) {
  val scheme = MaterialTheme.colorScheme
  ConstraintLayout(modifier = modifier) {
    val (labelOvers, labelRuns, labelWickets) = createRefs()
    val (btnMinusBall, btnAddBall, btnMinusRun, btnAddRun, btnMinusWicket, btnAddWicket) =
      createRefs()

    createHorizontalChain(btnAddBall, btnAddRun)

    TallyIconButton(
      onClick = { add { setWicket(true) } },
      icon = Res.drawable.ic_add,
      contentDescription = stringResource(Res.string.add_wicket),
      containerColor = scheme.tertiaryContainer,
      contentColor = scheme.onTertiaryContainer,
      buttonSize = 56.dp,
      iconSize = 24.dp,
      restingCorner = 20.dp,
      pressedCorner = 12.dp,
      enabled = canAddWicket,
      modifier =
        Modifier.constrainAs(btnAddWicket) {
          centerHorizontallyTo(btnAddRun)
          top.linkTo(parent.top)
        },
    )
    Text(
      modifier =
        Modifier.constrainAs(labelWickets) {
          // Kept between the two buttons: large text shrinks instead of sliding under them.
          start.linkTo(btnMinusWicket.end, 8.dp)
          end.linkTo(btnAddWicket.start, 8.dp)
          width = Dimension.fillToConstraints
          centerVerticallyTo(btnAddWicket)
        },
      textAlign = TextAlign.Center,
      text = stringResource(Res.string.wickets),
      style = MaterialTheme.typography.titleLarge,
      maxLines = 1,
      autoSize =
        TextAutoSize.StepBased(
          minFontSize = 8.sp,
          maxFontSize = MaterialTheme.typography.titleLarge.fontSize,
        ),
    )
    TallyIconButton(
      onClick = { undo { setWicket(false) } },
      icon = Res.drawable.ic_minus,
      contentDescription = stringResource(Res.string.minus_wicket),
      containerColor = scheme.surfaceContainerHigh,
      contentColor = scheme.onSurfaceVariant,
      buttonSize = 56.dp,
      iconSize = 24.dp,
      restingCorner = 20.dp,
      pressedCorner = 12.dp,
      modifier =
        Modifier.constrainAs(btnMinusWicket) {
          centerHorizontallyTo(btnAddBall)
          top.linkTo(parent.top)
        },
    )

    TallyIconButton(
      onClick = { undo { setRun(1, false) } },
      icon = Res.drawable.ic_minus,
      contentDescription = stringResource(Res.string.minus_run),
      containerColor = scheme.surfaceContainerHigh,
      contentColor = scheme.onSurfaceVariant,
      buttonSize = 54.dp,
      iconSize = 22.dp,
      restingCorner = 18.dp,
      pressedCorner = 10.dp,
      modifier =
        Modifier.constrainAs(btnMinusRun) {
          centerHorizontallyTo(btnAddRun)
          top.linkTo(btnAddWicket.bottom, 16.dp)
          bottom.linkTo(labelRuns.top, 10.dp)
        },
    )
    TallyIconButton(
      onClick = { undo { setBall(1, false) } },
      icon = Res.drawable.ic_minus,
      contentDescription = stringResource(Res.string.minus_ball),
      containerColor = scheme.surfaceContainerHigh,
      contentColor = scheme.onSurfaceVariant,
      buttonSize = 54.dp,
      iconSize = 22.dp,
      restingCorner = 18.dp,
      pressedCorner = 10.dp,
      modifier =
        Modifier.constrainAs(btnMinusBall) {
          centerHorizontallyTo(btnAddBall)
          top.linkTo(btnMinusWicket.bottom, 16.dp)
          bottom.linkTo(labelOvers.top, 10.dp)
        },
    )
    Text(
      modifier =
        Modifier.constrainAs(labelRuns) {
          centerHorizontallyTo(btnAddRun)
          bottom.linkTo(btnAddRun.top, 6.dp)
        },
      textAlign = TextAlign.Center,
      text = stringResource(Res.string.runs),
      style = MaterialTheme.typography.titleLarge,
    )
    Text(
      modifier =
        Modifier.constrainAs(labelOvers) {
          centerHorizontallyTo(btnAddBall)
          bottom.linkTo(btnAddBall.top, 6.dp)
        },
      textAlign = TextAlign.Center,
      text = stringResource(Res.string.overs),
      style = MaterialTheme.typography.titleLarge,
    )

    TallyIconButton(
      onClick = { add { setRun(1, true) } },
      icon = Res.drawable.ic_add,
      contentDescription = stringResource(Res.string.add_run),
      containerColor = scheme.primaryContainer,
      contentColor = scheme.onPrimaryContainer,
      buttonSize = 92.dp,
      iconSize = 36.dp,
      restingCorner = 28.dp,
      pressedCorner = 16.dp,
      modifier =
        Modifier.constrainAs(btnAddRun) { bottom.linkTo(parent.bottom) }
          .flySource(ScoreFlyKey.RunButton),
    )
    TallyIconButton(
      onClick = { add { setBall(1, true) } },
      icon = Res.drawable.ic_add,
      contentDescription = stringResource(Res.string.add_ball),
      containerColor = scheme.primaryContainer,
      contentColor = scheme.onPrimaryContainer,
      buttonSize = 92.dp,
      iconSize = 36.dp,
      restingCorner = 28.dp,
      pressedCorner = 16.dp,
      enabled = canAddBall,
      modifier =
        Modifier.constrainAs(btnAddBall) { bottom.linkTo(parent.bottom) }
          .flySource(ScoreFlyKey.BallButton),
    )
  }
}

@Composable
private fun ScoringButtonsPreviewContent() {
  Surface {
    ScoringButtons(
      add = { it() },
      undo = { it() },
      setWicket = {},
      setBall = { _, _ -> },
      setRun = { _, _ -> },
      modifier = Modifier.fillMaxWidth().padding(16.dp),
    )
  }
}

@LightPreview
@Composable
private fun ScoringButtonsLightPreview() {
  AppTheme(darkTheme = false) { ScoringButtonsPreviewContent() }
}

@DarkPreview
@Composable
private fun ScoringButtonsDarkPreview() {
  AppTheme(darkTheme = true) { ScoringButtonsPreviewContent() }
}

@Composable
private fun TallyIconButton(
  onClick: () -> Unit,
  icon: DrawableResource,
  contentDescription: String,
  containerColor: Color,
  contentColor: Color,
  buttonSize: Dp,
  iconSize: Dp,
  restingCorner: Dp,
  pressedCorner: Dp,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
) {
  Box(modifier = modifier) {
    IconTooltip(text = contentDescription) {
      FilledTonalIconButton(
        onClick = onClick,
        enabled = enabled,
        shapes =
          IconButtonDefaults.shapes(
            shape = RoundedCornerShape(restingCorner),
            pressedShape = RoundedCornerShape(pressedCorner),
          ),
        colors =
          IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = containerColor,
            contentColor = contentColor,
          ),
        modifier = Modifier.size(buttonSize),
      ) {
        Icon(
          modifier = Modifier.size(iconSize),
          painter = painterResource(icon),
          contentDescription = contentDescription,
        )
      }
    }
  }
}
