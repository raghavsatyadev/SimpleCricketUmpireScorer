@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.library.support.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import io.github.raghavsatyadev.appkit.components.IconTooltip
import io.github.raghavsatyadev.appkit.energy.EnergyIconButton
import io.github.raghavsatyadev.appkit.energy.energyTopBarColors
import io.github.raghavsatyadev.library.support.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import scus.composeapp.generated.resources.Res
import scus.composeapp.generated.resources.back
import scus.composeapp.generated.resources.ic_arrow_back

@Composable
fun AppToolBar(
  modifier: Modifier = Modifier,
  title: String,
  actions: @Composable RowScope.() -> Unit = {},
  onNavigateBack: (() -> Unit)? = null,
  scrollBehavior: TopAppBarScrollBehavior? = null,
  centerTitle: Boolean = true,
) {
  val colors = energyTopBarColors()
  val navigationIcon: @Composable () -> Unit = {
    if (onNavigateBack != null) {
      val backLabel = stringResource(Res.string.back)
      IconTooltip(backLabel) {
        EnergyIconButton(onClick = onNavigateBack) {
          Icon(
            painter = painterResource(Res.drawable.ic_arrow_back),
            contentDescription = backLabel,
          )
        }
      }
    }
  }
  if (scrollBehavior != null) {
    MediumFlexibleTopAppBar(
      modifier = modifier.fillMaxWidth(),
      title = {
        Text(
          text = title,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      },
      titleHorizontalAlignment = Alignment.CenterHorizontally,
      navigationIcon = navigationIcon,
      actions = actions,
      colors = colors,
      scrollBehavior = scrollBehavior,
    )
  } else if (centerTitle) {
    CenterAlignedTopAppBar(
      modifier = modifier.fillMaxWidth(),
      title = {
        Text(
          text = title,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      },
      navigationIcon = navigationIcon,
      actions = actions,
      colors = colors,
    )
  } else {
    TopAppBar(
      modifier = modifier.fillMaxWidth(),
      title = {
        Text(
          text = title,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      },
      navigationIcon = navigationIcon,
      actions = actions,
      colors = colors,
    )
  }
}

@LightPreview
@Composable
fun AppToolBarPreview() {
  AppTheme(darkTheme = false) { AppToolBar(title = "SCUS", onNavigateBack = {}) }
}

@DarkPreview
@Composable
fun AppToolBarDarkPreview() {
  AppTheme(darkTheme = true) { AppToolBar(title = "SCUS", onNavigateBack = {}) }
}

@LightPreview
@Composable
fun AppToolBarWithoutBackButtonPreview() {
  AppTheme(darkTheme = false) { AppToolBar(title = "SCUS", onNavigateBack = null) }
}

@DarkPreview
@Composable
fun AppToolBarWithoutBackButtonDarkPreview() {
  AppTheme(darkTheme = true) { AppToolBar(title = "SCUS", onNavigateBack = null) }
}

@LightPreview
@Composable
fun AppToolBarCollapsingPreview() {
  AppTheme(darkTheme = false) {
    AppToolBar(
      title = "SCUS",
      onNavigateBack = {},
      scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(),
    )
  }
}

@DarkPreview
@Composable
fun AppToolBarCollapsingDarkPreview() {
  AppTheme(darkTheme = true) {
    AppToolBar(
      title = "SCUS",
      onNavigateBack = {},
      scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(),
    )
  }
}
