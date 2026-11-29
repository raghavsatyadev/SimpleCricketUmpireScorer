package io.github.raghavsatyadev.library.ui.dashboard

import androidx.compose.runtime.Composable
import io.github.raghavsatyadev.library.support.components.DarkRealDevicePreview
import io.github.raghavsatyadev.library.support.components.LightRealDevicePreview
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecord
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchStatus
import io.github.raghavsatyadev.library.support.models.db.match_record.TeamDetail
import io.github.raghavsatyadev.library.support.theme.AppTheme

internal fun sampleDashboardRecords(): List<MatchRecord> =
  listOf(
    MatchRecord(
      matchRecordId = "match_in_progress",
      startDateTime = 1745345640000L,
      endDateTime = 0L,
      team1Detail = TeamDetail(teamName = "Ahmedabad Royals", runs = 148, wickets = 6, balls = 120),
      team2Detail = TeamDetail(teamName = "Mumbai Strikers", runs = 92, wickets = 3, balls = 74),
      ballsPerInning = 120,
      didTeam1WonToss = true,
      isTeam1BattingFirst = true,
      isFirstInningComplete = true,
      rrrAtSecondInningStart = "7.45",
      status = MatchStatus.IN_PROGRESS,
      location = "Ahmedabad",
      matchAdminID = "preview_admin",
    ),
    MatchRecord(
      matchRecordId = "match_team1_won",
      startDateTime = 1745259240000L,
      endDateTime = 1745270040000L,
      team1Detail = TeamDetail(teamName = "Bengaluru Lions", runs = 176, wickets = 5, balls = 120),
      team2Detail = TeamDetail(teamName = "Chennai Kings", runs = 169, wickets = 8, balls = 120),
      ballsPerInning = 120,
      didTeam1WonToss = true,
      isTeam1BattingFirst = true,
      isFirstInningComplete = true,
      rrrAtSecondInningStart = "8.85",
      status = MatchStatus.TEAM_1_WON,
      location = "Bengaluru",
      matchAdminID = "preview_admin",
    ),
    MatchRecord(
      matchRecordId = "match_team2_won",
      startDateTime = 1745172840000L,
      endDateTime = 1745183640000L,
      team1Detail = TeamDetail(teamName = "Kolkata Knights", runs = 142, wickets = 9, balls = 120),
      team2Detail = TeamDetail(teamName = "Hyderabad Eagles", runs = 143, wickets = 4, balls = 111),
      ballsPerInning = 120,
      didTeam1WonToss = false,
      isTeam1BattingFirst = true,
      isFirstInningComplete = true,
      rrrAtSecondInningStart = "7.15",
      status = MatchStatus.TEAM_2_WON,
      location = "Kolkata",
      matchAdminID = "preview_admin",
    ),
    MatchRecord(
      matchRecordId = "match_draw",
      startDateTime = 1745086440000L,
      endDateTime = 1745097240000L,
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
    ),
  )

@LightRealDevicePreview
@Composable
private fun DashboardPopulatedLightPreview() {
  AppTheme(darkTheme = false) {
    DashboardContent(
      matchRecords = sampleDashboardRecords(),
      loaded = true,
      onAddMatchClick = {},
      onMatchClick = {},
      onCopyMatchRecord = {},
      onDeleteMatchRecord = {},
    )
  }
}

@DarkRealDevicePreview
@Composable
private fun DashboardPopulatedDarkPreview() {
  AppTheme(darkTheme = true) {
    DashboardContent(
      matchRecords = sampleDashboardRecords(),
      loaded = true,
      onAddMatchClick = {},
      onMatchClick = {},
      onCopyMatchRecord = {},
      onDeleteMatchRecord = {},
    )
  }
}

@LightRealDevicePreview
@Composable
private fun DashboardEmptyLightPreview() {
  AppTheme(darkTheme = false) {
    DashboardContent(
      matchRecords = emptyList(),
      loaded = true,
      onAddMatchClick = {},
      onMatchClick = {},
      onCopyMatchRecord = {},
      onDeleteMatchRecord = {},
    )
  }
}

@DarkRealDevicePreview
@Composable
private fun DashboardEmptyDarkPreview() {
  AppTheme(darkTheme = true) {
    DashboardContent(
      matchRecords = emptyList(),
      loaded = true,
      onAddMatchClick = {},
      onMatchClick = {},
      onCopyMatchRecord = {},
      onDeleteMatchRecord = {},
    )
  }
}

@DarkRealDevicePreview
@Composable
private fun DashboardDeleteDialogDarkPreview() {
  val records = sampleDashboardRecords()
  AppTheme(darkTheme = true) {
    DashboardContent(
      matchRecords = records,
      loaded = true,
      onAddMatchClick = {},
      onMatchClick = {},
      onCopyMatchRecord = {},
      onDeleteMatchRecord = {},
      initialPendingDelete = records.first(),
    )
  }
}
