package io.github.raghavsatyadev.library.support.share

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.UIKit.*

@Composable
internal actual fun rememberTextSharer(): (text: String, title: String) -> Unit = remember {
  { text, _ ->
    var presenter = UIApplication.sharedApplication.keyWindow?.rootViewController
    while (presenter?.presentedViewController != null) {
      presenter = presenter?.presentedViewController
    }
    presenter?.let { host ->
      val sheet =
        UIActivityViewController(activityItems = listOf(text), applicationActivities = null)
      // iPad shows the sheet as a popover, which needs a view to anchor to.
      sheet.popoverPresentationController?.sourceView = host.view
      host.presentViewController(sheet, animated = true, completion = null)
    }
  }
}
