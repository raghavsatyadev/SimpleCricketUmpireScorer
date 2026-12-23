package io.github.raghavsatyadev.library.ui.create_match

import io.github.raghavsatyadev.library.support.components.UiStateManager
import io.github.raghavsatyadev.library.support.core.CoreScreenViewModel
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecord
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecordExtensions.oversToBalls
import io.github.raghavsatyadev.library.support.models.db.match_record.TeamDetail
import io.github.raghavsatyadev.library.support.models.essential.CustomError
import io.github.raghavsatyadev.library.support.models.essential.ErrorCode
import io.github.raghavsatyadev.library.support.models.essential.UiState
import io.github.raghavsatyadev.library.support.repository.MatchRecordRepository
import io.github.raghavsatyadev.library.ui.match_record.MAX_OVERS_PER_INNING
import io.github.raghavsatyadev.library.ui.match_record.OversInputPattern
import kotlin.time.Clock
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.jetbrains.compose.resources.StringResource
import scus.composeapp.generated.resources.Res
import scus.composeapp.generated.resources.warning_match_location
import scus.composeapp.generated.resources.warning_overs
import scus.composeapp.generated.resources.warning_overs_invalid
import scus.composeapp.generated.resources.warning_overs_range
import scus.composeapp.generated.resources.warning_same_team_names
import scus.composeapp.generated.resources.warning_team_1_name
import scus.composeapp.generated.resources.warning_team_2_name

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
  val messageRes: StringResource,
  val formatArg: Int? = null,
  val clearedBy: Set<MatchField> = setOf(field),
) : Exception()

class CreateMatchScreenViewModel(
  private val matchRecordRepository: MatchRecordRepository,
  uiStateManager: UiStateManager,
) : CoreScreenViewModel(uiStateManager) {
  private val _createMatchRecordEvent = MutableStateFlow<UiState<MatchRecord>>(UiState.Initial)
  val createMatchRecordEvent = _createMatchRecordEvent.asStateFlow()

  private val _isSaving = MutableStateFlow(false)
  val isSaving = _isSaving.asStateFlow()

  fun saveMatchRecord(
    matchDateTime: Long,
    team1Name: String,
    team2Name: String,
    inningOver: String,
    didTeam1WinToss: Boolean,
    isTeam1BattingFirst: Boolean,
    matchLocation: String,
  ) {
    if (_isSaving.value) return
    val ballsPerInning =
      try {
        validateMatchDetails(matchLocation, inningOver, team1Name, team2Name)
      } catch (e: MatchFieldError) {
        _createMatchRecordEvent.value = UiState.Error(CustomError(ErrorCode.UNKNOWN_ERROR, e))
        return
      }
    _isSaving.value = true
    val matchRecord =
      MatchRecord(
        location = matchLocation.trim(),
        startDateTime = matchDateTime,
        ballsPerInning = ballsPerInning,
        team1Detail = TeamDetail(teamName = team1Name.trim()),
        team2Detail = TeamDetail(teamName = team2Name.trim()),
        didTeam1WonToss = didTeam1WinToss,
        isTeam1BattingFirst = isTeam1BattingFirst,
        localUpdateDateTime = Clock.System.now().toEpochMilliseconds(),
        matchAdminID = "",
      )
    launchSafe(
      onError = { e ->
        _isSaving.value = false
        _createMatchRecordEvent.value =
          UiState.Error(
            CustomError(ErrorCode.UNKNOWN_ERROR, e as? Exception ?: Exception(e.message, e))
          )
      }
    ) {
      try {
        val record = matchRecordRepository.insert(matchRecord)
        _createMatchRecordEvent.emit(UiState.Success(record))
      } catch (e: CancellationException) {
        _isSaving.value = false
        throw e
      } catch (e: Exception) {
        _isSaving.value = false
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
  ): Int {
    val trimmedOvers = inningOver.trim()
    val balls =
      if (OversInputPattern.matches(trimmedOvers)) {
        runCatching { oversToBalls(trimmedOvers) }.getOrNull()
      } else {
        null
      }
    when {
      team1Name.isBlank() ->
        throw MatchFieldError(MatchField.TEAM_1, Res.string.warning_team_1_name)
      team2Name.isBlank() ->
        throw MatchFieldError(MatchField.TEAM_2, Res.string.warning_team_2_name)
      team1Name.trim().equals(team2Name.trim(), ignoreCase = true) ->
        throw MatchFieldError(
          MatchField.TEAM_2,
          Res.string.warning_same_team_names,
          clearedBy = setOf(MatchField.TEAM_1, MatchField.TEAM_2),
        )
      trimmedOvers.isBlank() -> throw MatchFieldError(MatchField.OVERS, Res.string.warning_overs)
      balls == null -> throw MatchFieldError(MatchField.OVERS, Res.string.warning_overs_invalid)
      balls !in 1..MAX_BALLS ->
        throw MatchFieldError(
          MatchField.OVERS,
          Res.string.warning_overs_range,
          formatArg = MAX_OVERS_PER_INNING,
        )
      matchLocation.isBlank() ->
        throw MatchFieldError(MatchField.LOCATION, Res.string.warning_match_location)
    }
    return balls
  }

  fun createMatchEventConsumed() {
    _createMatchRecordEvent.value = UiState.Initial
  }

  private companion object {
    const val MAX_BALLS = MAX_OVERS_PER_INNING * 6
  }
}
