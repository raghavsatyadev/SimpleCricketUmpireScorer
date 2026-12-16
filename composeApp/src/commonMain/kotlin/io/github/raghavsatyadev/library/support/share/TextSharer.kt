package io.github.raghavsatyadev.library.support.share

import androidx.compose.runtime.Composable

/** Opens the platform share sheet for a piece of plain text; `title` heads the Android chooser. */
@Composable internal expect fun rememberTextSharer(): (text: String, title: String) -> Unit
