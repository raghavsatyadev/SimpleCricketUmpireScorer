package io.github.raghavsatyadev.library.support.share

import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

@Composable
internal actual fun rememberTextSharer(): (text: String, title: String) -> Unit {
  val context = LocalContext.current
  return remember(context) {
    { text, title ->
      val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
      context.startActivity(Intent.createChooser(send, title))
    }
  }
}
