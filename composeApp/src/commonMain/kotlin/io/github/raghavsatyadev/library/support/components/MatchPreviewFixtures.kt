package io.github.raghavsatyadev.library.support.components

import io.github.raghavsatyadev.library.support.models.BasicMatchUIDetails
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecord
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchStatus
import io.github.raghavsatyadev.library.support.models.db.match_record.TeamDetail

internal const val SAMPLE_MATCH_START_MILLIS = 1745345640000L

internal fun sampleDashboardRecords(): List<MatchRecord> =
  listOf(
    MatchRecord(
      matchRecordId = "match_in_progress",
      startDateTime = SAMPLE_MATCH_START_MILLIS,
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

internal fun sampleCompletedMatch(status: MatchStatus): MatchRecord =
  when (status) {
    MatchStatus.TEAM_2_WON ->
      MatchRecord(
        matchRecordId = "sample_team2_won",
        startDateTime = SAMPLE_MATCH_START_MILLIS,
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
        startDateTime = SAMPLE_MATCH_START_MILLIS,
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
        startDateTime = SAMPLE_MATCH_START_MILLIS,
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

internal val firstInningSampleDetails =
  BasicMatchUIDetails(
    currentTeamName = "Ahmedabad Royals",
    currentRunsAndWickets = "64-2",
    currentFormattedOvers = "6.4 / 10.0",
    totalOvers = "10",
    currentCRR = "9.60",
    isFirstInningComplete = false,
    currentOvers = "6.4",
    isTeam1 = true,
    otherTeamName = "Mumbai Strikers",
    otherTeamRunsAndWickets = "0-0",
    otherTeamOvers = "(0.0)",
    location = "Ahmedabad",
    matchTimings = "22 Apr 2025, 11:44 AM",
  )

internal val secondInningChaseSampleDetails =
  BasicMatchUIDetails(
    currentTeamName = "Mumbai Strikers",
    currentRunsAndWickets = "78-4",
    currentFormattedOvers = "7.3 / 10.0",
    totalOvers = "10",
    currentCRR = "10.40",
    isFirstInningComplete = true,
    currentRRR = "12.40",
    requiredRunsBalls = "31 runs from 15 balls",
    currentOvers = "7.3",
    isTeam1 = false,
    otherTeamName = "Ahmedabad Royals",
    otherTeamRunsAndWickets = "108-5",
    otherTeamOvers = "(10.0)",
    location = "Ahmedabad",
    matchTimings = "22 Apr 2025, 11:44 AM",
  )
