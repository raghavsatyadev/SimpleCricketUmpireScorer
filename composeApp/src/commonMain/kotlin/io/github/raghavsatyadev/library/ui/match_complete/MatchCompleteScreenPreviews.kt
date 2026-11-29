package io.github.raghavsatyadev.library.ui.match_complete

import androidx.compose.runtime.Composable
import io.github.raghavsatyadev.library.support.components.DarkRealDevicePreview
import io.github.raghavsatyadev.library.support.components.LightRealDevicePreview
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecord
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecordExtensions.toBasicMatchUIDetails
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchStatus
import io.github.raghavsatyadev.library.support.models.db.match_record.TeamDetail
import io.github.raghavsatyadev.library.support.theme.AppTheme

private fun sampleCompletedMatch(status: MatchStatus): MatchRecord =
  when (status) {
    MatchStatus.TEAM_2_WON ->
      MatchRecord(
        matchRecordId = "sample_team2_won",
        startDateTime = 1745345640000L,
        endDateTime = 1745356440000L,
        team1Detail =
          TeamDetail(teamName = "Ahmedabad Royals", runs = 148, wickets = 6, balls = 120),
        team2Detail =
          TeamDetail(teamName = "Mumbai Strikers", runs = 152, wickets = 4, balls = 116),
        ballsPerInning = 120,
        didTeam1WonToss = true,
        isTeam1BattingFirst = true,
        isFirstInningComplete = true,
        rrrAtSecondInningStart = "7.45",
        status = MatchStatus.TEAM_2_WON,
        location = "Ahmedabad",
        matchAdminID = "preview_admin",
      )
    MatchStatus.DRAW ->
      MatchRecord(
        matchRecordId = "sample_draw",
        startDateTime = 1745345640000L,
        endDateTime = 1745356440000L,
        team1Detail = TeamDetail(teamName = "Delhi Capitals", runs = 155, wickets = 7, balls = 120),
        team2Detail = TeamDetail(teamName = "Jaipur Royals", runs = 155, wickets = 6, balls = 120),
        ballsPerInning = 120,
        didTeam1WonToss = true,
        isTeam1BattingFirst = true,
        isFirstInningComplete = true,
        rrrAtSecondInningStart = "7.80",
        status = MatchStatus.DRAW,
        location = "New Delhi",
        matchAdminID = "preview_admin",
      )
    else ->
      MatchRecord(
        matchRecordId = "sample_team1_won",
        startDateTime = 1745345640000L,
        endDateTime = 1745356440000L,
        team1Detail =
          TeamDetail(teamName = "Bengaluru Lions", runs = 176, wickets = 5, balls = 120),
        team2Detail = TeamDetail(teamName = "Chennai Kings", runs = 169, wickets = 8, balls = 120),
        ballsPerInning = 120,
        didTeam1WonToss = true,
        isTeam1BattingFirst = true,
        isFirstInningComplete = true,
        rrrAtSecondInningStart = "8.85",
        status = MatchStatus.TEAM_1_WON,
        location = "Bengaluru",
        matchAdminID = "preview_admin",
      )
  }

@LightRealDevicePreview
@Composable
private fun MatchCompleteWonLightPreview() {
  val record = sampleCompletedMatch(MatchStatus.TEAM_2_WON)
  AppTheme(darkTheme = false) {
    MatchCompleteContent(
      matchRecord = record,
      team1Details = record.toBasicMatchUIDetails(true),
      team2Details = record.toBasicMatchUIDetails(false),
    )
  }
}

@DarkRealDevicePreview
@Composable
private fun MatchCompleteWonDarkPreview() {
  val record = sampleCompletedMatch(MatchStatus.TEAM_2_WON)
  AppTheme(darkTheme = true) {
    MatchCompleteContent(
      matchRecord = record,
      team1Details = record.toBasicMatchUIDetails(true),
      team2Details = record.toBasicMatchUIDetails(false),
    )
  }
}

@LightRealDevicePreview
@Composable
private fun MatchCompleteLostLightPreview() {
  val record = sampleCompletedMatch(MatchStatus.TEAM_2_WON)
  AppTheme(darkTheme = false) {
    MatchCompleteContent(
      matchRecord = record,
      team1Details = record.toBasicMatchUIDetails(true),
      team2Details = record.toBasicMatchUIDetails(false),
      initialShowTeam1 = true,
    )
  }
}

@DarkRealDevicePreview
@Composable
private fun MatchCompleteTeam1WonDarkPreview() {
  val record = sampleCompletedMatch(MatchStatus.TEAM_1_WON)
  AppTheme(darkTheme = true) {
    MatchCompleteContent(
      matchRecord = record,
      team1Details = record.toBasicMatchUIDetails(true),
      team2Details = record.toBasicMatchUIDetails(false),
    )
  }
}

@LightRealDevicePreview
@Composable
private fun MatchCompleteDrawLightPreview() {
  val record = sampleCompletedMatch(MatchStatus.DRAW)
  AppTheme(darkTheme = false) {
    MatchCompleteContent(
      matchRecord = record,
      team1Details = record.toBasicMatchUIDetails(true),
      team2Details = record.toBasicMatchUIDetails(false),
    )
  }
}
