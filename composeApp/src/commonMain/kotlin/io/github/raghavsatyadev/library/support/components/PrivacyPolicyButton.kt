@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package io.github.raghavsatyadev.library.support.components

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import io.github.raghavsatyadev.library.support.Constants
import io.github.raghavsatyadev.library.support.theme.AppTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import scus.composeapp.generated.resources.Res
import scus.composeapp.generated.resources.ic_privacy
import scus.composeapp.generated.resources.privacy_policy

/** Opens the hosted privacy policy in the browser. */
@Composable
fun PrivacyPolicyButton(modifier: Modifier = Modifier) {
  val uriHandler = LocalUriHandler.current
  val label = stringResource(Res.string.privacy_policy)
  IconTooltip(label, modifier = modifier) {
    IconButton(
      // openUri throws on a device with no browser.
      onClick = { runCatching { uriHandler.openUri(Constants.Links.PRIVACY_POLICY) } },
      shapes = IconButtonDefaults.shapes(),
    ) {
      Icon(painter = painterResource(Res.drawable.ic_privacy), contentDescription = label)
    }
  }
}

@LightPreview
@DarkPreview
@Composable
private fun PrivacyPolicyButtonPreview() {
  AppTheme { PrivacyPolicyButton() }
}
