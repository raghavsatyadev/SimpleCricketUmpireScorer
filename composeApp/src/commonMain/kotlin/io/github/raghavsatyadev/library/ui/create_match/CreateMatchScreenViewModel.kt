package io.github.raghavsatyadev.library.ui.create_match

import androidx.lifecycle.viewModelScope
import io.github.raghavsatyadev.library.support.components.UiStateManager
import io.github.raghavsatyadev.library.support.core.CoreScreenViewModel
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecord
import io.github.raghavsatyadev.library.support.models.db.match_record.TeamDetail
import io.github.raghavsatyadev.library.support.models.essential.CustomError
import io.github.raghavsatyadev.library.support.models.essential.ErrorCode
import io.github.raghavsatyadev.library.support.models.essential.UiState
import io.github.raghavsatyadev.library.support.repository.MatchRecordRepository
import kotlin.time.Clock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** A form field a validation message belongs to, so the screen shows it under that field. */
enum class MatchField {
  TEAM_1,
  TEAM_2,
  OVERS,
  LOCATION,
}

/**
 * A validation failure tied to one [field] of the create-match form. Typing into any of [clearedBy]
 * clears it: a clash between two fields (same team names) goes away when either one changes, not
 * only the one it is shown under.
 */
class MatchFieldError(
  val field: MatchField,
  message: String,
  val clearedBy: Set<MatchField> = setOf(field),
) : Exception(message)

class CreateMatchScreenViewModel(
  private val matchRecordRepository: MatchRecordRepository,
  uiStateManager: UiStateManager,
) : CoreScreenViewModel(uiStateManager) {
  private val _matchRecordFlow = MutableStateFlow<MatchRecord?>(null)
  private val _createMatchRecordEvent = MutableStateFlow<UiState<MatchRecord>>(UiState.Initial)

  val createMatchRecordEvent = _createMatchRecordEvent.asStateFlow()

  fun setMatchRecord(matchRecord: MatchRecord) {
    viewModelScope.launch { _matchRecordFlow.emit(matchRecord) }
  }

  fun resetMatchRecord() {
    viewModelScope.launch { _matchRecordFlow.emit(null) }
  }

  fun saveMatchRecord(
    matchDateTime: Long,
    team1Name: String,
    team2Name: String,
    inningOver: String,
    didTeam1WinToss: Boolean,
    isTeam1BattingFirst: Boolean,
    matchLocation: String,
  ) {
    executeWithLoader {
      try {
        validateMatchDetails(matchLocation, inningOver, team1Name, team2Name)
        val matchRecord =
          MatchRecord(
            location = matchLocation.trim(),
            startDateTime = matchDateTime,
            ballsPerInning = inningOver.trim().toInt() * 6,
            team1Detail = TeamDetail(teamName = team1Name.trim()),
            team2Detail = TeamDetail(teamName = team2Name.trim()),
            didTeam1WonToss = didTeam1WinToss,
            isTeam1BattingFirst = isTeam1BattingFirst,
            localUpdateDateTime = Clock.System.now().toEpochMilliseconds(),
            matchAdminID = "",
          )

        val record = matchRecordRepository.insert(matchRecord)
        _createMatchRecordEvent.emit(UiState.Success(record))
      } catch (e: Exception) {
        _createMatchRecordEvent.emit(UiState.Error(CustomError(ErrorCode.UNKNOWN_ERROR, e)))
      }
    }
  }

  /** Checks the fields from top to bottom, in the order the screen shows them. */
  private fun validateMatchDetails(
    matchLocation: String,
    inningOver: String,
    team1Name: String,
    team2Name: String,
  ) {
    val overs = inningOver.trim().toIntOrNull()
    when {
      team1Name.isBlank() -> throw MatchFieldError(MatchField.TEAM_1, "Please enter team 1 name")
      team2Name.isBlank() -> throw MatchFieldError(MatchField.TEAM_2, "Please enter team 2 name")
      team1Name.trim().equals(team2Name.trim(), ignoreCase = true) ->
        throw MatchFieldError(
          MatchField.TEAM_2,
          "Team 1 and team 2 need different names",
          clearedBy = setOf(MatchField.TEAM_1, MatchField.TEAM_2),
        )
      inningOver.isBlank() -> throw MatchFieldError(MatchField.OVERS, "Please enter match overs")
      overs == null || overs !in 1..MAX_OVERS ->
        throw MatchFieldError(MatchField.OVERS, "Overs per inning must be from 1 to $MAX_OVERS")
      matchLocation.isBlank() ->
        throw MatchFieldError(MatchField.LOCATION, "Please enter match location")
    }
  }

  fun createMatchEventConsumed() {
    _createMatchRecordEvent.value = UiState.Initial
  }

  private companion object {
    const val MAX_OVERS = 100
  }
}
