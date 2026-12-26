package io.github.raghavsatyadev.library.support.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize

/** Non-snapshot coordinates for celebration overlays, with top-center fallback if outside. */
internal class CelebrationAnchorHolder {
  var scoreCenter: Offset = Offset.Unspecified
  var overlayOrigin: Offset = Offset.Zero
  var overlaySize: IntSize = IntSize.Zero

  fun resolveOrigin(): Offset {
    val fallback = Offset(overlaySize.width / 2f, overlaySize.height * 0.25f)
    if (scoreCenter == Offset.Unspecified || overlaySize == IntSize.Zero) return fallback
    val relative = scoreCenter - overlayOrigin
    val inside =
      relative.x in 0f..overlaySize.width.toFloat() &&
        relative.y in 0f..overlaySize.height.toFloat()
    return if (inside) relative else fallback
  }
}
