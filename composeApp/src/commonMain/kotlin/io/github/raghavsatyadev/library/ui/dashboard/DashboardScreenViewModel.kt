package io.github.raghavsatyadev.library.ui.dashboard

import io.github.raghavsatyadev.library.support.components.UiStateManager
import io.github.raghavsatyadev.library.support.core.CoreScreenViewModel
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecord
import io.github.raghavsatyadev.library.support.models.db.match_record.TeamDetail
import io.github.raghavsatyadev.library.support.preferences.UmpirePreset
import io.github.raghavsatyadev.library.support.repository.MatchRecordRepository as MatchRecordDataUtil
import kotlin.time.Clock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.withContext

class DashboardScreenViewModel(
  private val matchRecordDataUtil: MatchRecordDataUtil,
  uiStateManager: UiStateManager,
) : CoreScreenViewModel(uiStateManager) {

  val matchRecordsFlow = matchRecordDataUtil.getAllLive().catch { showDataError(it) }

  private val _isQuickStarting = MutableStateFlow(false)
  val isQuickStarting = _isQuickStarting.asStateFlow()

  fun deleteMatchRecord(matchRecord: MatchRecord) {
    executeWithLoader { matchRecordDataUtil.delete(matchRecord.matchRecordId) }
  }

  /**
   * Creates and opens a fast gully/box match immediately using the user's saved [preset] and
   * default team names (`Team A` vs `Team B`).
   */
  fun quickStartMatch(preset: UmpirePreset, onMatchCreated: (MatchRecord) -> Unit) {
    if (_isQuickStarting.value) return
    _isQuickStarting.value = true
    executeWithLoader(onFinally = { _isQuickStarting.value = false }) {
      val now = Clock.System.now().toEpochMilliseconds()
      val overs = preset.defaultOvers.coerceIn(1, MAX_QUICK_OVERS)
      val record =
        matchRecordDataUtil.insert(
          MatchRecord(
            location = preset.defaultLocation.ifBlank { DEFAULT_QUICK_LOCATION },
            startDateTime = now,
            ballsPerInning = overs * BALLS_PER_OVER,
            team1Detail = TeamDetail(teamName = DEFAULT_TEAM_A),
            team2Detail = TeamDetail(teamName = DEFAULT_TEAM_B),
            didTeam1WonToss = true,
            isTeam1BattingFirst = true,
            localUpdateDateTime = now,
            matchAdminID = "",
          )
        )
      withContext(mainDispatcher) { onMatchCreated(record) }
    }
  }

  private companion object {
    const val BALLS_PER_OVER = 6
    const val MAX_QUICK_OVERS = 100
    const val DEFAULT_TEAM_A = "Team A"
    const val DEFAULT_TEAM_B = "Team B"
    const val DEFAULT_QUICK_LOCATION = "Local Ground"
  }
}
