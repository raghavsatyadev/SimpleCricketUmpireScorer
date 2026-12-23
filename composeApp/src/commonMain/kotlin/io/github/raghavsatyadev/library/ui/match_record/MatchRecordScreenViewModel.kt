package io.github.raghavsatyadev.library.ui.match_record

import androidx.lifecycle.viewModelScope
import io.github.raghavsatyadev.library.support.components.UiStateManager
import io.github.raghavsatyadev.library.support.core.CoreScreenViewModel
import io.github.raghavsatyadev.library.support.models.BasicMatchUIDetails
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecord
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecordExtensions.getRRR
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecordExtensions.isMatchCompleted
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecordExtensions.isTeam1CurrentlyBatting
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecordExtensions.toBasicMatchUIDetails
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchStatus
import io.github.raghavsatyadev.library.support.preferences.ExtrasRule
import io.github.raghavsatyadev.library.support.repository.MatchRecordRepository as MatchRecordDataUtil
import kotlin.time.Clock.System
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** A side is all out after ten wickets (eleven players). Team sizes are not configurable. */
internal const val MAX_WICKETS = 10

class MatchRecordScreenViewModel(
  private val matchRecordDataUtil: MatchRecordDataUtil,
  uiStateManager: UiStateManager,
) : CoreScreenViewModel(uiStateManager) {
  private val _matchRecordEvent = MutableStateFlow<BasicMatchUIDetails?>(null)
  val matchRecordEvent = _matchRecordEvent.asStateFlow()

  private val _hasLoadedFromDb = MutableStateFlow(false)
  val hasLoadedFromDb = _hasLoadedFromDb.asStateFlow()

  private val _matchNotFound = MutableStateFlow(false)
  val matchNotFound = _matchNotFound.asStateFlow()

  private val _completedRecord = MutableStateFlow<MatchRecord?>(null)
  val completedRecord = _completedRecord.asStateFlow()

  private var loadingJob: Job? = null

  /**
   * Serializes every read-modify-write of a match record. Each tap runs in its own coroutine, so
   * without this two fast taps read the same score and one update is lost.
   */
  private val recordMutex = Mutex()

  /** Shows [record] at once, until the database copy arrives. Does nothing once one is shown. */
  fun showPreview(record: MatchRecord?) {
    if (record != null && _matchRecordEvent.value == null && !_matchNotFound.value) {
      _matchRecordEvent.value = record.toBasicMatchUIDetails()
    }
  }

  private var currentLoadingMatchId: String? = null

  fun loadMatchRecord(matchRecordId: String) {
    if (currentLoadingMatchId == matchRecordId && loadingJob?.isActive == true) return
    loadingJob?.cancel()
    currentLoadingMatchId = matchRecordId

    loadingJob = viewModelScope.launch {
      try {
        matchRecordDataUtil.getItemLive(matchRecordId).distinctUntilChanged().collectLatest { value
          ->
          if (currentLoadingMatchId != matchRecordId) return@collectLatest
          if (value == null) {
            _matchNotFound.value = true
            _matchRecordEvent.value = null
            _completedRecord.value = null
          } else {
            _matchNotFound.value = false
            _hasLoadedFromDb.value = true
            _matchRecordEvent.emit(value.toBasicMatchUIDetails())
            if (value.isMatchCompleted()) {
              _completedRecord.value = value
            }
          }
        }
      } catch (e: CancellationException) {
        throw e
      } catch (e: Throwable) {
        if (currentLoadingMatchId == matchRecordId) {
          showDataError(e)
        }
      }
    }
  }

  private suspend fun withMatchRecord(
    matchRecordID: String,
    mutate: (MatchRecord) -> Boolean,
  ) {
    recordMutex.withLock {
      val matchRecord = matchRecordDataUtil.getItem(matchRecordID)
      if (matchRecord == null) {
        _matchNotFound.value = true
        return
      }
      if (mutate(matchRecord)) {
        matchRecordDataUtil.update(matchRecord)
      }
    }
  }

  fun reset(matchRecordID: String, resetFull: Boolean = false) {
    launchSafe {
      withMatchRecord(matchRecordID) { matchRecord ->
        if (resetFull) {
          matchRecord.team1Detail.runs = 0
          matchRecord.team1Detail.wickets = 0
          matchRecord.team1Detail.balls = 0
          matchRecord.team2Detail.runs = 0
          matchRecord.team2Detail.wickets = 0
          matchRecord.team2Detail.balls = 0
          matchRecord.isFirstInningComplete = false
          matchRecord.status = MatchStatus.NOT_STARTED
          matchRecord.rrrAtSecondInningStart = ""
          matchRecord.endDateTime = 0L
        } else {
          if (matchRecord.isTeam1CurrentlyBatting()) {
            matchRecord.team1Detail.runs = 0
            matchRecord.team1Detail.wickets = 0
            matchRecord.team1Detail.balls = 0
          } else {
            matchRecord.team2Detail.runs = 0
            matchRecord.team2Detail.wickets = 0
            matchRecord.team2Detail.balls = 0
          }
        }
        true
      }
    }
  }

  fun setRun(matchRecordID: String, runCount: Int, increase: Boolean = true) {
    launchSafe {
      withMatchRecord(matchRecordID) { matchRecord ->
        val team1CurrentlyBatting = matchRecord.isTeam1CurrentlyBatting()
        val batting =
          if (team1CurrentlyBatting) matchRecord.team1Detail else matchRecord.team2Detail
        if (increase) {
          batting.runs += runCount
        } else {
          if (batting.runs - runCount < 0) return@withMatchRecord false
          batting.runs -= runCount
        }
        matchRecord.markStarted()
        true
      }
    }
  }

  /** Scores a wide or no-ball as the saved [rule] says. */
  fun addExtra(matchRecordID: String, rule: ExtrasRule) {
    if (rule == ExtrasRule.REBALL_ONLY) return
    launchSafe {
      withMatchRecord(matchRecordID) { matchRecord ->
        val batting =
          if (matchRecord.isTeam1CurrentlyBatting()) matchRecord.team1Detail
          else matchRecord.team2Detail
        val countsAsBall = rule == ExtrasRule.RUN_ONLY_NO_REBALL
        if (countsAsBall && batting.balls >= matchRecord.ballsPerInning) {
          return@withMatchRecord false
        }
        batting.runs++
        if (countsAsBall) batting.balls++
        matchRecord.markStarted()
        true
      }
    }
  }

  fun setWicket(matchRecordID: String, increase: Boolean = true) {
    launchSafe {
      withMatchRecord(matchRecordID) { matchRecord ->
        val batting =
          if (matchRecord.isTeam1CurrentlyBatting()) matchRecord.team1Detail
          else matchRecord.team2Detail
        if (increase) {
          if (batting.wickets >= MAX_WICKETS) return@withMatchRecord false
          batting.wickets++
        } else {
          if (batting.wickets - 1 < 0) return@withMatchRecord false
          batting.wickets--
        }
        matchRecord.markStarted()
        true
      }
    }
  }

  fun setBall(matchRecordID: String, ballCount: Int, increase: Boolean = true) {
    launchSafe {
      withMatchRecord(matchRecordID) { matchRecord ->
        val batting =
          if (matchRecord.isTeam1CurrentlyBatting()) matchRecord.team1Detail
          else matchRecord.team2Detail
        if (increase) {
          if (batting.balls + ballCount > matchRecord.ballsPerInning) {
            return@withMatchRecord false
          }
          batting.balls += ballCount
        } else {
          if (batting.balls - ballCount < 0) return@withMatchRecord false
          batting.balls -= ballCount
        }
        matchRecord.markStarted()
        true
      }
    }
  }

  fun endInning(matchRecordID: String) {
    launchSafe {
      withMatchRecord(matchRecordID) { matchRecord ->
        matchRecord.isFirstInningComplete = true
        matchRecord.markStarted()
        matchRecord.rrrAtSecondInningStart = matchRecord.getRRR()
        true
      }
    }
  }

  fun endMatch(matchRecordID: String) {
    launchSafe {
      withMatchRecord(matchRecordID) { matchRecord ->
        matchRecord.finish()
        true
      }
    }
  }

  fun editTotalOvers(matchRecordID: String, editedOversInBalls: Int) {
    launchSafe {
      withMatchRecord(matchRecordID) { matchRecord ->
        val minBalls = maxOf(matchRecord.team1Detail.balls, matchRecord.team2Detail.balls, 1)
        if (editedOversInBalls < minBalls) return@withMatchRecord false
        matchRecord.ballsPerInning = editedOversInBalls
        true
      }
    }
  }

  /** The first scoring action moves a match from not started to in progress. */
  private fun MatchRecord.markStarted() {
    if (status == MatchStatus.NOT_STARTED) status = MatchStatus.IN_PROGRESS
  }

  /** Sets the result from the scores and the end time. */
  private fun MatchRecord.finish() {
    status =
      when {
        team1Detail.runs == team2Detail.runs -> MatchStatus.DRAW
        team1Detail.runs > team2Detail.runs -> MatchStatus.TEAM_1_WON
        else -> MatchStatus.TEAM_2_WON
      }
    endDateTime = System.now().toEpochMilliseconds()
  }
}
