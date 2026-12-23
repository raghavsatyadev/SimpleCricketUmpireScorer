package io.github.raghavsatyadev.library.support.components

import androidx.compose.runtime.Composable
import io.github.raghavsatyadev.appkit.components.StatusTone
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchStatus
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import scus.composeapp.generated.resources.Res
import scus.composeapp.generated.resources.draw
import scus.composeapp.generated.resources.in_progress
import scus.composeapp.generated.resources.not_started
import scus.composeapp.generated.resources.won

/** Display label resource and tone for a match-level [MatchStatus] pill. */
data class MatchStatusBadge(val labelRes: StringResource, val tone: StatusTone)

/**
 * Shared status-to-label mapping used across the dashboard hero, match cards, and scoring header so
 * every screen agrees on "Not started", "In Progress", or the result.
 */
fun MatchStatus.toStatusBadge(): MatchStatusBadge =
  when (this) {
    MatchStatus.NOT_STARTED -> MatchStatusBadge(Res.string.not_started, StatusTone.Neutral)
    MatchStatus.IN_PROGRESS -> MatchStatusBadge(Res.string.in_progress, StatusTone.Active)
    MatchStatus.DRAW -> MatchStatusBadge(Res.string.draw, StatusTone.Neutral)
    MatchStatus.TEAM_1_WON,
    MatchStatus.TEAM_2_WON -> MatchStatusBadge(Res.string.won, StatusTone.Positive)
  }

@Composable fun MatchStatus.statusLabel(): String = stringResource(toStatusBadge().labelRes)
