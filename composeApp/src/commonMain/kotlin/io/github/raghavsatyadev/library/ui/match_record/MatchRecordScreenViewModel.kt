package io.github.raghavsatyadev.library.ui.match_record

import androidx.lifecycle.viewModelScope
import io.github.raghavsatyadev.library.support.components.UiStateManager
import io.github.raghavsatyadev.library.support.core.CoreScreenViewModel
import io.github.raghavsatyadev.library.support.models.BasicMatchUIDetails
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecord
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecordExtensions.getRRR
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecordExtensions.isTeam1CurrentlyBatting
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecordExtensions.toBasicMatchUIDetails
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchStatus
import io.github.raghavsatyadev.library.support.preferences.ExtrasRule
import io.github.raghavsatyadev.library.support.repository.MatchRecordRepository as MatchRecordDataUtil
import kotlin.time.Clock.System
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** A side is all out after ten wickets (eleven players). Team sizes are not configurable. */
private const val MAX_WICKETS = 10

class MatchRecordScreenViewModel(
  private val matchRecordDataUtil: MatchRecordDataUtil,
  uiStateManager: UiStateManager,
) : CoreScreenViewModel(uiStateManager) {
  private val _matchRecordEvent = MutableStateFlow<BasicMatchUIDetails?>(null)
  val matchRecordEvent = _matchRecordEvent.asStateFlow()

  private var loadingJob: Job? = null

  /**
   * Serializes every read-modify-write of a match record. Each tap runs in its own coroutine, so
   * without this two fast taps read the same score and one update is lost.
   */
  private val recordMutex = Mutex()

  /** Shows [record] at once, until the database copy arrives. Does nothing once one is shown. */
  fun showPreview(record: MatchRecord?) {
    if (record != null && _matchRecordEvent.value == null) {
      _matchRecordEvent.value = record.toBasicMatchUIDetails()
    }
  }

  private var currentLoadingMatchId: String? = null

  fun loadMatchRecord(matchRecordId: String) {

    // Update the current match ID being loaded
    currentLoadingMatchId = matchRecordId

    loadingJob = viewModelScope.launch {
      try {
        matchRecordDataUtil.getItemLive(matchRecordId).distinctUntilChanged().collectLatest { value
          ->
          // Only emit if this is still the current loading match
          if (currentLoadingMatchId == matchRecordId) {
            _matchRecordEvent.emit(value.toBasicMatchUIDetails())
          }
        }
      } catch (_: Exception) {
        // Handle cancellation gracefully
        if (currentLoadingMatchId == matchRecordId) {
          _matchRecordEvent.emit(null)
        }
      }
    }
  }

  fun clearLoadingState() {
    // Cancel the loading job
    loadingJob?.cancel()

    // Clear the current match ID
    currentLoadingMatchId = null

    // Clear the state
    _matchRecordEvent.value = null
  }

  fun reset(matchRecordID: String, resetFull: Boolean = false) {
    viewModelScope.launch {
      recordMutex.withLock {
        withContext(ioDispatcher) {
          val matchRecord = matchRecordDataUtil.getItem(matchRecordID)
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
          } else {
            if (matchRecord.isTeam1CurrentlyBatting()) {
              matchRecord.team1Detail.runs = 0
              matchRecord.team1Detail.wickets = 0
              matchRecord.team1Detail.balls = 0
            } else {
              matchRecord.team2Detail.runs = 0
              matchRecord.team2Detail.wickets = 0
              matchRecord.team2Detail.balls = 0
              matchRecord.rrrAtSecondInningStart = ""
            }
          }
          matchRecordDataUtil.update(matchRecord)
        }
      }
    }
  }

  fun setRun(matchRecordID: String, runCount: Int, increase: Boolean = true) {
    viewModelScope.launch {
      recordMutex.withLock {
        withContext(ioDispatcher) {
          val matchRecord = matchRecordDataUtil.getItem(matchRecordID)
          val team1CurrentlyBatting = matchRecord.isTeam1CurrentlyBatting()
          if (increase) {
            val batting =
              if (team1CurrentlyBatting) matchRecord.team1Detail else matchRecord.team2Detail
            val other =
              if (team1CurrentlyBatting) matchRecord.team2Detail else matchRecord.team1Detail
            // In the chase a single hit can pass the target by at most a six.
            if (matchRecord.isFirstInningComplete && batting.runs + runCount > other.runs + 6) {
              return@withContext
            }
            batting.runs += runCount
          } else {
            if (team1CurrentlyBatting) {
              if (matchRecord.team1Detail.runs - runCount < 0) return@withContext
              matchRecord.team1Detail.runs -= runCount
            } else {
              if (matchRecord.team2Detail.runs - runCount < 0) return@withContext
              matchRecord.team2Detail.runs -= runCount
            }
          }
          matchRecord.markStarted()
          matchRecordDataUtil.update(matchRecord)
        }
      }
    }
  }

  /** Scores a wide or no-ball as the saved [rule] says. */
  fun addExtra(matchRecordID: String, rule: ExtrasRule) {
    if (rule == ExtrasRule.REBALL_ONLY) return
    viewModelScope.launch {
      recordMutex.withLock {
        withContext(ioDispatcher) {
          val matchRecord = matchRecordDataUtil.getItem(matchRecordID)
          val team1CurrentlyBatting = matchRecord.isTeam1CurrentlyBatting()
          val batting =
            if (team1CurrentlyBatting) matchRecord.team1Detail else matchRecord.team2Detail
          val other =
            if (team1CurrentlyBatting) matchRecord.team2Detail else matchRecord.team1Detail
          val countsAsBall = rule == ExtrasRule.RUN_ONLY_NO_REBALL
          if (countsAsBall && batting.balls >= matchRecord.ballsPerInning) return@withContext
          if (matchRecord.isFirstInningComplete && batting.runs + 1 > other.runs + 6) {
            return@withContext
          }
          batting.runs++
          if (countsAsBall) batting.balls++
          matchRecord.markStarted()
          matchRecordDataUtil.update(matchRecord)
        }
      }
    }
  }

  fun setWicket(matchRecordID: String, increase: Boolean = true) {
    viewModelScope.launch {
      recordMutex.withLock {
        withContext(ioDispatcher) {
          val matchRecord = matchRecordDataUtil.getItem(matchRecordID)
          val team1CurrentlyBatting = matchRecord.isTeam1CurrentlyBatting()
          if (increase) {
            if (team1CurrentlyBatting) {
              if (matchRecord.team1Detail.wickets >= MAX_WICKETS) return@withContext
              matchRecord.team1Detail.wickets++
            } else {
              if (matchRecord.team2Detail.wickets >= MAX_WICKETS) return@withContext
              matchRecord.team2Detail.wickets++
            }
          } else {
            if (team1CurrentlyBatting) {
              if (matchRecord.team1Detail.wickets - 1 < 0) return@withContext
              matchRecord.team1Detail.wickets--
            } else {
              if (matchRecord.team2Detail.wickets - 1 < 0) return@withContext
              matchRecord.team2Detail.wickets--
            }
          }
          matchRecord.markStarted()
          matchRecordDataUtil.update(matchRecord)
        }
      }
    }
  }

  fun setBall(matchRecordID: String, ballCount: Int, increase: Boolean = true) {
    viewModelScope.launch {
      recordMutex.withLock {
        withContext(ioDispatcher) {
          val matchRecord = matchRecordDataUtil.getItem(matchRecordID)
          val team1CurrentlyBatting = matchRecord.isTeam1CurrentlyBatting()
          if (increase) {
            if (team1CurrentlyBatting) {
              if (matchRecord.team1Detail.balls + ballCount > matchRecord.ballsPerInning) {
                return@withContext
              }
              matchRecord.team1Detail.balls += ballCount
            } else {
              if (matchRecord.team2Detail.balls + ballCount > matchRecord.ballsPerInning) {
                return@withContext
              }
              matchRecord.team2Detail.balls += ballCount
            }
          } else {
            if (team1CurrentlyBatting) {
              if (matchRecord.team1Detail.balls - ballCount < 0) return@withContext
              matchRecord.team1Detail.balls -= ballCount
            } else {
              if (matchRecord.team2Detail.balls - ballCount < 0) return@withContext
              matchRecord.team2Detail.balls -= ballCount
            }
          }
          matchRecord.markStarted()
          matchRecordDataUtil.update(matchRecord)
        }
      }
    }
  }

  fun endInning(matchRecordID: String) {
    viewModelScope.launch {
      recordMutex.withLock {
        withContext(ioDispatcher) {
          val matchRecord = matchRecordDataUtil.getItem(matchRecordID)
          matchRecord.isFirstInningComplete = true
          matchRecord.rrrAtSecondInningStart = matchRecord.getRRR()
          matchRecordDataUtil.update(matchRecord)
        }
      }
    }
  }

  fun endMatch(matchRecordID: String) {
    viewModelScope.launch {
      recordMutex.withLock {
        withContext(ioDispatcher) {
          val matchRecord = matchRecordDataUtil.getItem(matchRecordID)
          matchRecord.finish()
          matchRecordDataUtil.update(matchRecord)
        }
      }
    }
  }

  fun editTotalOvers(matchRecordID: String, editedOversInBalls: Int) {
    viewModelScope.launch {
      recordMutex.withLock {
        withContext(ioDispatcher) {
          val matchRecord = matchRecordDataUtil.getItem(matchRecordID)
          val minBalls = maxOf(matchRecord.team1Detail.balls, matchRecord.team2Detail.balls, 1)
          if (editedOversInBalls < minBalls) return@withContext
          matchRecord.ballsPerInning = editedOversInBalls
          matchRecordDataUtil.update(matchRecord)
        }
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
