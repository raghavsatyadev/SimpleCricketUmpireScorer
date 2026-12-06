package io.github.raghavsatyadev.library.support.components

import androidx.compose.runtime.Composable

/**
 * Tells the platform the first screen is ready, so startup is measured until real content is on
 * screen. Android reports it to `reportFullyDrawn()` (time to full display); other platforms ignore
 * it.
 */
@Composable internal expect fun ReportDrawn(ready: Boolean)
