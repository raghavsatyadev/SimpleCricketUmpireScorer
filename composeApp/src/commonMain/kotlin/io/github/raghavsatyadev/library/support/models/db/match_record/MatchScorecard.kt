package io.github.raghavsatyadev.library.support.models.db.match_record

import io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecordExtensions.getMatchTimings
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecordExtensions.getOvers
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecordExtensions.getTeamOvers
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecordExtensions.getTeamRunsAndWickets

private const val ALL_OUT_WICKETS = 10

/** The match as a plain-text scorecard, ready to share; the side that batted first leads. */
fun MatchRecord.toScorecardText(): String {
  val battingOrder = if (isTeam1BattingFirst) listOf(true, false) else listOf(false, true)
  val scores =
    battingOrder.joinToString("\n") { team1 ->
      val name = if (team1) team1Detail.teamName else team2Detail.teamName
      "$name: ${getTeamRunsAndWickets(team1)} ${getTeamOvers(team1)}"
    }
  return listOf(
      "${team1Detail.teamName} vs ${team2Detail.teamName} (${getOvers()} overs)",
      scores,
      resultLine(),
      listOf(location, getMatchTimings()).filter { it.isNotBlank() }.joinToString(" · "),
    )
    .filter { it.isNotBlank() }
    .joinToString("\n\n")
}

/** "A won by 12 runs" for the side batting first, "B won by 4 wickets" for the chasing side. */
private fun MatchRecord.resultLine(): String {
  val team1Won =
    when (status) {
      MatchStatus.TEAM_1_WON -> true
      MatchStatus.TEAM_2_WON -> false
      MatchStatus.DRAW -> return "Match tied"
      MatchStatus.NOT_STARTED,
      MatchStatus.IN_PROGRESS -> return "Match in progress"
    }
  val winner = if (team1Won) team1Detail else team2Detail
  val loser = if (team1Won) team2Detail else team1Detail
  val margin =
    if (team1Won == isTeam1BattingFirst) {
      counted(winner.runs - loser.runs, "run")
    } else {
      counted(ALL_OUT_WICKETS - winner.wickets, "wicket")
    }
  return "${winner.teamName} won by $margin"
}

private fun counted(count: Int, unit: String) = if (count == 1) "1 $unit" else "$count ${unit}s"
