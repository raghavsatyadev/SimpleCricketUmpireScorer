@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.library.ui.match_record

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import io.github.raghavsatyadev.appkit.components.IconTooltip
import io.github.raghavsatyadev.appkit.energy.EnergyHue
import io.github.raghavsatyadev.appkit.energy.EnergyMotionSpecs
import io.github.raghavsatyadev.appkit.energy.GlassPanel
import io.github.raghavsatyadev.appkit.energy.LocalAppEnergyHue
import io.github.raghavsatyadev.appkit.energy.OnEnergy
import io.github.raghavsatyadev.appkit.energy.fill
import io.github.raghavsatyadev.appkit.energy.isDarkEnergy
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
 * Pinned Borealis umpire tally deck: volumetric hue-shifting `+` keys (Emerald for runs/overs,
 * Coral for wickets) paired with quiet smoked/frost glass `-` undo keys and tactile corner/scale
 * morph on press.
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
  val appHue = LocalAppEnergyHue.current
  ConstraintLayout(modifier = modifier) {
    val (labelOvers, labelRuns, labelWickets) = createRefs()
    val (btnMinusBall, btnAddBall, btnMinusRun, btnAddRun, btnMinusWicket, btnAddWicket) =
      createRefs()

    createHorizontalChain(btnAddBall, btnAddRun)

    TallyIconButton(
      onClick = { add { setWicket(true) } },
      icon = Res.drawable.ic_add,
      contentDescription = stringResource(Res.string.add_wicket),
      volumetricHue = EnergyHue.Coral,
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
      volumetricHue = null,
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
      volumetricHue = null,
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
      volumetricHue = null,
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
      volumetricHue = appHue,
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
      volumetricHue = appHue,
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
  volumetricHue: EnergyHue?,
  buttonSize: Dp,
  iconSize: Dp,
  restingCorner: Dp,
  pressedCorner: Dp,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
) {
  val interaction = remember { MutableInteractionSource() }
  val pressed by interaction.collectIsPressedAsState()
  val corner by
    animateDpAsState(
      targetValue = if (pressed) pressedCorner else restingCorner,
      animationSpec = EnergyMotionSpecs.spatial(fast = true),
      label = "tallyCorner",
    )
  val scale by
    animateFloatAsState(
      targetValue = if (pressed && enabled) 0.94f else 1f,
      animationSpec = EnergyMotionSpecs.spatial(fast = true),
      label = "tallyScale",
    )
  val shape = RoundedCornerShape(corner)
  val dark = isDarkEnergy
  val scheme = MaterialTheme.colorScheme

  Box(modifier = modifier) {
    IconTooltip(text = contentDescription) {
      if (volumetricHue != null) {
        val fill = remember(volumetricHue) { volumetricHue.fill() }
        val specular =
          Brush.verticalGradient(
            listOf(Color.White.copy(alpha = if (dark) 0.24f else 0.36f), Color.Transparent)
          )
        Box(
          modifier =
            Modifier.size(buttonSize)
              .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.38f
              }
              .clip(shape)
              .background(Brush.linearGradient(fill))
              .background(specular)
              .border(
                width = 1.dp,
                color = Color.White.copy(alpha = if (dark) 0.28f else 0.45f),
                shape = shape,
              )
              .clickable(
                enabled = enabled,
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = onClick,
              ),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            modifier = Modifier.size(iconSize),
            painter = painterResource(icon),
            contentDescription = contentDescription,
            tint = OnEnergy,
          )
        }
      } else {
        GlassPanel(
          shape = shape,
          modifier =
            Modifier.size(buttonSize).graphicsLayer {
              scaleX = scale
              scaleY = scale
              alpha = if (enabled) 1f else 0.42f
            },
          onClick = if (enabled) onClick else null,
        ) {
          Box(modifier = Modifier.size(buttonSize), contentAlignment = Alignment.Center) {
            Icon(
              modifier = Modifier.size(iconSize),
              painter = painterResource(icon),
              contentDescription = contentDescription,
              tint = scheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}
