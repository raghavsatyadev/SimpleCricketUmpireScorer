package io.github.raghavsatyadev.library.support.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import io.github.raghavsatyadev.appkit.energy.EnergyButton
import io.github.raghavsatyadev.appkit.energy.EnergyDialog
import io.github.raghavsatyadev.appkit.energy.EnergyHue
import io.github.raghavsatyadev.library.support.models.essential.ErrorCode
import org.jetbrains.compose.resources.stringResource
import scus.composeapp.generated.resources.Res
import scus.composeapp.generated.resources.okay

@Composable
fun ErrorDialog(errorCode: ErrorCode, errorMessage: String? = null, onDismiss: () -> Unit) {
  EnergyDialog(
    modifier = Modifier.padding(horizontal = 16.dp).widthIn(max = 520.dp).fillMaxWidth(),
    properties = DialogProperties(usePlatformDefaultWidth = false),
    onDismissRequest = onDismiss,
    hue = EnergyHue.Coral,
    text = { Text(text = errorMessage ?: errorCode.name) },
    confirmButton = {
      EnergyButton(onClick = onDismiss) {
        Text(text = stringResource(Res.string.okay))
      }
    },
  )
}
