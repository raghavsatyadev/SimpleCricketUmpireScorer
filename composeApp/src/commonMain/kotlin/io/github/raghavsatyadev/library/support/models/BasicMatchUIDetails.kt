package io.github.raghavsatyadev.library.support.models

import io.github.raghavsatyadev.library.support.models.db.match_record.MatchStatus

/**
 * Basic match ui details
 *
 * @property currentTeamName The name of the team currently batting.
 * @property currentRunsAndWickets The current runs and wickets in the format "runs/wickets".
 * @property currentFormattedOvers The current overs formatted as "10.5/50.0"
 * @property currentOvers The current overs in format "10.5"
 * @property totalOvers The total overs allocated for the match.
 * @property currentCRR The current run rate (CRR) of the batting team.
 * @property isFirstInningComplete Indicates if the first inning is complete.
 * @property currentRRR The required run rate (RRR) for the chasing team.
 * @property requiredRunsBalls The required runs and balls remaining in the format "runs (balls)".
 * @property matchStatus The current status of the match [MatchStatus]
 */
data class BasicMatchUIDetails(
  val currentTeamName: String,
  val currentRunsAndWickets: String,
  val currentFormattedOvers: String,
  val currentOvers: String,
  val totalOvers: String,
  val currentCRR: String,
  val isFirstInningComplete: Boolean = false,
  val currentRRR: String = "",
  val requiredRunsBalls: String = "",
  val matchStatus: MatchStatus = MatchStatus.IN_PROGRESS,
  /** True when these details are team 1's. */
  val isTeam1: Boolean = true,
  /** The name of the other team, the one not in these details. */
  val otherTeamName: String = "",
  /** The other team's score as the match card shows it: "runs-wickets". */
  val otherTeamRunsAndWickets: String = "",
  /** The overs the other team has batted, as the match card shows them: "(overs)". */
  val otherTeamOvers: String = "",
  val location: String = "",
  /** When the match started and, once it is over, ended. */
  val matchTimings: String = "",
  /** Wickets lost by the batting side (0..10). */
  val currentWickets: Int = 0,
  /** Legal balls bowled to the batting side. */
  val currentBalls: Int = 0,
  /** Minimum valid total balls per innings (max of both teams' bowled balls). */
  val minTotalBalls: Int = 0,
  /** Total legal balls allocated per innings. */
  val ballsPerInning: Int = 0,
)
