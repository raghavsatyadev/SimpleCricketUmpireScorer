package io.github.raghavsatyadev.library.support.components

import androidx.activity.compose.ReportDrawnWhen
import androidx.compose.runtime.Composable

@Composable
internal actual fun ReportDrawn(ready: Boolean) {
  ReportDrawnWhen { ready }
}
