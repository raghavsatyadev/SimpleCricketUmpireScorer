package io.github.raghavsatyadev.library.ui.match_record

import androidx.compose.runtime.Composable
import io.github.raghavsatyadev.library.support.components.DarkRealDevicePreview
import io.github.raghavsatyadev.library.support.components.LightRealDevicePreview
import io.github.raghavsatyadev.library.support.models.BasicMatchUIDetails
import io.github.raghavsatyadev.library.support.theme.AppTheme

private val firstInningSample =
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

private val secondInningChaseSample =
  BasicMatchUIDetails(
    currentTeamName = "Mumbai Strikers",
    currentRunsAndWickets = "78-4",
    currentFormattedOvers = "7.3 / 10.0",
    totalOvers = "10",
    currentCRR = "10.40",
    isFirstInningComplete = true,
    currentRRR = "12.40",
    requiredRunsBalls = "31 (15)",
    currentOvers = "7.3",
    isTeam1 = false,
    otherTeamName = "Ahmedabad Royals",
    otherTeamRunsAndWickets = "108-5",
    otherTeamOvers = "(10.0)",
    location = "Ahmedabad",
    matchTimings = "22 Apr 2025, 11:44 AM",
  )

@LightRealDevicePreview
@Composable
private fun MatchRecordFirstInningLightPreview() {
  AppTheme(darkTheme = false) { MatchRecordContent(record = firstInningSample) }
}

@DarkRealDevicePreview
@Composable
private fun MatchRecordFirstInningDarkPreview() {
  AppTheme(darkTheme = true) { MatchRecordContent(record = firstInningSample) }
}

@LightRealDevicePreview
@Composable
private fun MatchRecordChaseLightPreview() {
  AppTheme(darkTheme = false) { MatchRecordContent(record = secondInningChaseSample) }
}

@DarkRealDevicePreview
@Composable
private fun MatchRecordChaseDarkPreview() {
  AppTheme(darkTheme = true) { MatchRecordContent(record = secondInningChaseSample) }
}

@DarkRealDevicePreview
@Composable
private fun MatchRecordResetDialogDarkPreview() {
  AppTheme(darkTheme = true) {
    MatchRecordContent(record = secondInningChaseSample, showResetDialog = true)
  }
}
